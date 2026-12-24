package com.multiemulan.shared.lan.core

import android.util.Log
import com.multiemulan.shared.AppLog
import com.multiemulan.shared.ConsoleFiles
import com.multiemulan.shared.LanPerformance
import com.multiemulan.shared.NesOutput
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

internal class LanSessionLog(
    private val files: ConsoleFiles,
    private val fallback: ConsoleFiles,
    start: String,
    private val gameOutput: NesOutput,
) : SioLog {
    private data class Entry(val millis: Long, val line: String)
    private val started = System.nanoTime()
    override val name = "lan_${SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.ROOT).format(Date())}"
    private val queue = ArrayBlockingQueue<Entry>(256)
    private val dropped = AtomicInteger()
    @Volatile private var ending: Entry? = null
    private var windowStart = started
    private var lastFrame = 0L
    private var frames = 0
    private var frameTotal = 0L
    private var frameMax = 0L
    private var workTotal = 0L
    private var audioTotal = 0L
    private var transfers = 0L
    private var stale = 0L
    private var open = 0L
    private var pending = 0
    private var pendingAgeMax = 0L
    private var sendQueueMax = 0L
    private var tcpWriteMax = 0L
    private var sioQueueMax = 0L
    private var checkpoint = false
    private var checkpointMax = 0L
    private var traces = 0
    private var modeChanges = 0L
    private var probes = 0L
    private var errors = 0L

    private var busy = false
    private var sioMode = -1
    private var busyErrors = 0L
    private var modeErrors = 0L
    private var queueErrors = 0L
    private var peerErrors = 0L
    private var lastRendered = 0L
    private var lastSourceFrames = 0L
    private var hudTime = started
    private var hudRendered = 0L
    private var hudFrames = 0
    private var hudTransfers = 0L

    init {
        AppLog.record("LAN", "$name start $start")
        record("start $start")
        Thread(::writeLogs, "LAN log writer").apply { isDaemon = true }.start()
    }

    override fun record(message: String) {
        if (!queue.offer(entry(message))) dropped.incrementAndGet()
    }

    override fun allowSioTrace(): Boolean = traces++ < 12

    override fun app(tag: String, message: String) {
        AppLog.record(tag, message)
    }

    override fun sio(
        completed: Long, staleWords: Long, openWords: Long, busy: Boolean,
        sendWait: Long, tcpWrite: Long, sioWait: Long, changes: Long,
        mode: Int, errBusy: Long, errMode: Long, errQueue: Long, errPeer: Long, pendingAge: Long,
    ) {
        transfers += completed
        hudTransfers += completed
        this.busy = busy
        sioMode = mode
        busyErrors += errBusy
        modeErrors += errMode
        queueErrors += errQueue
        peerErrors += errPeer
        stale += staleWords
        open += openWords
        if (busy) pending++
        pendingAgeMax = maxOf(pendingAgeMax, pendingAge)
        sendQueueMax = maxOf(sendQueueMax, sendWait)
        tcpWriteMax = maxOf(tcpWriteMax, tcpWrite)
        sioQueueMax = maxOf(sioQueueMax, sioWait)
        modeChanges += changes and 0xffff
        probes += (changes ushr 16) and 0xffff
        errors += changes ushr 32
    }

    fun frame(now: Long, workNanos: Long, audioNanos: Long, rttNanos: Long, checkpointNanos: Long?) {
        val frameNanos = if (lastFrame == 0L) workNanos else now - lastFrame
        lastFrame = now
        frames++
        hudFrames++
        frameTotal += frameNanos
        frameMax = maxOf(frameMax, frameNanos)
        workTotal += workNanos
        audioTotal += audioNanos
        if (checkpointNanos != null) {
            checkpoint = true
            checkpointMax = maxOf(checkpointMax, checkpointNanos)
        }
        val elapsed = now - windowStart
        val hudElapsed = now - hudTime
        if (hudElapsed < 333_000_000L && elapsed < 1_000_000_000L) return
        fun ms(nanos: Long) = nanos / 1e6
        val output = gameOutput.lanOutputStats()
        val details = "errBusy=$busyErrors errMode=$modeErrors errQueue=$queueErrors errPeer=$peerErrors"
        val mode = when (sioMode) {
            2 -> "Multi-Player"
            1 -> "Normal32"
            0 -> "Normal8"
            -1 -> "—"
            else -> sioMode.toString()
        }
        if (hudElapsed >= 333_000_000L) {
            val seconds = hudElapsed / 1e9
            gameOutput.onLanPerformance(LanPerformance(
                hudFrames / seconds, (output.rendered - hudRendered) / seconds,
                ms(workTotal / frames), ms(frameTotal / frames),
                if (rttNanos < 0) -1.0 else ms(rttNanos),
                hudTransfers / seconds, busy, mode, "$details upstream=$errors", output,
            ))
            hudTime = now
            hudFrames = 0
            hudTransfers = 0L
            hudRendered = output.rendered
        }
        if (elapsed < 1_000_000_000L) return
        val seconds = elapsed / 1e9
        val realFps = (output.rendered - lastRendered) / seconds
        lastRendered = output.rendered
        val pcmPerSecond = (output.audioSourceFrames - lastSourceFrames) / seconds
        lastSourceFrames = output.audioSourceFrames
        record(String.format(Locale.ROOT,
            "fps=%.1f frameMsAvg=%.2f frameMsMax=%.2f workMsAvg=%.2f audioMsAvg=%.2f " +
                "rttMs=%.2f sioPerSec=%.1f pendingFrames=%d pendingAgeMax=%d staleWords=%d wordsFFFF=%d " +
                "tcpQueueMsMax=%.2f tcpWriteMsMax=%.2f sioQueueMsMax=%.2f checkpoint=%s checkpointMsMax=%.2f " +
                "modeChanges=%d probe32=%d sioErrors=%d droppedLogs=%d " +
                "coreFPS=%.1f realFPS=%.1f renderDrops=%d audioBufMs=%d audioUnderruns=%d audioDrops=%d " +
                "audioStarvations=%d audioSourceHz=%d audioTrackHz=%d audioPcmPerSec=%.1f mode=%s %s",
            frames / seconds, ms(frameTotal / frames), ms(frameMax), ms(workTotal / frames),
            ms(audioTotal / frames), if (rttNanos < 0) -1.0 else ms(rttNanos),
            transfers / seconds, pending, pendingAgeMax, stale, open, ms(sendQueueMax), ms(tcpWriteMax), ms(sioQueueMax),
            checkpoint, ms(checkpointMax), modeChanges, probes, errors, dropped.getAndSet(0),
            frames / seconds, realFps, output.renderDrops, output.audioBufferMs, output.audioUnderruns,
            output.audioDrops, output.audioStarvations, output.audioSourceRate, output.audioTrackRate,
            pcmPerSecond, mode, details,
        ))
        windowStart = now
        frames = 0
        frameTotal = 0
        frameMax = 0
        workTotal = 0
        audioTotal = 0
        transfers = 0
        stale = 0
        open = 0
        pending = 0
        pendingAgeMax = 0
        sendQueueMax = 0
        tcpWriteMax = 0
        sioQueueMax = 0
        checkpoint = false
        checkpointMax = 0
        traces = 0
        modeChanges = 0
        probes = 0
        errors = 0
        busyErrors = 0
        modeErrors = 0
        queueErrors = 0
        peerErrors = 0
    }

    fun finish(reason: String) {
        AppLog.record("LAN", "$name end reason=$reason")
        ending = entry("end reason=$reason")
    }

    private fun entry(line: String) =
        Entry((System.nanoTime() - started) / 1_000_000, line.replace('\n', ' ').replace('\r', ' '))

    private fun writeLogs() {
        var target = files
        var output: OutputStream? = null
        var segment = 0
        var size = 0

        fun append(entry: Entry) {
            val line = "${entry.millis}ms ${entry.line}\n".toByteArray(Charsets.UTF_8)
            if (output == null || size + line.size > MAX_BYTES) {
                output?.close()
                val fileName = "${name}_${(segment++).toString().padStart(3, '0')}.log"
                output = try {
                    target.openLanLog(fileName)
                } catch (failure: Exception) {
                    AppLog.record("ERR", "$name escritura SAF; usando almacenamiento privado", failure)
                    target = fallback
                    target.openLanLog(fileName)
                }.buffered()
                size = 0
                runCatching { target.rotateLanLogs() }
            }
            output?.write(line)
            size += line.size
        }

        try {
            while (true) {
                val next = queue.poll(250, TimeUnit.MILLISECONDS)
                if (next != null) {
                    append(next)
                } else {
                    val end = ending
                    if (end != null && queue.isEmpty()) {
                        append(end)
                        break
                    }
                    output?.flush()
                }
            }
        } catch (error: Exception) {
            Log.w("LanSessionLog", "No se pudo escribir el registro LAN", error)
        } finally {
            runCatching { output?.close() }
        }
    }

    private companion object {
        const val MAX_BYTES = 512 * 1024
    }
}
