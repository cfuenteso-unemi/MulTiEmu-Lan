package com.multiemulan.app

/** Playback queue length the audio is steered towards, in milliseconds (the queue plus what AudioTrack still holds). */
internal const val TARGET_BUFFER_MS = 80

private const val MAX_NUDGE = 0.005

/**
 * How much to squeeze (positive) or stretch (negative) the audio so the playback queue settles near [targetMs].
 * A queue that keeps growing turns into delay and one that runs dry into clicks, so the conversion rate moves by at
 * most 0.5 % and the change is smoothed from one frame to the next.
 */
internal fun nextNudge(bufferMs: Int, previous: Double, targetMs: Int = TARGET_BUFFER_MS): Double {
    val error = (bufferMs - targetMs).toDouble() / targetMs
    val wanted = (error * 0.02).coerceIn(-MAX_NUDGE, MAX_NUDGE)
    return previous + (wanted - previous) * 0.1
}
