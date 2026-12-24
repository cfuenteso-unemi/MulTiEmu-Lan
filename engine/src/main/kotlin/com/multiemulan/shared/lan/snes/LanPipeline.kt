package com.multiemulan.shared.lan.snes

import com.multiemulan.shared.lan.core.LanProtocolException

import java.io.IOException
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread
import com.multiemulan.shared.lan.core.PING_COUNT
import com.multiemulan.shared.lan.core.Timing
import kotlin.math.ceil

/** Only the emulation thread advances frame. Each sender owns its future input timeline. */
class LanPipeline(private val session: NesLockstep, private val frameNs: Long) : AutoCloseable {
    private val outgoing = ArrayBlockingQueue<ByteArray>(64)
    private val incoming = ArrayBlockingQueue<Int>(32)
    private val local = ArrayDeque<Int>()
    private val failure = AtomicReference<Exception?>()
    private val hashes = mutableMapOf<Int, ByteArray>()
    private val hashWorker = Executors.newSingleThreadExecutor { Thread(it, "LAN SHA").apply { priority = Thread.MIN_PRIORITY } }
    @Volatile private var closed = false
    private val timing = Timing()
    @Volatile var rtt = -1L
        private set
    val jitter get() = timing.jitter
    @Volatile var hashTime = 0L
        private set
    var frame = 0
        private set
    var delayFrames = 2
        private set
    var waitNs = 0L
        private set
    private var nextLocal = 2
    private var nextRemote = 2
    private var filteredRtt = -1.0
    private var filteredJitter = 0.0
    private var lowerReplies = 0
    private var targetDelay = 2

    // Called under the ping monitor, once per reply (normally every 60 frames).
    private fun observeDelay(elapsed: Long) {
        filteredRtt = if (filteredRtt < 0) elapsed.toDouble() else filteredRtt + (elapsed - filteredRtt) / 4
        filteredJitter += (jitter - filteredJitter) / 4
        val budget = maxOf(filteredRtt / 2 + filteredJitter, elapsed / 2.0 + jitter)
        val floor = if (filteredJitter >= frameNs / 4.0) 3 else 2
        val wanted = (1 + ceil(budget / frameNs).toInt()).coerceIn(floor, 8)
        if (wanted >= targetDelay) {
            targetDelay = wanted
            lowerReplies = 0
        } else if (++lowerReplies >= 5) {
            targetDelay--
            lowerReplies = 0
        }
    }

    private val pingSamples = LongArray(PING_COUNT)
    private var sampleIndex = 0
    private var sampleCount = 0
    private var pingToken = -1
    private var pingStart = 0L

    private fun worker(name: String, body: () -> Unit) = thread(name = name) {
        try {
            body()
        } catch (error: Exception) {
            if (!closed) fail(error)
        }
    }

    private fun fail(error: Exception) {
        failure.compareAndSet(null, error)
        session.close()
    }

    private val reader = worker("LAN receive") {
        while (!closed) {
            val header = ByteBuffer.wrap(session.channel.receive(9))
            val type = header.get().toInt()
            val number = header.int
            val value = header.int
            when (type) {
                INPUT -> {
                    check(number == nextRemote++ && value in 0..65535) { "Entrada LAN inesperada: $number" }
                    check(incoming.offer(value)) { "Demasiadas entradas LAN pendientes." }
                }
                PING -> send(PONG, number)
                PONG -> synchronized(this) {
                    check(number == pingToken && pingStart != 0L)
                    val elapsed = System.nanoTime() - pingStart
                    pingStart = 0
                    pingSamples[sampleIndex] = elapsed
                    sampleIndex = (sampleIndex + 1) % pingSamples.size
                    if (sampleCount < pingSamples.size) sampleCount++
                    if (sampleCount == pingSamples.size) {
                        rtt = pingSamples.sortedArray()[sampleCount / 2]
                        timing.observe(elapsed, ::observeDelay)
                        pingToken = -1
                    } else {
                        send(PING, pingToken)
                    }
                }
                HASH -> compare(number, session.channel.receive(32))
                else -> throw IOException("Mensaje LAN desconocido.")
            }
        }
    }
    private val writer = worker("LAN send") {
        while (!closed) {
            val packet = outgoing.take()
            if (packet[0].toInt() == PING) synchronized(this) { pingStart = System.nanoTime() }
            session.channel.send(packet)
        }
    }

    private fun send(type: Int, number: Int, value: Int = 0, payload: ByteArray = byteArrayOf()) {
        val bytes = ByteBuffer.allocate(9 + payload.size).put(type.toByte()).putInt(number).putInt(value).put(payload).array()
        check(outgoing.offer(bytes)) { "Cola de envío LAN llena." }
    }

    @Synchronized private fun compare(number: Int, digest: ByteArray) {
        val other = hashes.remove(number)
        if (other == null) {
            check(hashes.size < 4) { "Control de estado LAN pendiente." }
            hashes[number] = digest
        } else if (!other.contentEquals(digest)) {
            throw LanProtocolException("Desincronización en el fotograma $number.")
        }
    }

    fun checkpoint(snapshot: ByteArray) {
        val number = frame
        val owned = snapshot.copyOf()
        hashWorker.execute {
            try {
                val start = System.nanoTime()
                val digest = MessageDigest.getInstance("SHA-256").digest(owned)
                hashTime = System.nanoTime() - start
                compare(number, digest)
                send(HASH, number, payload = digest)
            } catch (error: Exception) {
                if (!closed) fail(error)
            }
        }
    }

    fun advance(buttons: Int): NesInputs {
        require(buttons in 0..65535)
        failure.get()?.let { throw it }
        if (frame % 60 == 0) synchronized(this) {
            if (pingToken < 0) {
                pingToken = frame
                send(PING, frame)
            }
            delayFrames = targetDelay
        }
        while (nextLocal <= frame + delayFrames) {
            send(INPUT, nextLocal++, buttons)
            local.addLast(buttons)
        }
        val own = if (frame < 2) 0 else local.removeFirst()
        val start = System.nanoTime()
        val other = if (frame < 2) 0 else {
            var value = incoming.poll()
            while (value == null) {
                failure.get()?.let { throw it }
                check(!closed && System.nanoTime() - start < 5_000_000_000L) { "Tiempo de espera LAN agotado." }
                value = incoming.poll(20, TimeUnit.MILLISECONDS)
            }
            value
        }
        waitNs = System.nanoTime() - start
        frame++
        return if (session.isHost) NesInputs(own, other) else NesInputs(other, own)
    }

    override fun close() {
        closed = true
        session.close()
        writer.interrupt()
        hashWorker.shutdownNow()
        reader.join()
        writer.join()
    }

    private companion object {
        const val INPUT = 1
        const val PING = 2
        const val PONG = 3
        const val HASH = 4
    }
}
