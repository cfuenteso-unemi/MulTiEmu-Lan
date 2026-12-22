package com.multiemulan.app

import android.graphics.Bitmap
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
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
import java.util.concurrent.Executors
import kotlin.math.roundToInt

private val romImportThread = Executors.newSingleThreadExecutor { task -> Thread(task, "NES import") }

class MainActivity : ComponentActivity() {
    private var session: NesSession? = null
    private var game by mutableStateOf<GameOutput?>(null)
    private var resumed = false
    private var importing by mutableStateOf(false)
    private var importError by mutableStateOf<String?>(null)
    private var selection by mutableStateOf<ImportedRoms?>(null)
    private val pressed = mutableSetOf<NesButton>()
    private val selectRom = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) importRom(uri)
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
                        Button(
                            enabled = !importing && selection == null,
                            onClick = { selectRom.launch(arrayOf("*/*")) },
                        ) {
                            Text(if (importing) "Importando…" else "Elegir ROM de NES")
                        }
                        importError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        selection?.let { batch ->
                            AlertDialog(
                                onDismissRequest = ::discardSelection,
                                title = { Text("Elige una ROM") },
                                text = {
                                    LazyColumn(Modifier.heightIn(max = 280.dp)) {
                                        items(batch.options) { rom ->
                                            TextButton(
                                                onClick = { openRom(batch, rom) },
                                                modifier = Modifier.fillMaxWidth(),
                                            ) { Text(rom.name) }
                                        }
                                    }
                                },
                                confirmButton = {
                                    TextButton(onClick = ::discardSelection) { Text("Cancelar") }
                                },
                            )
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
        discardSelection()
        session?.stop()
        super.onDestroy()
    }

    private fun discardSelection() {
        val batch = selection ?: return
        selection = null
        romImportThread.execute(batch::discard)
    }

    private fun importRom(uri: Uri) {
        importing = true
        importError = null
        val app = applicationContext
        romImportThread.execute {
            val result = runCatching {
                val resolver = app.contentResolver
                val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                    ?.use { if (it.moveToFirst()) it.getString(0) else null }
                val source = resolver.openInputStream(uri)
                    ?: throw RomImportException("No se pudo abrir el archivo seleccionado.")
                source.use { NesRomImporter.import(it, name, File(app.cacheDir, "nes-import")) }
            }
            runOnUiThread {
                if (isDestroyed) {
                    result.getOrNull()?.let { romImportThread.execute(it::discard) }
                    return@runOnUiThread
                }
                importing = false
                result.onSuccess { batch ->
                    val single = batch.options.singleOrNull()
                    if (single == null) selection = batch else openRom(batch, single)
                }.onFailure { failure ->
                    Log.e("MulTiEmu", "Error al importar ROM", failure)
                    importError = (failure as? RomImportException)?.message ?: "No se pudo importar el archivo."
                }
            }
        }
    }

    private fun openRom(batch: ImportedRoms, rom: ImportedRom) {
        selection = null
        session?.stop()
        pressed.clear()
        val output = GameOutput(batch::discard)
        val app = applicationContext
        game = output
        session = FceummSession(app, output, !resumed, {
            try {
                val directory = File(app.noBackupFilesDir, "roms").apply { mkdirs() }
                val file = File(directory, "active.nes")
                val target = AtomicFile(file)
                val stream = target.startWrite()
                try {
                    rom.file.inputStream().use { it.copyTo(stream) }
                    target.finishWrite(stream)
                } catch (failure: Exception) {
                    target.failWrite(stream)
                    throw failure
                }
                file
            } finally {
                batch.discard()
            }
        }) { failure ->
            Log.e("MulTiEmu", "Error al ejecutar FCEUmm", failure)
            output.error = failure.message ?: "No se pudo ejecutar la ROM."
        }
    }
}

private class GameOutput(private val cleanup: () -> Unit) : NesOutput {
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
        try {
            audio?.release()
        } finally {
            audio = null
            cleanup()
        }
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
