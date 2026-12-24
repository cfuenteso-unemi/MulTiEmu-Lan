package com.multiemulan.desktop

import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.SourceDataLine

/** Stereo 16-bit output at 48 kHz. Core audio is resampled linearly and dropped, never queued, when the device is full. */
class AudioOut private constructor(private val line: SourceDataLine, private val sourceRate: Int) : AutoCloseable {
    private var phase = 0.0
    private var lastLeft = 0
    private var lastRight = 0
    private var bytes = ByteArray(0)

    fun write(samples: ShortArray, frames: Int) {
        if (frames <= 0) return
        val step = sourceRate.toDouble() / OUT_RATE
        val capacity = ((frames - phase) / step).toInt() * 4 + 8
        if (bytes.size < capacity) bytes = ByteArray(capacity)
        var position = phase
        var length = 0
        while (position < frames) {
            val index = position.toInt()
            val fraction = position - index
            val leftBefore = if (index == 0) lastLeft else samples[(index - 1) * 2].toInt()
            val rightBefore = if (index == 0) lastRight else samples[(index - 1) * 2 + 1].toInt()
            val left = (leftBefore + (samples[index * 2] - leftBefore) * fraction).toInt()
            val right = (rightBefore + (samples[index * 2 + 1] - rightBefore) * fraction).toInt()
            bytes[length++] = left.toByte()
            bytes[length++] = (left shr 8).toByte()
            bytes[length++] = right.toByte()
            bytes[length++] = (right shr 8).toByte()
            position += step
        }
        phase = position - frames
        lastLeft = samples[(frames - 1) * 2].toInt()
        lastRight = samples[(frames - 1) * 2 + 1].toInt()
        if (length > 0 && line.available() >= length) line.write(bytes, 0, length)
    }

    override fun close() {
        line.stop()
        line.close()
    }

    companion object {
        const val OUT_RATE = 48_000

        fun open(sourceRate: Int): AudioOut? {
            if (sourceRate !in 4000..192000) return null
            return try {
                val format = AudioFormat(OUT_RATE.toFloat(), 16, 2, true, false)
                val line = AudioSystem.getSourceDataLine(format)
                line.open(format, OUT_RATE * 4 / 5)
                line.start()
                AudioOut(line, sourceRate)
            } catch (_: Exception) {
                null
            }
        }
    }
}
