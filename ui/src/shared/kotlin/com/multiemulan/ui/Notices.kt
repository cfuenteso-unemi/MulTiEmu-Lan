package com.multiemulan.ui

import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** A short message that slides in from the top, like the notices of a console. [icon] "gamepad" draws a controller. */
data class Notice(val icon: String, val title: String, val text: String, val id: Long)

object UiNotices {
    /** The notice on screen, or null. */
    var current by mutableStateOf<Notice?>(null)

    /** The last one shown, kept while the notice slides out. */
    var last by mutableStateOf<Notice?>(null)

    private var counter = 0L

    @Synchronized
    fun show(icon: String, title: String, text: String = "") {
        val notice = Notice(icon, title, text, ++counter)
        last = notice
        current = notice
        UiSounds.play(UiSound.Confirm)
    }
}

/** Draws the current notice at the top center for about three and a half seconds. */
@Composable
fun NoticeHost(modifier: Modifier = Modifier) {
    val notice = UiNotices.current
    LaunchedEffect(notice?.id) {
        if (notice != null) {
            var start = -1L
            var done = false
            while (!done) {
                withFrameNanos { nanos ->
                    if (start < 0) start = nanos
                    if (nanos - start > 3_500_000_000L) {
                        if (UiNotices.current?.id == notice.id) UiNotices.current = null
                        done = true
                    }
                }
            }
        }
    }
    val progress by animateFloatAsState(if (notice != null) 1f else 0f,
        animationSpec = if (UiPrefs.reduceMotion) snap() else tween(280), label = "Aviso")
    val shown = UiNotices.last
    if (shown != null && progress > 0.01f) {
        val theme = consoleTheme(null)
        val glass = Brush.verticalGradient(listOf(Color.White.copy(alpha = .98f), Color.White.copy(alpha = .80f)))
        val rim = Brush.verticalGradient(listOf(Color.White, theme.accent.copy(alpha = .5f)))
        Row(modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(top = 12.dp)
            .graphicsLayer {
                translationY = -(1f - progress) * 140f
                alpha = progress
            }
            .shadow(10.dp, CircleShape).clip(CircleShape).background(glass).border(2.dp, rim, CircleShape)
            .padding(start = 10.dp, end = 22.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(theme.accent), contentAlignment = Alignment.Center) {
                if (shown.icon == "gamepad") GamepadIcon(Color.White, theme.accent)
                else Text(shown.icon, color = Color.White, fontSize = 20.sp)
            }
            Column {
                Text(shown.title, color = Ink, style = theme.label, fontWeight = FontWeight.Bold, maxLines = 1)
                if (shown.text.isNotEmpty()) Text(shown.text, color = Ink, fontSize = 12.sp, maxLines = 1)
            }
        }
    }
}
