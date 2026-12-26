package com.multiemulan.desktop

import androidx.compose.runtime.Composable
import com.multiemulan.ui.WelcomeStep
import com.multiemulan.ui.WelcomeWizard
import javax.swing.JFileChooser

private fun chooseFolder(state: DesktopState) {
    val chooser = JFileChooser(state.root).apply {
        fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
        dialogTitle = "Carpeta de MulTiEmu-Lan"
    }
    if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) state.configure(chooser.selectedFile)
}

/** First-run guide of the PC app. */
@Composable
internal fun WelcomeHost(state: DesktopState, theme: ConsoleThemeSpec) {
    WelcomeWizard(theme, listOf(
        WelcomeStep("Bienvenido a MulTiEmu-Lan",
            "Juega NES, SNES y GBA en tu PC, solo o por red local con otros jugadores. Esta guía tiene cuatro pasos cortos."),
        WelcomeStep("Tu carpeta de emuladores",
            "Elige una carpeta para ROMs, partidas y portadas. Se crea una subcarpeta por consola, con la misma estructura que en Android.",
            "Elegir carpeta") { chooseFolder(state) },
        WelcomeStep("Controles",
            "Teclado: WASD o flechas para moverte, J/K o Z/X para los botones y Enter para Start. También puedes usar un mando.",
            "Configurar mando") { state.startPadConfig() },
        WelcomeStep("Juega en red",
            "Haz clic en un juego y elige Crear sala o Unirse a la sala. Los dos equipos deben estar en la misma red."),
    )) {
        DesktopSettings.set("welcomeDone", "true")
        state.welcome = false
    }
}
