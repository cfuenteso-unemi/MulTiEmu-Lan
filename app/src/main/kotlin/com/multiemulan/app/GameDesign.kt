package com.multiemulan.app

import android.view.KeyEvent.*
import androidx.compose.animation.core.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import kotlin.math.sin
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.*
import com.multiemulan.shared.Console
import com.multiemulan.shared.NesButton
import com.multiemulan.shared.NesButton.*
import com.multiemulan.shared.NesButton.R

internal val Blue = Color(0xFF0095DA)
internal val Cyan = Color(0xFF2AE3FF)
internal val Ink = Color(0xFF3C4043)
private val pearl = Color(0xFFE2EFF2)
private val glass = Brush.verticalGradient(listOf(Color.White, Color.White, pearl))
internal val keyButtons = mapOf(
    KEYCODE_W to UP,
    KEYCODE_DPAD_UP to UP,
    KEYCODE_S to DOWN,
    KEYCODE_DPAD_DOWN to DOWN,
    KEYCODE_A to LEFT,
    KEYCODE_DPAD_LEFT to LEFT,
    KEYCODE_D to RIGHT,
    KEYCODE_DPAD_RIGHT to RIGHT,
    KEYCODE_J to B,
    KEYCODE_Z to B,
    KEYCODE_K to A,
    KEYCODE_X to A,
    KEYCODE_U to Y,
    KEYCODE_C to Y,
    KEYCODE_I to X,
    KEYCODE_V to X,
    KEYCODE_Q to L,
    KEYCODE_E to R,
    KEYCODE_ENTER to START,
    KEYCODE_SHIFT_LEFT to SELECT,
    KEYCODE_SHIFT_RIGHT to SELECT,
    KEYCODE_TAB to SELECT,
    KEYCODE_DEL to SELECT,
)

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
                moveTo(0f,y)
                cubicTo(size.width*.36f,y+size.height*.12f+swell,size.width*.68f,y-size.height*.12f-swell,size.width,y)
                lineTo(size.width,size.height); lineTo(0f,size.height); close()
            }
            drawPath(path,Color.White.copy(alpha=.24f))
        }
    }
}

@Composable
internal fun GlassAction(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Row(modifier.padding(2.dp).onFocusChanged { focused = it.isFocused }.clip(CircleShape)
        .background(glass).border(1.dp,if(focused) Cyan else pearl,CircleShape)
        .clickable(enabled=enabled,onClick=onClick).alpha(if(enabled) 1f else .45f)
        .padding(horizontal=12.dp,vertical=8.dp), horizontalArrangement=Arrangement.Center,
        verticalAlignment=Alignment.CenterVertically, content=content)
}

@Composable
internal fun Pill(label: String, click: () -> Unit) {
    Box(Modifier.clip(CircleShape).background(glass).border(2.dp,Cyan,CircleShape)
        .clickable(onClick=click).padding(horizontal=16.dp,vertical=10.dp)) { Text(label,color=Ink) }
}

@Composable
internal fun LibraryHeader(theme: ConsoleThemeSpec, filter: Console?, games: List<LibraryGame>,
    lan: Boolean, ready: Boolean, downloading: Boolean, change: (Console?) -> Unit,
    cores: () -> Unit, download: () -> Unit, unionLabel: Boolean = false) {
    var expanded by remember { mutableStateOf(false) }
    val counts = remember(games) { games.groupingBy { it.console }.eachCount() }
    fun count(console: Console?) = if (console == null) games.size else counts[console] ?: 0
    Column(Modifier.fillMaxWidth().padding(horizontal = theme.spacing), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(theme.spacing)) {
            Text(if (lan) (if (unionLabel) "Unión" else "LAN") else "Local · P1", Modifier.background(theme.surface, theme.shape)
                .padding(theme.spacing), style = theme.label)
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
            FilledTonalButton(cores, enabled = ready, shape = theme.shape) { Text("Cores", style = theme.label) }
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
        Text(game.name, color = Ink, style = theme.label, minLines = 2, maxLines = 2, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun HomeDock(theme: ConsoleThemeSpec, ready: Boolean, lan: () -> Unit, pick: () -> Unit, ip: () -> Unit, settings: () -> Unit,
    union: (() -> Unit)? = null) {
    Box(Modifier.fillMaxWidth().padding(4.dp), contentAlignment = Alignment.Center) {
        Row(Modifier.widthIn(max = 420.dp).fillMaxWidth().clip(theme.shape)
            .background(theme.surface.copy(alpha = .82f)).border(1.dp, theme.accent.copy(alpha = .35f), theme.shape)) {
            (listOf(Triple("Salas", "♟", lan)) + listOfNotNull(union?.let { Triple("Unión", "✦", it) }) + listOf(Triple("ROMs", "▤", pick),
                Triple("Red / IP", "◎", ip), Triple("Ajustes", "⚙", settings))).forEach { (label, icon, action) ->
                Column(Modifier.weight(1f).clickable(enabled = ready, onClick = action).padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(icon, color = theme.accent, fontSize = 22.sp)
                    Text(label, color = Ink, style = theme.label)
                }
            }
        }
    }
}

@Composable
internal fun Controller(console: Console, size: Float, send: (NesButton,Boolean)->Unit) {
    val theme = consoleTheme(console)
    val callback by rememberUpdatedState(send)
    BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal=8.dp)) {
        val unit = minOf(50.dp * size,maxHeight/4,maxWidth/7)
        val snes = console == Console.SNES
        Column(Modifier.align(Alignment.BottomStart),horizontalAlignment=Alignment.CenterHorizontally) {
            if(console != Console.NES) Pad(L,"L",Modifier.size(unit*2,unit),theme,callback)
            Box(Modifier.size(unit*3)) {
                val shape = theme.shape
                Spacer(Modifier.align(Alignment.Center).size(unit,unit*3).background(theme.middle,shape))
                Spacer(Modifier.align(Alignment.Center).size(unit*3,unit).background(theme.middle,shape))
                for ((button,label,align) in listOf(Triple(UP,"▲",Alignment.TopCenter),Triple(LEFT,"◀",Alignment.CenterStart),
                    Triple(RIGHT,"▶",Alignment.CenterEnd),Triple(DOWN,"▼",Alignment.BottomCenter)))
                    Pad(button,label,Modifier.align(align).size(unit),theme,callback,true)
            }
        }
        Column(Modifier.align(Alignment.BottomEnd),horizontalAlignment=Alignment.CenterHorizontally) {
            if(console != Console.NES) Pad(R,"R",Modifier.size(unit*2,unit),theme,callback)
            Box(Modifier.size(unit*3)) {
                Pad(A,"A",Modifier.align(Alignment.CenterEnd).size(unit),theme,callback)
                Pad(B,"B",Modifier.align(Alignment.BottomCenter).size(unit),theme,callback)
                if(snes) {
                    Pad(X,"X",Modifier.align(Alignment.TopCenter).size(unit),theme,callback)
                    Pad(Y,"Y",Modifier.align(Alignment.CenterStart).size(unit),theme,callback)
                }
            }
        }
        Row(Modifier.align(Alignment.BottomCenter)) {
            Pad(SELECT,"−",Modifier.size(unit*.9f,unit*.64f),theme,callback)
            Pad(START,"+",Modifier.size(unit*.9f,unit*.64f),theme,callback)
        }
    }
}

@Composable
private fun Pad(button:NesButton,label:String,modifier:Modifier,theme:ConsoleThemeSpec,send:(NesButton,Boolean)->Unit,cross:Boolean=false) {
    var held by remember { mutableStateOf(false) }
    val callback by rememberUpdatedState(send)
    val shape = if(cross || button == L || button == R) theme.shape else CircleShape
    Box(modifier.padding(1.dp).shadow(if(held) 6.dp else 1.dp,shape,spotColor=theme.accent)
        .background(if (held) theme.accent else if (cross) theme.middle else theme.surface,shape)
        .border(if(held) 3.dp else 1.dp,theme.accent,shape)
        .pointerInput(button) {
            try {
                awaitPointerEventScope {
                    while(true) {
                        val event = awaitPointerEvent()
                        val down = event.changes.any { it.pressed }
                        if(held != down) { held = down; callback(button,down) }
                        event.changes.forEach { it.consume() }
                    }
                }
            } finally { if(held) { held=false; callback(button,false) } }
        },contentAlignment=Alignment.Center) { Text(label,color=if (held) Color.White else Ink) }
}
