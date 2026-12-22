package com.multiemulan.shared

const val LAN_PORT = 35420

interface LanChannel {
    fun send(bytes: ByteArray)
    fun receive(size: Int): ByteArray
    fun close()
}

class LanProtocolException(message: String) : Exception(message)

data class LanIdentity(val appVersion: Int, val core: ByteArray, val rom: ByteArray)

data class NesInputs(val player1: Int, val player2: Int)

class NesLockstep(private val channel: LanChannel, val isHost: Boolean) {
    private val local = IntArray(2)
    private val remote = IntArray(2)
    private var frame = 0

    fun verify(identity: LanIdentity) {
        require(identity.core.size == 32 && identity.rom.size == 32)
        val peer = exchange(0x4e455301.toBytes() + identity.appVersion.toBytes() + identity.core + identity.rom)
        if (peer.readInt(0) != 0x4e455301) throw LanProtocolException("Protocolo LAN incompatible.")
        if (peer.readInt(4) != identity.appVersion) throw LanProtocolException("La versión de la app no coincide.")
        if (!peer.copyOfRange(8, 40).contentEquals(identity.core)) {
            throw LanProtocolException("La versión del core FCEUmm no coincide.")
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

    fun advance(buttons: Int): NesInputs {
        require(buttons in 0..0xffff)
        val peer = exchange((frame + local.size).toBytes() + buttons.toBytes())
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
