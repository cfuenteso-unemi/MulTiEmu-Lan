package com.multiemulan.shared.lan.core

import com.multiemulan.shared.Console
import com.multiemulan.shared.lan.gba.GbaLink
import com.multiemulan.shared.lan.gba.GbaWireless
import com.multiemulan.shared.lan.snes.SNES_SERVICE

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import java.io.DataInputStream
import java.io.EOFException
import java.io.IOException
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

private fun service(console: Console) = when (console) {
    Console.NES -> "_multiemu._tcp"
    Console.SNES -> SNES_SERVICE
    Console.GBA -> GbaLink.SERVICE
    Console.NEOGEO -> "_multiemu-neogeo._tcp"
}

data class LanRoom(
    val name: String,
    val game: String,
    val address: String,
    val console: Console?,
    val rttMs: Double? = null,
    val measuring: Boolean = false,
)

class LanSocket(context: Context? = null) : LanChannel {
    private val wifi = context?.applicationContext?.getSystemService(WifiManager::class.java)
    private var sessionLock: WifiManager.WifiLock? = null
    private val socket = Socket()
    private var connected = socket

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
            @Suppress("DEPRECATION")
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
                WifiManager.WIFI_MODE_FULL_LOW_LATENCY else WifiManager.WIFI_MODE_FULL_HIGH_PERF
            sessionLock = wifi?.createWifiLock(mode, "MulTiEmu:session")?.apply { acquire() }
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
        sessionLock?.release()
        sessionLock = null
    }
}

class LanHost : AutoCloseable {
    val server = ServerSocket()

    private var echo: RoomEcho? = null
    val probePort get() = echo?.port

    @Synchronized fun bind() {
        server.reuseAddress = true
        server.bind(InetSocketAddress(LAN_PORT), 1)
        echo = try { RoomEcho() } catch (_: IOException) { null }
    }

    @Synchronized override fun close() {
        echo?.close()
        runCatching { server.close() }
    }
}

fun lanAddresses(): String = NetworkInterface.getNetworkInterfaces().toList()
    .filter { it.isUp && !it.isLoopback }
    .flatMap { it.inetAddresses.toList() }
    .filterIsInstance<Inet4Address>()
    .filter { it.isSiteLocalAddress }
    .mapNotNull { it.hostAddress }
    .distinct()
    .joinToString()

@Suppress("DEPRECATION")
class LanDiscovery(context: Context) {
    private val nsd = context.getSystemService(NsdManager::class.java)
    private val wifi = context.applicationContext.getSystemService(WifiManager::class.java)
    private val main = Handler(Looper.getMainLooper())
    private val rooms = linkedMapOf<String, LanRoom>()
    private val queue = linkedMapOf<String, NsdServiceInfo>()
    private val found = mutableSetOf<String>()
    private var resolving: NsdServiceInfo? = null
    private var discovery: NsdManager.DiscoveryListener? = null
    private var registration: NsdManager.RegistrationListener? = null
    private var multicast: WifiManager.MulticastLock? = null

    private var probes: ExecutorService? = null
    private var announcer: RoomBeacon? = null
    private var scanner: RoomBeacon? = null

    fun advertise(console: Console, game: String, probePort: Int? = null, wireless: Boolean = false, onError: (String) -> Unit) {
        stop()
        val info = NsdServiceInfo().apply {
            serviceName = Build.MODEL.take(16).ifBlank { "Android" }
            serviceType = if (wireless) GbaWireless.SERVICE else service(console)
            port = LAN_PORT
            probePort?.let { setAttribute("echo", it.toString()) }
            setAttribute("console", console.name)
            setAttribute("game", game.take(60))
        }
        val listener = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(info: NsdServiceInfo) {
                main.post { if (registration !== this) runCatching { nsd.unregisterService(this) } }
            }
            override fun onRegistrationFailed(info: NsdServiceInfo, code: Int) {
                main.post { if (registration === this) onError("No se pudo anunciar la sala ($code). Usa la IP.") }
            }
            override fun onServiceUnregistered(info: NsdServiceInfo) = Unit
            override fun onUnregistrationFailed(info: NsdServiceInfo, code: Int) = Unit
        }
        registration = listener
        nsd.registerService(info, NsdManager.PROTOCOL_DNS_SD, listener)
        // Some routers drop multicast between Wi-Fi clients, so the room is also announced by UDP broadcast.
        announcer = runCatching {
            RoomBeacon().also {
                it.announce(if (wireless) GbaWireless.SERVICE else service(console), info.serviceName, console.name, game, probePort)
            }
        }.getOrNull()
    }

    fun browse(console: Console, onRooms: (List<LanRoom>) -> Unit, onError: (String) -> Unit, wireless: Boolean = false) {
        stop()
        probes = Executors.newFixedThreadPool(2)
        multicast = wifi?.createMulticastLock("MulTiEmu LAN")?.apply { acquire() }
        val listener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(type: String) {
                main.post { if (discovery !== this) runCatching { nsd.stopServiceDiscovery(this) } }
            }
            override fun onServiceFound(info: NsdServiceInfo) {
                main.post {
                    if (discovery === this && found.add(info.serviceName)) {
                        queue[info.serviceName] = info
                        resolveNext(onRooms, onError)
                    }
                }
            }
            override fun onServiceLost(info: NsdServiceInfo) {
                main.post {
                    if (discovery === this) {
                        found.remove(info.serviceName)
                        queue.remove(info.serviceName)
                        rooms.remove(info.serviceName)
                        onRooms(rooms.values.toList())
                    }
                }
            }
            override fun onStartDiscoveryFailed(type: String, code: Int) {
                main.post {
                    if (discovery === this) {
                        stop()
                        onError("No se pudieron buscar salas ($code). Usa la IP.")
                    }
                }
            }
            override fun onDiscoveryStopped(type: String) = Unit
            override fun onStopDiscoveryFailed(type: String, code: Int) = Unit
        }
        discovery = listener
        val type = if (wireless) GbaWireless.SERVICE else service(console)
        nsd.discoverServices(type, NsdManager.PROTOCOL_DNS_SD, listener)
        scanner = runCatching {
            RoomBeacon().also { beacon ->
                beacon.listen(type) { heard -> main.post { if (discovery === listener) mergeBeacons(heard, onRooms) } }
            }
        }.getOrNull()
    }

    private fun mergeBeacons(heard: List<BeaconRoom>, onRooms: (List<LanRoom>) -> Unit) {
        val prefix = "beacon:"
        val known = rooms.filterKeys { !it.startsWith(prefix) }.values.map { it.address }.toSet()
        rooms.keys.removeAll { it.startsWith(prefix) }
        for (room in heard) {
            if (room.address in known) continue
            rooms[prefix + room.address + "|" + room.name] = LanRoom(
                room.name, room.game, room.address, Console.entries.firstOrNull { it.name == room.console },
            )
        }
        onRooms(rooms.values.toList())
    }

    private fun resolveNext(onRooms: (List<LanRoom>) -> Unit, onError: (String) -> Unit) {
        if (resolving != null) return
        val service = queue.values.firstOrNull() ?: return
        queue.remove(service.serviceName)
        resolving = service
        val owner = discovery
        fun finished(resolved: NsdServiceInfo?) {
            main.post {
                if (discovery !== owner || resolving !== service) return@post
                resolving = null
                val host = resolved?.host
                val address = host?.hostAddress
                if (resolved != null && host != null && address != null && resolved.port == LAN_PORT &&
                    service.serviceName in found
                ) {
                    val game = resolved.attributes["game"]?.decodeToString().orEmpty()
                    val consoleId = resolved.attributes["console"]?.decodeToString()
                    val console = Console.entries.firstOrNull { it.name == consoleId }
                    val port = resolved.attributes["echo"]?.decodeToString()?.toIntOrNull()?.takeIf { it in 1..65535 }
                    val room = LanRoom(service.serviceName, game, address, console, measuring = port != null)
                    rooms[room.name] = room
                    if (port != null) {
                        probes?.execute {
                            val rtt = try { measureRoomRtt(host, port) } catch (_: IOException) { null }
                            main.post {
                                if (discovery === owner && rooms[room.name] === room) {
                                    rooms[room.name] = room.copy(rttMs = rtt, measuring = false)
                                    onRooms(rooms.values.toList())
                                }
                            }
                        }
                    }
                    onRooms(rooms.values.toList())
                }
                resolveNext(onRooms, onError)
            }
        }
        try {
            nsd.resolveService(service, object : NsdManager.ResolveListener {
                override fun onResolveFailed(info: NsdServiceInfo, code: Int) = finished(null)
                override fun onServiceResolved(info: NsdServiceInfo) = finished(info)
            })
        } catch (_: IllegalArgumentException) {
            resolving = null
            onError("No se pudo resolver una sala. Usa la IP.")
        }
    }

    fun stop() {
        discovery?.let { runCatching { nsd.stopServiceDiscovery(it) } }
        registration?.let { runCatching { nsd.unregisterService(it) } }
        multicast?.let { if (it.isHeld) it.release() }
        discovery = null
        registration = null
        multicast = null
        probes?.shutdownNow()
        probes = null
        announcer?.close()
        announcer = null
        scanner?.close()
        scanner = null
        resolving = null
        rooms.clear()
        queue.clear()
        found.clear()
    }
}
