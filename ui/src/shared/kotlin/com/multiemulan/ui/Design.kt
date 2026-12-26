package com.multiemulan.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

val Blue = Color(0xFF0095DA)
val Cyan = Color(0xFF2AE3FF)
val Ink = Color(0xFF3C4043)
private val pearl = Color(0xFFE2EFF2)
private val glass = Brush.verticalGradient(listOf(Color.White, Color.White, pearl))

/** Animated gradient with three slow waves, tinted by the console theme. */
@Composable
fun WavesBackground(theme: ConsoleThemeSpec) {
    val phase = rememberInfiniteTransition(label = "Ondas").animateFloat(
        0f, (2 * PI).toFloat(), infiniteRepeatable(tween(12000, easing = LinearEasing)), label = "Fase")
    val layers = remember { floatArrayOf(.25f, .48f, .68f) }
    val path = remember { Path() }
    Canvas(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(
        theme.top, theme.middle, theme.surface
    )))) {
        for (fraction in layers) {
            val y = size.height * fraction
            val swell = sin((if (UiPrefs.reduceMotion) 0f else phase.value) + fraction * 6) * size.height * .09f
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
fun GlassAction(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    sound: UiSound = UiSound.Confirm, content: @Composable RowScope.() -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Row(modifier.padding(2.dp).onFocusChanged { focused = it.isFocused }.clip(CircleShape)
        .background(glass).border(1.dp, if (focused) Cyan else pearl, CircleShape)
        .clickable(enabled = enabled, onClick = { UiSounds.play(sound); onClick() }).alpha(if (enabled) 1f else .45f)
        .padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically, content = content)
}

@Composable
fun Pill(label: String, click: () -> Unit) {
    Box(Modifier.clip(CircleShape).background(glass).border(2.dp, Cyan, CircleShape)
        .clickable(onClick = { UiSounds.play(UiSounds.forLabel(label)); click() }).padding(horizontal = 16.dp, vertical = 10.dp)) { Text(label, color = Ink) }
}

@Composable
fun PanelAction(theme: ConsoleThemeSpec, label: String, click: () -> Unit) {
    Surface(onClick = { UiSounds.play(UiSounds.forLabel(label)); click() }, modifier = Modifier.fillMaxWidth(), shape = theme.shape,
        color = theme.middle.copy(alpha = .55f), contentColor = Ink) {
        Text(label, Modifier.padding(14.dp), style = theme.label)
    }
}
