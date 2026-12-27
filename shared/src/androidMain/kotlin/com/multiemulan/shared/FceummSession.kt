package com.multiemulan.shared

import android.content.Context
import dev.kotlinds.libretrokmp.Device
import com.multiemulan.shared.lan.snes.*
import com.multiemulan.shared.lan.core.LanPeerDisconnected
import com.multiemulan.shared.lan.core.LanProtocolException
import com.multiemulan.shared.lan.core.LanSessionLog
import android.net.Uri
import com.multiemulan.shared.lan.gba.GbaMultiPak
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

internal val coreThread = Executors.newSingleThreadExecutor { task -> Thread(task, "FCEUmm") }

class FceummSession(
    context: Context,
    private val output: NesOutput,
    initiallyPaused: Boolean,
    importRom: () -> File,
    private val lockstep: NesLockstep? = null,
    private val appVersion: Int = 0,
    private val coreSpec: CoreSpec = CoreSpec.FCEUMM,
    private val dataFiles: ConsoleFiles? = null,
    private val gbaUsesSrm: Boolean = false,
    private val romTitle: String = "",
    private val onStorageMessage: (String) -> Unit = {},
    private val multiPak: GbaMultiPak? = null,
    private val onSioActive: () -> Unit = {},
    private val lanLogTree: Uri? = null,
    private val lanLogPeer: String? = null,
    onError: (Throwable) -> Unit,
) : NesSession {
    @Volatile private var stopped = false
    @Volatile private var paused = initiallyPaused
    private var inputMask = 0
    private var pendingPresses = 0

    private val stateRequests = java.util.concurrent.ArrayBlockingQueue<Boolean>(4)

    override fun requestState(load: Boolean) {
        if (lockstep == null && multiPak == null) stateRequests.offer(load)
    }

    init {
        val app = context.applicationContext
        coreThread.execute {
            val log = lanLogPeer?.let { peer ->
                LanSessionLog(ConsoleFiles(app, lanLogTree, coreSpec.console),
                    ConsoleFiles(app, null, coreSpec.console), "$peer core=${coreSpec.title} rom=$romTitle", output)
            }
            var reason = "closed"
            try {
                if (!stopped) runCore(app, importRom, log)
            } catch (failure: Exception) {
                if (!stopped) {
                    reason = failure.message ?: failure.javaClass.simpleName
                    if (failure is LanPeerDisconnected) AppLog.record("LAN", "Sesión ${coreSpec.title}: $reason")
                    else AppLog.record("ERR", "Sesión ${coreSpec.title}: $reason", failure)
                    onError(failure)
                }
            } catch (failure: LinkageError) {
                if (!stopped) {
                    reason = failure.message ?: failure.javaClass.simpleName
                    AppLog.record("ERR", "Sesión ${coreSpec.title}: $reason", failure)
                    onError(failure)
                }
            } finally {
                log?.finish(reason)
                lockstep?.close()
                multiPak?.close()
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
        multiPak?.close()
    }

    private fun runCore(context: Context, importRom: () -> File, log: LanSessionLog?) {
        val store = CoreStore(context)
        val library = if (multiPak == null) store.verifiedFile(coreSpec) else gbaSioLibrary(context)
        if (multiPak != null) {
            val loaded = if (library.isFile) {
                try {
                    System.loadLibrary("multiemu_mgba_sio")
                    true
                } catch (_: UnsatisfiedLinkError) {
                    false
                }
            } else false
            if (!loaded) multiPak.connectSio(libraryAvailable = false)
        }
        check(library.isFile) { "${coreSpec.title} no está disponible para ${store.abi}." }
        val rom = importRom()
        if (stopped) return
        val scratch = if (lockstep != null || multiPak != null) {
            Files.createTempDirectory(context.cacheDir.toPath(), "lan-core-").toFile()
        } else null
        var frameInput = NesInputs(0, 0)
        var neoBios: ByteArray? = null
        var presenting = true
        var audioNanos = 0L
        val stem = File(romTitle.replace('\\', '/')).name.substringBeforeLast('.').ifBlank { "ROM" }
        val directories = scratch ?: File(context.filesDir, "emulators/${coreSpec.console.name.lowercase()}")
        val bios = if (dataFiles?.tree != null) Files.createTempDirectory(context.cacheDir.toPath(), "bios-").toFile() else null
        val frontend = object : LibretroFrontend {
            override val systemDirectory = (bios ?: File(directories, if (scratch == null) "bios" else "system").apply { mkdirs() }).path
            override val saveDirectory = File(directories, "saves").apply { mkdirs() }.path

            override fun onVideoFrame(frame: VideoFrame) {
                if (presenting) output.onVideo(frame.width, frame.height, frame.pixels)
            }

            override fun onAudio(samples: ShortArray, frames: Int) {
                if (!presenting) return
                if (log == null) {
                    output.onAudio(samples, frames)
                } else {
                    val start = System.nanoTime()
                    output.onAudio(samples, frames)
                    audioNanos += System.nanoTime() - start
                }
            }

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
            if (coreSpec.console == Console.NEOGEO) {
                val files = ConsoleFiles(context, dataFiles?.tree ?: lanLogTree, Console.NEOGEO)
                val bytes = listOf("roms", "bios").firstNotNullOfOrNull { files.read(it, "neogeo.zip", 16 * 1024 * 1024) }
                    ?: throw IllegalStateException("Falta neogeo.zip, la BIOS de Neo Geo. Cópiala junto a los juegos o a la carpeta bios de Neo Geo.")
                neoBios = bytes
                val system = File(frontend.systemDirectory).apply { mkdirs() }
                File(system, "neogeo.zip").writeBytes(bytes)
                File(File(system, "fbneo").apply { mkdirs() }, "neogeo.zip").writeBytes(bytes)
                rom.parentFile?.let { folder ->
                    val beside = File(folder, "neogeo.zip")
                    if (!beside.isFile || beside.length() != bytes.size.toLong()) beside.writeBytes(bytes)
                }
            }
            // Both emulated GBAs must be identical on both phones: no user BIOS in LAN.
            if (bios != null && dataFiles != null && multiPak == null) {
                for (name in dataFiles.names("bios")) {
                    dataFiles.read("bios", name, 8 * 1024 * 1024)?.let { File(bios, name).writeBytes(it) }
                }
            }
            LibretroCore(library.path, frontend).use { core ->
                lockstep?.verify(LanIdentity(
                    appVersion, library.sha256(), neoBios?.let { romAndBiosHash(rom, it) } ?: rom.sha256(), core.systemInfo.libraryVersion,
                    store.abi, coreSpec.console,
                ))
                core.loadGame(rom.path)
                AppLog.record("CORE", "${coreSpec.title} ${core.systemInfo.libraryVersion} ROM=$romTitle")
                log?.record("loaded coreVersion=${core.systemInfo.libraryVersion}")
                val saves = dataFiles?.names("saves").orEmpty()
                val gba = coreSpec.console == Console.GBA
                val preferSrm = gba && gbaUsesSrm
                val primary = if (preferSrm) "$stem.srm" else "$stem.sav"
                val alternate = if (preferSrm) "$stem.sav" else "$stem.srm"
                fun existing(name: String) = saves.firstOrNull { it == name }
                    ?: saves.firstOrNull { it.equals(name, ignoreCase = true) }
                val primaryFile = existing(primary)
                val loadName = primaryFile ?: existing(alternate) ?: primary
                val saveName = if (gba) primaryFile ?: primary else loadName
                val bytesFromCanonical = dataFiles?.read("saves", loadName)
                val storedSave = bytesFromCanonical?.let { loadName to it }
                    ?: dataFiles?.takeIf { it.tree != null }
                        ?.readDisplacedSave(primary, alternate, core.memorySize(MemoryType.SAVE_RAM))
                storedSave?.let { (source, bytes) ->
                    AppLog.record("ROM", "Cargando $source (${bytes.size} bytes)")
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
                            .onFailure {
                                AppLog.record("ERR", "Estado de $romTitle", it)
                                onStorageMessage(it.message ?: "Error de almacenamiento.")
                            }
                    }
                }
                try {
                    multiPak?.connectSio(true, core.readMemory(MemoryType.SAVE_RAM) ?: ByteArray(0), rom.sha256())
                    core.setControllerPortDevice(0, Device.JOYPAD)
                    if (lockstep != null) core.setControllerPortDevice(1, Device.JOYPAD)
                    val timing = core.avInfo.timing
                    check(timing.fps.isFinite() && timing.fps > 0)
                    val frameNanos = (1_000_000_000.0 / timing.fps).roundToLong()
                    output.onAudioStart(timing.sampleRate.takeIf { it.isFinite() && it > 0 }?.roundToInt() ?: 0)
                    val network = lockstep?.let {
                        RollbackPipeline(it, frameNanos, object : RollbackHost {
                            override val portableState: Boolean get() = coreSpec.console != Console.NEOGEO

                            override fun save(): ByteArray = core.saveState()
                                ?: throw LanProtocolException("${coreSpec.title} no pudo guardar el estado de la partida.")

                            override fun load(state: ByteArray) {
                                if (!core.loadState(state)) {
                                    throw LanProtocolException("${coreSpec.title} no pudo restaurar el estado de la partida.")
                                }
                            }

                            override fun step(inputs: NesInputs, present: Boolean) {
                                frameInput = inputs
                                presenting = present
                                core.run()
                                presenting = true
                            }
                        })
                    }
                    multiPak?.let {
                        output.onLanCheckpoint(it.rttNanos, 0L, 0L)
                        output.onLanFrame(0L, 2)
                        onSioActive()
                    }
                    var lastRtt = -1L
                    var saveTime = 0L
                    try {
                        var deadline = System.nanoTime()
                        while (!stopped) {
                            val frameStart = if (log != null) System.nanoTime() else 0L
                            audioNanos = 0
                            var checkpointNanos: Long? = null
                            if (lockstep == null && stateRequests.isNotEmpty()) handleRequests()
                            if (paused && lockstep == null && multiPak == null) {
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
                            // Rollback: la sesion de red guarda y compara los estados por si misma.
                            val inputMask = pollButtons()
                            if (multiPak == null) {
                                if (network != null) {
                                    network.tick(inputMask)
                                } else {
                                    frameInput = NesInputs(inputMask, 0)
                                    core.run()
                                }
                            } else {
                                val start = System.nanoTime()
                                val previousCheckpoint = multiPak.lastCheckpoint
                                var snapshotNanos = 0L
                                multiPak.advance(inputMask, { rtc, inputs ->
                                    output.onLanFrame(System.nanoTime() - start, 2)
                                    frameInput = NesInputs(if (multiPak.player == 1) inputs.p1 else inputs.p2, 0)
                                    multiPak.runSioFrame(rtc, if (multiPak.player == 1) inputs.p2 else inputs.p1, core::run)
                                }, {
                                    snapshotNanos = System.nanoTime()
                                    core.readMemory(MemoryType.SAVE_RAM) ?: ByteArray(0)
                                }, { checkNotNull(core.saveState()) })
                                if (multiPak.lastCheckpoint !== previousCheckpoint) {
                                    checkpointNanos = System.nanoTime() - snapshotNanos
                                }
                                if (log != null) multiPak.recordSio(log)
                            }
                            if (network != null) {
                                val rtt = network.rtt
                                if (rtt != lastRtt) {
                                    output.onLanCheckpoint(rtt, saveTime, network.hashTime)
                                    lastRtt = rtt
                                }
                                output.onLanFrame(network.waitNs, network.delayFrames)
                            }
                            val frameDone = System.nanoTime()
                            deadline += frameNanos + (network?.syncNanos ?: 0L)
                            val remaining = deadline - frameDone
                            if (remaining > 0) {
                                Thread.sleep(remaining / 1_000_000, (remaining % 1_000_000).toInt())
                            } else if (multiPak != null || remaining < -frameNanos) {
                                deadline = frameDone
                            }
                            log?.frame(System.nanoTime(), frameDone - frameStart, audioNanos,
                                multiPak?.rttNanos ?: network?.rtt ?: -1L, checkpointNanos)
                        }
                    } finally {
                        network?.close()
                        if (dataFiles != null) runCatching { handleRequests(); flushSave() }.onFailure {
                            AppLog.record("ERR", "Guardado de $romTitle", it)
                            onStorageMessage(it.message ?: "Error al guardar.")
                        }
                    }
                } finally {
                    multiPak?.detachSio()
                }
            }
        } finally {
            bios?.deleteRecursively()
            scratch?.deleteRecursively()
        }
    }
}

private fun gbaSioLibrary(context: Context): File =
    File(context.applicationInfo.nativeLibraryDir, "libmultiemu_mgba_sio.so")

internal fun probeCoreVersion(file: File): String = coreThread.submit<String> {
    val frontend = object : LibretroFrontend {
        override val systemDirectory = file.parentFile!!.path
        override val saveDirectory = systemDirectory
    }
    LibretroCore(file.path, frontend).use { it.systemInfo.libraryVersion.ifBlank { "desconocida" } }
}.get()

/** Same value as the desktop app: SHA-256 of the game ZIP followed by the BIOS ZIP. */
internal fun romAndBiosHash(rom: File, bios: ByteArray): ByteArray {
    val digest = MessageDigest.getInstance("SHA-256")
    rom.inputStream().use { stream ->
        val bytes = ByteArray(8192)
        while (true) {
            val count = stream.read(bytes)
            if (count == -1) break
            digest.update(bytes, 0, count)
        }
    }
    digest.update(bios)
    return digest.digest()
}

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
