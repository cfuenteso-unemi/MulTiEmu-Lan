package com.multiemulan.shared.lan.core

import java.io.IOException
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.SocketTimeoutException
import java.nio.ByteBuffer
import java.util.concurrent.ThreadLocalRandom
import kotlin.concurrent.thread

private const val REQUEST = 0x4d455051
private const val RESPONSE = 0x4d455052
private const val SIZE = 12
internal const val PING_COUNT = 5

/** Dedicated discovery endpoint. Probes never enter the gameplay accept queue. */
internal class RoomEcho : AutoCloseable {
    private val socket = DatagramSocket()
    val port get() = socket.localPort

    init {
        thread(name = "LAN room echo", isDaemon = true) {
            socket.use {
                val data = ByteArray(SIZE + 1)
                val fields = ByteBuffer.wrap(data)
                val packet = DatagramPacket(data, data.size)
                try {
                    while (!socket.isClosed) {
                        packet.length = data.size
                        socket.receive(packet)
                        if (packet.length == SIZE && fields.getInt(0) == REQUEST) {
                            fields.putInt(0, RESPONSE)
                            socket.send(packet)
                        }
                    }
                } catch (_: IOException) {
                    // Closing the host wakes receive().
                }
            }
        }
    }

    override fun close() = socket.close()
}

internal fun measureRoomRtt(address: InetAddress, port: Int): Double? {
    val samples = mutableListOf<Long>()
    DatagramSocket().use { socket ->
        socket.connect(address, port)
        val bytes = ByteArray(SIZE + 1)
        val fields = ByteBuffer.wrap(bytes)
        val packet = DatagramPacket(bytes, SIZE, address, port)
        repeat(PING_COUNT) {
            if (Thread.currentThread().isInterrupted) return null
            val token = ThreadLocalRandom.current().nextLong()
            fields.putInt(0, REQUEST)
            fields.putLong(4, token)
            packet.length = SIZE
            val start = System.nanoTime()
            socket.send(packet)
            while (true) {
                val remaining = 200_000_000L - (System.nanoTime() - start)
                if (remaining <= 0) break
                socket.soTimeout = ((remaining + 999_999) / 1_000_000).toInt()
                packet.length = bytes.size
                try {
                    socket.receive(packet)
                } catch (_: SocketTimeoutException) {
                    break
                }
                if (packet.length == SIZE && fields.getInt(0) == RESPONSE && fields.getLong(4) == token) {
                    samples += System.nanoTime() - start
                    break
                }
            }
        }
    }
    if (samples.isEmpty()) return null
    samples.sort()
    return (samples[(samples.size - 1) / 2] + samples[samples.size / 2]) / 2_000_000.0
}
