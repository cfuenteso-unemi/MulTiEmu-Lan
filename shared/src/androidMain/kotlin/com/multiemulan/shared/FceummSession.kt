package com.multiemulan.shared

import android.content.Context
import dev.kotlinds.libretrokmp.Device
import com.multiemulan.shared.lan.snes.*
import com.multiemulan.shared.lan.core.LanProtocolException
import dev.kotlinds.libretrokmp.MemoryType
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
    private val dataFiles: ConsoleFiles? = null,
    private val romTitle: String = "",
    private val onStorageMessage: (String) -> Unit = {},
    onError: (Throwable) -> Unit,
) : NesSession {
    @Volatile private var stopped = false
    @Volatile private var paused = initiallyPaused
    private var inputMask = 0
    private var pendingPresses = 0

    private val stateRequests = java.util.concurrent.ArrayBlockingQueue<Boolean>(4)

    override fun requestState(load: Boolean) {
        if (lockstep == null) stateRequests.offer(load)
    }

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
        val stem = File(romTitle.replace('\\', '/')).name.substringBeforeLast('.').ifBlank { "ROM" }
        val directories = scratch ?: File(context.filesDir, "emulators/${coreSpec.console.name.lowercase()}")
        val bios = if (dataFiles?.tree != null) Files.createTempDirectory(context.cacheDir.toPath(), "bios-").toFile() else null
        val frontend = object : LibretroFrontend {
            override val systemDirectory = (bios ?: File(directories, if (scratch == null) "bios" else "system").apply { mkdirs() }).path
            override val saveDirectory = File(directories, "saves").apply { mkdirs() }.path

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
            if (bios != null && dataFiles != null) {
                for (name in dataFiles.names("bios")) {
                    dataFiles.read("bios", name, 8 * 1024 * 1024)?.let { File(bios, name).writeBytes(it) }
                }
            }
            LibretroCore(library.path, frontend).use { core ->
                lockstep?.verify(LanIdentity(
                    appVersion, library.sha256(), rom.sha256(), core.systemInfo.libraryVersion,
                    store.abi, coreSpec.console,
                ))
                core.loadGame(rom.path)
                val saves = dataFiles?.names("saves").orEmpty()
                val saveName = listOf("$stem.sav", "$stem.srm").firstNotNullOfOrNull { candidate ->
                    saves.firstOrNull { it.equals(candidate, ignoreCase = true) }
                } ?: "$stem.sav"
                dataFiles?.read("saves", saveName)?.let { bytes ->
                    check(bytes.isNotEmpty() && bytes.size <= core.memorySize(MemoryType.SAVE_RAM) &&
                        core.writeMemory(MemoryType.SAVE_RAM, bytes)) { "Save incompatible con la memoria de ${coreSpec.title}." }
                }
                fun flushSave() {
                    if (dataFiles != null) core.readMemory(MemoryType.SAVE_RAM)?.takeIf { it.isNotEmpty() }?.let {
                        dataFiles.replaceSave(saveName, it)
                    }
                }
                fun handleRequests() {
                    val files = dataFiles ?: return
                    while (true) {
                        val load = stateRequests.poll() ?: break
                        runCatching {
                            if (load) {
                                val bytes = files.read("savestates", "$stem.state") ?: error("Sin estado guardado.")
                                check(core.loadState(bytes)) { "Estado incompatible." }
                            } else {
                                files.write("savestates", "$stem.state", checkNotNull(core.saveState()))
                                flushSave()
                            }
                        }.onSuccess { onStorageMessage(if (load) "Estado cargado." else "Partida guardada.") }
                            .onFailure { onStorageMessage(it.message ?: "Error de almacenamiento.") }
                    }
                }
                core.setControllerPortDevice(0, Device.JOYPAD)
                if (lockstep != null) core.setControllerPortDevice(1, Device.JOYPAD)
                val timing = core.avInfo.timing
                check(timing.fps.isFinite() && timing.fps > 0)
                val frameNanos = (1_000_000_000.0 / timing.fps).roundToLong()
                output.onAudioStart(timing.sampleRate.takeIf { it.isFinite() && it > 0 }?.roundToInt() ?: 0)
                val network = lockstep?.let { LanPipeline(it, frameNanos) }
                var lastRtt = -1L
                var saveTime = 0L
                try {
                    var deadline = System.nanoTime()
                    while (!stopped) {
                        if (lockstep == null && stateRequests.isNotEmpty()) handleRequests()
                        if (paused && lockstep == null) {
                            output.onPause()
                            flushSave()
                            while (paused && !stopped) {
                                handleRequests()
                                Thread.sleep(16)
                            }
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
                        val inputMask = pollButtons()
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
                    if (dataFiles != null) runCatching { handleRequests(); flushSave() }.onFailure { onStorageMessage(it.message ?: "Error al guardar.") }
                }
            }
        } finally {
            bios?.deleteRecursively()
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
