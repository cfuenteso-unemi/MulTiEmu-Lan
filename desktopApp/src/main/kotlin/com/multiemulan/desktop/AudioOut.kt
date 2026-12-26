package com.multiemulan.desktop

import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.SourceDataLine

/**
 * Stereo 16-bit output at 48 kHz with bounded latency. The core's audio is resampled linearly, and the ratio is nudged
 * by up to 0.5 % to keep about [TARGET_FRAMES] frames in the device buffer, so clock drift and short frame-time spikes
 * stretch the sound slightly instead of letting the buffer grow (delay) or run dry (clicks). A block is dropped only if
 * the device has no room at all.
 */
class AudioOut private constructor(private val line: SourceDataLine, @Volatile var sourceRate: Int) : AutoCloseable {
    private var phase = 0.0
    private var lastLeft = 0
    private var lastRight = 0
    private var bytes = ByteArray(0)

    /** 0.0 to 1.0, set from the volume setting when the game opens. */
    @Volatile var gain = 1.0

    @Volatile var underruns = 0
        private set

    @Volatile var drops = 0
        private set

    val bufferMs: Int get() = (line.bufferSize - line.available()) / 4 * 1000 / OUT_RATE

    fun write(samples: ShortArray, frames: Int) {
        if (frames <= 0) return
        val free = line.available()
        val fill = (line.bufferSize - free) / 4
        if (fill == 0) underruns++
        val error = (fill - TARGET_FRAMES).toDouble() / TARGET_FRAMES
        val adjust = (error * 0.02).coerceIn(-MAX_ADJUST, MAX_ADJUST)
        val step = sourceRate.toDouble() / OUT_RATE * (1 + adjust)
        val capacity = ((frames - phase) / step).toInt() * 4 + 8
        if (bytes.size < capacity) bytes = ByteArray(capacity)
        var position = phase
        var length = 0
        while (position < frames) {
            val index = position.toInt()
            val fraction = position - index
            val leftBefore = if (index == 0) lastLeft else samples[(index - 1) * 2].toInt()
            val rightBefore = if (index == 0) lastRight else samples[(index - 1) * 2 + 1].toInt()
            val left = ((leftBefore + (samples[index * 2] - leftBefore) * fraction) * gain).toInt()
            val right = ((rightBefore + (samples[index * 2 + 1] - rightBefore) * fraction) * gain).toInt()
            bytes[length++] = left.toByte()
            bytes[length++] = (left shr 8).toByte()
            bytes[length++] = right.toByte()
            bytes[length++] = (right shr 8).toByte()
            position += step
        }
        phase = position - frames
        lastLeft = samples[(frames - 1) * 2].toInt()
        lastRight = samples[(frames - 1) * 2 + 1].toInt()
        if (length > 0 && free >= length) line.write(bytes, 0, length) else if (length > 0) drops++
    }

    override fun close() {
        line.stop()
        line.close()
    }

    companion object {
        const val OUT_RATE = 48_000
        private const val TARGET_FRAMES = OUT_RATE * 60 / 1000
        private const val MAX_ADJUST = 0.005

        fun open(sourceRate: Int): AudioOut? {
            if (sourceRate !in 4000..192000) return null
            // The second test window runs on the same PC, and two copies of the same music a few ms apart sound like a bad radio.
            if (DesktopInstance.number > 1) return null
            return try {
                val format = AudioFormat(OUT_RATE.toFloat(), 16, 2, true, false)
                val line = AudioSystem.getSourceDataLine(format)
                line.open(format, OUT_RATE / 4 * 4)
                line.start()
                AudioOut(line, sourceRate)
            } catch (_: Exception) {
                null
            }
        }
    }
}
