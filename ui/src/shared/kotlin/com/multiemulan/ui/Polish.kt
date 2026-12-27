package com.multiemulan.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlin.math.pow

/** Accessibility choices shared by both apps. Each app saves them through [onChanged]. */
object UiPrefs {
    /** 0 normal, 1 large, 2 extra large. */
    var fontLevel by mutableStateOf(0)
    var reduceMotion by mutableStateOf(false)

    /** 0 colored waves, 1 pearl with rings, 2 sky with bubbles. */
    var wallpaper by mutableStateOf(0)

    /** Index in [avatarLabels]. */
    var avatar by mutableStateOf(0)
    val avatarLabels = listOf("P1", "J1", "★", "♪", "☺", "♥")
    val avatarLabel: String get() = avatarLabels[avatar.coerceIn(0, avatarLabels.lastIndex)]
    var onChanged: () -> Unit = {}

    val fontScale: Float get() = when (fontLevel) {
        1 -> 1.2f
        2 -> 1.45f
        else -> 1f
    }
}

/**
 * Material theme, text size from the accessibility settings, and automatic scaling: the whole interface grows or shrinks with the
 * window so it looks the same on a phone, a tablet, a window and full screen. [referenceWidth] x [referenceHeight] is the size
 * (in landscape) where the scale is 1; the scale follows the size gently (power 0.6) and stays between 0.85 and 2.2.
 */
@Composable
fun AppTheme(colorScheme: ColorScheme, referenceWidth: Dp = 640.dp, referenceHeight: Dp = 360.dp,
    content: @Composable () -> Unit) {
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val landscape = maxWidth >= maxHeight
        val width = if (landscape) referenceWidth else referenceHeight
        val height = if (landscape) referenceHeight else referenceWidth
        val ratio = minOf(maxWidth / width, maxHeight / height)
        val scale = ratio.toDouble().pow(0.6).toFloat().coerceIn(0.85f, 2.2f)
        CompositionLocalProvider(LocalDensity provides Density(density.density * scale, density.fontScale * UiPrefs.fontScale)) {
            MaterialTheme(colorScheme = colorScheme) {
                Box(Modifier.fillMaxSize()) {
                    NavTarget(root = true)
                    content()
                    NoticeHost(Modifier.align(Alignment.TopCenter))
                }
            }
        }
    }
}

/** Background and avatar, for the settings of both apps. */
@Composable
fun AppearanceSettings(theme: ConsoleThemeSpec) {
    val names = listOf("Ondas de color", "Perla", "Cielo y pompas")
    SheetButton(theme, SheetAction("Fondo · ${names[UiPrefs.wallpaper.coerceIn(0, 2)]}", "▨") {
        UiPrefs.wallpaper = (UiPrefs.wallpaper + 1) % 3
        UiPrefs.onChanged()
    })
    SheetButton(theme, SheetAction("Avatar · ${UiPrefs.avatarLabel}", "◉") {
        UiPrefs.avatar = (UiPrefs.avatar + 1) % UiPrefs.avatarLabels.size
        UiPrefs.onChanged()
    })
}

/** Text size and reduced motion, for the settings of both apps. */
@Composable
fun AccessibilitySettings(theme: ConsoleThemeSpec) {
    val levels = listOf("Normal", "Grande", "Muy grande")
    SheetButton(theme, SheetAction("Tamaño de letra · ${levels[UiPrefs.fontLevel.coerceIn(0, 2)]}", "A") {
        UiPrefs.fontLevel = (UiPrefs.fontLevel + 1) % 3
        UiPrefs.onChanged()
    })
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Reducir animaciones", Modifier.weight(1f), color = Ink)
        Switch(UiPrefs.reduceMotion, {
            UiPrefs.reduceMotion = it
            UiPrefs.onChanged()
            UiSounds.toggle()
        })
    }
}

data class WelcomeStep(val title: String, val text: String, val actionLabel: String? = null, val action: (() -> Unit)? = null)

/** First-run guide. Closing it with back or Escape counts as finishing. */
@Composable
fun WelcomeWizard(theme: ConsoleThemeSpec, steps: List<WelcomeStep>, onFinish: () -> Unit) {
    var index by remember { mutableStateOf(0) }
    val step = steps[index]
    val last = index == steps.lastIndex
    Dialog(onDismissRequest = onFinish) {
        Surface(shape = theme.shape, color = theme.surface) {
            NavTarget()
            Column(Modifier.widthIn(max = 460.dp).padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Paso ${index + 1} de ${steps.size}", color = theme.accent, style = theme.label)
                Text(step.title, color = Ink, style = MaterialTheme.typography.titleLarge)
                Text(step.text, color = Ink, style = theme.label)
                val label = step.actionLabel
                val action = step.action
                if (label != null && action != null) SheetButton(theme, SheetAction(label, "▸") { action() })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (index > 0) Box(Modifier.weight(1f)) {
                        SheetButton(theme, SheetAction("Anterior", "←", sound = UiSound.Back) { index-- })
                    }
                    Box(Modifier.weight(1f)) {
                        SheetButton(theme, SheetAction(if (last) "Empezar" else "Siguiente", if (last) "▶" else "→",
                            sound = if (last) UiSound.Start else UiSound.Confirm) {
                            if (last) onFinish() else index++
                        })
                    }
                }
            }
        }
    }
}
