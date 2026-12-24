package com.multiemulan.shared

import android.content.Context
import com.multiemulan.shared.lan.core.LanPeerDisconnected
import com.multiemulan.shared.lan.gba.GbaWireless
import com.multiemulan.shared.lan.gba.GpspRfu
import com.multiemulan.shared.lan.snes.NesInputs
import com.multiemulan.shared.lan.snes.buttonMask
import dev.kotlinds.libretrokmp.Device
import dev.kotlinds.libretrokmp.LibretroCore
import dev.kotlinds.libretrokmp.LibretroFrontend
import dev.kotlinds.libretrokmp.MemoryType
import dev.kotlinds.libretrokmp.VideoFrame
import java.io.File
import java.nio.file.Files
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/**
 * Runs gpSP with the GBA Wireless Adapter. Each phone emulates its own GBA at full speed;
 * only the adapter packets cross the network (see [GbaWireless]).
 */
class GpspSession(
    context: Context,
    private val output: NesOutput,
    importRom: () -> File,
    private val radio: GbaWireless,
    private val dataFiles: ConsoleFiles?,
    private val gbaUsesSrm: Boolean,
    private val romTitle: String,
    private val onStorageMessage: (String) -> Unit,
    onError: (Throwable) -> Unit,
) : NesSession {
    @Volatile private var stopped = false
    private var inputMask = 0
    private var pendingPresses = 0

    init {
        val app = context.applicationContext
        coreThread.execute {
            try {
                if (!stopped) runCore(app, importRom)
            } catch (failure: Exception) {
                if (!stopped) {
                    if (failure is LanPeerDisconnected) AppLog.record("LAN", "Sesión gpSP: ${failure.message}")
                    else AppLog.record("ERR", "Sesión gpSP: ${failure.message}", failure)
                    onError(failure)
                }
            } catch (failure: LinkageError) {
                if (!stopped) {
                    AppLog.record("ERR", "Sesión gpSP: ${failure.message}", failure)
                    onError(failure)
                }
            } finally {
                radio.close()
                output.onClosed()
            }
        }
    }

    @Synchronized override fun setButtons(buttons: Set<NesButton>) {
        val next = buttonMask(buttons)
        pendingPresses = pendingPresses or (next and inputMask.inv())
        inputMask = next
    }

    @Synchronized override fun clearButtons() {
        inputMask = 0
        pendingPresses = 0
    }

    @Synchronized private fun pollButtons(): Int {
        val result = inputMask or pendingPresses
        pendingPresses = 0
        return result
    }

    override fun setPaused(paused: Boolean) = Unit

    override fun requestState(load: Boolean) = Unit

    override fun stop() {
        stopped = true
        radio.close()
    }

    private fun runCore(context: Context, importRom: () -> File) {
        val library = File(context.applicationInfo.nativeLibraryDir, "libmultiemu_gpsp_rfu.so")
        check(library.isFile) { "El modo inalámbrico no está incluido en esta compilación." }
        System.loadLibrary("multiemu_gpsp_rfu")
        check(GpspRfu.abiVersion() == 1) { "El puente inalámbrico no coincide con la app." }
        val rom = importRom()
        if (stopped) return
        val scratch = Files.createTempDirectory(context.cacheDir.toPath(), "gpsp-").toFile()
        var frameInput = NesInputs(0, 0)
        val stem = File(romTitle.replace('\\', '/')).name.substringBeforeLast('.').ifBlank { "ROM" }
        val primary = if (gbaUsesSrm) "$stem.srm" else "$stem.sav"
        val alternate = if (gbaUsesSrm) "$stem.sav" else "$stem.srm"
        val frontend = object : LibretroFrontend {
            override val systemDirectory = File(scratch, "system").apply { mkdirs() }.path
            override val saveDirectory = File(scratch, "saves").apply { mkdirs() }.path

            override fun onVideoFrame(frame: VideoFrame) =
                output.onVideo(frame.width, frame.height, frame.pixels)

            override fun onAudio(samples: ShortArray, frames: Int) = output.onAudio(samples, frames)

            override fun inputState(port: Int, device: Int, index: Int, id: Int): Short {
                if (port != 0 || device != Device.JOYPAD || index != 0 || id !in 0..15) return 0
                return if ((frameInput.player1 and (1 shl id)) != 0) 1 else 0
            }
        }
        try {
            LibretroCore(library.path, frontend).use { core ->
                core.loadGame(rom.path)
                AppLog.record("CORE", "gpSP ${core.systemInfo.libraryVersion} ROM=$romTitle (inalámbrico)")
                val saves = dataFiles?.names("saves").orEmpty()
                val loadName = saves.firstOrNull { it == primary } ?: saves.firstOrNull { it == alternate } ?: primary
                var originalSize = 0
                dataFiles?.read("saves", loadName)?.let { bytes ->
                    AppLog.record("ROM", "Cargando $loadName (${bytes.size} bytes)")
                    originalSize = bytes.size
                    check(bytes.isNotEmpty() && bytes.size <= core.memorySize(MemoryType.SAVE_RAM) &&
                        core.writeMemory(MemoryType.SAVE_RAM, bytes)) { "Save incompatible con gpSP." }
                }
                var lastSaved = core.readMemory(MemoryType.SAVE_RAM)
                fun flushSave() {
                    val files = dataFiles ?: return
                    val bytes = core.readMemory(MemoryType.SAVE_RAM)?.takeIf { it.isNotEmpty() } ?: return
                    if (lastSaved?.contentEquals(bytes) == true) return
                    // gpSP always exposes 128 KB: keep the size of the existing save while the rest is unused.
                    val keep = if (originalSize in 1 until bytes.size &&
                        (originalSize until bytes.size).all { bytes[it] == 0xFF.toByte() }) originalSize else bytes.size
                    files.replaceSave(primary, bytes.copyOf(keep))
                    lastSaved = bytes
                }
                core.setControllerPortDevice(0, Device.JOYPAD)
                val timing = core.avInfo.timing
                check(timing.fps.isFinite() && timing.fps > 0)
                val frameNanos = (1_000_000_000.0 / timing.fps).roundToLong()
                output.onAudioStart(timing.sampleRate.takeIf { it.isFinite() && it > 0 }?.roundToInt() ?: 0)
                radio.attach()
                try {
                    var deadline = System.nanoTime()
                    var frames = 0
                    while (!stopped) {
                        radio.checkFailure()
                        frameInput = NesInputs(pollButtons(), 0)
                        core.run()
                        if (++frames % SAVE_PERIOD == 0) flushSave()
                        deadline += frameNanos
                        val remaining = deadline - System.nanoTime()
                        if (remaining > 0) {
                            Thread.sleep(remaining / 1_000_000, (remaining % 1_000_000).toInt())
                        } else if (remaining < -frameNanos) {
                            deadline = System.nanoTime()
                        }
                    }
                } finally {
                    radio.close()
                    runCatching { flushSave() }.onFailure {
                        AppLog.record("ERR", "Guardado de $romTitle", it)
                        onStorageMessage(it.message ?: "Error al guardar.")
                    }
                }
            }
        } finally {
            scratch.deleteRecursively()
        }
    }

    private companion object {
        const val SAVE_PERIOD = 1800
    }
}
