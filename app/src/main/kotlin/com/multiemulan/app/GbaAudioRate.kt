package com.multiemulan.app

import kotlin.math.abs

private const val GBA_FPS = 16777216.0 / 280896

internal fun detectGbaSourceRate(pcmFrames: Long, videoFrames: Int): Int? {
    if (videoFrames <= 0) return null
    val measured = pcmFrames.toDouble() / videoFrames * GBA_FPS
    return intArrayOf(32768, 65536, 131072, 262144).firstOrNull { abs(measured - it) < it * 0.1 }
}
