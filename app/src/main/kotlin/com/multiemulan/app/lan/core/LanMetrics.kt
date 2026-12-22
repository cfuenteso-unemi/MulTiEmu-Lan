package com.multiemulan.app.lan.core

import androidx.compose.runtime.*

internal class LanMetrics(private val lanLabel: String?) {
    var metrics by mutableStateOf("RTT — | Jitter — | D — | Underruns —")
        private set
    private var rttNanos = -1L
    private var jitterNanos = -1L
    private var saveNanos = 0L
    private var hashNanos = 0L
    private var framesPlayed = 0L
    private var windowWait = 0L
    private var maxWait = 0L

    fun onLanCheckpoint(rtt: Long, save: Long, hash: Long) {
        if (rttNanos >= 0) jitterNanos = kotlin.math.abs(rtt - rttNanos)
        rttNanos = rtt
        saveNanos = save
        hashNanos = hash
    }

    fun onLanFrame(waitNanos: Long, delayFrames: Int, audio: android.media.AudioTrack?, playback: com.multiemulan.app.QueuedAudio?) {
        windowWait += waitNanos
        maxWait = maxOf(maxWait, waitNanos)
        framesPlayed++
        if (framesPlayed % 60 != 0L) return
        fun ms(ns: Long) = "%.2f".format(java.util.Locale.ROOT, ns / 1e6)
        val jitter = if (jitterNanos < 0) "—" else ms(jitterNanos)
        val underruns = audio?.underrunCount ?: 0
        metrics = "RTT ${ms(rttNanos)} | Jitter $jitter | D ${ms(windowWait / 60)} | Underruns $underruns"
        android.util.Log.i("LanMetrics", "$lanLabel frame=$framesPlayed $metrics (ms) " +
            "waitMaxMs=${ms(maxWait)} saveMs=${ms(saveNanos)} sha256Ms=${ms(hashNanos)} " +
            "delayFrames=$delayFrames partialWrites=${playback?.partialWrites ?: 0} droppedSamples=${playback?.droppedSamples ?: 0}")
        windowWait = 0
        maxWait = 0
    }


}
