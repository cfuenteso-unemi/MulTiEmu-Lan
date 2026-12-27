package com.multiemulan.app

import android.content.SharedPreferences
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.runtime.*
import com.multiemulan.shared.Console
import com.multiemulan.shared.NesButton

internal class CoreProfile(val console: Console, private val prefs: SharedPreferences) {
    private val values = mutableStateMapOf<String, Int>().apply {
        val prefix = "${console.name.lowercase()}_"
        for ((key, stored) in prefs.all) {
            if (key.startsWith(prefix) && stored is Int) put(key.removePrefix(prefix), stored)
        }
    }
    fun value(name: String, default: Int = 0): Int =
        values[name] ?: default

    fun set(name: String, value: Int) {
        values[name] = value
        prefs.edit().putInt("${console.name.lowercase()}_$name", value).apply()
    }

    fun button(code: Int): NesButton? = when (val button = keyButtons[code]) {
        NesButton.X, NesButton.Y -> button.takeIf { console == Console.SNES || console == Console.NEOGEO }
        NesButton.L, NesButton.R -> button.takeIf { console == Console.SNES || console == Console.GBA }
        NesButton.A -> if (value("swap") == 1) NesButton.B else button
        NesButton.B -> if (value("swap") == 1) NesButton.A else button
        else -> button
    }

    fun audio(reported: Int) = choosePcmBuffer(value("sampleRate"), reported) { rate ->
        AudioTrack.getMinBufferSize(rate, AudioFormat.CHANNEL_OUT_STEREO, AudioFormat.ENCODING_PCM_16BIT)
    }
}

internal fun choosePcmBuffer(preferred: Int, reported: Int, minimumAt: (Int) -> Int): Pair<Int, Int> {
        // Libretro delivers interleaved stereo PCM16, irrespective of the core.
        val frameBytes = 2 * Short.SIZE_BYTES
        for (rate in listOf(preferred, reported, 48000, 44100).distinct()) {
            if (rate !in 4000..192000) continue
            val minimum = minimumAt(rate)
            if (minimum <= 0) continue
            val bytes = maxOf(minimum, rate * frameBytes / 10)
            val aligned = ((bytes.toLong() + frameBytes - 1) / frameBytes) * frameBytes
            if (aligned <= Int.MAX_VALUE) return rate to aligned.toInt()
        }
        error("Sin salida PCM estéreo compatible.")
}
