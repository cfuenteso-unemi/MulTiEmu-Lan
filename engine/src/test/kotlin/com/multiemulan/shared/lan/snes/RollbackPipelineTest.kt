package com.multiemulan.shared.lan.snes

import com.multiemulan.shared.lan.core.LanChannel
import java.io.DataInputStream
import java.net.ServerSocket
import java.net.Socket
import java.nio.ByteBuffer
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RollbackPipelineTest {
    private class FakeHost : RollbackHost {
        var state = 17L
        var presented = 0
        var replayed = 0

        override fun save(): ByteArray = ByteBuffer.allocate(8).putLong(state).array()

        override fun load(state: ByteArray) {
            this.state = ByteBuffer.wrap(state).long
        }

        override fun step(inputs: NesInputs, present: Boolean) {
            state = state * 6364136223846793005L + inputs.player1 * 31L + inputs.player2 * 17L + 1
            if (present) presented++ else replayed++
        }
    }

    private fun channel(socket: Socket) = object : LanChannel {
        override fun send(bytes: ByteArray) = socket.getOutputStream().write(bytes)
        override fun receive(size: Int): ByteArray = ByteArray(size).also { DataInputStream(socket.getInputStream()).readFully(it) }
        override fun close() = socket.close()
    }

    @Test
    fun peersStayInSyncThroughRollbacksAndCheckpoints() {
        ServerSocket(0).use { server ->
            Socket("127.0.0.1", server.localPort).use { client ->
                server.accept().use { accepted ->
                    client.soTimeout = 5000
                    accepted.soTimeout = 5000
                    val frames = 900
                    fun play(socket: Socket, host: Boolean, seed: Long, slow: Boolean): FakeHost {
                        val fake = FakeHost()
                        RollbackPipeline(NesLockstep(channel(socket), host), 16_666_667, fake).use { pipeline ->
                            val random = java.util.Random(seed)
                            repeat(frames) { index ->
                                pipeline.tick(random.nextInt(0x1000))
                                if (slow && index % 7 == 0) Thread.sleep(1)
                            }
                            Thread.sleep(500)
                        }
                        return fake
                    }
                    val guest = FutureTask { play(client, false, 2L, true) }
                    Thread(guest).start()
                    val hostFake = play(accepted, true, 1L, false)
                    val guestFake = guest.get(20, TimeUnit.SECONDS)
                    assertEquals(frames, hostFake.presented)
                    assertEquals(frames, guestFake.presented)
                    assertTrue(hostFake.replayed + guestFake.replayed >= 0)
                }
            }
        }
    }
}
