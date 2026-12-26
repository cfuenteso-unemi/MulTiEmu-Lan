package com.multiemulan.desktop

import com.multiemulan.ui.UiSound
import com.multiemulan.ui.UiSoundOutput
import com.multiemulan.ui.UiSounds
import java.io.ByteArrayInputStream
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.FloatControl
import kotlin.math.log10

/** Interface sounds on the PC: one Clip per sound. The second test window stays silent, like its game audio. */
object DesktopSounds : UiSoundOutput {
    private val clips = HashMap<UiSound, Clip>()

    fun start() {
        UiSounds.enabled = DesktopSettings.get("uiSounds", "true") == "true"
        UiSounds.volume = DesktopSettings.get("uiSoundsVolume", "0.7").toFloatOrNull()?.coerceIn(0f, 1f) ?: 0.7f
        UiSounds.onChanged = {
            DesktopSettings.set("uiSounds", UiSounds.enabled.toString())
            DesktopSettings.set("uiSoundsVolume", UiSounds.volume.toString())
        }
        if (DesktopInstance.number == 1) UiSounds.install(this)
    }

    override fun prepare(sound: UiSound, wav: ByteArray) {
        val clip = AudioSystem.getClip()
        clip.open(AudioSystem.getAudioInputStream(ByteArrayInputStream(wav)))
        clips[sound] = clip
    }

    @Synchronized
    override fun play(sound: UiSound, volume: Float) {
        val clip = clips[sound] ?: return
        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            val gain = clip.getControl(FloatControl.Type.MASTER_GAIN) as FloatControl
            gain.value = (20f * log10(volume.coerceAtLeast(0.01f))).coerceIn(gain.minimum, gain.maximum)
        }
        clip.stop()
        clip.framePosition = 0
        clip.start()
    }
}
