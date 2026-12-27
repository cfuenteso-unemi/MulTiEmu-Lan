package com.multiemulan.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
private fun AvatarBubble(theme: ConsoleThemeSpec, avatar: String) {
    Box(Modifier.size(40.dp).clip(CircleShape)
        .background(Brush.verticalGradient(listOf(Color.White, theme.surface)))
        .border(2.dp, theme.accent.copy(alpha = .6f), CircleShape), contentAlignment = Alignment.Center) {
        Text(avatar, color = theme.accent, style = theme.label)
    }
}

@Composable
private fun ModeChip(theme: ConsoleThemeSpec, mode: String) {
    Text(mode, Modifier.background(theme.surface, theme.shape).padding(horizontal = 10.dp, vertical = 6.dp),
        color = Ink, style = theme.label, maxLines = 1)
}

@Composable
private fun FilterChip(theme: ConsoleThemeSpec, text: String, open: Boolean, modifier: Modifier, onToggle: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Text(text, modifier.onFocusChanged { focused = it.isFocused }.clip(theme.shape)
        .background(if (open) theme.accent else theme.surface.copy(alpha = .85f))
        .border(if (focused) 3.dp else 1.dp, if (focused) Cyan else theme.accent.copy(alpha = .35f), theme.shape)
        .clickable {
            UiSounds.move()
            onToggle()
        }.padding(horizontal = 12.dp, vertical = 8.dp),
        color = if (open) Color.White else Ink, style = theme.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

/**
 * Top bar of the home screen. On a wide window it is one row: player, mode, active filter and the status capsule. On a narrow
 * one (a phone held upright) the filter moves to its own row and the capsule drops the battery percentage, so nothing is squeezed.
 */
@Composable
fun HomeTopBar(theme: ConsoleThemeSpec, mode: String, filterLabel: String, filtersOpen: Boolean,
    onToggleFilters: () -> Unit, avatar: String = "P1") {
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
    val chip = "$filterLabel ${if (filtersOpen) "▴" else "▾"}"
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= 560.dp) {
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AvatarBubble(theme, avatar)
                ModeChip(theme, mode)
                FilterChip(theme, chip, filtersOpen, Modifier.widthIn(max = 220.dp), onToggleFilters)
                Spacer(Modifier.weight(1f))
                StatusCapsule(theme, time)
            }
        } else {
            Column(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AvatarBubble(theme, avatar)
                    ModeChip(theme, mode)
                    Spacer(Modifier.weight(1f))
                    StatusCapsule(theme, time, compact = true)
                }
                FilterChip(theme, chip, filtersOpen, Modifier.widthIn(max = 320.dp), onToggleFilters)
            }
        }
    }
}
