package com.multiemulan.shared.lan.gba

import com.multiemulan.shared.AppLog
import com.multiemulan.shared.lan.core.LanChannel
import com.multiemulan.shared.lan.core.LanProtocolException
import com.multiemulan.shared.lan.core.LanSessionLog
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException

/** Session state owned by the core thread. The RTC advances only with emulation. */
class GbaMultiPak internal constructor(
    private val channel: LanChannel,
    internal val player: Int,
    private val epochMillis: Long,
    val rttNanos: Long,
) : AutoCloseable {
    data class Inputs(val p1: Int, val p2: Int)

    class Checkpoint internal constructor(
        val frame: Long,
        val rtcMillis: Long,
        val inputsInFlight: List<Inputs>,
        val batteryRam: ByteArray,
        val state: ByteArray,
    )

    private val serial = GbaLink.Serial(channel, player)
    private val sioOutput = LongArray(12)
    private var sioQueueNanos = 0L
    private var lastSioState = -1L
    private var incomingFrame = 0L
    private var incomingEvent = GbaLink.Serial.NO_EVENT
    private var sioAttached = false

    internal fun connectSio(
        libraryAvailable: Boolean,
        saveRam: ByteArray = ByteArray(0),
        romSha256: ByteArray = ByteArray(0),
    ) {
        val local = try {
            if (libraryAvailable && GbaSio.abiVersion() == 7) 1 else 0
        } catch (_: UnsatisfiedLinkError) {
            0
        }
        channel.send(byteArrayOf(local.toByte()))
        val remote = channel.receive(1).single().toInt()
        if (local == 0 || remote != 1) throw GbaSioUnavailable()
        // Each phone emulates both GBAs from this file: any difference diverges silently.
        verifyRom(romSha256)
        // Each phone emulates both GBAs, so it needs both battery saves.
        // The host sends first so large writes never block each other.
        fun sendSave() {
            channel.send(ByteBuffer.allocate(4).putInt(saveRam.size).array())
            channel.send(saveRam)
        }
        fun receiveSave(): ByteArray {
            val size = ByteBuffer.wrap(channel.receive(4)).int
            check(size in 0..MAX_SAVE) { "Partida del otro jugador inválida." }
            return channel.receive(size)
        }
        val peerSave = if (player == 1) {
            sendSave()
            receiveSave()
        } else {
            receiveSave().also { sendSave() }
        }
        check(GbaSio.attach(player - 1, peerSave)) { "No se pudo conectar el cable de mGBA." }
        sioAttached = true
        serial.start()
    }

    /** Both ends must run a byte-identical ROM. Each side sends first, so both detect a mismatch. */
    fun verifyRom(sha256: ByteArray) {
        require(sha256.size == 32) { "SHA-256 de ROM invalido." }
        channel.send(sha256)
        val remote = channel.receive(sha256.size)
        if (!remote.contentEquals(sha256)) {
            fun short(bytes: ByteArray) = bytes.take(4).joinToString("") { "%02x".format(it) }
            throw LanProtocolException(
                "La ROM GBA no es idéntica en los dos teléfonos (local ${short(sha256)}, otro ${short(remote)}). " +
                    "Usa exactamente el mismo archivo en ambos.",
            )
        }
    }

    internal fun runSioFrame(rtcMillis: Long, peerButtons: Int, runFrame: () -> Unit) {
        check(GbaSio.beginFrame(rtcMillis, peerButtons)) {
            "El cable virtual dejó de estar disponible."
        }
        runFrame()
        check(GbaSio.endFrame(sioOutput)) { "Las dos GBA se bloquearon en el cable virtual." }
    }

    private val hashWorker = Executors.newSingleThreadExecutor { task ->
        Thread(task, "GBA LAN state hash").apply {
            isDaemon = true
            priority = Thread.MIN_PRIORITY
        }
    }

    private fun fold(bytes: ByteArray): Long =
        ByteBuffer.wrap(MessageDigest.getInstance("SHA-256").digest(bytes)).int.toLong() and 0xffffffffL

    /** Core thread: read both emulated GBAs in player order (P1, P2). Hashing runs off-thread. */
    private fun captureDigest(number: Int) {
        val first = GbaSio.state(0) ?: throw IllegalStateException("No se pudo leer el estado de la GBA de P1.")
        val second = GbaSio.state(1) ?: throw IllegalStateException("No se pudo leer el estado de la GBA de P2.")
        try {
            hashWorker.execute {
                try {
                    serial.localDigest(number, (fold(first) shl 32) or fold(second))
                } catch (error: Exception) {
                    serial.fail(error)
                }
            }
        } catch (_: RejectedExecutionException) {
            // Session already closing.
        }
    }

    internal fun detachSio() {
        if (sioAttached) {
            GbaSio.detach()
            sioAttached = false
        }
    }

    override fun close() {
        hashWorker.shutdownNow()
        serial.close()
    }

    private val buffered = ArrayDeque<Inputs>().apply {
        repeat(INPUT_DELAY) { addLast(Inputs(0, 0)) }
    }
    private val localInputs = ArrayDeque(List(INPUT_DELAY) { 0 })
    private var frame = 0L
    private var checkpointDue = false
    private var quietFrames = 0
    var lastCheckpoint: Checkpoint? = null
        private set

    private fun rtcMillis(): Long = epochMillis + frame * CYCLES_PER_FRAME * 1000L / CPU_HZ

    /** Both peers call from their core threads. runFrame applies the supplied RTC before emulating. */
    fun advance(
        buttons: Int,
        runFrame: (rtcMillis: Long, inputs: Inputs) -> Unit,
        readBatteryRam: () -> ByteArray,
        saveState: () -> ByteArray,
    ) {
        require(buttons in 0..65535)
        var remoteInput = 0
        if (sioAttached) {
            serial.checkFailure()
            remoteInput = collectRemoteFrame()
            val local = localInputs.removeFirst()
            localInputs.addLast(buttons)
            runFrame(rtcMillis(), orderedInputs(local, remoteInput))
            serial.send(GbaLink.Frame(frame, buttons, sioOutput[0]))
        } else {
            val target = frame + INPUT_DELAY
            channel.send(ByteBuffer.allocate(12).putLong(target).putInt(buttons).array())
            val packet = ByteBuffer.wrap(channel.receive(12))
            check(packet.long == target) { "Fotograma Multi-Pak inesperado." }
            val remote = packet.int
            check(remote in 0..65535) { "Entrada Multi-Pak inválida." }
            buffered.addLast(orderedInputs(buttons, remote))
            runFrame(rtcMillis(), buffered.removeFirst())
        }
        frame++
        if (sioAttached && frame % DIGEST_PERIOD == 0L) captureDigest(frame.toInt())
        // A single-core state cannot describe the linked pair.
        if (!sioAttached && frame % CHECKPOINT_PERIOD == 0L) checkpointDue = true
        val active = sioAttached && (sioOutput[1] ushr 48 != 0L ||
            sioOutput[0] != GbaLink.Serial.NO_EVENT || incomingEvent != GbaLink.Serial.NO_EVENT)
        quietFrames = if (active) 0 else minOf(quietFrames + 1, CHECKPOINT_QUIET_FRAMES)
        if (checkpointDue && (!sioAttached || quietFrames >= CHECKPOINT_QUIET_FRAMES)) {
            checkpointDue = false
            val ram = readBatteryRam().copyOf()
            val state = saveState().copyOf()
            check(state.isNotEmpty()) { "mGBA no pudo guardar el estado Multi-Pak." }
            val inputsInFlight = if (sioAttached) localInputs.map { orderedInputs(it, remoteInput) }
                else buffered.toList()
            lastCheckpoint = Checkpoint(frame, rtcMillis(), inputsInFlight, ram, state)
        }
    }

    private fun orderedInputs(local: Int, remote: Int): Inputs =
        if (player == 1) Inputs(local, remote) else Inputs(remote, local)

    private fun collectRemoteFrame(): Int {
        val remote = if (frame >= INPUT_DELAY) serial.awaitInput(frame - INPUT_DELAY).buttons else 0
        val event = serial.takeEvent()
        incomingEvent = event?.event ?: GbaLink.Serial.NO_EVENT
        if (event != null) {
            incomingFrame = event.number
            sioQueueNanos = maxOf(sioQueueNanos, System.nanoTime() - event.queuedAt)
        }
        return remote
    }

    internal fun recordSio(log: LanSessionLog) {
        val state = sioOutput[1]
        val mode = ((state ushr 32) and 0xffff).toShort().toInt()
        val control = state.toInt() and 0xffff
        val rcnt = (state ushr 16).toInt() and 0xffff
        // BUSY is expected to toggle on every word. Its duration belongs in the summary.
        val stableState = (state and 0x0000ffffffffffffL) and 0x10080L.inv()
        val changes = sioOutput[5]
        val modeChanged = lastSioState ushr 32 != stableState ushr 32
        val errBusy = sioOutput[6]
        val errMode = sioOutput[7]
        val errQueue = sioOutput[8]
        val errPeer = sioOutput[9]
        if (stableState != lastSioState || changes ushr 32 != 0L ||
            errBusy + errMode + errQueue + errPeer != 0L) {
            if (log.allowSioTrace()) {
                val name = when (mode) {
                    2 -> "Multi-Player"
                    1 -> "Normal32"
                    else -> mode.toString()
                }
                val role = if (player == 1) "Master" else "Slave"
                val words = sioOutput[10]
                val sample = if (mode == 2) " tx=0x${(words ushr 16).toString(16).padStart(4, '0')}" +
                    " rx=0x${(words and 0xffff).toString(16).padStart(4, '0')}" else ""
                val upstream = if (changes ushr 32 != 0L) " upstream=${GbaSio.upstreamError()}" else ""
                val line = "role=$role mode=$name rcnt=0x${rcnt.toString(16)} " +
                    "siocnt=0x${control.toString(16)} transitions=${changes and 0xffff} " +
                    "probe32=${(changes ushr 16) and 0xffff} errors=${changes ushr 32} " +
                    "errBusy=$errBusy errMode=$errMode errQueue=$errQueue errPeer=$errPeer$sample$upstream"
                log.record("sio $line")
                if (modeChanged || upstream.isNotEmpty() || errBusy + errMode + errQueue + errPeer != 0L) {
                    AppLog.record("SIO", "${log.name} $line")
                }
            }
            lastSioState = stableState
        }
        log.sio(sioOutput[2], sioOutput[3], sioOutput[4], state ushr 48 != 0L,
            serial.sendQueueNanos, serial.tcpWriteNanos, sioQueueNanos, changes,
            mode, errBusy, errMode, errQueue, errPeer, sioOutput[11])
        sioQueueNanos = 0L
    }

    private companion object {
        const val INPUT_DELAY = 2
        const val MAX_SAVE = 128 * 1024
        const val CHECKPOINT_QUIET_FRAMES = 4
        const val CHECKPOINT_PERIOD = 300L
        const val DIGEST_PERIOD = 300L
        const val CYCLES_PER_FRAME = 280896L
        const val CPU_HZ = 16777216L
    }
}

class GbaSioUnavailable : IllegalStateException("SIO pendiente · falta el puente nativo en uno de los dispositivos.")

internal object GbaSio {
    external fun abiVersion(): Int
    external fun attach(player: Int, peerSave: ByteArray): Boolean
    external fun beginFrame(rtcMillis: Long, peerButtons: Int): Boolean
    external fun endFrame(output: LongArray): Boolean
    external fun state(player: Int): ByteArray?
    external fun upstreamError(): String
    external fun detach()
}
