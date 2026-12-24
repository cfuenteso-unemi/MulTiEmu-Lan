package com.multiemulan.desktop

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.multiemulan.shared.Console
import com.multiemulan.shared.NesButton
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
import java.util.concurrent.locks.LockSupport
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/** Local play of one ROM on its own thread. [onClosed] receives the failure, or null after a normal stop. */
class DesktopSession(
    private val console: Console,
    private val core: File,
    private val rom: File,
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
        val saveFile = File(DesktopStorage.dir(console, "saves"), rom.nameWithoutExtension + ".sav")
        var audio: AudioOut? = null
        val frontend = object : LibretroFrontend {
            override val systemDirectory = DesktopStorage.dir(console, "bios").path
            override val saveDirectory = DesktopStorage.dir(console, "saves").path

            override fun onVideoFrame(frame: VideoFrame) = publish(frame)

            override fun onAudio(samples: ShortArray, frames: Int) {
                audio?.write(samples, frames)
            }

            override fun inputState(port: Int, device: Int, index: Int, id: Int): Short {
                if (port != 0 || device != Device.JOYPAD || index != 0 || id !in 0..15) return 0
                return if ((buttons and (1 shl id)) != 0) 1 else 0
            }
        }
        LibretroCore(core.path, frontend).use { libretro ->
            libretro.loadGame(rom.path)
            onStatus("${console.label} · ${libretro.systemInfo.libraryName} ${libretro.systemInfo.libraryVersion} · ${rom.nameWithoutExtension}")
            libretro.setControllerPortDevice(0, Device.JOYPAD)
            if (saveFile.isFile) {
                val bytes = saveFile.readBytes()
                check(bytes.isNotEmpty() && bytes.size <= libretro.memorySize(MemoryType.SAVE_RAM) &&
                    libretro.writeMemory(MemoryType.SAVE_RAM, bytes)) { "La partida guardada no es compatible con este core." }
            }
            var saved = libretro.readMemory(MemoryType.SAVE_RAM)
            val timing = libretro.avInfo.timing
            check(timing.fps.isFinite() && timing.fps > 0) { "El core no informó una velocidad válida." }
            audio = AudioOut.open(timing.sampleRate.roundToInt())
            val frameNanos = (1_000_000_000.0 / timing.fps).roundToLong()
            try {
                var deadline = System.nanoTime()
                var frames = 0
                while (!stopped) {
                    if (paused) {
                        while (paused && !stopped) Thread.sleep(16)
                        deadline = System.nanoTime()
                        continue
                    }
                    libretro.run()
                    if (++frames % SAVE_PERIOD == 0) saved = flush(libretro, saveFile, saved)
                    deadline += frameNanos
                    val remaining = deadline - System.nanoTime()
                    if (remaining > 0) LockSupport.parkNanos(remaining)
                    else if (remaining < -frameNanos) deadline = System.nanoTime()
                }
            } finally {
                audio?.close()
                audio = null
                runCatching { flush(libretro, saveFile, saved) }
            }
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

    private companion object {
        const val SAVE_PERIOD = 1800
    }
}
