package com.multiemulan.shared

import android.content.Context
import dev.kotlinds.libretrokmp.Device
import dev.kotlinds.libretrokmp.JoypadButton
import dev.kotlinds.libretrokmp.LibretroCore
import dev.kotlinds.libretrokmp.LibretroFrontend
import dev.kotlinds.libretrokmp.VideoFrame
import java.io.File
import java.util.concurrent.Executors
import kotlin.math.roundToInt
import kotlin.math.roundToLong

private val coreThread = Executors.newSingleThreadExecutor { task -> Thread(task, "FCEUmm") }

class FceummSession(
    context: Context,
    private val output: NesOutput,
    initiallyPaused: Boolean,
    importRom: () -> File,
    onError: (Throwable) -> Unit,
) : NesSession {
    @Volatile private var stopped = false
    @Volatile private var paused = initiallyPaused
    @Volatile private var inputMask = 0

    init {
        val app = context.applicationContext
        coreThread.execute {
            try {
                if (!stopped) runCore(app, importRom)
            } catch (failure: Exception) {
                if (!stopped) onError(failure)
            } catch (failure: LinkageError) {
                if (!stopped) onError(failure)
            } finally {
                output.onClosed()
            }
        }
    }

    override fun setButtons(buttons: Set<NesButton>) {
        inputMask = buttons.fold(0) { mask, button ->
            val id = when (button) {
                NesButton.UP -> JoypadButton.UP
                NesButton.DOWN -> JoypadButton.DOWN
                NesButton.LEFT -> JoypadButton.LEFT
                NesButton.RIGHT -> JoypadButton.RIGHT
                NesButton.A -> JoypadButton.A
                NesButton.B -> JoypadButton.B
                NesButton.SELECT -> JoypadButton.SELECT
                NesButton.START -> JoypadButton.START
            }
            mask or (1 shl id)
        }
    }

    override fun setPaused(paused: Boolean) {
        this.paused = paused
    }

    override fun stop() {
        stopped = true
    }

    private fun runCore(context: Context, importRom: () -> File) {
        val library = File(context.applicationInfo.nativeLibraryDir, "libfceumm_libretro_android.so")
        check(library.isFile) { "FCEUmm requiere un dispositivo ARM64." }
        val rom = importRom()
        if (stopped) return
        var frameInput = 0
        val frontend = object : LibretroFrontend {
            override val systemDirectory = File(context.filesDir, "system").apply { mkdirs() }.path
            override val saveDirectory = File(context.filesDir, "saves").apply { mkdirs() }.path

            override fun onVideoFrame(frame: VideoFrame) =
                output.onVideo(frame.width, frame.height, frame.pixels)

            override fun onAudio(samples: ShortArray, frames: Int) = output.onAudio(samples, frames)

            override fun inputState(port: Int, device: Int, index: Int, id: Int): Short =
                if (port == 0 && device == Device.JOYPAD && index == 0 &&
                    id in 0..15 && (frameInput and (1 shl id)) != 0
                ) 1 else 0
        }
        LibretroCore(library.path, frontend).use { core ->
            core.loadGame(rom.path)
            core.setControllerPortDevice(0, Device.JOYPAD)
            val timing = core.avInfo.timing
            check(timing.fps.isFinite() && timing.fps > 0)
            val frameNanos = (1_000_000_000.0 / timing.fps).roundToLong()
            output.onAudioStart(timing.sampleRate.roundToInt())
            var deadline = System.nanoTime()
            while (!stopped) {
                if (paused) {
                    output.onPause()
                    while (paused && !stopped) Thread.sleep(16)
                    if (stopped) break
                    output.onResume()
                    deadline = System.nanoTime()
                }
                frameInput = inputMask
                core.run()
                deadline += frameNanos
                val remaining = deadline - System.nanoTime()
                if (remaining > 0) {
                    Thread.sleep(remaining / 1_000_000, (remaining % 1_000_000).toInt())
                } else if (remaining < -frameNanos) {
                    deadline = System.nanoTime()
                }
            }
        }
    }
}
