package com.multiemulan.app

import com.multiemulan.shared.lan.snes.LanIdentity
import com.multiemulan.shared.Console
import com.multiemulan.shared.lan.core.LanProtocolException
import com.multiemulan.shared.lan.core.LanChannel
import com.multiemulan.shared.lan.snes.NesInputs
import com.multiemulan.shared.lan.snes.NesLockstep
import com.multiemulan.shared.lan.snes.LanPipeline
import com.multiemulan.shared.lan.gba.GbaLink
import com.multiemulan.shared.lan.gba.GbaMultiPak
import java.io.DataInputStream
import java.net.ServerSocket
import java.net.Socket
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class NesLockstepTest {
    private val identity = LanIdentity(3, ByteArray(32) { 1 }, ByteArray(32) { 2 })

    private fun channel(socket: Socket): LanChannel = object : LanChannel {
        override fun send(bytes: ByteArray) = socket.getOutputStream().write(bytes)
        override fun receive(size: Int) = ByteArray(size).also { DataInputStream(socket.getInputStream()).readFully(it) }
        override fun close() = socket.close()
    }

    @Test
    fun gbaPeersShareRtcAndDelayInputsByTwoFrames() {
        ServerSocket(0).use { server ->
            Socket("127.0.0.1", server.localPort).use { client ->
                server.accept().use { accepted ->
                    client.soTimeout = 2000
                    accepted.soTimeout = 2000
                    fun play(socket: Socket, host: Boolean): List<Pair<Long, GbaMultiPak.Inputs>> =
                        GbaLink(channel(socket), host).handshake().use { session ->
                            buildList {
                                repeat(3) {
                                    session.advance(if (host) 0xabcd else 0x1234, { rtc, inputs ->
                                        add(rtc to inputs)
                                    }, { byteArrayOf() }, { byteArrayOf(1) })
                                }
                            }
                        }

                    val peer = java.util.concurrent.FutureTask { play(client, false) }
                    Thread(peer).start()
                    val frames = play(accepted, true)
                    assertEquals(frames, peer.get(2, java.util.concurrent.TimeUnit.SECONDS))
                    assertEquals(listOf(GbaMultiPak.Inputs(0, 0), GbaMultiPak.Inputs(0, 0),
                        GbaMultiPak.Inputs(0xabcd, 0x1234)), frames.map { it.second })
                    assertTrue(frames[2].first > frames[0].first)
                }
            }
        }
    }

    @Test
    fun peersApplyNumberedInputsAndComparePeriodicSnapshots() {
        ServerSocket(0).use { server ->
            Socket("127.0.0.1", server.localPort).use { client ->
                server.accept().use { accepted ->
                    LanPipeline(NesLockstep(channel(accepted), true), 16_666_667).use { host ->
                        LanPipeline(NesLockstep(channel(client), false), 16_666_667).use { guest ->
                            repeat(604) { frame ->
                                if (frame % 300 == 0) {
                                    host.checkpoint(byteArrayOf(frame.toByte()))
                                    guest.checkpoint(byteArrayOf(frame.toByte()))
                                }
                                val first = host.advance(if (frame < 20) frame else 0x0fff)
                                assertEquals(first, guest.advance(if (frame < 20) frame * 2 else 0x0f55))
                                if (frame < 22) {
                                    val sampled = (frame - 2).coerceAtLeast(0)
                                    assertEquals(NesInputs(sampled, sampled * 2), first)
                                } else if (frame > 30) {
                                    assertEquals(NesInputs(0x0fff, 0x0f55), first)
                                }
                            }
                            host.checkpoint(byteArrayOf(1))
                            guest.checkpoint(byteArrayOf(2))
                            assertThrows(Exception::class.java) {
                                repeat(10000) { host.advance(1); guest.advance(2) }
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun identifiesAppCoreAndRomMismatches() {
        for ((offset, message) in listOf(4 to "app", 8 to "core", 40 to "ROM")) {
            val step = NesLockstep(ScriptedPeer(tamper = offset), true)
            val failure = assertThrows(LanProtocolException::class.java) { step.verify(identity) }
            assertTrue(failure.message.orEmpty().contains(message))
        }
    }

    @Test
    fun coreMismatchTellsGuestToMatchHostAndVersionIsChecked() {
        val guest = NesLockstep(ScriptedPeer(tamper = 8), false)
        val failure = assertThrows(LanProtocolException::class.java) { guest.verify(identity) }
        assertTrue(failure.message.orEmpty().contains("este teléfono"))
        val host = NesLockstep(ScriptedPeer(tamper = 72), true)
        val version = assertThrows(LanProtocolException::class.java) { host.verify(identity) }
        assertTrue(version.message.orEmpty().contains("invitado"))
    }

    @Test
    fun rejectsSnesWithDifferentConsoleRomCoreOrState() {
        val snes = identity.copy(console = Console.SNES, coreVersion = "1.63 test")
        for ((offset, message) in listOf(152 to "consola", 40 to "ROM", 8 to "core", 72 to "core")) {
            val failure = assertThrows(LanProtocolException::class.java) {
                NesLockstep(ScriptedPeer(tamper = offset), true).verify(snes)
            }
            assertTrue(failure.message.orEmpty().contains(message))
        }
    }

    @Test
    fun differentArchitecturesAcceptDifferentCoreHashWhenVersionMatches() {
        // Flipping the ABI (136) and the core hash (8) emulates a PC x86_64 peer against an arm64 phone.
        NesLockstep(TamperedPeer(listOf(136, 8)), true).verify(identity)
    }

    @Test
    fun differentArchitecturesStillRejectDifferentCoreVersion() {
        val failure = assertThrows(LanProtocolException::class.java) {
            NesLockstep(TamperedPeer(listOf(136, 8, 72)), true).verify(identity)
        }
        assertTrue(failure.message.orEmpty().contains("core"))
    }

    private class TamperedPeer(private val offsets: List<Int>) : LanChannel {
        private lateinit var sent: ByteArray

        override fun send(bytes: ByteArray) {
            sent = bytes.copyOf()
        }

        override fun receive(size: Int): ByteArray = sent.copyOf().apply {
            offsets.forEach { this[it] = (this[it].toInt() xor 1).toByte() }
        }

        override fun close() = Unit
    }

    private class ScriptedPeer(private val tamper: Int? = null) : LanChannel {

        private lateinit var sent: ByteArray

        override fun send(bytes: ByteArray) {
            sent = bytes.copyOf()
        }

        override fun receive(size: Int): ByteArray = sent.copyOf().apply {
            tamper?.let { this[it] = (this[it].toInt() xor 1).toByte() }
        }

        override fun close() = Unit
    }
}
