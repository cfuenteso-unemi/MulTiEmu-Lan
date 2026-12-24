package com.multiemulan.desktop

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.multiemulan.shared.Console
import com.multiemulan.shared.NesButton
import com.multiemulan.shared.lan.core.LanProtocolException
import com.multiemulan.shared.lan.snes.LAN_PROTOCOL
import com.multiemulan.shared.lan.snes.LanIdentity
import com.multiemulan.shared.lan.snes.LanPipeline
import com.multiemulan.shared.lan.snes.NesInputs
import com.multiemulan.shared.lan.snes.NesLockstep
import com.multiemulan.shared.lan.snes.buttonMask
import dev.kotlinds.libretrokmp.Device
import dev.kotlinds.libretrokmp.LibretroCore
import dev.kotlinds.libretrokmp.LibretroFrontend
import dev.kotlinds.libretrokmp.MemoryType
import dev.kotlinds.libretrokmp.VideoFrame
import java.awt.image.BufferedImage
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.concurrent.locks.LockSupport
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/**
 * One ROM on its own thread. With [lockstep] it plays NES or SNES against a peer: the host is P1 and the guest P2.
 * [onClosed] receives the failure, or null after a normal stop.
 */
class DesktopSession(
    private val console: Console,
    private val core: File,
    private val rom: File,
    private val lockstep: NesLockstep?,
    private val onVideo: (ImageBitmap) -> Unit,
    private val onStatus: (String) -> Unit,
    private val onClosed: (Throwable?) -> Unit,
) {
    @Volatile private var stopped = false
    @Volatile private var buttons = 0
    @Volatile var paused = false
    private val thread = Thread({ emulate() }, "Emulation").apply { isDaemon = true }
    private var image: BufferedImage? = null

    fun start() = thread.start()

    fun setButtons(pressed: Set<NesButton>) {
        buttons = buttonMask(pressed)
    }

    fun stop() {
        stopped = true
        lockstep?.close()
        thread.join(3000)
    }

    private fun emulate() {
        var failure: Throwable? = null
        try {
            play()
        } catch (error: Exception) {
            if (!stopped) failure = error
        } catch (error: LinkageError) {
            if (!stopped) failure = error
        } finally {
            lockstep?.close()
        }
        onClosed(failure)
    }

    private fun publish(frame: VideoFrame) {
        var target = image
        if (target == null || target.width != frame.width || target.height != frame.height) {
            target = BufferedImage(frame.width, frame.height, BufferedImage.TYPE_INT_RGB)
            image = target
        }
        target.setRGB(0, 0, frame.width, frame.height, frame.pixels, 0, frame.width)
        onVideo(target.toComposeImageBitmap())
    }

    private fun play() {
        val lan = lockstep
        val scratch = if (lan != null) Files.createTempDirectory("multiemu-lan-").toFile() else null
        val saveFile = if (lan == null) File(DesktopStorage.dir(console, "saves"), rom.nameWithoutExtension + ".sav") else null
        var frameInput = NesInputs(0, 0)
        var audio: AudioOut? = null
        val frontend = object : LibretroFrontend {
            override val systemDirectory =
                (if (scratch != null) File(scratch, "system").apply { mkdirs() } else DesktopStorage.dir(console, "bios")).path
            override val saveDirectory =
                (if (scratch != null) File(scratch, "saves").apply { mkdirs() } else DesktopStorage.dir(console, "saves")).path

            override fun onVideoFrame(frame: VideoFrame) = publish(frame)

            override fun onAudio(samples: ShortArray, frames: Int) {
                audio?.write(samples, frames)
            }

            override fun inputState(port: Int, device: Int, index: Int, id: Int): Short {
                if (device != Device.JOYPAD || index != 0 || id !in 0..15) return 0
                val mask = if (lan != null) {
                    when (port) {
                        0 -> frameInput.player1
                        1 -> frameInput.player2
                        else -> 0
                    }
                } else if (port == 0) buttons else 0
                return if ((mask and (1 shl id)) != 0) 1 else 0
            }
        }
        try {
            LibretroCore(core.path, frontend).use { libretro ->
                lan?.verify(LanIdentity(
                    LAN_PROTOCOL, core.sha256(), rom.sha256(), libretro.systemInfo.libraryVersion,
                    "windows-x86_64", console,
                ))
                libretro.loadGame(rom.path)
                val label = "${console.label} · ${libretro.systemInfo.libraryName} ${libretro.systemInfo.libraryVersion} · ${rom.nameWithoutExtension}"
                val player = if (lan?.isHost == false) 2 else 1
                onStatus(if (lan != null) "$label · LAN P$player" else label)
                libretro.setControllerPortDevice(0, Device.JOYPAD)
                if (lan != null) libretro.setControllerPortDevice(1, Device.JOYPAD)
                if (saveFile != null && saveFile.isFile) {
                    val bytes = saveFile.readBytes()
                    check(bytes.isNotEmpty() && bytes.size <= libretro.memorySize(MemoryType.SAVE_RAM) &&
                        libretro.writeMemory(MemoryType.SAVE_RAM, bytes)) { "La partida guardada no es compatible con este core." }
                }
                var saved = if (saveFile != null) libretro.readMemory(MemoryType.SAVE_RAM) else null
                val timing = libretro.avInfo.timing
                check(timing.fps.isFinite() && timing.fps > 0) { "El core no informó una velocidad válida." }
                audio = AudioOut.open(timing.sampleRate.roundToInt())
                val frameNanos = (1_000_000_000.0 / timing.fps).roundToLong()
                val network = lan?.let { LanPipeline(it, frameNanos) }
                try {
                    var deadline = System.nanoTime()
                    var frames = 0
                    var lastRtt = -1L
                    while (!stopped) {
                        if (paused && network == null) {
                            while (paused && !stopped) Thread.sleep(16)
                            deadline = System.nanoTime()
                            continue
                        }
                        if (network != null && network.frame % CHECKPOINT_PERIOD == 0) {
                            val snapshot = libretro.saveState()
                                ?: throw LanProtocolException("El core no pudo guardar el estado de la partida.")
                            network.checkpoint(snapshot)
                            if (network.frame <= DUMP_UNTIL) dumpCheckpoint(snapshot, network.frame, player)
                        }
                        val mask = buttons
                        frameInput = network?.advance(mask) ?: NesInputs(mask, 0)
                        libretro.run()
                        if (network != null) {
                            val rtt = network.rtt
                            if (rtt != lastRtt && rtt >= 0 && network.frame % 60 == 0) {
                                lastRtt = rtt
                                onStatus("$label · LAN P$player · RTT ${"%.1f".format(rtt / 1e6)} ms")
                            }
                        } else if (saveFile != null && ++frames % SAVE_PERIOD == 0) {
                            saved = flush(libretro, saveFile, saved)
                        }
                        deadline += frameNanos
                        val remaining = deadline - System.nanoTime()
                        if (remaining > 0) LockSupport.parkNanos(remaining)
                        else if (remaining < -frameNanos) deadline = System.nanoTime()
                    }
                } finally {
                    network?.close()
                    audio?.close()
                    audio = null
                    if (saveFile != null) runCatching { flush(libretro, saveFile, saved) }
                }
            }
        } finally {
            scratch?.deleteRecursively()
        }
    }

    private fun flush(libretro: LibretroCore, file: File, previous: ByteArray?): ByteArray? {
        val current = libretro.readMemory(MemoryType.SAVE_RAM)?.takeIf { it.isNotEmpty() } ?: return previous
        if (previous != null && previous.contentEquals(current)) return previous
        val temp = File(file.parentFile, file.name + ".tmp")
        temp.writeBytes(current)
        Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        return current
    }

    /** Debug aid for desync reports: the first checkpoints of each side, to diff them byte by byte. */
    private fun dumpCheckpoint(snapshot: ByteArray, frame: Int, player: Int) {
        runCatching {
            val dir = DesktopStorage.dir(console, "logs")
            File(dir, "lan-p$player-f$frame.state").writeBytes(snapshot)
            val digest = MessageDigest.getInstance("SHA-256").digest(snapshot).joinToString("") { "%02x".format(it) }
            File(dir, "lan-p$player.log").appendText(
                "t=${System.currentTimeMillis()} frame=$frame size=${snapshot.size} sha256=$digest rom=${rom.name} core=${core.name}\n")
        }
    }

    private fun File.sha256(): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        inputStream().use { stream ->
            val bytes = ByteArray(8192)
            while (true) {
                val count = stream.read(bytes)
                if (count == -1) break
                digest.update(bytes, 0, count)
            }
        }
        return digest.digest()
    }

    private companion object {
        const val SAVE_PERIOD = 1800
        const val CHECKPOINT_PERIOD = 300
        const val DUMP_UNTIL = 600
    }
}
