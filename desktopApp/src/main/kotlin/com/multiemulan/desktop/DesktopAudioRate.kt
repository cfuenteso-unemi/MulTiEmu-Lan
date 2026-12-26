package com.multiemulan.desktop

import kotlin.math.abs

/**
 * mGBA can switch its PCM rate while a game runs (Pokemon uses 65536 Hz) although the rate reported at load stays at
 * 32768. Measured over eight video frames, the audio per frame tells which one it really is.
 */
fun detectGbaSourceRate(pcmFrames: Long, videoFrames: Int): Int? {
    if (videoFrames < 8 || pcmFrames <= 0) return null
    val perFrame = pcmFrames.toDouble() / videoFrames
    return listOf(32768, 65536, 131072).firstOrNull { rate ->
        val expected = rate / GBA_FPS
        abs(perFrame - expected) < expected * 0.1
    }
}

private const val GBA_FPS = 59.7275
