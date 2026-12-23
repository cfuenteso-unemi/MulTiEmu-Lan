package com.multiemulan.app

import com.multiemulan.shared.lan.core.LanChannel
import com.multiemulan.shared.lan.core.LanProtocolException
import com.multiemulan.shared.lan.gba.GbaLink
import java.io.DataInputStream
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GbaRomCheckTest {
    private fun channel(socket: Socket): LanChannel = object : LanChannel {
        override fun send(bytes: ByteArray) = socket.getOutputStream().write(bytes)
        override fun receive(size: Int) = ByteArray(size).also { DataInputStream(socket.getInputStream()).readFully(it) }
        override fun close() = socket.close()
    }

    private fun exchange(host: ByteArray, guest: ByteArray): Pair<Throwable?, Throwable?> =
        ServerSocket(0).use { server ->
            Socket("127.0.0.1", server.localPort).use { client ->
                server.accept().use { accepted ->
                    client.soTimeout = 2000
                    accepted.soTimeout = 2000
                    val peer = FutureTask<Throwable?> {
                        runCatching { GbaLink(channel(client), false).handshake().use { it.verifyRom(guest) } }.exceptionOrNull()
                    }
                    Thread(peer).start()
                    val local = runCatching { GbaLink(channel(accepted), true).handshake().use { it.verifyRom(host) } }.exceptionOrNull()
                    local to peer.get(2, TimeUnit.SECONDS)
                }
            }
        }

    @Test
    fun identicalRomsPass() {
        val (host, guest) = exchange(ByteArray(32) { 7 }, ByteArray(32) { 7 })
        assertNull(host)
        assertNull(guest)
    }

    @Test
    fun differentRomsAreRejectedOnBothPhones() {
        val (host, guest) = exchange(ByteArray(32) { 7 }, ByteArray(32) { 8 })
        for (failure in listOf(host, guest)) {
            assertTrue(failure is LanProtocolException)
            assertTrue(failure!!.message.orEmpty().contains("ROM"))
        }
    }
}