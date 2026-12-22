package com.multiemulan.shared.lan.core

import com.multiemulan.shared.Console
import com.multiemulan.shared.lan.gba.GbaLink
import com.multiemulan.shared.lan.snes.SNES_SERVICE

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import java.io.DataInputStream
import java.io.IOException
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket

private fun service(console: Console) = when (console) {
    Console.NES -> "_multiemu._tcp"
    Console.SNES -> SNES_SERVICE
    Console.GBA -> GbaLink.SERVICE
}

data class LanRoom(val name: String, val game: String, val address: String, val console: Console?)

class LanSocket : LanChannel {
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
        }
        peer.tcpNoDelay = true
        peer.soTimeout = 5000
    }

    override fun send(bytes: ByteArray) = connected.getOutputStream().write(bytes)

    override fun receive(size: Int): ByteArray =
        ByteArray(size).also { DataInputStream(connected.getInputStream()).readFully(it) }

    @Synchronized
    override fun close() {
        runCatching { connected.close() }
        runCatching { socket.close() }
    }
}

class LanHost : AutoCloseable {
    val server = ServerSocket()

    fun bind() {
        server.reuseAddress = true
        server.bind(InetSocketAddress(LAN_PORT), 1)
    }

    override fun close() {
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

    fun advertise(console: Console, game: String, onError: (String) -> Unit) {
        stop()
        val info = NsdServiceInfo().apply {
            serviceName = Build.MODEL.take(16).ifBlank { "Android" }
            serviceType = service(console)
            port = LAN_PORT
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
    }

    fun browse(console: Console, onRooms: (List<LanRoom>) -> Unit, onError: (String) -> Unit) {
        stop()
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
        nsd.discoverServices(service(console), NsdManager.PROTOCOL_DNS_SD, listener)
    }

    private fun resolveNext(onRooms: (List<LanRoom>) -> Unit, onError: (String) -> Unit) {
        if (resolving != null) return
        val service = queue.values.firstOrNull() ?: return
        queue.remove(service.serviceName)
        resolving = service
        val owner = discovery
        fun finished(resolved: NsdServiceInfo?) {
            main.post {
                resolving = null
                val address = resolved?.host?.hostAddress
                if (discovery === owner && address != null && resolved.port == LAN_PORT &&
                    service.serviceName in found
                ) {
                    val game = resolved.attributes["game"]?.decodeToString().orEmpty()
                    val consoleId = resolved.attributes["console"]?.decodeToString()
                    val console = Console.entries.firstOrNull { it.name == consoleId }
                    rooms[service.serviceName] = LanRoom(service.serviceName, game, address, console)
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
        rooms.clear()
        queue.clear()
        found.clear()
    }
}
