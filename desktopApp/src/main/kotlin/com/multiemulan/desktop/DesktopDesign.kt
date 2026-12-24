package com.multiemulan.desktop

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.multiemulan.shared.Console
import kotlin.math.sin

internal val Blue = Color(0xFF0095DA)
internal val Cyan = Color(0xFF2AE3FF)
internal val Ink = Color(0xFF3C4043)
private val pearl = Color(0xFFE2EFF2)
private val glass = Brush.verticalGradient(listOf(Color.White, Color.White, pearl))

@Composable
internal fun Waves(theme: ConsoleThemeSpec) {
    val phase = rememberInfiniteTransition(label = "Ondas").animateFloat(
        0f, (2 * Math.PI).toFloat(), infiniteRepeatable(tween(12000, easing = LinearEasing)), label = "Fase")
    val layers = remember { floatArrayOf(.25f, .48f, .68f) }
    val path = remember { Path() }
    Canvas(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(
        theme.top, theme.middle, theme.surface
    )))) {
        for (fraction in layers) {
            val y = size.height * fraction
            val swell = sin(phase.value + fraction * 6) * size.height * .09f
            path.apply {
                reset()
                moveTo(0f, y)
                cubicTo(size.width * .36f, y + size.height * .12f + swell, size.width * .68f, y - size.height * .12f - swell, size.width, y)
                lineTo(size.width, size.height); lineTo(0f, size.height); close()
            }
            drawPath(path, Color.White.copy(alpha = .24f))
        }
    }
}

@Composable
internal fun GlassAction(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Row(modifier.padding(2.dp).onFocusChanged { focused = it.isFocused }.clip(CircleShape)
        .background(glass).border(1.dp, if (focused) Cyan else pearl, CircleShape)
        .clickable(enabled = enabled, onClick = onClick).alpha(if (enabled) 1f else .45f)
        .padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically, content = content)
}

@Composable
internal fun Pill(label: String, click: () -> Unit) {
    Box(Modifier.clip(CircleShape).background(glass).border(2.dp, Cyan, CircleShape)
        .clickable(onClick = click).padding(horizontal = 16.dp, vertical = 10.dp)) { Text(label, color = Ink) }
}

@Composable
internal fun PanelAction(theme: ConsoleThemeSpec, label: String, click: () -> Unit) {
    Surface(onClick = click, modifier = Modifier.fillMaxWidth(), shape = theme.shape,
        color = theme.middle.copy(alpha = .55f), contentColor = Ink) {
        Text(label, Modifier.padding(14.dp), style = theme.label)
    }
}

@Composable
internal fun LibraryHeader(theme: ConsoleThemeSpec, filter: Console?, games: List<LibraryGame>,
    downloading: Boolean, change: (Console?) -> Unit, download: () -> Unit, folder: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val counts = remember(games) { games.groupingBy { it.console }.eachCount() }
    fun count(console: Console?) = if (console == null) games.size else counts[console] ?: 0
    Column(Modifier.fillMaxWidth().padding(horizontal = theme.spacing), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(theme.spacing)) {
            Text("Local · P1", Modifier.background(theme.surface, theme.shape).padding(theme.spacing), style = theme.label)
            Box {
                TextButton({ expanded = true }, shape = theme.shape) {
                    Text("${filter?.label ?: "Todas"} · ${count(filter)} ▾")
                }
                DropdownMenu(expanded, { expanded = false }) {
                    listOf(null, Console.GBA, Console.SNES, Console.NES).forEach { console ->
                        DropdownMenuItem(text = { Text("${console?.label ?: "Todas"} · ${count(console)}") }, onClick = {
                            expanded = false
                            change(console)
                        })
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(theme.spacing)) {
            FilledTonalButton(download, enabled = !downloading && count(filter) > 0, shape = theme.shape) {
                Text(if (downloading) "Descargando…" else "Descargar portadas", style = theme.label)
            }
            FilledTonalButton(folder, shape = theme.shape) { Text("Cambiar carpeta", style = theme.label) }
        }
    }
}

@Composable
internal fun LibraryCard(theme: ConsoleThemeSpec, game: LibraryGame, cover: ImageBitmap?, ready: Boolean, play: () -> Unit) {
    val shape = theme.shape
    Column(Modifier.fillMaxWidth().aspectRatio(1f).padding(4.dp).shadow(3.dp, shape)
        .clip(shape).background(theme.surface)
        .clickable(enabled = ready, onClick = play).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            if (cover != null) Image(cover, null, Modifier.fillMaxSize())
            else Text(game.console.label, color = theme.accent, style = theme.label)
        }
        Text(game.file.nameWithoutExtension, color = Ink, style = theme.label, minLines = 2, maxLines = 2,
            textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis)
    }
}

internal data class DockItem(val label: String, val icon: String, val enabled: Boolean = true, val action: () -> Unit)

@Composable
internal fun HomeDock(theme: ConsoleThemeSpec, items: List<DockItem>) {
    Box(Modifier.fillMaxWidth().padding(4.dp), contentAlignment = Alignment.Center) {
        Row(Modifier.widthIn(max = 520.dp).fillMaxWidth().clip(theme.shape)
            .background(theme.surface.copy(alpha = .82f)).border(1.dp, theme.accent.copy(alpha = .35f), theme.shape)) {
            items.forEach { item ->
                Column(Modifier.weight(1f).clickable(enabled = item.enabled, onClick = item.action)
                    .alpha(if (item.enabled) 1f else .45f).padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(item.icon, color = theme.accent, fontSize = 22.sp)
                    Text(item.label, color = Ink, style = theme.label)
                }
            }
        }
    }
}
