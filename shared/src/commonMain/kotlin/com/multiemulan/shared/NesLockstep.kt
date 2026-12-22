package com.multiemulan.shared

import kotlin.time.TimeSource

const val LAN_PORT = 35420

interface LanChannel {
    fun send(bytes: ByteArray)
    fun receive(size: Int): ByteArray
    fun close()
}

class LanProtocolException(message: String) : Exception(message)

data class LanIdentity(
    val appVersion: Int,
    val core: ByteArray,
    val rom: ByteArray,
    val coreVersion: String = "",
    val abi: String = "arm64-v8a",
    val console: Console = Console.NES,
)

data class NesInputs(val player1: Int, val player2: Int)

class NesLockstep(private val channel: LanChannel, val isHost: Boolean) {
    private val local = IntArray(2)
    private val remote = IntArray(2)
    private var frame = 0

    fun verify(identity: LanIdentity) {
        require(identity.core.size == 32 && identity.rom.size == 32)
        val peer = exchange(0x4e455302.toBytes() + identity.appVersion.toBytes() + identity.core + identity.rom +
            identity.coreVersion.encodeToByteArray().copyOf(64) + identity.abi.encodeToByteArray().copyOf(16) +
            identity.console.ordinal.toBytes())
        if (peer.readInt(0) != 0x4e455302) throw LanProtocolException("Protocolo LAN incompatible. Usa la misma versión de la app.")
        if (peer.readInt(4) != identity.appVersion) throw LanProtocolException("La versión de la app no coincide.")
        if (peer.readInt(152) != identity.console.ordinal) throw LanProtocolException("La consola no coincide.")
        val sameAbi = peer.copyOfRange(136, 152).contentEquals(identity.abi.encodeToByteArray().copyOf(16))
        val sameVersion = peer.copyOfRange(72, 136).contentEquals(identity.coreVersion.encodeToByteArray().copyOf(64))
        val sameHash = peer.copyOfRange(8, 40).contentEquals(identity.core)
        if (!sameVersion || (!sameHash && (sameAbi || identity.console == Console.NES))) {
            val action = if (isHost) "El invitado debe instalar el mismo core que el anfitrión."
                else "Instala en este teléfono el mismo core que usa el anfitrión."
            throw LanProtocolException("La versión o el hash del core no coincide. $action")
        }
        if (!peer.copyOfRange(40, 72).contentEquals(identity.rom)) {
            throw LanProtocolException("La ROM no coincide. Abre la misma ROM en ambos teléfonos.")
        }
    }

    fun shouldCheckState(): Boolean = frame % 300 == 0

    fun verifyState(digest: ByteArray) {
        require(digest.size == 32)
        val peer = exchange(frame.toBytes() + digest)
        if (peer.readInt(0) != frame || !peer.copyOfRange(4, peer.size).contentEquals(digest)) {
            throw LanProtocolException("Desincronización en el fotograma $frame.")
        }
    }

    var inputWaitNanos = 0L
        private set

    fun sampleRttNanos(): Long {
        val token = frame.toBytes()
        fun echo() = channel.send(channel.receive(token.size))
        if (!isHost) echo()
        val start = TimeSource.Monotonic.markNow()
        val reply = exchange(token)
        val elapsed = start.elapsedNow().inWholeNanoseconds
        if (!reply.contentEquals(token)) throw LanProtocolException("Eco TCP inesperado.")
        if (isHost) echo()
        return elapsed
    }

    fun advance(buttons: Int): NesInputs {
        require(buttons in 0..0xffff)
        channel.send((frame + local.size).toBytes() + buttons.toBytes())
        val start = TimeSource.Monotonic.markNow()
        val peer = channel.receive(8)
        inputWaitNanos = start.elapsedNow().inWholeNanoseconds
        val incoming = peer.readInt(4)
        if (peer.readInt(0) != frame + local.size || incoming !in 0..0xffff) {
            throw LanProtocolException("Desincronización de entradas en el fotograma $frame.")
        }
        val slot = frame % local.size
        val own = local[slot]
        val other = remote[slot]
        local[slot] = buttons
        remote[slot] = incoming
        frame++
        return if (isHost) NesInputs(own, other) else NesInputs(other, own)
    }

    fun close() = channel.close()

    private fun exchange(packet: ByteArray): ByteArray {
        channel.send(packet)
        return channel.receive(packet.size)
    }
}

private fun Int.toBytes() = ByteArray(4) { (this ushr (it * 8)).toByte() }

private fun ByteArray.readInt(offset: Int): Int =
    (0..3).fold(0) { value, index -> value or ((this[offset + index].toInt() and 255) shl (index * 8)) }
