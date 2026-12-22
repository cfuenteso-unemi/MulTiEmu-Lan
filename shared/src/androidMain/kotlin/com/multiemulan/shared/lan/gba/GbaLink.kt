package com.multiemulan.shared.lan.gba

import com.multiemulan.shared.lan.core.LanChannel
import java.nio.ByteBuffer
import java.util.concurrent.ArrayBlockingQueue

/** Each endpoint owns one emulated GBA. Cycles refer to its own SIO clock. */
class GbaLink(private val channel: LanChannel, host: Boolean) {
    private val player = if (host) 1 else 2
    private val queues = List(2) { ArrayBlockingQueue<Transfer>(32) }

    data class Transfer(val cycle: Long, val word: Int)

    fun handshake() {
        val hello = byteArrayOf(71, 66, 65, 1, player.toByte())
        channel.send(hello)
        hello[4] = (3 - player).toByte()
        check(channel.receive(hello.size).contentEquals(hello)) { "Protocolo GBA Link incompatible." }
    }

    fun enqueueLocal(transfer: Transfer) = queues[player - 1].add(transfer)

    fun exchange() {
        val local = queues[player - 1].take()
        channel.send(ByteBuffer.allocate(12).putLong(local.cycle).putInt(local.word).array())
        val remote = ByteBuffer.wrap(channel.receive(12))
        queues[2 - player].add(Transfer(remote.long, remote.int))
    }

    fun pollRemote(): Transfer? = queues[2 - player].poll()

    companion object { const val SERVICE = "_multiemu-gba._tcp" }
}
