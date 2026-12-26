package com.multiemulan.app

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.multiemulan.ui.UiSound
import com.multiemulan.ui.UiSoundOutput
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/** Plays the generated interface sounds with a SoundPool, which is made for short sounds that repeat. */
internal class AndroidUiSounds(private val context: Context) : UiSoundOutput {
    private val pool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
    private val ids = ConcurrentHashMap<UiSound, Int>()
    private val loaded: MutableSet<Int> = ConcurrentHashMap.newKeySet()

    init {
        pool.setOnLoadCompleteListener { _, id, status -> if (status == 0) loaded.add(id) }
    }

    override fun prepare(sound: UiSound, wav: ByteArray) {
        val file = File(context.cacheDir, "ui-sounds/${sound.name.lowercase()}.wav")
        file.parentFile?.mkdirs()
        file.writeBytes(wav)
        ids[sound] = pool.load(file.path, 1)
    }

    override fun play(sound: UiSound, volume: Float) {
        val id = ids[sound] ?: return
        if (id in loaded) pool.play(id, volume, volume, 1, 0, 1f)
    }
}
