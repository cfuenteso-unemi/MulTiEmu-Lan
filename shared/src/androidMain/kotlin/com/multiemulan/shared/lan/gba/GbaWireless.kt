package com.multiemulan.shared.lan.gba

import com.multiemulan.shared.lan.core.LanChannel
import com.multiemulan.shared.lan.core.LanPeerDisconnected
import java.io.IOException
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

/**
 * Carries the GBA Wireless Adapter packets of gpSP between two phones.
 * Every phone emulates one GBA, so nothing here is lockstepped.
 * Frame: type (1 byte), payload length (2 bytes, big endian), payload.
 * Type 0 is a keep-alive, type 1 is a gpSP packet addressed to the other player.
 */
class GbaWireless private constructor(private val channel: LanChannel, val host: Boolean) : AutoCloseable {
    /** libretro client ids: the host is 0 and the guest is 1. */
    val localId = if (host) 0 else 1
    private val peerId = 1 - localId
    private val closed = AtomicBoolean()
    private val failure = AtomicReference<Exception>()
    @Volatile private var attached = false

    /** Starts the gpSP session and the two network threads. Call it from the core thread once the game is loaded. */
    fun attach() {
        check(GpspRfu.begin(localId)) { "El puente inalámbrico ya está en uso." }
        attached = true
        if (host) GpspRfu.peerConnected(peerId)
        Thread(::writeFrames, "GBA RFU send").apply { isDaemon = true }.start()
        Thread(::readFrames, "GBA RFU receive").apply { isDaemon = true }.start()
    }

    fun checkFailure() {
        failure.get()?.let { throw it }
    }

    private fun writeFrames() = onWire {
        var lastSend = System.nanoTime()
        while (!closed.get()) {
            val packet = GpspRfu.take(250)
            if (packet != null && packet.size > 2) {
                val destination = ((packet[0].toInt() and 0xff) shl 8) or (packet[1].toInt() and 0xff)
                if (destination != peerId && destination != BROADCAST) continue
                send(TYPE_DATA, packet, 2, packet.size - 2)
                lastSend = System.nanoTime()
            } else if (System.nanoTime() - lastSend > KEEP_ALIVE_NANOS) {
                send(TYPE_PING, ByteArray(0), 0, 0)
                lastSend = System.nanoTime()
            }
        }
    }

    private fun send(type: Int, source: ByteArray, offset: Int, length: Int) {
        val frame = ByteArray(HEADER + length)
        frame[0] = type.toByte()
        frame[1] = (length ushr 8).toByte()
        frame[2] = length.toByte()
        source.copyInto(frame, HEADER, offset, offset + length)
        channel.send(frame)
    }

    private fun readFrames() = onWire {
        while (!closed.get()) {
            val header = channel.receive(HEADER)
            val length = ((header[1].toInt() and 0xff) shl 8) or (header[2].toInt() and 0xff)
            check(length <= MAX_PAYLOAD) { "Paquete inalámbrico demasiado grande." }
            val payload = if (length > 0) channel.receive(length) else ByteArray(0)
            when (header[0].toInt()) {
                TYPE_PING -> Unit
                TYPE_DATA -> if (length > 0) GpspRfu.push(peerId, payload)
                else -> error("Paquete inalámbrico desconocido.")
            }
        }
    }

    private inline fun onWire(work: () -> Unit) {
        try {
            work()
        } catch (error: Exception) {
            if (!closed.get()) {
                failure.compareAndSet(null, if (error is IOException) LanPeerDisconnected(error) else error)
                close()
            }
        }
    }

    override fun close() {
        if (closed.compareAndSet(false, true)) {
            if (attached) runCatching { GpspRfu.end() }
            channel.close()
        }
    }

    companion object {
        const val SERVICE = "_multiemu-gba-rfu._tcp"
        private const val TYPE_PING = 0
        private const val TYPE_DATA = 1
        private const val HEADER = 3
        private const val MAX_PAYLOAD = 1024
        private const val BROADCAST = 0xFFFF
        private const val KEEP_ALIVE_NANOS = 1_000_000_000L

        /** Both phones must agree on the protocol before the game starts. */
        fun handshake(channel: LanChannel, host: Boolean): GbaWireless {
            val role = if (host) 1 else 2
            val hello = byteArrayOf(71, 82, 70, 1, role.toByte())
            channel.send(hello)
            val peer = channel.receive(hello.size)
            check(peer.copyOfRange(0, 4).contentEquals(hello.copyOfRange(0, 4))) { "Protocolo inalámbrico incompatible." }
            check(peer[4].toInt() == 3 - role) { "Los dos teléfonos tienen el mismo rol." }
            return GbaWireless(channel, host)
        }
    }
}
