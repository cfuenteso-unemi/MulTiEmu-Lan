package com.multiemulan.app

import android.content.Context
import android.graphics.Bitmap
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.net.Uri
import android.os.Bundle
import android.util.AtomicFile
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.multiemulan.shared.FceummSession
import com.multiemulan.shared.NesButton
import com.multiemulan.shared.NesOutput
import com.multiemulan.shared.NesSession
import java.io.File
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    private var session: NesSession? = null
    private var game by mutableStateOf<GameOutput?>(null)
    private var resumed = false
    private val pressed = mutableSetOf<NesButton>()
    private val selectRom = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) openRom(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    Column(
                        Modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Button(onClick = { selectRom.launch(arrayOf("*/*")) }) {
                            Text("Elegir ROM de NES")
                        }
                        val current = game
                        current?.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        NesVideo(current?.frame, Modifier.weight(1f).fillMaxWidth())
                        if (current != null && current.error == null) {
                            NesControls { button, down ->
                                if (game === current) {
                                    if (down) pressed.add(button) else pressed.remove(button)
                                    session?.setButtons(pressed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        resumed = true
        session?.setPaused(false)
    }

    override fun onPause() {
        resumed = false
        pressed.clear()
        session?.setButtons(emptySet())
        session?.setPaused(true)
        super.onPause()
    }

    override fun onDestroy() {
        session?.stop()
        super.onDestroy()
    }

    private fun openRom(uri: Uri) {
        session?.stop()
        pressed.clear()
        val output = GameOutput()
        val app = applicationContext
        game = output
        session = FceummSession(app, output, !resumed, { copyRom(app, uri) }) { failure ->
            Log.e("MulTiEmu", "Error al ejecutar FCEUmm", failure)
            output.error = failure.message ?: "No se pudo ejecutar la ROM."
        }
    }
}

private fun copyRom(context: Context, uri: Uri): File {
    val directory = File(context.noBackupFilesDir, "roms").apply { mkdirs() }
    val file = File(directory, "active.nes")
    val target = AtomicFile(file)
    val source = checkNotNull(context.contentResolver.openInputStream(uri)) {
        "No se pudo abrir el archivo seleccionado."
    }
    source.buffered().use { input ->
        val header = byteArrayOf(0x4e, 0x45, 0x53, 0x1a)
        require(header.all { input.read() == it.toInt() }) { "Selecciona una ROM NES con cabecera iNES." }
        val output = target.startWrite()
        try {
            output.write(header)
            input.copyTo(output)
            target.finishWrite(output)
        } catch (failure: Exception) {
            target.failWrite(output)
            throw failure
        }
    }
    return file
}

private class GameOutput : NesOutput {
    var frame by mutableStateOf<ImageBitmap?>(null)
        private set
    var error by mutableStateOf<String?>(null)
    private var audio: AudioTrack? = null

    override fun onVideo(width: Int, height: Int, argb: IntArray) {
        frame = Bitmap.createBitmap(argb, width, height, Bitmap.Config.ARGB_8888).asImageBitmap()
    }

    override fun onAudioStart(sampleRate: Int) {
        val channels = AudioFormat.CHANNEL_OUT_STEREO
        val encoding = AudioFormat.ENCODING_PCM_16BIT
        val minimum = AudioTrack.getMinBufferSize(sampleRate, channels, encoding)
        check(minimum > 0) { "Frecuencia de audio no admitida: $sampleRate Hz." }
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder().setSampleRate(sampleRate)
                    .setChannelMask(channels).setEncoding(encoding).build()
            )
            .setBufferSizeInBytes(maxOf(minimum, sampleRate * 4 / 10))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        audio = track
        track.play()
    }

    override fun onAudio(samples: ShortArray, frames: Int) {
        val written = audio?.write(samples, 0, frames * 2, AudioTrack.WRITE_NON_BLOCKING)
        check(written == null || written >= 0) { "Error de reproducción de audio ($written)." }
    }

    override fun onPause() {
        audio?.pause()
        audio?.flush()
    }

    override fun onResume() {
        audio?.play()
    }

    override fun onClosed() {
        audio?.release()
        audio = null
    }
}

@Composable
private fun NesVideo(frame: ImageBitmap?, modifier: Modifier) {
    Canvas(modifier.background(Color.Black)) {
        if (frame != null) {
            val scale = minOf(size.width / frame.width, size.height / frame.height)
            val width = (frame.width * scale).roundToInt()
            val height = (frame.height * scale).roundToInt()
            drawImage(
                image = frame,
                dstSize = IntSize(width, height),
                dstOffset = IntOffset(
                    ((size.width - width) / 2).roundToInt(),
                    ((size.height - height) / 2).roundToInt()
                ),
                filterQuality = FilterQuality.None,
            )
        }
    }
}

@Composable
private fun NesControls(onButton: (NesButton, Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            PadButton(NesButton.UP, "↑", onButton)
            Row {
                PadButton(NesButton.LEFT, "←", onButton)
                PadButton(NesButton.DOWN, "↓", onButton)
                PadButton(NesButton.RIGHT, "→", onButton)
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row {
                PadButton(NesButton.B, "B", onButton)
                PadButton(NesButton.A, "A", onButton)
            }
            Row {
                PadButton(NesButton.SELECT, "Select", onButton)
                PadButton(NesButton.START, "Start", onButton)
            }
        }
    }
}

@Composable
private fun PadButton(button: NesButton, label: String, onButton: (NesButton, Boolean) -> Unit) {
    var held by androidx.compose.runtime.remember { mutableStateOf(false) }
    val currentCallback by androidx.compose.runtime.rememberUpdatedState(onButton)
    Surface(
        modifier = Modifier.padding(2.dp).sizeIn(minWidth = 44.dp, minHeight = 44.dp)
            .pointerInput(button) {
                try {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val down = event.changes.any { it.pressed }
                            if (down != held) {
                                held = down
                                currentCallback(button, down)
                            }
                            event.changes.forEach { it.consume() }
                        }
                    }
                } finally {
                    if (held) {
                        held = false
                        currentCallback(button, false)
                    }
                }
            },
        shape = MaterialTheme.shapes.medium,
        color = if (held) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Box(Modifier.padding(horizontal = 4.dp), contentAlignment = Alignment.Center) {
            Text(label)
        }
    }
}
