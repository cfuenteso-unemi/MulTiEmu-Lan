package com.multiemulan.shared.lan.snes

import com.multiemulan.shared.Console
import com.multiemulan.shared.lan.core.*

/** Wire protocol version shared by every platform. It replaces the app versionCode in the identity exchange. */
const val LAN_PROTOCOL = 3

data class LanIdentity(
    val appVersion: Int,
    val core: ByteArray,
    val rom: ByteArray,
    val coreVersion: String = "",
    val abi: String = "arm64-v8a",
    val console: Console = Console.NES,
)

data class NesInputs(val player1: Int, val player2: Int)

class NesLockstep(val channel: LanChannel, val isHost: Boolean) {
    /** True when the other side runs on another platform or CPU. Saved states of some cores then differ byte by byte even if the game is identical. */
    @Volatile var crossPlatform = false
        private set

    fun verify(identity: LanIdentity) {
        require(identity.core.size == 32 && identity.rom.size == 32)
        val peer = exchange(0x4e455303.toBytes() + identity.appVersion.toBytes() + identity.core + identity.rom +
            identity.coreVersion.encodeToByteArray().copyOf(64) + identity.abi.encodeToByteArray().copyOf(16) +
            identity.console.ordinal.toBytes())
        if (peer.readInt(0) != 0x4e455303) throw LanProtocolException("Protocolo LAN incompatible. Actualiza la app en ambos dispositivos.")
        if (peer.readInt(4) != identity.appVersion) {
            throw LanProtocolException("La versión del protocolo LAN no coincide (aquí ${identity.appVersion}, el otro ${peer.readInt(4)}). Actualiza la app en ambos dispositivos.")
        }
        if (peer.readInt(152) != identity.console.ordinal) throw LanProtocolException("La consola no coincide.")
        val sameAbi = peer.copyOfRange(136, 152).contentEquals(identity.abi.encodeToByteArray().copyOf(16))
        crossPlatform = !sameAbi
        val sameVersion = peer.copyOfRange(72, 136).contentEquals(identity.coreVersion.encodeToByteArray().copyOf(64))
        val sameHash = peer.copyOfRange(8, 40).contentEquals(identity.core)
        if (!sameVersion || (!sameHash && sameAbi)) {
            val action = if (isHost) "El invitado debe instalar el mismo core que el anfitrión."
                else "Instala en este teléfono el mismo core que usa el anfitrión."
            throw LanProtocolException("La versión o el hash del core no coincide. $action")
        }
        if (!peer.copyOfRange(40, 72).contentEquals(identity.rom)) {
            throw LanProtocolException("La ROM no coincide. Abre la misma ROM en ambos teléfonos.")
        }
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
