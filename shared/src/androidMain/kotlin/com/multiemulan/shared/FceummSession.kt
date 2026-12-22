package com.multiemulan.shared

import android.content.Context
import dev.kotlinds.libretrokmp.Device
import dev.kotlinds.libretrokmp.JoypadButton
import dev.kotlinds.libretrokmp.LibretroCore
import dev.kotlinds.libretrokmp.LibretroFrontend
import dev.kotlinds.libretrokmp.VideoFrame
import java.io.File
import java.security.MessageDigest
import java.nio.file.Files
import java.util.concurrent.Executors
import kotlin.math.roundToInt
import kotlin.math.roundToLong

private val coreThread = Executors.newSingleThreadExecutor { task -> Thread(task, "FCEUmm") }

class FceummSession(
    context: Context,
    private val output: NesOutput,
    initiallyPaused: Boolean,
    importRom: () -> File,
    private val lockstep: NesLockstep? = null,
    private val appVersion: Int = 0,
    private val coreSpec: CoreSpec = CoreSpec.FCEUMM,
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
                lockstep?.close()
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
                NesButton.X -> JoypadButton.X
                NesButton.Y -> JoypadButton.Y
                NesButton.L -> JoypadButton.L
                NesButton.R -> JoypadButton.R
            }
            mask or (1 shl id)
        }
    }

    override fun setPaused(paused: Boolean) {
        this.paused = paused
    }

    override fun stop() {
        stopped = true
        lockstep?.close()
    }

    private fun runCore(context: Context, importRom: () -> File) {
        val store = CoreStore(context)
        val library = store.verifiedFile(coreSpec)
        check(library.isFile) { "${coreSpec.title} no está disponible para ${store.abi}." }
        val rom = importRom()
        if (stopped) return
        val scratch = lockstep?.let { Files.createTempDirectory(context.cacheDir.toPath(), "lan-core-").toFile() }
        var frameInput = NesInputs(0, 0)
        val frontend = object : LibretroFrontend {
            override val systemDirectory = File(scratch ?: context.filesDir, "system").apply { mkdirs() }.path
            override val saveDirectory = File(scratch ?: context.filesDir, if (coreSpec.bundled) "saves" else "saves-snes").apply { mkdirs() }.path

            override fun onVideoFrame(frame: VideoFrame) =
                output.onVideo(frame.width, frame.height, frame.pixels)

            override fun onAudio(samples: ShortArray, frames: Int) = output.onAudio(samples, frames)

            override fun inputState(port: Int, device: Int, index: Int, id: Int): Short {
                if (device != Device.JOYPAD || index != 0 || id !in 0..15) return 0
                val mask = when (port) {
                    0 -> frameInput.player1
                    1 -> frameInput.player2
                    else -> 0
                }
                return if ((mask and (1 shl id)) != 0) 1 else 0
            }
        }
        try {
            LibretroCore(library.path, frontend).use { core ->
                lockstep?.verify(LanIdentity(
                    appVersion, library.sha256(), rom.sha256(), core.systemInfo.libraryVersion,
                    store.abi, coreSpec.console,
                ))
                core.loadGame(rom.path)
                core.setControllerPortDevice(0, Device.JOYPAD)
                if (lockstep != null) core.setControllerPortDevice(1, Device.JOYPAD)
                val timing = core.avInfo.timing
                check(timing.fps.isFinite() && timing.fps > 0)
                val frameNanos = (1_000_000_000.0 / timing.fps).roundToLong()
                output.onAudioStart(timing.sampleRate.roundToInt())
                val network = lockstep?.let { LanPipeline(it, frameNanos) }
                var lastRtt = -1L
                var saveTime = 0L
                try {
                    var deadline = System.nanoTime()
                    while (!stopped) {
                        if (paused && lockstep == null) {
                            output.onPause()
                            while (paused && !stopped) Thread.sleep(16)
                            if (stopped) break
                            output.onResume()
                            deadline = System.nanoTime()
                        }
                        if (network != null && network.frame % 300 == 0) {
                            val start = System.nanoTime()
                            val state = core.saveState() ?: throw LanProtocolException("${coreSpec.title} no pudo guardar el estado de la partida.")
                            saveTime = System.nanoTime() - start
                            network.checkpoint(state)
                        }
                        frameInput = network?.advance(inputMask) ?: NesInputs(inputMask, 0)
                        core.run()
                        if (network != null) {
                            val rtt = network.rtt
                            if (rtt != lastRtt) {
                                output.onLanCheckpoint(rtt, saveTime, network.hashTime)
                                lastRtt = rtt
                            }
                            output.onLanFrame(network.waitNs, network.delayFrames)
                        }
                        deadline += frameNanos
                        val remaining = deadline - System.nanoTime()
                        if (remaining > 0) {
                            Thread.sleep(remaining / 1_000_000, (remaining % 1_000_000).toInt())
                        } else if (remaining < -frameNanos) {
                            deadline = System.nanoTime()
                        }
                    }
                } finally {
                    network?.close()
                }
            }
        } finally {
            scratch?.deleteRecursively()
        }
    }
}

internal fun probeCoreVersion(file: File): String = coreThread.submit<String> {
    val frontend = object : LibretroFrontend {
        override val systemDirectory = file.parentFile!!.path
        override val saveDirectory = systemDirectory
    }
    LibretroCore(file.path, frontend).use { it.systemInfo.libraryVersion.ifBlank { "desconocida" } }
}.get()

internal fun File.sha256(): ByteArray {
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
