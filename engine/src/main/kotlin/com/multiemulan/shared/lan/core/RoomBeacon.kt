package com.multiemulan.shared.lan.core

import java.io.IOException
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.SocketAddress
import java.net.SocketTimeoutException
import kotlin.concurrent.thread

/** UDP port for room beacons. mDNS often does not cross a home router's Wi-Fi, but broadcasts do. */
const val BEACON_PORT = 35421

private const val MAGIC = "MULTIEMU-ROOM1"
private const val PERIOD_MS = 1000L
private const val EXPIRE_MS = 5000L

data class BeaconRoom(val name: String, val game: String, val address: String, val console: String, val echo: Int?)

/** "_multiemu._tcp.local." and "_multiemu._tcp" name the same service. */
fun beaconService(type: String): String = type.trim().trimEnd('.').removeSuffix(".local").trimEnd('.').lowercase()

fun encodeBeacon(service: String, name: String, console: String, game: String, echo: Int?): ByteArray =
    listOf(MAGIC, beaconService(service), name.take(32), console, game.take(60), (echo ?: 0).toString())
        .joinToString("\n") { it.replace('\n', ' ').replace('\r', ' ') }
        .toByteArray(Charsets.UTF_8)

/** Returns the service type and the room, with [address] taken from the packet source. */
fun parseBeacon(bytes: ByteArray, length: Int, address: String): Pair<String, BeaconRoom>? {
    val fields = String(bytes, 0, length, Charsets.UTF_8).split('\n')
    if (fields.size != 6 || fields[0] != MAGIC) return null
    val echo = fields[5].toIntOrNull()?.takeIf { it in 1..65535 }
    return fields[1] to BeaconRoom(fields[2], fields[4], address, fields[3], echo)
}

/** Sends or listens for room beacons over UDP broadcast. Use one instance per direction. */
class RoomBeacon : AutoCloseable {
    @Volatile private var closed = false
    private var sender: DatagramSocket? = null
    private var receiver: DatagramSocket? = null

    private fun targets(): List<InetAddress> = buildList {
        runCatching {
            NetworkInterface.getNetworkInterfaces().toList()
                .filter { it.isUp && !it.isLoopback }
                .flatMap { it.interfaceAddresses }
                .mapNotNullTo(this) { it.broadcast }
        }
        add(InetAddress.getByName("255.255.255.255"))
    }.distinct()

    fun announce(service: String, name: String, console: String, game: String, echo: Int?) {
        val payload = encodeBeacon(service, name, console, game, echo)
        val socket = DatagramSocket().apply { broadcast = true }
        synchronized(this) {
            if (closed) {
                socket.close()
                return
            }
            sender = socket
        }
        thread(name = "Room beacon", isDaemon = true) {
            try {
                while (!closed) {
                    for (target in targets()) {
                        runCatching { socket.send(DatagramPacket(payload, payload.size, target, BEACON_PORT)) }
                    }
                    Thread.sleep(PERIOD_MS)
                }
            } catch (_: InterruptedException) {
            } finally {
                socket.close()
            }
        }
    }

    /** Throws if the port cannot be opened. [onRooms] runs on the listener thread whenever the list changes. */
    fun listen(service: String, onRooms: (List<BeaconRoom>) -> Unit) {
        val wanted = beaconService(service)
        val socket = DatagramSocket(null as SocketAddress?).apply {
            reuseAddress = true
            broadcast = true
            soTimeout = 500
            bind(InetSocketAddress(BEACON_PORT))
        }
        synchronized(this) {
            if (closed) {
                socket.close()
                return
            }
            receiver = socket
        }
        thread(name = "Room listener", isDaemon = true) {
            val seen = LinkedHashMap<String, Pair<BeaconRoom, Long>>()
            val buffer = ByteArray(1024)
            var last = emptyList<BeaconRoom>()
            try {
                while (!closed) {
                    try {
                        val packet = DatagramPacket(buffer, buffer.size)
                        socket.receive(packet)
                        val heard = parseBeacon(packet.data, packet.length, packet.address.hostAddress.orEmpty())
                        if (heard != null && heard.first == wanted) {
                            seen[heard.second.address + "|" + heard.second.name] = heard.second to System.currentTimeMillis()
                        }
                    } catch (_: SocketTimeoutException) {
                    }
                    val now = System.currentTimeMillis()
                    seen.values.removeAll { now - it.second > EXPIRE_MS }
                    val current = seen.values.map { it.first }
                    if (current != last) {
                        last = current
                        onRooms(current)
                    }
                }
            } catch (_: IOException) {
            } finally {
                socket.close()
            }
        }
    }

    override fun close() {
        closed = true
        synchronized(this) {
            sender?.close()
            receiver?.close()
        }
    }
}
