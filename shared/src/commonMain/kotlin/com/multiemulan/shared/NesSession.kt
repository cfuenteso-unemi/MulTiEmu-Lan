package com.multiemulan.shared

enum class NesButton { UP, DOWN, LEFT, RIGHT, A, B, SELECT, START, X, Y, L, R }

interface NesOutput {
    fun onVideo(width: Int, height: Int, argb: IntArray)
    fun onAudioStart(sampleRate: Int)
    fun onAudio(samples: ShortArray, frames: Int)
    fun onPause()
    fun onResume()
    fun onClosed()
}

interface NesSession {
    fun setButtons(buttons: Set<NesButton>)
    fun setPaused(paused: Boolean)
    fun stop()
}
