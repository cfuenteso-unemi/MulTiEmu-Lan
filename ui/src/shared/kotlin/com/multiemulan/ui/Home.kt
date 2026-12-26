package com.multiemulan.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** A game as the shared screens see it. Each app maps its own library entry to this. */
data class UiGame(val title: String, val console: UiConsole) {
    /** Same key in every screen: console and title. */
    val key: String get() = "${console.name}/$title"
}

data class DockItem(
    val label: String,
    val icon: String,
    val enabled: Boolean = true,
    val sound: UiSound = UiSound.Open,
    val action: () -> Unit,
)

private fun clockText(): String {
    val now = java.time.LocalTime.now()
    return String.format(java.util.Locale.ROOT, "%02d:%02d", now.hour, now.minute)
}

/** Top bar of the home screen: mode on the left, the apps' actions and the clock on the right. */
@Composable
fun HomeTopBar(theme: ConsoleThemeSpec, mode: String, actions: @Composable RowScope.() -> Unit = {}) {
    var time by remember { mutableStateOf(clockText()) }
    LaunchedEffect(Unit) {
        var last = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (nanos - last > 5_000_000_000L) {
                    last = nanos
                    time = clockText()
                }
            }
        }
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(theme.spacing)) {
        Text(mode, Modifier.background(theme.surface, theme.shape).padding(theme.spacing), color = Ink, style = theme.label)
        Spacer(Modifier.weight(1f))
        actions()
        Text(time, color = Ink, style = theme.label)
    }
}

/** One tab per console, like the colored folders of the Wii U menu. [counts] has the number of games per console (null = all). */
@Composable
fun ConsoleTabs(theme: ConsoleThemeSpec, selected: UiConsole?, counts: Map<UiConsole?, Int>,
    modifier: Modifier = Modifier, onSelect: (UiConsole?) -> Unit) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Row(Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (console in listOf<UiConsole?>(null) + UiConsole.entries) {
                val accent = consoleAccent(console)
                val active = console == selected
                var focused by remember { mutableStateOf(false) }
                Box(Modifier.weight(1f).onFocusChanged { focused = it.isFocused }.clip(theme.shape)
                    .background(if (active) accent else theme.surface.copy(alpha = .85f))
                    .border(if (focused) 3.dp else 1.dp, if (focused) Cyan else accent.copy(alpha = .35f), theme.shape)
                    .clickable {
                        UiSounds.move()
                        onSelect(console)
                    }.padding(vertical = 10.dp, horizontal = 4.dp), contentAlignment = Alignment.Center) {
                    Text("${console?.label ?: "Todas"} · ${counts[console] ?: 0}", color = if (active) Color.White else Ink,
                        style = theme.label, maxLines = 1, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

/** Game tile: cover, title and console badge. It grows when it has the focus (keyboard, gamepad or D-pad). */
@Composable
fun GameTile(theme: ConsoleThemeSpec, game: UiGame, cover: ImageBitmap?, enabled: Boolean,
    favorite: Boolean = false, onFavorite: (() -> Unit)? = null,
    sound: UiSound = UiSound.Confirm, onClick: () -> Unit) {
    val shape = theme.shape
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused && !UiPrefs.reduceMotion) 1.06f else 1f, label = "Escala")
    Column(Modifier.fillMaxWidth().aspectRatio(1f).padding(4.dp)
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .shadow(if (focused) 10.dp else 3.dp, shape)
        .clip(shape).background(theme.surface)
        .border(if (focused) 3.dp else 0.dp, if (focused) Cyan else Color.Transparent, shape)
        .onFocusChanged { focused = it.isFocused }
        .clickable(enabled = enabled, onClick = {
            UiSounds.play(sound)
            onClick()
        }).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            if (cover != null) Image(cover, null, Modifier.fillMaxSize())
            else Text(game.console.label, color = theme.accent, style = theme.label)
            Text(game.console.label, Modifier.align(Alignment.TopStart)
                .background(consoleAccent(game.console), RoundedCornerShape(6.dp)).padding(horizontal = 5.dp, vertical = 1.dp),
                                color = Color.White, fontSize = 10.sp)
            if (onFavorite != null) Text(if (favorite) "★" else "☆", Modifier.align(Alignment.TopEnd)
                .clickable {
                    UiSounds.move()
                    onFavorite()
                }.padding(4.dp),
                color = if (favorite) Color(0xFFFFB300) else theme.accent.copy(alpha = .7f), fontSize = 18.sp)
        }
        Text(game.title, color = Ink, style = theme.label, minLines = 2, maxLines = 2,
            textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis)
    }
}

/** Bottom dock of the home screen. The focused item is highlighted. */
@Composable
fun WiiDock(theme: ConsoleThemeSpec, items: List<DockItem>, maxWidth: Dp = 840.dp) {
    Box(Modifier.fillMaxWidth().padding(4.dp), contentAlignment = Alignment.Center) {
        Row(Modifier.widthIn(max = maxWidth).fillMaxWidth().clip(theme.shape)
            .background(theme.surface.copy(alpha = .82f)).border(1.dp, theme.accent.copy(alpha = .35f), theme.shape)) {
            items.forEach { item ->
                var focused by remember { mutableStateOf(false) }
                Column(Modifier.weight(1f).onFocusChanged { focused = it.isFocused }
                    .background(if (focused) theme.accent.copy(alpha = .18f) else Color.Transparent)
                    .clickable(enabled = item.enabled, onClick = {
                        UiSounds.play(item.sound)
                        item.action()
                    }).alpha(if (item.enabled) 1f else .45f).padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(item.icon, color = theme.accent, fontSize = 22.sp)
                    Text(item.label, color = Ink, style = theme.label, maxLines = 1)
                }
            }
        }
    }
}
