package com.multiemulan.desktop

import com.multiemulan.shared.lan.core.LAN_PORT
import com.multiemulan.shared.lan.core.LanChannel
import com.multiemulan.shared.lan.core.LanPeerDisconnected
import java.io.DataInputStream
import java.io.EOFException
import java.io.IOException
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketException

/** Same TCP behaviour as the Android LanSocket, without Wi-Fi locks. */
class DesktopSocket : LanChannel {
    private val socket = Socket()
    @Volatile private var connected = socket

    fun connect(address: String) {
        socket.connect(InetSocketAddress(address, LAN_PORT), 5000)
        configure(socket)
    }

    fun accept(server: ServerSocket) {
        configure(server.accept())
    }

    private fun configure(peer: Socket) {
        synchronized(this) {
            if (socket.isClosed) {
                peer.close()
                throw IOException("Conexión cancelada.")
            }
            connected = peer
        }
        peer.tcpNoDelay = true
        peer.soTimeout = 5000
    }

    val peerEndpoint: String
        get() = connected.remoteSocketAddress?.toString()?.removePrefix("/") ?: "?"

    override fun send(bytes: ByteArray) = exchange { connected.getOutputStream().write(bytes) }

    override fun receive(size: Int): ByteArray = exchange {
        ByteArray(size).also { DataInputStream(connected.getInputStream()).readFully(it) }
    }

    private inline fun <T> exchange(io: () -> T): T {
        try {
            return io()
        } catch (failure: EOFException) {
            close()
            throw LanPeerDisconnected(failure)
        } catch (failure: SocketException) {
            close()
            throw LanPeerDisconnected(failure)
        }
    }

    @Synchronized
    override fun close() {
        runCatching { connected.close() }
        runCatching { socket.close() }
    }
}

fun openRoomServer(): ServerSocket = ServerSocket().apply {
    reuseAddress = true
    bind(InetSocketAddress(LAN_PORT), 1)
}

fun lanAddresses(): String = NetworkInterface.getNetworkInterfaces().toList()
    .filter { it.isUp && !it.isLoopback }
    .flatMap { it.inetAddresses.toList() }
    .filterIsInstance<Inet4Address>()
    .filter { it.isSiteLocalAddress }
    .mapNotNull { it.hostAddress }
    .distinct()
    .joinToString()

fun validIp(value: String): Boolean {
    val parts = value.split('.')
    return parts.size == 4 && parts.all { (it.toIntOrNull() ?: -1) in 0..255 }
}
