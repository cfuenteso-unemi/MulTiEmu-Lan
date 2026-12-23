package com.multiemulan.app

import android.media.AudioTrack
import android.os.Process
import com.multiemulan.shared.AppLog
import kotlin.concurrent.thread

internal class QueuedAudio(
    private val track: AudioTrack,
    private val rate: Int,
    gbaFrame: Int = 0,
    private val keepCoreRunning: Boolean = false,
) {
    private val pcm = ShortArray(when {
        keepCoreRunning -> rate / 10
        gbaFrame > 0 -> gbaFrame * 4
        else -> rate / 4
    } * 2)
    private val prime = when {
        keepCoreRunning -> rate * 60 / 1000 * 2
        gbaFrame > 0 -> gbaFrame * 4
        else -> rate * 60 / 1000 * 2
    }
    private val smoothingSamples = (rate / 200).coerceAtLeast(1) * 2
    @Volatile private var queuedSamples = 0
    @Volatile private var submittedFrames = 0
    val bufferMs: Int
        get() {
            val trackFrames = if (keepCoreRunning && running) {
                // Both counters wrap at 32 bits. The outstanding distance stays within the track capacity.
                (submittedFrames - track.playbackHeadPosition).coerceIn(0, track.bufferSizeInFrames)
            } else 0
            return (queuedSamples / 2 + trackFrames) * 1000 / rate
        }
    @Volatile var sourceUnderruns = 0
        private set
    private val lock = Object()
    private var head = 0
    private var count = 0
    @Volatile private var running = false
    @Volatile private var error: Exception? = null
    private var consumer: Thread? = null
    @Volatile var partialWrites = 0L
        private set
    @Volatile var droppedSamples = 0L
        private set

    fun enqueue(samples: ShortArray, suppliedSize: Int) = synchronized(lock) {
        val size = minOf(samples.size, suppliedSize) and -2
        error?.let { throw it }
        var offset = 0
        while (offset < size && running) {
            while (count == pcm.size && running && error == null) lock.wait()
            error?.let { throw it }
            if (!running) break
            val tail = (head + count) % pcm.size
            val n = minOf(size - offset, pcm.size - count, pcm.size - tail)
            samples.copyInto(pcm, tail, offset, offset + n)
            count += n
            queuedSamples = count
            offset += n
            lock.notifyAll()
        }
        if (!keepCoreRunning) droppedSamples += size - offset
    }

    fun start() {
        submittedFrames = 0
        running = true
        consumer = thread(name = "PCM playback") {
            try {
                Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
                synchronized(lock) {
                    while (running && count < prime) lock.wait()
                    if (!running) return@thread
                    val preload = minOf(count, track.bufferSizeInFrames * 2, pcm.size - head)
                    val written = track.write(pcm, head, preload, AudioTrack.WRITE_NON_BLOCKING)
                    check(written >= 0 && written % 2 == 0) { "Precarga PCM estéreo inválida ($written)." }
                    if (written < preload) partialWrites++
                    if (keepCoreRunning) submittedFrames += written / 2
                    head = (head + written) % pcm.size
                    count -= written
                    queuedSamples = count
                    lock.notifyAll()
                    track.play()
                }
                val chunk = ShortArray(minOf(2048, prime))
                var recovering = false
                var lastLeft = 0
                var lastRight = 0
                while (running) {
                    val size = synchronized(lock) {
                        if (!keepCoreRunning) while (running && count == 0) lock.wait()
                        // An empty queue is normal while AudioTrack still holds audio. Adding
                        // silence then is audible, so wait until the track is nearly dry.
                        else while (running && count == 0 &&
                            submittedFrames - track.playbackHeadPosition > rate / 50) lock.wait(4)
                        if (!running) return@thread
                        if (keepCoreRunning && count == 0) {
                            if (!recovering) sourceUnderruns++
                            recovering = true
                            return@synchronized 0
                        }
                        val n = minOf(count, chunk.size, pcm.size - head)
                        pcm.copyInto(chunk, 0, head, head + n)
                        head = (head + n) % pcm.size
                        count -= n
                        queuedSamples = count
                        lock.notifyAll()
                        n
                    }
                    val length = if (size == 0) {
                        val n = minOf(chunk.size, smoothingSamples)
                        val frames = n / 2
                        for (i in 0 until frames) {
                            val gain = frames - i - 1
                            chunk[2 * i] = (lastLeft * gain / frames).toShort()
                            chunk[2 * i + 1] = (lastRight * gain / frames).toShort()
                        }
                        n
                    } else {
                        if (recovering) {
                            val frames = minOf(size, smoothingSamples) / 2
                            for (i in 0 until frames) {
                                chunk[2 * i] = (chunk[2 * i] * (i + 1) / frames).toShort()
                                chunk[2 * i + 1] = (chunk[2 * i + 1] * (i + 1) / frames).toShort()
                            }
                            recovering = false
                        }
                        size
                    }
                    lastLeft = chunk[length - 2].toInt()
                    lastRight = chunk[length - 1].toInt()
                    var offset = 0
                    while (running && offset < length) {
                        val written = track.write(chunk, offset, length - offset, AudioTrack.WRITE_BLOCKING)
                        if (!running) break
                        check(written >= 0 && written % 2 == 0) { "Escritura PCM estéreo inválida ($written)." }
                        if (written < length - offset) partialWrites++
                        if (keepCoreRunning) submittedFrames += written / 2
                        offset += written
                        if (written == 0) Thread.sleep(1)
                    }
                }
            } catch (failure: Exception) {
                if (running) AppLog.record("ERR", "Reproducción PCM", failure)
                synchronized(lock) {
                    if (running) error = failure
                    lock.notifyAll()
                }
            }
        }
    }

    fun pause() {
        synchronized(lock) {
            running = false
            lock.notifyAll()
        }
        track.pause()
        consumer?.join()
        track.flush()
        synchronized(lock) {
            head = 0
            count = 0
            queuedSamples = 0
        }
    }
}