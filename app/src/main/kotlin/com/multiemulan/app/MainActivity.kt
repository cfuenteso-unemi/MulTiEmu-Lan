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
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.multiemulan.shared.FceummSession
import com.multiemulan.shared.Console
import com.multiemulan.shared.CoreSpec
import com.multiemulan.shared.CoreStore
import com.multiemulan.shared.InstalledCore
import com.multiemulan.shared.LanDiscovery
import com.multiemulan.shared.LanHost
import com.multiemulan.shared.LanRoom
import com.multiemulan.shared.LanSocket
import com.multiemulan.shared.NesLockstep
import com.multiemulan.shared.lanAddresses
import com.multiemulan.shared.NesButton
import com.multiemulan.shared.NesOutput
import com.multiemulan.shared.NesSession
import java.io.File
import java.io.IOException
import java.util.concurrent.Executors
import kotlin.math.roundToInt

private val romImportThread = Executors.newSingleThreadExecutor { task -> Thread(task, "NES import") }

private val coreManagerThread = Executors.newSingleThreadExecutor()

private val lanThread = Executors.newCachedThreadPool()

class MainActivity : ComponentActivity() {
    private val coreStore by lazy { CoreStore(applicationContext) }
    private var cores by mutableStateOf(emptyMap<CoreSpec, InstalledCore>())
    private var showCores by mutableStateOf(false)
    private var confirmCore by mutableStateOf<CoreSpec?>(null)
    private var managingCore by mutableStateOf(false)
    private var coreProgress by mutableStateOf<Int?>(null)
    private var coreError by mutableStateOf<String?>(null)
    private var flow by mutableStateOf(GameFlow())
    private val lan by lazy { LanDiscovery(applicationContext) }
    private val romDir by lazy { File(noBackupFilesDir, "roms") }
    private val lanPrefs by lazy { getSharedPreferences("lan", MODE_PRIVATE) }
    private var reconnectAvailable by mutableStateOf(false)
    private var rooms by mutableStateOf(emptyList<LanRoom>())
    private var showRooms by mutableStateOf(false)
    private var address by mutableStateOf("")
    private var lanStatus by mutableStateOf<String?>(null)
    private var lanError by mutableStateOf<String?>(null)
    private var pending by mutableStateOf<LanSocket?>(null)
    private var host: LanHost? = null
    private var player by mutableStateOf(1)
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
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(
            android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT
        ))
        val activeExtension = lanPrefs.getString("activeExtension", "nes")
        savedGame("active", activeExtension, lanPrefs.getString("activeName", null))?.let {
            flow = flow.select(it)
        }
        reconnectAvailable = lastLanGame() != null
        coreManagerThread.execute {
            val bundled = runCatching { coreStore.recordBundled(CoreSpec.FCEUMM) }.getOrNull()
            val snes = coreStore.installed(CoreSpec.SNES9X)
            runOnUiThread {
                cores = listOfNotNull(
                    bundled?.let { CoreSpec.FCEUMM to it },
                    snes?.let { CoreSpec.SNES9X to it },
                ).toMap()
            }
        }
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    Column(
                        Modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                enabled = !importing && !managingCore && selection == null && pending == null,
                                onClick = { selectRom.launch(arrayOf("*/*")) },
                            ) { Text(if (importing) "Importando…" else "Elegir ROM") }
                            TextButton(enabled = pending == null && !importing && selection == null,
                                onClick = { showCores = true }) { Text("Cores") }
                        }
                        if (showCores) CoreManager()
                        confirmCore?.let { core ->
                            AlertDialog(
                                onDismissRequest = { confirmCore = null },
                                title = { Text(core.title) },
                                text = { Text("Licencia no comercial. Se descargará del Buildbot oficial de Libretro para ${coreStore.abi} y se verificará su firma.") },
                                confirmButton = {
                                    TextButton(onClick = {
                                        confirmCore = null
                                        manageCore(core, remove = false)
                                    }) { Text("Aceptar y descargar") }
                                },
                                dismissButton = {
                                    TextButton(onClick = { confirmCore = null }) { Text("Cancelar") }
                                },
                            )
                        }
                        BackHandler(enabled = !showRooms && flow.mode != GameMode.MENU) {
                            if (pending != null) stopLan() else stopGame()
                        }
                        if (flow.mode == GameMode.LAN) {
                            Text("${flow.selected?.core?.console?.label} LAN · Jugador $player")
                        }
                        val menuGame = flow.menuGame
                        if (!importing && !managingCore && selection == null && pending == null) {
                            if (menuGame != null) {
                                Text("${menuGame.core.console.label} · ${menuGame.name}")
                                Button(onClick = { startLocal(menuGame) }) { Text("Jugar local") }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(onClick = { startLan(true, null) }) { Text("Crear sala LAN") }
                                    TextButton(onClick = ::browseLan) { Text("Unirme") }
                                }
                            }
                            if (reconnectAvailable && flow.mode == GameMode.MENU) {
                                TextButton(onClick = ::reconnectLan) { Text("Reconectar") }
                            }
                        }
                        if (pending != null) {
                            Row {
                                TextButton(onClick = ::stopLan) { Text("Salir de LAN") }
                                game?.let { output ->
                                    TextButton(onClick = { output.showMetrics = !output.showMetrics }) {
                                        Text(if (output.showMetrics) "Ocultar métricas" else "Ver métricas")
                                    }
                                }
                            }
                        } else if (flow.mode == GameMode.LOCAL) {
                            TextButton(onClick = ::stopGame) { Text("Volver al menú") }
                        }
                        lanStatus?.let { Text(it) }
                        lanError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        if (showRooms) {
                            AlertDialog(
                                onDismissRequest = ::stopBrowsing,
                                title = { Text("Salas en LAN") },
                                text = {
                                    Column {
                                        OutlinedTextField(
                                            value = address,
                                            onValueChange = { address = it.take(45) },
                                            singleLine = true,
                                            label = { Text("IP del host") },
                                        )
                                        if (rooms.isEmpty()) Text("Buscando salas en la red local…")
                                        LazyColumn(Modifier.heightIn(max = 160.dp)) {
                                            items(rooms) { room ->
                                                TextButton(
                                                    enabled = room.console == menuGame?.core?.console,
                                                    onClick = { startLan(false, room.address) },
                                                ) {
                                                    Text("${room.console?.label ?: "Versión anterior"} · ${room.name} · ${room.game}")
                                                }
                                            }
                                        }
                                        lanError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                                    }
                                },
                                confirmButton = {
                                    TextButton(
                                        enabled = validIp(address.trim()),
                                        onClick = { startLan(false, address.trim()) },
                                    ) { Text("Unirse por IP") }
                                },
                                dismissButton = {
                                    TextButton(onClick = ::stopBrowsing) { Text("Cerrar") }
                                },
                            )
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
                        Box(Modifier.weight(1f).fillMaxWidth()) {
                            NesVideo(current?.frame, Modifier.matchParentSize())
                            if (flow.mode == GameMode.LAN && current?.showMetrics == true) {
                                Text(current.metrics, Modifier.background(Color.Black), color = Color.White,
                                    style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                        if (current != null && current.error == null) {
                            NesControls(checkNotNull(flow.selected).core.console) { button, down ->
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

    @Composable
    private fun CoreManager() {
        val links = LocalUriHandler.current
        AlertDialog(
            onDismissRequest = { showCores = false },
            title = { Text("Gestor de cores") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CoreSpec.entries) { core ->
                        val info = cores[core]
                        Text("${core.console.label} · ${core.title}")
                        Text(core.architectures.joinToString())
                        TextButton(onClick = { links.openUri(core.licenseUrl) }) { Text(core.license) }
                        if (info != null) {
                            Text("Versión ${info.version}")
                            Text("SHA-256 ${info.sha256}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (core.bundled) {
                            Text(if (coreStore.abi in core.architectures) "Incluido en el APK" else "No disponible para ${coreStore.abi}")
                        } else {
                            Row {
                                TextButton(
                                    enabled = !managingCore && coreStore.abi in core.architectures,
                                    onClick = { confirmCore = core },
                                ) { Text(if (info == null) "Descargar" else "Actualizar") }
                                if (info != null) {
                                    TextButton(enabled = !managingCore, onClick = { manageCore(core, remove = true) }) {
                                        Text("Borrar")
                                    }
                                }
                            }
                        }
                    }
                    item {
                        if (managingCore) {
                            val percent = coreProgress
                            if (percent == null) LinearProgressIndicator(Modifier.fillMaxWidth())
                            else LinearProgressIndicator(progress = { percent / 100f }, modifier = Modifier.fillMaxWidth())
                            Text(percent?.let { "Descargando $it %" } ?: "Procesando core…")
                        }
                        coreError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCores = false }) { Text("Cerrar") } },
        )
    }

    private fun manageCore(core: CoreSpec, remove: Boolean) {
        if (managingCore) return
        stopLan()
        stopGame()
        managingCore = true
        coreProgress = null
        coreError = null
        coreManagerThread.execute {
            val result = runCatching {
                if (remove) {
                    coreStore.delete(core)
                    null
                } else coreStore.install(core) { percent -> runOnUiThread { coreProgress = percent } }
            }
            runOnUiThread {
                managingCore = false
                result.onSuccess { info ->
                    cores = if (info == null) cores - core else cores + (core to info)
                }.onFailure {
                    val cause = if (it is java.util.concurrent.ExecutionException) it.cause ?: it else it
                    coreError = cause.message ?: "No se pudo preparar el core."
                    Log.e("MulTiEmu", "Error en gestor de cores", it)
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

    override fun onStop() {
        if (showRooms || pending != null) stopLan()
        super.onStop()
    }

    override fun onDestroy() {
        discardSelection()
        stopLan()
        stopGame()
        super.onDestroy()
    }

    private fun browseLan() {
        val selected = flow.menuGame ?: return
        if (!ensureCore(selected)) return
        lanError = null
        rooms = emptyList()
        showRooms = true
        try {
            lan.browse({ rooms = it }, { lanError = it })
        } catch (failure: RuntimeException) {
            lanError = networkMessage(failure)
        }
    }

    private fun stopBrowsing() {
        showRooms = false
        rooms = emptyList()
        lan.stop()
    }

    private fun savedGame(prefix: String, extension: String?, name: String?): SelectedGame? {
        if (extension !in setOf("nes", "sfc", "smc")) return null
        val file = File(romDir, "$prefix.$extension")
        return if (file.isFile) SelectedGame(name ?: "ROM", file) else null
    }

    private fun lastLanGame(): SelectedGame? {
        if (!lanPrefs.contains("host")) return null
        return savedGame("last-lan", lanPrefs.getString("lastExtension", "nes"), lanPrefs.getString("game", null))
    }

    private fun reconnectLan() {
        val previous = lastLanGame() ?: return
        val isHost = lanPrefs.getBoolean("host", false)
        val remote = lanPrefs.getString("address", null)
        if (!isHost && remote == null) return
        if (!ensureCore(previous)) return
        stopLan()
        stopGame()
        flow = flow.select(previous)
        startLan(isHost, remote, reconnect = true)
    }

    private fun startLan(isHost: Boolean, remote: String?, reconnect: Boolean = false) {
        val selected = flow.menuGame ?: return
        if (!ensureCore(selected)) return
        stopBrowsing()
        lanError = null
        val socket = LanSocket()
        val listener = if (isHost) LanHost() else null
        pending = socket
        host = listener
        flow = flow.start(GameMode.CONNECTING)
        lanStatus = if (isHost) "Creando sala…" else "Conectando…"
        lanThread.execute {
            try {
                if (listener != null) {
                    listener.bind()
                    val ips = lanAddresses().ifBlank { "sin IPv4 local" }
                    runOnUiThread {
                        if (pending === socket) {
                            lanStatus = "${selected.core.console.label} · IP del host: $ips · Esperando jugador 2"
                            try {
                                lan.advertise(selected.core.console, selected.name) {
                                    if (pending === socket) lanError = it
                                }
                            } catch (_: RuntimeException) {
                                lanError = "No se pudo anunciar la sala. Usa la IP."
                            }
                        }
                    }
                    listener.server.use { socket.accept(it) }
                } else {
                    socket.connect(checkNotNull(remote))
                }
                runOnUiThread {
                    if (pending === socket) {
                        lan.stop()
                        startLanGame(socket, isHost, remote, selected, reconnect)
                    } else socket.close()
                }
            } catch (failure: Exception) {
                listener?.close()
                socket.close()
                runOnUiThread {
                    if (pending === socket) {
                        stopLan()
                        lanError = networkMessage(failure)
                    }
                }
            }
        }
    }

    private fun startLanGame(
        socket: LanSocket,
        isHost: Boolean,
        remote: String?,
        selected: SelectedGame,
        reconnect: Boolean,
    ) {
        flow = flow.connected()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        player = if (isHost) 1 else 2
        lanStatus = null
        val output = GameOutput("${selected.core.console.label} P$player") {}
        game = output
        @Suppress("DEPRECATION")
        val version = packageManager.getPackageInfo(packageName, 0).versionCode
        session = FceummSession(applicationContext, output, false, {
            if (!reconnect) {
                val extension = selected.file.extension
                val destination = File(romDir, "last-lan.$extension")
                if (selected.file != destination) selected.file.copyAtomicallyTo(destination)
                lanPrefs.edit().putBoolean("host", isHost).putString("address", remote)
                    .putString("game", selected.name).putString("lastExtension", extension).apply()
                runOnUiThread { reconnectAvailable = true }
            }
            selected.file
        }, NesLockstep(socket, isHost), version, selected.core) { failure ->
            runOnUiThread {
                if (pending === socket) {
                    stopLan()
                    lanError = networkMessage(failure)
                }
            }
        }
    }

    private fun stopLan() {
        val socket = pending
        val listener = host
        pending = null
        host = null
        stopBrowsing()
        listener?.close()
        socket?.close()
        if (flow.mode == GameMode.CONNECTING || flow.mode == GameMode.LAN) stopGame()
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        lanStatus = null
        lanError = null
    }

    private fun stopGame() {
        session?.stop()
        session = null
        game = null
        pressed.clear()
        flow = flow.exit()
    }

    private fun ensureCore(selected: SelectedGame): Boolean {
        val core = selected.core
        importError = when {
            coreStore.abi !in core.architectures -> "${core.title} no está disponible para ${coreStore.abi}."
            !core.bundled && cores[core] == null -> "Instala ${core.title} desde Cores."
            else -> null
        }
        if (importError == null) return true
        showCores = true
        return false
    }

    private fun startLocal(selected: SelectedGame) {
        if (!ensureCore(selected)) return
        lanError = null
        flow = flow.start(GameMode.LOCAL)
        val output = GameOutput {}
        game = output
        session = FceummSession(applicationContext, output, !resumed, { selected.file },
            coreSpec = selected.core) { failure ->
            Log.e("MulTiEmu", "Error al ejecutar ${selected.core.title}", failure)
            runOnUiThread {
                if (game === output) {
                    stopGame()
                    importError = failure.message ?: "No se pudo ejecutar la ROM."
                }
            }
        }
    }

    private fun validIp(value: String): Boolean {
        val parts = value.split('.')
        return parts.size == 4 && parts.all { (it.toIntOrNull() ?: -1) in 0..255 }
    }

    private fun networkMessage(failure: Throwable): String = when (failure) {
        is SecurityException -> "Android bloqueó el acceso a la red local. Revisa los permisos de la app en Ajustes."
        is IOException -> if (failure.message.orEmpty().contains("permission", ignoreCase = true) ||
            failure.message.orEmpty().contains("EPERM", ignoreCase = true)
        ) {
            "Android bloqueó el acceso a la red local. Revisa los permisos de la app en Ajustes."
        } else {
            "Se perdió la conexión o no se pudo abrir. Comprueba que ambos teléfonos estén en la misma red."
        }
        else -> failure.message ?: "No se pudo iniciar la partida LAN."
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
        stopLan()
        stopGame()
        importing = true
        romImportThread.execute {
            val result = runCatching {
                val extension = rom.file.extension
                val file = File(romDir, "active.$extension")
                rom.file.copyAtomicallyTo(file)
                lanPrefs.edit().putString("activeName", rom.name).putString("activeExtension", extension).apply()
                SelectedGame(rom.name, file)
            }
            batch.discard()
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                importing = false
                result.onSuccess { flow = flow.select(it) }.onFailure {
                    importError = "No se pudo guardar la ROM seleccionada."
                    Log.e("MulTiEmu", "Error al guardar ROM", it)
                }
            }
        }
    }
}

private fun File.copyAtomicallyTo(destination: File) {
    val target = AtomicFile(destination)
    val stream = target.startWrite()
    try {
        inputStream().use { it.copyTo(stream) }
        target.finishWrite(stream)
    } catch (failure: Exception) {
        target.failWrite(stream)
        throw failure
    }
}

private class GameOutput(private val lanLabel: String? = null, private val cleanup: () -> Unit) : NesOutput {
    var frame by mutableStateOf<ImageBitmap?>(null)
        private set
    var error by mutableStateOf<String?>(null)
    var showMetrics by mutableStateOf(false)
    var metrics by mutableStateOf("RTT — | Jitter — | D — | Underruns —")
        private set
    private var audio: AudioTrack? = null
    private var rttNanos = -1L
    private var jitterNanos = -1L
    private var saveNanos = 0L
    private var hashNanos = 0L
    private var framesPlayed = 0L
    private var windowWait = 0L
    private var maxWait = 0L
    private var partialWrites = 0L
    private var droppedSamples = 0L

    override fun onLanCheckpoint(rtt: Long, save: Long, hash: Long) {
        if (rttNanos >= 0) jitterNanos = kotlin.math.abs(rtt - rttNanos)
        rttNanos = rtt
        saveNanos = save
        hashNanos = hash
    }

    override fun onLanFrame(waitNanos: Long) {
        windowWait += waitNanos
        maxWait = maxOf(maxWait, waitNanos)
        framesPlayed++
        if (framesPlayed % 60 != 0L) return
        fun ms(ns: Long) = "%.2f".format(java.util.Locale.ROOT, ns / 1e6)
        val jitter = if (jitterNanos < 0) "—" else ms(jitterNanos)
        val underruns = audio?.underrunCount ?: 0
        metrics = "RTT ${ms(rttNanos)} | Jitter $jitter | D ${ms(windowWait / 60)} | Underruns $underruns"
        android.util.Log.i("LanMetrics", "$lanLabel frame=$framesPlayed $metrics (ms) " +
            "waitMaxMs=${ms(maxWait)} saveMs=${ms(saveNanos)} sha256Ms=${ms(hashNanos)} " +
            "partialWrites=$partialWrites droppedSamples=$droppedSamples")
        windowWait = 0
        maxWait = 0
    }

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
        if (lanLabel != null && written != null && written in 0 until frames * 2) {
            partialWrites++
            droppedSamples += frames * 2 - written
        }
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
private fun NesControls(console: Console, onButton: (NesButton, Boolean) -> Unit) {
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
            if (console == Console.SNES) {
                Row {
                    PadButton(NesButton.L, "L", onButton)
                    PadButton(NesButton.R, "R", onButton)
                }
                Row {
                    PadButton(NesButton.Y, "Y", onButton)
                    PadButton(NesButton.X, "X", onButton)
                }
            }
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
