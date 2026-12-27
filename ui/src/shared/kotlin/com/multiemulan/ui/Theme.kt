package com.multiemulan.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Consoles the interface has a look for. Each app maps its own console type to this one. */
enum class UiConsole(val label: String) { NES("NES"), SNES("SNES"), GBA("GBA"), NEOGEO("Neo Geo") }

data class ConsoleThemeSpec(
    val top: Color,
    val middle: Color,
    val surface: Color,
    val accent: Color,
    val radius: Dp,
    val spacing: Dp = 8.dp,
    val label: TextStyle = TextStyle(fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
) {
    val shape get() = RoundedCornerShape(radius)
}

private val home = ConsoleThemeSpec(Color(0xFFBCE9BC), Color(0xFFA8E8E1), Color.White, Color(0xFF007DA3), 20.dp)
private val nes = ConsoleThemeSpec(Color(0xFFB6B6B8), Color(0xFFD3D3D4), Color(0xFFF4F3F2), Color(0xFFE60012), 0.dp)
private val snes = ConsoleThemeSpec(Color(0xFFC1BCD3), Color(0xFFD7D5DE), Color(0xFFF4F1FA), Color(0xFF5B4B9E), 10.dp)
private val gba = ConsoleThemeSpec(Color(0xFF9993D4), Color(0xFFB9B9ED), Color(0xFFF4F5FF), Color(0xFF3049A6), 16.dp)
private val neogeo = ConsoleThemeSpec(Color(0xFFCDBF8F), Color(0xFFE3D9B5), Color(0xFFF8F4E6), Color(0xFF9A6A00), 6.dp)

/** Accent color of a console (or of the home look when [console] is null), without animation. */
fun consoleAccent(console: UiConsole?): Color = when (console) {
    UiConsole.NES -> nes.accent
    UiConsole.SNES -> snes.accent
    UiConsole.GBA -> gba.accent
    UiConsole.NEOGEO -> neogeo.accent
    null -> home.accent
}

/** The look of a console, or the home look when [console] is null. Colors change with a short animation. */
@Composable
fun consoleTheme(console: UiConsole?): ConsoleThemeSpec {
    val target = when (console) {
        UiConsole.NES -> nes
        UiConsole.SNES -> snes
        UiConsole.GBA -> gba
        UiConsole.NEOGEO -> neogeo
        null -> home
    }
    return target.copy(
        top = animateColorAsState(target.top, label = "Fondo").value,
        middle = animateColorAsState(target.middle, label = "Ondas").value,
        surface = animateColorAsState(target.surface, label = "Superficie").value,
        accent = animateColorAsState(target.accent, label = "Acento").value,
    )
}
