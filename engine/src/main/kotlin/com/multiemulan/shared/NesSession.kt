package com.multiemulan.shared

enum class NesButton { UP, DOWN, LEFT, RIGHT, A, B, SELECT, START, X, Y, L, R }

data class LanOutputStats(
    val rendered: Long = 0,
    val renderDrops: Long = 0,
    val audioBufferMs: Int = 0,
    val audioUnderruns: Int = 0,
    val audioDrops: Long = 0,
    val audioStarvations: Int = 0,
    val audioSourceRate: Int = 0,
    val audioTrackRate: Int = 0,
    val audioSourceFrames: Long = 0,
)

data class LanPerformance(
    val coreFps: Double,
    val realFps: Double,
    val workMs: Double,
    val frameMs: Double,
    val rttMs: Double,
    val sioPerSecond: Double,
    val pending: Boolean,
    val mode: String,
    val errors: String,
    val output: LanOutputStats,
)

interface NesOutput {
    fun onVideo(width: Int, height: Int, argb: IntArray)
    fun onAudioStart(sampleRate: Int)
    fun onAudio(samples: ShortArray, frames: Int)
    fun onLanCheckpoint(rtt: Long, save: Long, hash: Long) {}
    fun onLanFrame(waitNanos: Long, delayFrames: Int) {}
    fun lanOutputStats(): LanOutputStats = LanOutputStats()
    fun onLanPerformance(performance: LanPerformance) {}
    fun onPause()
    fun onResume()
    fun onClosed()
}

interface NesSession {
    fun setButtons(buttons: Set<NesButton>)
    fun clearButtons()
    fun setPaused(paused: Boolean)
    fun requestState(load: Boolean)
    fun stop()
}
