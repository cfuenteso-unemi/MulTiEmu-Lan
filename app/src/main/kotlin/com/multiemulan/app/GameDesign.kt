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
internal fun Waves() {
    val phase = rememberInfiniteTransition(label = "Ondas").animateFloat(
        0f, (2 * Math.PI).toFloat(), infiniteRepeatable(tween(12000, easing = LinearEasing)), label = "Fase")
    val layers = remember { floatArrayOf(.25f, .48f, .68f) }
    val path = remember { Path() }
    Canvas(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(
        Color(0xFF66CC6E), Color(0xFF8DE07D), Color(0xFF9CE8DF), Color(0xFFB5F0EA), Color(0xFFF6FBF9)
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
internal fun LibraryHeader(filter: Console?, count: Int, ready: Boolean, downloading: Boolean,
    change: (Console?) -> Unit, cores: () -> Unit, download: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box {
            Pill("Mis ROMs (${filter?.label ?: "Todas"}) · $count juegos ▾") { expanded = true }
            DropdownMenu(expanded, { expanded = false }) {
                listOf(null, Console.GBA, Console.SNES, Console.NES).forEach { console ->
                    DropdownMenuItem(text = { Text(console?.label ?: "Todas") }, onClick = {
                        expanded = false
                        change(console)
                    })
                }
            }
        }
        Row {
            GlassAction(cores, enabled = ready) { Text("▦  Cores") }
            GlassAction(download, enabled = !downloading && count > 0) {
                Text(if (downloading) "Descargando…" else "Descargar portadas")
            }
        }
    }
}

@Composable
internal fun LibraryCard(game: LibraryGame, cover: ImageBitmap?, ready: Boolean, play: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(Modifier.fillMaxWidth().aspectRatio(1f).padding(4.dp).shadow(3.dp, shape)
        .clip(shape).background(glass).border(3.dp, Color.White, shape)
        .clickable(enabled = ready, onClick = play).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            if (cover != null) Image(cover, null, Modifier.fillMaxSize())
            else Text(game.console.label, color = Blue)
        }
        Text(game.name, color = Ink, maxLines = 2, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun HomeDock(ready: Boolean, lan: () -> Unit, pick: () -> Unit, ip: () -> Unit, settings: () -> Unit) {
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly) {
        listOf(Triple("Salas",Color(0xFFFF8C1A),lan),Triple("ROMs",Color(0xFFFFC107),pick),
            Triple("Red / IP",Color(0xFF1E88E5),ip),Triple("Ajustes",Color(0xFF00C9C8),settings))
            .forEachIndexed { i,(label,color,action) ->
                Column(Modifier.clip(RoundedCornerShape(18.dp)).clickable(enabled=ready,onClick=action)
                    .padding(4.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                    Box(Modifier.size(46.dp).background(Brush.verticalGradient(listOf(Color.White,color)),RoundedCornerShape(15.dp)),
                        contentAlignment=Alignment.Center) { Text(listOf("♟","▤","◎","⚙")[i],color=Ink,fontSize=22.sp) }
                    Text(label,color=Ink)
                }
            }
    }
}

@Composable
internal fun Controller(console: Console, size: Float, send: (NesButton,Boolean)->Unit) {
    val callback by rememberUpdatedState(send)
    BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal=8.dp)) {
        val unit = minOf(50.dp * size,maxHeight/4,maxWidth/7)
        val snes = console == Console.SNES
        Column(Modifier.align(Alignment.BottomStart),horizontalAlignment=Alignment.CenterHorizontally) {
            if(console != Console.NES) Pad(L,"L",Modifier.size(unit*2,unit),callback)
            Box(Modifier.size(unit*3)) {
                val shape = RoundedCornerShape(8.dp)
                Spacer(Modifier.align(Alignment.Center).size(unit,unit*3).background(glass,shape))
                Spacer(Modifier.align(Alignment.Center).size(unit*3,unit).background(glass,shape))
                for ((button,label,align) in listOf(Triple(UP,"▲",Alignment.TopCenter),Triple(LEFT,"◀",Alignment.CenterStart),
                    Triple(RIGHT,"▶",Alignment.CenterEnd),Triple(DOWN,"▼",Alignment.BottomCenter)))
                    Pad(button,label,Modifier.align(align).size(unit),callback,true)
            }
        }
        Column(Modifier.align(Alignment.BottomEnd),horizontalAlignment=Alignment.CenterHorizontally) {
            if(console != Console.NES) Pad(R,"R",Modifier.size(unit*2,unit),callback)
            Box(Modifier.size(unit*3)) {
                Pad(A,"A",Modifier.align(Alignment.CenterEnd).size(unit),callback)
                Pad(B,"B",Modifier.align(Alignment.BottomCenter).size(unit),callback)
                if(snes) {
                    Pad(X,"X",Modifier.align(Alignment.TopCenter).size(unit),callback)
                    Pad(Y,"Y",Modifier.align(Alignment.CenterStart).size(unit),callback)
                }
            }
        }
        Row(Modifier.align(Alignment.BottomCenter)) {
            Pad(SELECT,"−",Modifier.size(unit*.9f,unit*.64f),callback)
            Pad(START,"+",Modifier.size(unit*.9f,unit*.64f),callback)
        }
    }
}

@Composable
private fun Pad(button:NesButton,label:String,modifier:Modifier,send:(NesButton,Boolean)->Unit,cross:Boolean=false) {
    var held by remember { mutableStateOf(false) }
    val callback by rememberUpdatedState(send)
    val shape = if(cross) RoundedCornerShape(8.dp) else CircleShape
    Box(modifier.padding(1.dp).shadow(if(held) 6.dp else 1.dp,shape,spotColor=Cyan)
        .background(if(cross) glass else Brush.radialGradient(listOf(Color.White,pearl)),shape)
        .border(if(held) 3.dp else 1.dp,if(held) Cyan else Color.White,shape)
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
        },contentAlignment=Alignment.Center) { Text(label,color=Ink) }
}
