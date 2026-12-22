package com.multiemulan.app

import android.media.AudioTrack
import android.os.Process
import kotlin.concurrent.thread

internal class QueuedAudio(private val track: AudioTrack, rate: Int) {
    // Stereo PCM. Reserve 250 ms and prime 60 ms before playback.
    private val pcm = ShortArray((rate / 4) * 2)
    private val prime = rate * 60 / 1000 * 2
    private val lock = Object()
    private var head = 0
    private var count = 0
    @Volatile private var running = false
    @Volatile private var error: Exception? = null
    private var consumer: Thread? = null
    @Volatile var partialWrites = 0L
        private set
    var droppedSamples = 0L
        private set

    fun enqueue(samples: ShortArray, size: Int) = synchronized(lock) {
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
            offset += n
            lock.notifyAll()
        }
        droppedSamples += size - offset
    }

    fun start() {
        running = true
        consumer = thread(name = "PCM playback") {
            try {
                Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
                synchronized(lock) {
                    while (running && count < prime) lock.wait()
                    if (!running) return@thread
                    val preload = minOf(count, track.bufferSizeInFrames * 2)
                    val written = track.write(pcm, head, preload, AudioTrack.WRITE_NON_BLOCKING)
                    check(written >= 0) { "Error de precarga de audio ($written)." }
                    if (written < preload) partialWrites++
                    head = (head + written) % pcm.size
                    count -= written
                    lock.notifyAll()
                    track.play()
                }
                val chunk = ShortArray(minOf(2048, prime))
                while (running) {
                    val size = synchronized(lock) {
                        while (running && count == 0) lock.wait()
                        if (!running) return@thread
                        val n = minOf(count, chunk.size, pcm.size - head)
                        pcm.copyInto(chunk, 0, head, head + n)
                        head = (head + n) % pcm.size
                        count -= n
                        lock.notifyAll()
                        n
                    }
                    var offset = 0
                    while (running && offset < size) {
                        val written = track.write(chunk, offset, size - offset, AudioTrack.WRITE_BLOCKING)
                        if (!running) break
                        check(written >= 0) { "Error de audio ($written)." }
                        if (written < size - offset) partialWrites++
                        offset += written
                        if (written == 0) Thread.sleep(1)
                    }
                }
            } catch (failure: Exception) {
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
        head = 0
        count = 0
    }
}