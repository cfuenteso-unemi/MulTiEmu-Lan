package com.multiemulan.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/** The short sounds of the interface. They are generated in code, so there are no audio files and no licensing. */
enum class UiSound { Move, Confirm, Back, Toggle, Error, Open, Close, Start }

/** Platform side: [prepare] gets each sound once as a WAV file in memory, [play] plays it at [volume] (0..1). */
interface UiSoundOutput {
    fun prepare(sound: UiSound, wav: ByteArray)
    fun play(sound: UiSound, volume: Float)
}

object UiSounds {
    var enabled by mutableStateOf(true)
    var volume by mutableFloatStateOf(0.7f)

    /** Called after the user changes [enabled] or [volume], so the app can save them. */
    var onChanged: () -> Unit = {}

    @Volatile private var output: UiSoundOutput? = null

    fun install(output: UiSoundOutput) {
        for (sound in UiSound.entries) runCatching { output.prepare(sound, SoundSynth.wav(sound)) }
        this.output = output
    }

    fun play(sound: UiSound) {
        val target = output ?: return
        if (!enabled || volume <= 0f) return
        runCatching { target.play(sound, volume) }
    }

    fun menu(open: Boolean) = play(if (open) UiSound.Open else UiSound.Close)
    fun toggle() = play(UiSound.Toggle)
    private var lastMove = 0L

    /** At most one move sound every 30 ms, so holding a direction ticks cleanly instead of buzzing. */
    fun move() {
        val now = System.nanoTime()
        if (now - lastMove < 30_000_000L) return
        lastMove = now
        play(UiSound.Move)
    }
    fun error() = play(UiSound.Error)

    private val backWords = listOf("Cerrar", "Cancelar", "Volver", "Salir", "Desconectar")

    /** Buttons that leave or cancel sound like going back; all others like accepting. */
    fun forLabel(label: String): UiSound = if (backWords.any { label.startsWith(it) }) UiSound.Back else UiSound.Confirm
}

/** Switch and volume slider for the settings dialogs of both apps. */
@Composable
fun SoundSettings() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Sonidos de la interfaz", Modifier.weight(1f))
        Switch(UiSounds.enabled, {
            UiSounds.enabled = it
            UiSounds.onChanged()
            if (it) UiSounds.toggle()
        })
    }
    if (UiSounds.enabled) {
        Text("Volumen de los sonidos · ${(UiSounds.volume * 100).roundToInt()} %")
        Slider(
            value = UiSounds.volume,
            onValueChange = { UiSounds.volume = it },
            onValueChangeFinished = {
                UiSounds.onChanged()
                UiSounds.move()
            },
            valueRange = 0f..1f,
        )
    }
}

internal object SoundSynth {
    const val RATE = 44100

    private class Tone(val from: Double, val to: Double, val startMs: Int, val lengthMs: Int, val gain: Double)

    private fun tones(sound: UiSound): List<Tone> = when (sound) {
        UiSound.Move -> listOf(Tone(1760.0, 1500.0, 0, 30, .42), Tone(3520.0, 3000.0, 0, 14, .16))
        UiSound.Confirm -> listOf(Tone(880.0, 880.0, 0, 70, .6), Tone(1319.0, 1319.0, 60, 130, .6))
        UiSound.Back -> listOf(Tone(988.0, 988.0, 0, 60, .5), Tone(659.0, 659.0, 50, 120, .5))
        UiSound.Toggle -> listOf(Tone(1175.0, 1175.0, 0, 50, .5), Tone(1568.0, 1568.0, 40, 90, .45))
        UiSound.Error -> listOf(Tone(196.0, 196.0, 0, 120, .7), Tone(165.0, 165.0, 110, 170, .7))
        UiSound.Open -> listOf(Tone(500.0, 1000.0, 0, 150, .5))
        UiSound.Close -> listOf(Tone(1000.0, 500.0, 0, 130, .5))
        UiSound.Start -> listOf(
            Tone(523.0, 523.0, 0, 110, .55), Tone(659.0, 659.0, 70, 110, .55),
            Tone(784.0, 784.0, 140, 110, .55), Tone(1047.0, 1047.0, 210, 280, .55),
        )
    }

    fun samples(sound: UiSound): ShortArray {
        val list = tones(sound)
        val totalMs = list.maxOf { it.startMs + it.lengthMs } + 20
        val mix = DoubleArray(totalMs * RATE / 1000)
        for (tone in list) {
            val first = tone.startMs * RATE / 1000
            val count = tone.lengthMs * RATE / 1000
            var phase = 0.0
            for (i in 0 until count) {
                val t = i.toDouble() / count
                phase += 2 * PI * (tone.from + (tone.to - tone.from) * t) / RATE
                val attack = minOf(1.0, i / (RATE * 0.004))
                val fade = (1 - t).pow(2)
                val wave = sin(phase) + .25 * sin(2 * phase) + .08 * sin(3 * phase)
                mix[first + i] += wave * attack * fade * tone.gain * .5
            }
        }
        return ShortArray(mix.size) { (mix[it].coerceIn(-1.0, 1.0) * Short.MAX_VALUE * .8).roundToInt().toShort() }
    }

    fun wav(sound: UiSound): ByteArray {
        val pcm = samples(sound)
        val data = pcm.size * 2
        val out = ByteArray(44 + data)
        fun put(offset: Int, value: Int, bytes: Int) {
            for (i in 0 until bytes) out[offset + i] = (value shr (8 * i)).toByte()
        }
        fun tag(offset: Int, text: String) {
            for (i in text.indices) out[offset + i] = text[i].code.toByte()
        }
        tag(0, "RIFF"); put(4, 36 + data, 4); tag(8, "WAVE")
        tag(12, "fmt "); put(16, 16, 4); put(20, 1, 2); put(22, 1, 2)
        put(24, RATE, 4); put(28, RATE * 2, 4); put(32, 2, 2); put(34, 16, 2)
        tag(36, "data"); put(40, data, 4)
        for (i in pcm.indices) put(44 + i * 2, pcm[i].toInt(), 2)
        return out
    }
}
