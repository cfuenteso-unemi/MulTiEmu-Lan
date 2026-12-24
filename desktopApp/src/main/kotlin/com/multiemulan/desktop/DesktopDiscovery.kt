package com.multiemulan.desktop

import com.multiemulan.shared.Console
import com.multiemulan.shared.lan.core.LAN_PORT
import com.multiemulan.shared.lan.snes.SNES_SERVICE
import java.io.IOException
import java.net.Inet4Address
import java.net.InetAddress
import java.net.NetworkInterface
import javax.jmdns.JmDNS
import javax.jmdns.ServiceEvent
import javax.jmdns.ServiceInfo
import javax.jmdns.ServiceListener
import kotlin.concurrent.thread

data class DesktopRoom(val name: String, val game: String, val address: String, val console: Console?)

/** Same service types and attributes as the Android NSD rooms: console and game, port [LAN_PORT]. */
private fun serviceType(console: Console): String {
    val base = when (console) {
        Console.NES -> "_multiemu._tcp"
        Console.SNES -> SNES_SERVICE
        Console.GBA -> "_multiemu-gba._tcp"
    }
    return base.trimEnd('.').removeSuffix(".local") + ".local."
}

private fun localAddresses(): List<InetAddress> = NetworkInterface.getNetworkInterfaces().toList()
    .filter { it.isUp && !it.isLoopback && it.supportsMulticast() }
    .flatMap { it.inetAddresses.toList() }
    .filterIsInstance<Inet4Address>()
    .filter { it.isSiteLocalAddress }

/** mDNS room announcement and search over every private IPv4 network of this PC. */
class DesktopDiscovery : AutoCloseable {
    private val instances = mutableListOf<JmDNS>()
    private val rooms = LinkedHashMap<String, DesktopRoom>()
    private val own = (System.getenv("COMPUTERNAME") ?: "PC").take(16)
    private var closed = false

    private fun open(): List<JmDNS> {
        val addresses = localAddresses()
        val opened = if (addresses.isEmpty()) listOfNotNull(runCatching { JmDNS.create() }.getOrNull())
        else addresses.mapNotNull { runCatching { JmDNS.create(it) }.getOrNull() }
        if (opened.isEmpty()) throw IOException("No se pudo abrir mDNS en ninguna red.")
        synchronized(this) {
            if (closed) {
                opened.forEach { runCatching { it.close() } }
                throw IOException("Búsqueda cancelada.")
            }
            instances += opened
        }
        return opened
    }

    fun advertise(console: Console, game: String) {
        val type = serviceType(console)
        val properties = mapOf("console" to console.name, "game" to game.take(60))
        for (dns in open()) dns.registerService(ServiceInfo.create(type, own, LAN_PORT, 0, 0, properties))
    }

    fun browse(console: Console, onRooms: (List<DesktopRoom>) -> Unit) {
        val type = serviceType(console)
        fun publish() = onRooms(synchronized(rooms) { rooms.values.toList() })
        for (dns in open()) {
            dns.addServiceListener(type, object : ServiceListener {
                override fun serviceAdded(event: ServiceEvent) {
                    dns.requestServiceInfo(event.type, event.name, true)
                }

                override fun serviceRemoved(event: ServiceEvent) {
                    synchronized(rooms) { rooms.values.removeAll { it.name == event.name } }
                    publish()
                }

                override fun serviceResolved(event: ServiceEvent) {
                    val info = event.info
                    val address = info.inet4Addresses.firstOrNull()?.hostAddress ?: return
                    if (info.port != LAN_PORT) return
                    val room = DesktopRoom(
                        event.name,
                        info.getPropertyString("game").orEmpty(),
                        address,
                        Console.entries.firstOrNull { it.name == info.getPropertyString("console") } ?: console,
                    )
                    synchronized(rooms) { rooms[address] = room }
                    publish()
                }
            })
        }
    }

    /** Closing unregisters the services, which can take a few seconds, so it runs in the background. */
    override fun close() {
        val toClose = synchronized(this) {
            closed = true
            instances.toList().also { instances.clear() }
        }
        if (toClose.isEmpty()) return
        thread(name = "mDNS close", isDaemon = true) {
            toClose.forEach { runCatching { it.unregisterAllServices() }; runCatching { it.close() } }
        }
    }
}
