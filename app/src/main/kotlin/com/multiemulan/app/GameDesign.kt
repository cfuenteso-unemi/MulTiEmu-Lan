package com.multiemulan.app

import android.view.KeyEvent.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.*
import com.multiemulan.shared.Console
import com.multiemulan.shared.NesButton
import com.multiemulan.shared.NesButton.*
import com.multiemulan.shared.NesButton.R
import com.multiemulan.ui.ConsoleTabs
import com.multiemulan.ui.DockItem
import com.multiemulan.ui.GameTile
import com.multiemulan.ui.LibraryTools
import com.multiemulan.ui.LibraryUi
import com.multiemulan.ui.HomeTopBar
import com.multiemulan.ui.UiConsole
import com.multiemulan.ui.UiGame
import com.multiemulan.ui.UiSound
import com.multiemulan.ui.WiiDock

// Colors and basic components come from the shared :ui module. These forwards keep the existing call sites unchanged.
internal val Blue = com.multiemulan.ui.Blue
internal val Cyan = com.multiemulan.ui.Cyan
internal val Ink = com.multiemulan.ui.Ink

@Composable
internal fun Waves(theme: ConsoleThemeSpec) = com.multiemulan.ui.Waves(theme)

@Composable
internal fun GlassAction(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    sound: com.multiemulan.ui.UiSound = com.multiemulan.ui.UiSound.Confirm,
    content: @Composable RowScope.() -> Unit) = com.multiemulan.ui.GlassAction(onClick, modifier, enabled, sound, content)

@Composable
internal fun Pill(label: String, click: () -> Unit) = com.multiemulan.ui.Pill(label, click)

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
internal fun LibraryHeader(theme: ConsoleThemeSpec, filter: Console?, games: List<LibraryGame>,
    lan: Boolean, ready: Boolean, downloading: Boolean, change: (Console?) -> Unit,
    cores: () -> Unit, download: () -> Unit, unionLabel: Boolean = false, compact: Boolean = false) {
    val counts = remember(games) {
        mapOf<UiConsole?, Int>(null to games.size) + games.groupingBy { it.console.toUi() }.eachCount()
    }
    val label = "${filter?.label ?: "Todas"} · ${counts[filter?.toUi()] ?: 0}" +
        (if (LibraryUi.query.isNotBlank()) " · búsqueda" else "") + (if (LibraryUi.favoritesOnly) " · ★" else "")
    Column(Modifier.fillMaxWidth().padding(horizontal = theme.spacing)) {
        HomeTopBar(theme, if (lan) (if (unionLabel) "Unión" else "LAN") else "Local", label, LibraryUi.filtersOpen, { LibraryUi.filtersOpen = !LibraryUi.filtersOpen })
        androidx.compose.runtime.LaunchedEffect(compact) { if (compact) LibraryUi.filtersOpen = false }
        if (LibraryUi.filtersOpen && compact) androidx.compose.ui.window.Dialog(onDismissRequest = { LibraryUi.filtersOpen = false }) {
            Column(Modifier.clip(theme.shape).background(theme.surface).padding(12.dp)) {
                ConsoleTabs(theme, filter?.toUi(), counts) { change(it.toConsole()) }
                LibraryTools(theme)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                    GlassAction(download, enabled = !downloading && (counts[filter?.toUi()] ?: 0) > 0) {
                        Text(if (downloading) "Descargando…" else "Descargar portadas")
                    }
                    GlassAction(cores, enabled = ready) { Text("Cores") }
                }
            }
        }
        if (LibraryUi.filtersOpen && !compact) {
            ConsoleTabs(theme, filter?.toUi(), counts) { change(it.toConsole()) }
            LibraryTools(theme)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                GlassAction(download, enabled = !downloading && (counts[filter?.toUi()] ?: 0) > 0) {
                    Text(if (downloading) "Descargando…" else "Descargar portadas")
                }
            GlassAction(cores, enabled = ready) { Text("Cores") }
            }
        }
    }
}

@Composable
internal fun LibraryCard(theme: ConsoleThemeSpec, game: LibraryGame, cover: ImageBitmap?, ready: Boolean,
    modifier: Modifier = Modifier.fillMaxWidth().aspectRatio(1f), play: () -> Unit) {
    val ui = UiGame(libraryTitle(game), game.console.toUi(), libraryLabel(game))
    GameTile(theme, ui, cover, ready, favorite = LibraryUi.meta.get(ui.key).favorite,
        onFavorite = { LibraryUi.meta.toggleFavorite(ui.key) }, sound = UiSound.Start, modifier = modifier, onClick = play)
}

@Composable
internal fun HomeDock(theme: ConsoleThemeSpec, ready: Boolean, lan: () -> Unit, pick: () -> Unit, ip: () -> Unit, settings: () -> Unit,
    union: (() -> Unit)? = null) {
    WiiDock(theme, listOfNotNull(
        DockItem("Salas", "♟", ready, action = lan),
        union?.let { DockItem("Unión", "✦", ready, action = it) },
        DockItem("ROMs", "▤", ready, action = pick),
        DockItem("Red / IP", "◎", ready, action = ip),
        DockItem("Ajustes", "⚙", ready, action = settings),
    ), maxWidth = 420.dp)
}

internal fun Console.toUi() = UiConsole.valueOf(name)

internal fun UiConsole?.toConsole(): Console? = this?.let { Console.valueOf(it.name) }

@Composable
internal fun ClassicController(console: Console, size: Float, send: (NesButton,Boolean)->Unit) {
    val theme = consoleTheme(console)
    val callback by rememberUpdatedState(send)
    BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal=8.dp)) {
        val unit = minOf(50.dp * size,maxHeight/4,maxWidth/7)
        val snes = console == Console.SNES
        val neo = console == Console.NEOGEO
        Column(Modifier.align(Alignment.BottomStart),horizontalAlignment=Alignment.CenterHorizontally) {
            if(console != Console.NES && !neo) Pad(L,"L",Modifier.size(unit*2,unit),theme,callback)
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
            if(console != Console.NES && !neo) Pad(R,"R",Modifier.size(unit*2,unit),theme,callback)
            Box(Modifier.size(unit*3)) {
                Pad(A,if(neo) "B" else "A",Modifier.align(Alignment.CenterEnd).size(unit),theme,callback)
                Pad(B,if(neo) "A" else "B",Modifier.align(Alignment.BottomCenter).size(unit),theme,callback)
                if(snes || neo) {
                    Pad(X,if(neo) "D" else "X",Modifier.align(Alignment.TopCenter).size(unit),theme,callback)
                    Pad(Y,if(neo) "C" else "Y",Modifier.align(Alignment.CenterStart).size(unit),theme,callback)
                }
            }
        }
        Row(Modifier.align(Alignment.BottomCenter)) {
            Pad(SELECT,if(neo) "Coin" else "−",Modifier.size(unit*(if(neo) 1.1f else .9f),unit*.64f),theme,callback)
            Pad(START,if(neo) "Start" else "+",Modifier.size(unit*(if(neo) 1.1f else .9f),unit*.64f),theme,callback)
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
