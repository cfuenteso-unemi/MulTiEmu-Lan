package com.multiemulan.desktop

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.multiemulan.ui.ActionItem
import com.multiemulan.ui.ChoiceItem
import com.multiemulan.ui.CustomItem
import com.multiemulan.ui.SettingsCategory
import com.multiemulan.ui.SettingsPanel
import com.multiemulan.ui.SliderItem
import com.multiemulan.ui.SoundSettings
import com.multiemulan.ui.ToggleItem

/** Settings window of the PC app. */
@Composable
internal fun SettingsDialog(state: DesktopState, theme: ConsoleThemeSpec) {
    val categories = listOf(
        SettingsCategory("Apariencia", "◐", listOf(
            CustomItem {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Descargar portadas", Modifier.weight(1f))
                    Switch(state.downloadArt, state::chooseDownloadArt)
                }
            },
            CustomItem { com.multiemulan.ui.WallpaperSettings(theme) },
            CustomItem { SoundSettings() },
            ActionItem("Limpiar caché de portadas", "⌫") { state.clearCovers() },
        )),
        SettingsCategory("Video", "▭", listOf(
            ChoiceItem("aspect", "Proporción", listOf("Nativa", "4:3", "3:2")),
            ChoiceItem("filter", "Filtro", listOf("Píxel", "Suave")),
            ToggleItem("intscale", "Escalado entero (píxeles nítidos)"),
            ToggleItem("scanlines", "Líneas de escaneo (efecto CRT)"),
            ActionItem("Pantalla completa (F11)", "⛶") { state.toggleFullscreen() },
        )),
        SettingsCategory("Audio", "♪", listOf(
            SliderItem("volume", "Volumen del juego (al abrirlo)", 0, 100, 100),
        )),
        SettingsCategory("Controles", "✥", listOf(
            CustomItem { Text("Mando: ${state.padStatus}", style = theme.label) },
            ActionItem("Configurar mando", "✥") { state.startPadConfig() },
            SliderItem("padDeadzone", "Zona muerta del stick", 5, 90, 37),
        )),
        SettingsCategory("Accesibilidad", "◎", listOf(CustomItem { com.multiemulan.ui.AccessibilitySettings(theme) })),
        SettingsCategory("Guardado", "▤", listOf(
            ChoiceItem("autosave", "Guardado automático", listOf("Cada 15 s", "Cada 30 s", "Cada 60 s", "Solo al salir"), default = 1),
            CustomItem { Text("Carpeta: ${state.root ?: "sin configurar"}", style = theme.label) },
            CustomItem { Text("Datos: ${DesktopPaths.base}", style = theme.label) },
            CustomItem { Text("Versión: ${DesktopVersion.name}", style = theme.label) },
            ActionItem("Buscar actualizaciones", "⟳") {
                state.settingsOpen = false
                DesktopUpdater.checkNow()
            },
            ActionItem("Gestionar cores", "◈") {
                state.settingsOpen = false
                state.openCores()
            },
        )),
    )
    SettingsPanel(theme, "Ajustes", DesktopStore.store, categories) { state.settingsOpen = false }
}
