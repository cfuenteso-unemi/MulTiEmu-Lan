package com.multiemulan.shared.lan.gba

import com.multiemulan.shared.lan.core.LanChannel
import com.multiemulan.shared.lan.core.LanPeerDisconnected
import com.multiemulan.shared.lan.core.PING_COUNT
import java.nio.ByteBuffer
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

/** Each endpoint owns one emulated GBA. The host initiates Multi-Player transfers. */
class GbaLink(private val channel: LanChannel, host: Boolean) {
    private val player = if (host) 1 else 2

    fun handshake(): GbaMultiPak {
        val hello = byteArrayOf(71, 66, 65, 7, player.toByte())
        channel.send(hello)
        hello[4] = (3 - player).toByte()
        check(channel.receive(hello.size).contentEquals(hello)) { "Protocolo GBA Link incompatible." }

        val epoch = if (player == 1) {
            ByteBuffer.allocate(8).putLong(System.currentTimeMillis()).array().also(channel::send)
        } else {
            channel.receive(8)
        }
        val epochMillis = ByteBuffer.wrap(epoch).long
        check(epochMillis in 0L..4_102_444_800_000L) { "RTC GBA fuera de rango." }
        val samples = LongArray(PING_COUNT)
        for (sender in 1..2) {
            for (index in samples.indices) {
                val ping = byteArrayOf(sender.toByte(), index.toByte())
                if (sender == player) {
                    val start = System.nanoTime()
                    channel.send(ping)
                    check(channel.receive(ping.size).contentEquals(ping)) { "Eco GBA inesperado." }
                    samples[index] = System.nanoTime() - start
                } else {
                    check(channel.receive(ping.size).contentEquals(ping)) { "Sonda GBA inesperada." }
                    channel.send(ping)
                }
            }
        }
        samples.sort()
        return GbaMultiPak(channel, player, epochMillis, samples[samples.size / 2])
    }

    internal data class Frame(
        val number: Long,
        val buttons: Int,
        val event: Long,
        val queuedAt: Long = System.nanoTime(),
    )

    /** One reader and one writer own the socket after the capability exchange. */
    internal class Serial(private val channel: LanChannel, private val player: Int) : AutoCloseable {
        private val outgoing = ArrayBlockingQueue<Frame>(QUEUE_CAPACITY)
        private val incoming = ArrayBlockingQueue<Frame>(QUEUE_CAPACITY)
        private val events = ArrayBlockingQueue<Frame>(QUEUE_CAPACITY)
        @Volatile var sendQueueNanos = 0L
            private set
        @Volatile var tcpWriteNanos = 0L
            private set
        private val closed = AtomicBoolean()
        private val failure = AtomicReference<Exception>()
        private val writer = Thread(::writeFrames, "GBA LAN send").apply { isDaemon = true }
        private val reader = Thread(::readFrames, "GBA LAN receive").apply { isDaemon = true }

        fun start() {
            writer.start()
            reader.start()
        }

        fun send(frame: Frame) {
            checkFailure()
            if (!closed.get()) {
                check(outgoing.offer(frame)) { "La cola de envío GBA está llena." }
            }
        }

        fun awaitInput(number: Long): Frame {
            while (true) {
                checkFailure()
                if (closed.get()) throw LanPeerDisconnected()
                val frame = incoming.poll(10, TimeUnit.MILLISECONDS) ?: continue
                check(frame.number == number) { "Fotograma de entrada GBA inesperado." }
                checkFailure()
                return frame
            }
        }
        fun takeEvent(): Frame? = events.poll()

        fun checkFailure() {
            failure.get()?.let { throw it }
        }

        private fun writeFrames() = onWire {
            val packet = ByteBuffer.allocate(PACKET_SIZE)
            while (!closed.get()) {
                val frame = outgoing.take()
                packet.clear()
                packet.putLong(frame.number).putShort(frame.buttons.toShort()).putLong(frame.event)
                val now = System.nanoTime()
                sendQueueNanos = now - frame.queuedAt
                channel.send(packet.array())
                tcpWriteNanos = System.nanoTime() - now
            }
        }

        private fun readFrames() = onWire {
            var expected = 0L
            while (!closed.get()) {
                val packet = ByteBuffer.wrap(channel.receive(PACKET_SIZE))
                val number = packet.long
                val buttons = packet.short.toInt() and 0xffff
                val event = packet.long
                check(number == expected++) { "Fotograma Multi-Pak inesperado." }
                check(validEvent(event)) { "Evento SIO inválido." }
                val frame = Frame(number, buttons, event)
                // Inputs keep their two-frame delay. Cable events preserve TCP order
                // and can be applied at the next boundary in either direction.
                if (event != NO_EVENT) {
                    check(events.offer(frame)) { "La cola SIO está llena." }
                }
                check(incoming.offer(frame)) { "La cola de recepción GBA está llena." }
            }
        }

        private fun validEvent(event: Long): Boolean = when {
            event == NO_EVENT -> true
            event < 0 -> false
            // P2 receives a start containing baud and word. P1 receives a reply
            // containing the original frame number and a word or a rejection.
            player == 2 -> event <= 0x3ffff
            else -> (event and 0x1ffffL) <= 0x10000
        }

        private inline fun onWire(work: () -> Unit) {
            try {
                work()
            } catch (error: Exception) {
                if (!closed.get()) {
                    failure.compareAndSet(null, error)
                    close()
                }
            }
        }

        override fun close() {
            if (closed.compareAndSet(false, true)) {
                try {
                    channel.close()
                } finally {
                    reader.interrupt()
                    writer.interrupt()
                }
            }
        }

        companion object {
            const val NO_EVENT = -1L
            private const val PACKET_SIZE = 18
            private const val QUEUE_CAPACITY = 256
        }
    }

    companion object { const val SERVICE = "_multiemu-gba._tcp" }
}
