package com.multiemulan.shared.lan.snes

import com.multiemulan.shared.lan.core.LanProtocolException
import java.io.IOException
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread

/** What the rollback needs from an emulator core. */
interface RollbackHost {
    fun save(): ByteArray

    fun load(state: ByteArray)

    /** False when the saved states of this core differ between platforms (FBNeo), so they are not compared across them. */
    val portableState: Boolean get() = true

    /** Runs one frame. [present] is false while past frames are re-simulated: the host must not show video or play audio. */
    fun step(inputs: NesInputs, present: Boolean)
}

/**
 * Rollback netcode for two players. Your own buttons act on the next frame; the other player's buttons are predicted
 * (the last ones received). When the real buttons arrive and differ, the core goes back to the saved state of that
 * frame and re-simulates up to the present. It only waits when the peer is more than [MAX_LEAD] frames behind.
 * Both sides must use the same [INPUT_DELAY], which is part of protocol version 2.
 */
class RollbackPipeline(
    private val session: NesLockstep,
    private val frameNs: Long,
    private val host: RollbackHost,
) : AutoCloseable {
    private val outgoing = ArrayBlockingQueue<ByteArray>(128)
    private val failure = AtomicReference<Exception?>()
    private val hashes = mutableMapOf<Int, ByteArray>()
    private val hashWorker = Executors.newSingleThreadExecutor { Thread(it, "LAN SHA").apply { priority = Thread.MIN_PRIORITY } }
    private val lock = Object()
    @Volatile private var closed = false

    private val states = arrayOfNulls<ByteArray>(RING)
    private val localRing = IntArray(RING)
    private val remoteRing = IntArray(RING)
    private val predicted = IntArray(RING)
    @Volatile private var nextRemote = INPUT_DELAY
    @Volatile private var peerLead = 0
    private var checkedUpTo = 0
    private var nextCheckpoint = 0

    @Volatile var frame = 0
        private set
    @Volatile var rtt = -1L
        private set
    @Volatile var hashTime = 0L
        private set
    @Volatile var rollbacks = 0L
        private set
    var longestRollback = 0
        private set
    var waitNs = 0L
        private set

    /** Frames this side has simulated beyond the peer's confirmed buttons. */
    var delayFrames = 0
        private set

    /** Extra time to add to the frame period when this side is running ahead of the peer. */
    var syncNanos = 0L
        private set

    private val pingSamples = LongArray(PING_SAMPLES)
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
        synchronized(lock) { lock.notifyAll() }
    }

    private val reader = worker("LAN receive") {
        while (!closed) {
            val header = ByteBuffer.wrap(session.channel.receive(9))
            val type = header.get().toInt()
            val number = header.int
            val value = header.int
            when (type) {
                INPUT -> synchronized(lock) {
                    check(number == nextRemote) { "Entrada LAN inesperada: $number" }
                    check(number < frame + RING - 4) { "El otro jugador se adelantó demasiado." }
                    remoteRing[number % RING] = value and 0xffff
                    peerLead = value ushr 16
                    nextRemote = number + 1
                    lock.notifyAll()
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

    private fun checkpoint(number: Int, snapshot: ByteArray) {
        if (session.crossPlatform && !host.portableState) return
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

    private fun lastRemote(confirmed: Int) = if (confirmed > 0) remoteRing[(confirmed - 1) % RING] else 0

    private fun inputsFor(number: Int, remote: Int): NesInputs {
        val mine = localRing[number % RING]
        return if (session.isHost) NesInputs(mine, remote) else NesInputs(remote, mine)
    }

    private fun resimulate(from: Int, to: Int, confirmed: Int) {
        val snapshot = states[from % RING] ?: throw LanProtocolException("Falta el estado para repetir el fotograma $from.")
        host.load(snapshot)
        rollbacks++
        longestRollback = maxOf(longestRollback, to - from)
        val last = lastRemote(confirmed)
        for (number in from until to) {
            if (number > from) states[number % RING] = host.save()
            val remote = if (number < confirmed) remoteRing[number % RING] else last
            predicted[number % RING] = remote
            host.step(inputsFor(number, remote), present = false)
        }
    }

    /** Sends this side's buttons and simulates exactly one new frame, rolling back first if a prediction was wrong. */
    fun tick(buttons: Int) {
        require(buttons in 0..65535)
        failure.get()?.let { throw it }
        val now = frame
        if (now % 60 == 0) synchronized(this) {
            if (pingToken < 0) {
                pingToken = now
                send(PING, now)
            }
        }
        val lead = (now - nextRemote).coerceIn(0, 255)
        localRing[(now + INPUT_DELAY) % RING] = buttons
        send(INPUT, now + INPUT_DELAY, buttons or (lead shl 16))

        val waitStart = System.nanoTime()
        synchronized(lock) {
            while (now - nextRemote >= MAX_LEAD) {
                failure.get()?.let { throw it }
                check(!closed && System.nanoTime() - waitStart < 5_000_000_000L) { "Tiempo de espera LAN agotado." }
                lock.wait(20)
            }
        }
        failure.get()?.let { throw it }
        waitNs = System.nanoTime() - waitStart

        val confirmed = nextRemote
        val limit = minOf(confirmed, now)
        var wrong = -1
        for (number in checkedUpTo until limit) {
            if (predicted[number % RING] != remoteRing[number % RING]) {
                wrong = number
                break
            }
        }
        if (wrong >= 0) resimulate(wrong, now, confirmed)
        checkedUpTo = limit

        states[now % RING] = host.save()
        val remote = if (now < confirmed) remoteRing[now % RING] else lastRemote(confirmed)
        predicted[now % RING] = remote
        host.step(inputsFor(now, remote), present = true)
        frame = now + 1

        if (nextCheckpoint < frame && checkedUpTo >= nextCheckpoint && confirmed >= nextCheckpoint) {
            val snapshot = states[nextCheckpoint % RING]
            if (snapshot != null) checkpoint(nextCheckpoint, snapshot)
            nextCheckpoint += CHECKPOINT_PERIOD
        }

        delayFrames = lead
        val difference = lead - peerLead
        syncNanos = if (difference >= 2) frameNs * minOf(difference, 4) / 128 else 0L
    }

    override fun close() {
        closed = true
        session.close()
        writer.interrupt()
        hashWorker.shutdownNow()
        synchronized(lock) { lock.notifyAll() }
        reader.join()
        writer.join()
    }

    companion object {
        /** Frames between pressing a button and seeing its effect. Same on both sides. */
        const val INPUT_DELAY = 1
        const val MAX_LEAD = 8
        const val CHECKPOINT_PERIOD = 300
        private const val RING = 64
        private const val PING_SAMPLES = 5
        private const val INPUT = 1
        private const val PING = 2
        private const val PONG = 3
        private const val HASH = 4
    }
}
