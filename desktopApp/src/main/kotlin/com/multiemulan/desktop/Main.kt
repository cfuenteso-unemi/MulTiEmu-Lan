package com.multiemulan.desktop

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import kotlin.math.roundToInt

fun main() = application {
    val state = remember { DesktopState() }
    Window(
        onCloseRequest = {
            state.stop()
            exitApplication()
        },
        title = "MulTiEmu-Lan",
        onPreviewKeyEvent = state::onKey,
    ) {
        MaterialTheme { Screen(state, window) }
    }
}

private fun chooseRom(parent: Frame): File? {
    val dialog = FileDialog(parent, "Abrir ROM", FileDialog.LOAD)
    dialog.isVisible = true
    val name = dialog.file ?: return null
    return File(dialog.directory, name)
}

@Composable
private fun Screen(state: DesktopState, window: Frame) {
    Column(Modifier.fillMaxSize().background(Color(0xFF0D1117))) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { chooseRom(window)?.let(state::open) }, enabled = !state.busy) { Text("Abrir ROM") }
            Spacer(Modifier.width(12.dp))
            Text(state.status, color = Color.White)
        }
        Canvas(Modifier.fillMaxSize()) {
            val frame = state.frame ?: return@Canvas
            if (size.width <= 0f || size.height <= 0f) return@Canvas
            val ratio = frame.width.toFloat() / frame.height
            val height = minOf(size.width / ratio, size.height).roundToInt()
            val width = (height * ratio).roundToInt()
            drawImage(
                image = frame,
                dstSize = IntSize(width, height),
                dstOffset = IntOffset(((size.width - width) / 2).roundToInt(), ((size.height - height) / 2).roundToInt()),
                filterQuality = FilterQuality.None,
            )
        }
    }
}
