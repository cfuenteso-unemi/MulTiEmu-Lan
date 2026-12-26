package com.multiemulan.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

/** Accessibility choices shared by both apps. Each app saves them through [onChanged]. */
object UiPrefs {
    /** 0 normal, 1 large, 2 extra large. */
    var fontLevel by mutableStateOf(0)
    var reduceMotion by mutableStateOf(false)
    var onChanged: () -> Unit = {}

    val fontScale: Float get() = when (fontLevel) {
        1 -> 1.2f
        2 -> 1.45f
        else -> 1f
    }
}

/** Material theme plus the text size chosen in the accessibility settings (it scales every text, dialogs included). */
@Composable
fun AppTheme(colorScheme: ColorScheme, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale * UiPrefs.fontScale)) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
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
