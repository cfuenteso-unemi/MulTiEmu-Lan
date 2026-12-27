package com.multiemulan.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

/** One button of a sheet or menu. [sound] null means the caller already plays one. */
data class SheetAction(
    val label: String,
    val icon: String = "▶",
    val enabled: Boolean = true,
    val sound: UiSound? = UiSound.Confirm,
    val onClick: () -> Unit,
)

@Composable
private fun SheetFrame(theme: ConsoleThemeSpec, alpha: Float, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = theme.shape, color = theme.surface.copy(alpha = alpha)) {
            NavTarget()
            Column(Modifier.widthIn(max = 460.dp).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
        }
    }
}

@Composable
internal fun SheetButton(theme: ConsoleThemeSpec, action: SheetAction, modifier: Modifier = Modifier) {
    var focused by remember { mutableStateOf(false) }
    Row(modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused }.clip(theme.shape)
        .background(theme.middle.copy(alpha = if (focused) .9f else .55f))
        .border(if (focused) 3.dp else 0.dp, if (focused) Cyan else Color.Transparent, theme.shape)
        .clickable(enabled = action.enabled, onClick = {
            action.sound?.let { UiSounds.play(it) }
            action.onClick()
        }).alpha(if (action.enabled) 1f else .45f).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(action.icon, color = theme.accent, fontSize = 20.sp)
        Text(action.label, color = Ink, style = theme.label)
    }
}

/** The buttons of a sheet; the first enabled one starts with the focus so the keyboard and gamepad work at once. */
@Composable
private fun ActionList(theme: ConsoleThemeSpec, actions: List<SheetAction>) {
    val first = remember { FocusRequester() }
    val firstIndex = actions.indexOfFirst { it.enabled }
    LaunchedEffect(Unit) { if (firstIndex >= 0) runCatching { first.requestFocus() } }
    actions.forEachIndexed { index, action ->
        SheetButton(theme, action, if (index == firstIndex) Modifier.focusRequester(first) else Modifier)
    }
}

/** Game page: cover, title, console, and what can be done with the game. [extra] goes between the header and the buttons. */
@Composable
fun GameSheet(theme: ConsoleThemeSpec, game: UiGame, cover: ImageBitmap?, notes: List<String> = emptyList(),
    actions: List<SheetAction>, onDismiss: () -> Unit, extra: @Composable ColumnScope.() -> Unit = {}) {
    SheetFrame(theme, 1f, onDismiss) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(112.dp).clip(RoundedCornerShape(12.dp)).background(Color.White), contentAlignment = Alignment.Center) {
                if (cover != null) Image(cover, null, Modifier.fillMaxSize())
                else Text(game.console.label, color = theme.accent, style = theme.label)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(game.title, color = Ink, style = MaterialTheme.typography.titleMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                Text(game.console.label, Modifier.background(consoleAccent(game.console), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp), color = Color.White, fontSize = 11.sp)
            }
        }
        notes.forEach { Text(it, color = Ink, style = theme.label) }
        LibraryUi.meta.summary(game.key)?.let { Text(it, color = Ink, style = theme.label) }
        extra()
        ActionList(theme, actions)
        val favorite = LibraryUi.meta.get(game.key).favorite
        SheetButton(theme, SheetAction(if (favorite) "Quitar de favoritos" else "Añadir a favoritos", if (favorite) "★" else "☆") {
            LibraryUi.meta.toggleFavorite(game.key)
        })
        SheetButton(theme, SheetAction("Cerrar", "✕", sound = UiSound.Back, onClick = onDismiss))
    }
}

/** In-game menu, the same in both apps. */
@Composable
fun HomeMenu(theme: ConsoleThemeSpec, title: String, info: List<String> = emptyList(), note: String? = null,
    actions: List<SheetAction>, onDismiss: () -> Unit) {
    SheetFrame(theme, .94f, onDismiss) {
        Text(title, color = Ink, style = MaterialTheme.typography.titleMedium)
        info.forEach { Text(it, color = Ink, style = theme.label) }
        ActionList(theme, actions)
        note?.let { Text(it, color = Ink, style = theme.label) }
    }
}
