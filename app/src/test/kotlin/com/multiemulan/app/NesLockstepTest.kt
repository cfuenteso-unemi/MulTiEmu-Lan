package com.multiemulan.app

import com.multiemulan.shared.LanIdentity
import com.multiemulan.shared.Console
import com.multiemulan.shared.LanProtocolException
import com.multiemulan.shared.LanChannel
import com.multiemulan.shared.NesInputs
import com.multiemulan.shared.NesLockstep
import java.io.EOFException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class NesLockstepTest {
    private val identity = LanIdentity(3, ByteArray(32) { 1 }, ByteArray(32) { 2 })

    @Test
    fun bothPlayersApplySameInputsAfterTwoFrames() {
        val guest = ScriptedPeer(1, 2, 3)
        val host = ScriptedPeer(4, 8, 16)
        val first = NesLockstep(guest, true)
        val second = NesLockstep(host, false)
        first.verify(identity)
        second.verify(identity)
        first.verifyState(ByteArray(32))
        second.verifyState(ByteArray(32))
        val firstFrames = listOf(4, 8, 16).map(first::advance)
        val secondFrames = listOf(1, 2, 3).map(second::advance)
        assertEquals(listOf(NesInputs(0, 0), NesInputs(0, 0), NesInputs(4, 1)), firstFrames)
        assertEquals(firstFrames, secondFrames)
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
    fun snesCarriesAllTwelveButtonsInBothPorts() {
        val snes = identity.copy(console = Console.SNES, coreVersion = "1.63 test")
        val hostMask = 0x0fff
        val guestMask = 0x0f55
        val host = NesLockstep(ScriptedPeer(guestMask, guestMask, guestMask), true)
        val guest = NesLockstep(ScriptedPeer(hostMask, hostMask, hostMask), false)
        host.verify(snes)
        guest.verify(snes)
        host.verifyState(ByteArray(32))
        guest.verifyState(ByteArray(32))
        repeat(2) {
            assertEquals(NesInputs(0, 0), host.advance(hostMask))
            assertEquals(NesInputs(0, 0), guest.advance(guestMask))
        }
        assertEquals(NesInputs(hostMask, guestMask), host.advance(hostMask))
        assertEquals(NesInputs(hostMask, guestMask), guest.advance(guestMask))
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
        val step = NesLockstep(ScriptedPeer(tamper = 4), true)
        assertThrows(LanProtocolException::class.java) { step.verifyState(ByteArray(32)) }
    }

    @Test
    fun detectsStateAndFrameMismatches() {
        val step = NesLockstep(ScriptedPeer(tamper = 4), true)
        assertThrows(LanProtocolException::class.java) { step.verifyState(ByteArray(32)) }
        val input = NesLockstep(ScriptedPeer(tamper = 0), true)
        assertThrows(LanProtocolException::class.java) { input.advance(1) }
    }

    @Test
    fun checksStateEveryThreeHundredFramesAndPropagatesDisconnect() {
        val step = NesLockstep(ScriptedPeer(), true)
        assertTrue(step.shouldCheckState())
        repeat(300) { step.advance(0) }
        assertTrue(step.shouldCheckState())
        val failed = NesLockstep(object : LanChannel {
            override fun send(bytes: ByteArray) = Unit
            override fun receive(size: Int): ByteArray = throw EOFException()
            override fun close() = Unit
        }, false)
        assertThrows(EOFException::class.java) { failed.advance(0) }
    }

    private class ScriptedPeer(vararg inputs: Int, private val tamper: Int? = null) : LanChannel {
        private val moves = ArrayDeque(inputs.toList())
        private lateinit var sent: ByteArray

        override fun send(bytes: ByteArray) {
            sent = bytes.copyOf()
        }

        override fun receive(size: Int): ByteArray = sent.copyOf().apply {
            if (size == 8 && moves.isNotEmpty()) {
                val buttons = moves.removeFirst()
                this[4] = buttons.toByte()
                this[5] = (buttons ushr 8).toByte()
            }
            tamper?.let { this[it] = (this[it].toInt() xor 1).toByte() }
        }

        override fun close() = Unit
    }
}
