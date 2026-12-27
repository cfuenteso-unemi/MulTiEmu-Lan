package com.multiemulan.desktop

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.multiemulan.shared.Console
import com.multiemulan.shared.NesButton
import com.multiemulan.shared.lan.core.LanProtocolException
import com.multiemulan.shared.lan.gba.GbaMultiPak
import com.multiemulan.shared.lan.gba.GbaWireless
import com.multiemulan.shared.lan.gba.GpspRfu
import com.multiemulan.shared.lan.snes.LAN_PROTOCOL
import com.multiemulan.shared.lan.snes.LanIdentity
import com.multiemulan.shared.lan.snes.RollbackHost
import com.multiemulan.shared.lan.snes.RollbackPipeline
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
    private val multiPak: GbaMultiPak?,
    private val radio: GbaWireless?,
    private val onVideo: (ImageBitmap) -> Unit,
    private val onStatus: (String) -> Unit,
    private val onClosed: (Throwable?) -> Unit,
) {
    @Volatile private var stopped = false
    @Volatile private var buttons = 0
    @Volatile var paused = false
    private val thread = Thread({ emulate() }, "Emulation").apply { isDaemon = true }
    private var image: BufferedImage? = null
    private var originalSize = 0

    fun start() = thread.start()

    @Volatile private var stateRequest = 0

    /** Local play only. 1 saves and 2 loads; the emulation thread does it between two frames. */
    fun requestState(load: Boolean) {
        stateRequest = if (load) 2 else 1
    }

    private fun handleState(libretro: LibretroCore) {
        val request = stateRequest
        if (request == 0) return
        stateRequest = 0
        val file = File(DesktopStorage.dir(console, "savestates"), rom.nameWithoutExtension + ".state")
        try {
            if (request == 1) {
                val bytes = libretro.saveState() ?: throw IllegalStateException("El core no pudo guardar el estado.")
                val temp = File(file.parentFile, file.name + ".tmp")
                temp.writeBytes(bytes)
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
            } else if (!file.isFile) {
                onStatus("No hay un estado guardado de este juego.")
            } else {
                check(libretro.loadState(file.readBytes())) { "El core no pudo cargar el estado." }
            }
        } catch (failure: Exception) {
            onStatus("Estado: ${failure.message ?: failure.javaClass.simpleName}")
        }
    }

    fun setButtons(pressed: Set<NesButton>) {
        buttons = buttonMask(pressed)
    }

    fun stop() {
        stopped = true
        lockstep?.close()
        multiPak?.close()
        radio?.close()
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
            multiPak?.close()
            radio?.close()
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
        val bios = if (console == Console.NEOGEO) neoGeoBios() else null
        val scratch = if (lan != null || multiPak != null || radio != null) Files.createTempDirectory("multiemu-lan-").toFile() else null
        val saveFile = if (lan == null) File(DesktopStorage.dir(console, "saves"), rom.nameWithoutExtension + ".sav") else null
        var frameInput = NesInputs(0, 0)
        if (bios != null && scratch != null) {
            val system = File(scratch, "system").apply { mkdirs() }
            Files.copy(bios.toPath(), File(system, bios.name).toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
        var presenting = true
        var audio: AudioOut? = null
        val log = runCatching {
            val role = if (multiPak != null) "gba-p${multiPak.player}" else if (radio != null) "rfu-p${if (radio.host) 1 else 2}" else if (lan != null) (if (lan.isHost) "lan-p1" else "lan-p2") else "local"
            DesktopSessionLog(DesktopStorage.dir(console, "logs"), role, "${console.label} · ${rom.nameWithoutExtension}")
        }.getOrNull()
        var pcmFrames = 0L
        var videoFrames = 0
        var pcmWindow = 0L
        var audioNanos = 0L
        val frontend = object : LibretroFrontend {
            override val systemDirectory =
                (if (scratch != null) File(scratch, "system").apply { mkdirs() } else DesktopStorage.dir(console, "bios")).path
            override val saveDirectory =
                (if (scratch != null) File(scratch, "saves").apply { mkdirs() } else DesktopStorage.dir(console, "saves")).path

            override fun onVideoFrame(frame: VideoFrame) {
                if (!presenting) return
                publish(frame)
                if (console == Console.GBA && ++videoFrames == 8) {
                    val measured = detectGbaSourceRate(pcmFrames, videoFrames)
                    val current = audio?.sourceRate
                    if (measured != null && current != null && measured != current) {
                        log?.record("audio: frecuencia real del core $measured Hz (antes $current Hz)")
                        audio?.sourceRate = measured
                    }
                    pcmFrames = 0L
                    videoFrames = 0
                }
            }

            override fun onAudio(samples: ShortArray, frames: Int) {
                if (!presenting) return
                pcmFrames += frames
                pcmWindow += frames
                val start = System.nanoTime()
                audio?.write(samples, frames)
                audioNanos += System.nanoTime() - start
            }

            override fun inputState(port: Int, device: Int, index: Int, id: Int): Short {
                if (device != Device.JOYPAD || index != 0 || id !in 0..15) return 0
                val mask = if (lan != null || multiPak != null) {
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
            if (multiPak != null) {
                // The same library is loaded twice: here for the JNI calls and below by JNA for the libretro API.
                val loaded = runCatching { System.load(core.absolutePath) }.isSuccess
                if (!loaded) multiPak.connectSio(libraryAvailable = false)
            }
            if (radio != null) {
                // Same file twice: here for the JNI calls of GpspRfu and below by JNA for the libretro API.
                System.load(core.absolutePath)
                check(GpspRfu.abiVersion() == 1) { "El puente inalámbrico no coincide con la app." }
            }
            LibretroCore(core.path, frontend).use { libretro ->
                lan?.verify(LanIdentity(
                    LAN_PROTOCOL, core.sha256(), identityHash(bios), libretro.systemInfo.libraryVersion,
                    "windows-x86_64", console,
                ))
                libretro.loadGame(rom.path)
                val label = "${console.label} · ${libretro.systemInfo.libraryName} ${libretro.systemInfo.libraryVersion} · ${rom.nameWithoutExtension}"
                val player = if (radio != null) (if (radio.host) 1 else 2) else if (lan?.isHost == false) 2 else 1
                onStatus(if (lan != null) "$label · LAN P$player" else if (radio != null) "$label · Unión inalámbrica P$player" else label)
                libretro.setControllerPortDevice(0, Device.JOYPAD)
                if (lan != null) libretro.setControllerPortDevice(1, Device.JOYPAD)
                if (saveFile != null && saveFile.isFile) {
                    val bytes = saveFile.readBytes()
                    originalSize = bytes.size
                    check(bytes.isNotEmpty() && bytes.size <= libretro.memorySize(MemoryType.SAVE_RAM) &&
                        libretro.writeMemory(MemoryType.SAVE_RAM, bytes)) { "La partida guardada no es compatible con este core." }
                }
                var saved = if (saveFile != null) libretro.readMemory(MemoryType.SAVE_RAM) else null
                multiPak?.connectSio(true, libretro.readMemory(MemoryType.SAVE_RAM) ?: ByteArray(0), rom.sha256())
                val timing = libretro.avInfo.timing
                check(timing.fps.isFinite() && timing.fps > 0) { "El core no informó una velocidad válida." }
                audio = AudioOut.open(timing.sampleRate.roundToInt())
                audio?.gain = (DesktopSettings.get("volume", "100").toIntOrNull() ?: 100).coerceIn(0, 100) / 100.0
                log?.record("inicio core=${libretro.systemInfo.libraryName} ${libretro.systemInfo.libraryVersion} fps=${timing.fps} sampleRate=${timing.sampleRate} audio=${if (audio != null) "abierto" else "sin salida"} rom=${rom.name}")
                val frameNanos = (1_000_000_000.0 / timing.fps).roundToLong()
                radio?.attach()
                val network = lan?.let {
                    RollbackPipeline(it, frameNanos, object : RollbackHost {
                        override val portableState: Boolean get() = console != Console.NEOGEO

                        override fun save(): ByteArray = libretro.saveState()
                            ?: throw LanProtocolException("El core no pudo guardar el estado de la partida.")

                        override fun load(state: ByteArray) {
                            if (!libretro.loadState(state)) throw LanProtocolException("El core no pudo restaurar el estado de la partida.")
                        }

                        override fun step(inputs: NesInputs, present: Boolean) {
                            frameInput = inputs
                            presenting = present
                            libretro.run()
                            presenting = true
                        }
                    })
                }
                try {
                    var deadline = System.nanoTime()
                    var frames = 0
                    var workNanos = 0L
                    var windowStart = System.nanoTime()
                    var logStart = System.nanoTime()
                    var logFrames = 0
                    var logWork = 0L
                    var logWorkMax = 0L
                    while (!stopped) {
                        val iterStart = System.nanoTime()
                        if (paused && network == null && multiPak == null && radio == null) {
                            while (paused && !stopped) Thread.sleep(16)
                            deadline = System.nanoTime()
                            continue
                        }
                        val mask = buttons
                        if (multiPak != null) {
                            val workStart = System.nanoTime()
                            multiPak.advance(mask, { rtc, inputs ->
                                frameInput = NesInputs(if (multiPak.player == 1) inputs.p1 else inputs.p2, 0)
                                multiPak.runSioFrame(rtc, if (multiPak.player == 1) inputs.p2 else inputs.p1) { libretro.run() }
                            }, { libretro.readMemory(MemoryType.SAVE_RAM) ?: ByteArray(0) }, { checkNotNull(libretro.saveState()) })
                            workNanos += System.nanoTime() - workStart
                            frames++
                            if (frames % 60 == 0) {
                                val now = System.nanoTime()
                                onStatus("$label · GBA LAN P${multiPak.player} · RTT ${"%.1f".format(multiPak.rttNanos / 1e6)} ms · " +
                                    "${"%.1f".format(60e9 / (now - windowStart))} fps · emulación ${"%.1f".format(workNanos / 60e6)} ms/fotograma")
                                workNanos = 0L
                                windowStart = now
                            }
                            if (saveFile != null && frames % SAVE_PERIOD == 0) saved = flush(libretro, saveFile, saved)
                        } else if (network != null) {
                            network.tick(mask)
                            val rtt = network.rtt
                            if (network.frame % 60 == 0 && rtt >= 0) {
                                onStatus("$label · LAN P$player · RTT ${"%.1f".format(rtt / 1e6)} ms · " +
                                    "adelanto ${network.delayFrames} · rollbacks ${network.rollbacks} (máx. ${network.longestRollback})")
                            }
                        } else {
                            radio?.checkFailure()
                            handleState(libretro)
                            frameInput = NesInputs(mask, 0)
                            libretro.run()
                            if (saveFile != null && ++frames % SAVE_PERIOD == 0) saved = flush(libretro, saveFile, saved)
                        }
                        val workDone = System.nanoTime() - iterStart
                        deadline += frameNanos + (network?.syncNanos ?: 0L)
                        val remaining = deadline - System.nanoTime()
                        if (remaining > 0) DesktopTiming.sleepUntil(deadline)
                        else if (multiPak != null || remaining < -frameNanos) deadline = System.nanoTime()
                        if (log != null) {
                            logFrames++
                            logWork += workDone
                            if (workDone > logWorkMax) logWorkMax = workDone
                            val now = System.nanoTime()
                            if (now - logStart >= 1_000_000_000L) {
                                val seconds = (now - logStart) / 1e9
                                val out = audio
                                val rtt = multiPak?.rttNanos ?: network?.rtt ?: -1L
                                log.record(String.format(java.util.Locale.ROOT,
                                    "fps=%.1f workMs=%.2f workMaxMs=%.2f audioWriteMs=%.3f pcmPerSec=%.0f sourceHz=%d bufferMs=%d underruns=%d drops=%d rttMs=%.2f",
                                    logFrames / seconds, logWork / logFrames / 1e6, logWorkMax / 1e6, audioNanos / logFrames / 1e6,
                                    pcmWindow / seconds, out?.sourceRate ?: 0, out?.bufferMs ?: -1, out?.underruns ?: -1, out?.drops ?: -1, rtt / 1e6))
                                logStart = now
                                logFrames = 0
                                logWork = 0L
                                logWorkMax = 0L
                                audioNanos = 0L
                                pcmWindow = 0L
                            }
                        }
                    }
                } finally {
                    network?.close()
                    multiPak?.detachSio()
                    radio?.close()
                    audio?.close()
                    audio = null
                    if (saveFile != null) runCatching { flush(libretro, saveFile, saved) }
                }
            }
        } catch (failure: Throwable) {
            log?.record("error: ${failure.javaClass.simpleName}: ${failure.message}")
            throw failure
        } finally {
            log?.close(if (stopped) "cerrada" else "terminada")
            scratch?.deleteRecursively()
        }
    }

    private fun flush(libretro: LibretroCore, file: File, previous: ByteArray?): ByteArray? {
        val current = libretro.readMemory(MemoryType.SAVE_RAM)?.takeIf { it.isNotEmpty() } ?: return previous
        if (previous != null && previous.contentEquals(current)) return previous
        // gpSP always exposes 128 KB: keep the size of the existing save while the rest is unused.
        val keep = if (radio != null && originalSize in 1 until current.size &&
            (originalSize until current.size).all { current[it] == 0xFF.toByte() }) originalSize else current.size
        val temp = File(file.parentFile, file.name + ".tmp")
        temp.writeBytes(current.copyOf(keep))
        Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        return current
    }

    /** Neo Geo needs neogeo.zip: FBNeo looks first next to the game, so that copy wins; the bios folder is the second place. */
    private fun neoGeoBios(): File {
        val folders = listOfNotNull(rom.parentFile, DesktopStorage.dir(console, "bios"))
        return folders.firstNotNullOfOrNull { folder -> File(folder, "neogeo.zip").takeIf { it.isFile } }
            ?: throw IllegalStateException(
                "Falta neogeo.zip, la BIOS de Neo Geo. Cópiala junto a los juegos (${rom.parentFile?.path}) o a la carpeta bios de Neo Geo.")
    }

    /** What both players must share: the ROM, and for Neo Geo the BIOS too. For other consoles it is the hash of the ROM alone. */
    private fun identityHash(bios: File?): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        for (file in listOfNotNull(rom, bios)) {
            file.inputStream().use { stream ->
                val bytes = ByteArray(8192)
                while (true) {
                    val count = stream.read(bytes)
                    if (count == -1) break
                    digest.update(bytes, 0, count)
                }
            }
        }
        return digest.digest()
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
        val SAVE_PERIOD: Int get() = when (DesktopSettings.get("autosave", "1")) {
            "0" -> 900
            "2" -> 3600
            "3" -> Int.MAX_VALUE
            else -> 1800
        }
    }
}
