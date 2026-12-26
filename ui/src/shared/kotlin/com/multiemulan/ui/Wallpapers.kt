package com.multiemulan.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.sin

/** Background of the home screens: waves, pearl or sky, as chosen in the settings. */
@Composable
fun Waves(theme: ConsoleThemeSpec) {
    when (UiPrefs.wallpaper) {
        1 -> PearlBackground(theme)
        2 -> SkyBackground()
        else -> WavesBackground(theme)
    }
}

/** Pearl white with a few big soft rings that drift slowly, tinted by the console. */
@Composable
fun PearlBackground(theme: ConsoleThemeSpec) {
    val phase by rememberInfiniteTransition(label = "Perla").animateFloat(
        0f, (2 * PI).toFloat(), infiniteRepeatable(tween(40_000, easing = LinearEasing)), label = "Fase")
    val rings = remember {
        listOf(floatArrayOf(.14f, .32f, .40f), floatArrayOf(.84f, .16f, .30f),
            floatArrayOf(.70f, .88f, .46f), floatArrayOf(.30f, .98f, .24f))
    }
    val tint = lerp(Color.White, theme.middle, .30f)
    Canvas(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.White, Color(0xFFF3F6F9), tint)))) {
        val unit = minOf(size.width, size.height)
        val drift = if (UiPrefs.reduceMotion) 0f else sin(phase) * unit * .015f
        for (ring in rings) {
            val center = Offset(size.width * ring[0] + drift, size.height * ring[1] - drift)
            val radius = unit * ring[2]
            drawCircle(Color.White.copy(alpha = .35f), radius, center)
            drawCircle(theme.accent.copy(alpha = .07f), radius, center, style = Stroke(radius * .16f))
            drawCircle(Color.White.copy(alpha = .6f), radius * .80f, center, style = Stroke(radius * .025f))
        }
    }
}

/** Blue sky with a sun, drifting clouds, a green meadow and bubbles that rise. Everything is drawn here, no image files. */
@Composable
fun SkyBackground() {
    val t by rememberInfiniteTransition(label = "Cielo").animateFloat(
        0f, 1f, infiniteRepeatable(tween(90_000, easing = LinearEasing)), label = "Tiempo")
    // x, start height, size, whole screens risen per loop
    val bubbles = remember {
        List(16) { i -> floatArrayOf(((i * 37) % 100) / 100f, ((i * 61) % 100) / 100f, .016f + (i % 5) * .007f, 3f + (i % 4)) }
    }
    val hill = remember { Path() }
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val time = if (UiPrefs.reduceMotion) 0f else t
        drawRect(Brush.verticalGradient(colors = listOf(Color(0xFF1E6FE0), Color(0xFF6FC3FF), Color(0xFFCDEFFF)), startY = 0f, endY = h * .72f))
        val sun = Offset(w * .78f, h * .14f)
        drawCircle(Brush.radialGradient(colors = listOf(Color.White, Color.White.copy(alpha = .35f), Color.Transparent),
            center = sun, radius = h * .45f), h * .45f, sun)
        for (cloud in 0 until 5) {
            val x = ((cloud * .23f + time * 1.3f * (1 + cloud % 3)) % 1.3f - .15f) * w
            val y = h * (.08f + .1f * (cloud % 3))
            val r = h * (.05f + .02f * (cloud % 2))
            for (puff in 0..3) {
                drawCircle(Color.White.copy(alpha = .7f), r * (1f - .12f * puff), Offset(x + puff * r * .9f, y + (puff % 2) * r * .25f))
            }
        }
        hill.reset()
        hill.moveTo(0f, h * .72f)
        hill.cubicTo(w * .3f, h * .66f, w * .6f, h * .78f, w, h * .70f)
        hill.lineTo(w, h)
        hill.lineTo(0f, h)
        hill.close()
        drawPath(hill, Brush.verticalGradient(colors = listOf(Color(0xFF7ED957), Color(0xFF2E9E3A)), startY = h * .66f, endY = h))
        val unit = minOf(w, h)
        for (bubble in bubbles) {
            val rise = (bubble[1] - time * bubble[3]) % 1f
            val center = Offset(bubble[0] * w, (if (rise < 0f) rise + 1f else rise) * h)
            val r = unit * bubble[2]
            drawCircle(Color.White.copy(alpha = .14f), r, center)
            drawCircle(Color.White.copy(alpha = .55f), r, center, style = Stroke(r * .08f))
            drawCircle(Color.White.copy(alpha = .8f), r * .18f, Offset(center.x - r * .4f, center.y - r * .4f))
        }
    }
}

/** Settings line that changes the background. */
@Composable
fun WallpaperSettings(theme: ConsoleThemeSpec) {
    val names = listOf("Ondas", "Perla", "Cielo")
    SheetButton(theme, SheetAction("Fondo · ${names[UiPrefs.wallpaper.coerceIn(0, 2)]}", "▨") {
        UiPrefs.wallpaper = (UiPrefs.wallpaper + 1) % 3
        UiPrefs.onChanged()
    })
}
