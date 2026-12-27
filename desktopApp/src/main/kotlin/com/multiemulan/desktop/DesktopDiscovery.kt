package com.multiemulan.desktop

import com.multiemulan.shared.Console
import com.multiemulan.shared.lan.core.LAN_PORT
import com.multiemulan.shared.lan.core.RoomBeacon
import com.multiemulan.shared.lan.gba.GbaWireless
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
private fun serviceType(console: Console, wireless: Boolean = false): String {
    val base = if (wireless) GbaWireless.SERVICE else when (console) {
        Console.NES -> "_multiemu._tcp"
        Console.SNES -> SNES_SERVICE
        Console.GBA -> "_multiemu-gba._tcp"
        Console.NEOGEO -> "_multiemu-neogeo._tcp"
    }
    return base.trimEnd('.').removeSuffix(".local") + ".local."
}

private fun localAddresses(): List<InetAddress> = NetworkInterface.getNetworkInterfaces().toList()
    .filter { it.isUp && !it.isLoopback && it.supportsMulticast() }
    .flatMap { it.inetAddresses.toList() }
    .filterIsInstance<Inet4Address>()
    .filter { it.isSiteLocalAddress }

/**
 * Room announcement and search by two independent ways: mDNS (works on hotspots and most networks) and a UDP broadcast
 * beacon (works when the router drops multicast). A room is found if either one gets through.
 */
class DesktopDiscovery : AutoCloseable {
    private val instances = mutableListOf<JmDNS>()
    private val rooms = LinkedHashMap<String, DesktopRoom>()
    @Volatile private var beaconRooms = emptyList<DesktopRoom>()
    private val own = (System.getenv("COMPUTERNAME") ?: "PC").take(16)
    private var announcer: RoomBeacon? = null
    private var scanner: RoomBeacon? = null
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

    fun advertise(console: Console, game: String, wireless: Boolean = false) {
        val type = serviceType(console, wireless)
        val properties = mapOf("console" to console.name, "game" to game.take(60))
        val beacon = runCatching {
            RoomBeacon().also { it.announce(type, own, console.name, game, null) }
        }
        beacon.getOrNull()?.let { synchronized(this) { announcer = it } }
        val mdns = runCatching {
            for (dns in open()) dns.registerService(ServiceInfo.create(type, own, LAN_PORT, 0, 0, properties))
        }
        if (beacon.isFailure && mdns.isFailure) throw IOException("No se pudo anunciar la sala. Usa la IP.")
    }

    fun browse(console: Console, wireless: Boolean = false, onRooms: (List<DesktopRoom>) -> Unit) {
        val type = serviceType(console, wireless)
        fun publish() {
            val merged = LinkedHashMap<String, DesktopRoom>()
            synchronized(rooms) { rooms.values.forEach { merged[it.address] = it } }
            beaconRooms.forEach { merged.putIfAbsent(it.address, it) }
            onRooms(merged.values.toList())
        }
        val beacon = runCatching {
            RoomBeacon().also { listener ->
                listener.listen(type) { heard ->
                    beaconRooms = heard.map { room ->
                        DesktopRoom(room.name, room.game, room.address,
                            Console.entries.firstOrNull { it.name == room.console } ?: console)
                    }
                    publish()
                }
            }
        }
        beacon.getOrNull()?.let { synchronized(this) { scanner = it } }
        val mdns = runCatching {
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
        if (beacon.isFailure && mdns.isFailure) throw IOException("No se pudo buscar salas en la red.")
    }

    /** Closing unregisters the services, which can take a few seconds, so it runs in the background. */
    override fun close() {
        val toClose: List<JmDNS>
        synchronized(this) {
            closed = true
            toClose = instances.toList()
            instances.clear()
            announcer?.close()
            scanner?.close()
            announcer = null
            scanner = null
        }
        if (toClose.isEmpty()) return
        thread(name = "mDNS close", isDaemon = true) {
            toClose.forEach { runCatching { it.unregisterAllServices() }; runCatching { it.close() } }
        }
    }
}
