package com.multiemulan.app

import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import android.view.KeyEvent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.*
import com.multiemulan.shared.ConsoleFiles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
import com.multiemulan.shared.lan.core.LanDiscovery
import com.multiemulan.shared.lan.core.LanHost
import com.multiemulan.shared.lan.core.LanRoom
import com.multiemulan.shared.lan.core.LanSocket
import com.multiemulan.shared.lan.gba.GbaLink
import com.multiemulan.shared.lan.snes.NesLockstep
import com.multiemulan.shared.lan.core.lanAddresses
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
    private var tree by mutableStateOf<Uri?>(null)
    private var downloadArt by mutableStateOf(true)
    private var coversVersion by mutableIntStateOf(0)
    private var suppressDownload by mutableStateOf(false)
    private var storageMessage by mutableStateOf<String?>(null)
    private val chooseTree = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) coreManagerThread.execute {
            runCatching {
                contentResolver.takePersistableUriPermission(uri, ConsoleFiles.FLAGS)
                Console.entries.forEach { ConsoleFiles(applicationContext, uri, it).initialize() }
            }.onSuccess {
                val previous = tree
                lanPrefs.edit().putString("tree", uri.toString()).apply()
                if (previous != null && previous != uri) runCatching {
                    contentResolver.releasePersistableUriPermission(previous, ConsoleFiles.FLAGS)
                }
                runOnUiThread { tree = uri; refreshLibrary(); storageMessage = "Carpeta preparada." }
            }.onFailure {
                if (uri != tree) runCatching { contentResolver.releasePersistableUriPermission(uri, ConsoleFiles.FLAGS) }
                runOnUiThread { storageMessage = "No se pudo preparar la carpeta: ${it.message}" }
            }
        }
    }

    private val library by lazy { RomLibrary(applicationContext) }
    private var libraryGames by mutableStateOf(emptyList<LibraryGame>())
    private var artStatus by mutableStateOf<String?>(null)
    private var downloading by mutableStateOf(false)

    private fun setLibraryFilter(console: Console?) {
        filter = console
        lanPrefs.edit().putString("libraryFilter", console?.name).apply()
    }

    private fun refreshLibrary() {
        val root = tree
        romImportThread.execute {
            val result = runCatching {
                if (!lanPrefs.getBoolean("libraryMigrated", false)) {
                    savedGame("active", lanPrefs.getString("activeExtension", "nes"), lanPrefs.getString("activeName", null))
                        ?.let(library::keep)
                    lastLanGame()?.let(library::keep)
                    // v0.10.0 kept one active slot per extension and only one display name.
                    romDir.listFiles().orEmpty().filter { it.nameWithoutExtension == "active" &&
                        it.extension in setOf("nes", "sfc", "smc", "gba") &&
                        it.extension != lanPrefs.getString("activeExtension", "nes")
                    }.forEach { library.keep(SelectedGame("ROM anterior.${it.extension}", it)) }
                    lanPrefs.edit().putBoolean("libraryMigrated", true).apply()
                }
                library.scan(root) { message -> runOnUiThread { storageMessage = message } }
            }
            runOnUiThread {
                if (!isDestroyed && root == tree) result.onSuccess { libraryGames = it }
                    .onFailure { storageMessage = it.message }
            }
        }
    }

    private fun rememberGame(selected: SelectedGame) {
        flow = flow.select(selected)
        lanPrefs.edit().putString("libraryPath", selected.file.absolutePath).apply()
    }

    private fun openLibrary(entry: LibraryGame) {
        val root = tree
        importing = true
        importError = null
        romImportThread.execute {
            val result = runCatching { library.open(entry, root) }
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                importing = false
                result.onSuccess {
                    rememberGame(it)
                    startLocal(it)
                }.onFailure { importError = it.message }
            }
        }
    }

    private fun cover(entry: LibraryGame, root: Uri?, download: Boolean): Bitmap? =
        BoxArt.load(entry, ConsoleFiles(applicationContext, root, entry.console),
            ConsoleFiles(applicationContext, null, entry.console), download)

    private fun downloadCovers(entries: List<LibraryGame>) {
        if (downloading) return
        val root = tree
        downloading = true
        artStatus = "Descargando portadas…"
        coreManagerThread.execute {
            var found = 0
            var missing = 0
            var errors = 0
            var diskErrors = 0
            var detail = ""
            for ((index, entry) in entries.withIndex()) {
                if (isDestroyed) return@execute
                runOnUiThread { artStatus = "Descargando · ${index + 1}/${entries.size} · ${entry.name}" }
                try {
                    if (cover(entry, root, true) == null) missing++ else found++
                } catch (failure: CoverStorageException) {
                    diskErrors++
                    detail = failure.localizedMessage.orEmpty()
                } catch (failure: Exception) {
                    errors++
                    detail = failure.localizedMessage.orEmpty()
                }
            }
            runOnUiThread {
                downloading = false
                coversVersion++
                artStatus = "Encontradas: $found · No encontradas: $missing" +
                    (if (errors > 0) " · Error de red: $errors" else "") +
                    (if (diskErrors > 0) " · Error de almacenamiento: $diskErrors" else "") +
                    (if (detail.isNotBlank()) " ($detail)" else "")
            }
        }
    }

    private fun clearCovers() {
        val root = tree
        suppressDownload = true
        coreManagerThread.execute {
            runCatching {
                for (location in listOf(null, root).distinct()) for (console in Console.entries)
                    BoxArt.clear(ConsoleFiles(applicationContext, location, console))
            }.onSuccess { runOnUiThread { coversVersion++; storageMessage = "Caché de portadas vacía." } }
                .onFailure { runOnUiThread { storageMessage = it.message } }
        }
    }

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
        tree = lanPrefs.getString("tree", null)?.let(Uri::parse)
        downloadArt = lanPrefs.getBoolean("downloadArt", true)
        val activeExtension = lanPrefs.getString("activeExtension", "nes")
        savedGame("active", activeExtension, lanPrefs.getString("activeName", null))?.let {
            flow = flow.select(it)
        }
        lanPrefs.getString("libraryPath", null)?.let(::File)?.takeIf { it.isFile }?.let {
            flow = flow.select(SelectedGame(it.name, it))
        }
        filter = Console.entries.find { it.name == lanPrefs.getString("libraryFilter", null) }
        reconnectAvailable = lastLanGame() != null
        coreManagerThread.execute {
            val bundled = runCatching { coreStore.recordBundled(CoreSpec.FCEUMM) }.getOrNull()
            val gba = coreStore.installed(CoreSpec.MGBA)
            val snes = coreStore.installed(CoreSpec.SNES9X)
            runOnUiThread {
                cores = listOfNotNull(
                    bundled?.let { CoreSpec.FCEUMM to it },
                    gba?.let { CoreSpec.MGBA to it },
                    snes?.let { CoreSpec.SNES9X to it },
                ).toMap()
            }
        }
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Blue, surface = Color.White,
                onSurface = Ink, secondary = Blue, surfaceContainerHigh = Color.White)) {
                val output = game
                if (output != null) PlayScreen(output) else BoxWithConstraints(Modifier.fillMaxSize()) {
                    Waves()
                    val ready = !importing && !managingCore && selection == null && pending == null
                    val pick = { selectRom.launch(arrayOf("*/*")) }
                    val location = tree
                    val messageHeight = maxHeight * .25f
                    val games = libraryGames.filter { filter == null || it.console == filter }
                    Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                        LibraryHeader(filter, games.size, ready, downloading, ::setLibraryFilter,
                            { showCores = true }, { downloadCovers(games) })
                        val suffix = filter?.label?.let { " $it" }.orEmpty()
                        Text((if (tree != null) "Carpeta preparada" else "Biblioteca local") +
                            " · ${games.size} juegos$suffix", Modifier.align(Alignment.CenterHorizontally))
                        artStatus?.let { Text(it, Modifier.align(Alignment.CenterHorizontally)) }
                        androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                            columns = androidx.compose.foundation.lazy.grid.GridCells.Adaptive(116.dp),
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            contentPadding = PaddingValues(8.dp)
                        ) {
                            items(games.size, key = { "${games[it].console}/${games[it].name}" }) { index ->
                                val entry = games[index]
                                val auto = downloadArt && !suppressDownload
                                val bitmap by produceState<ImageBitmap?>(null, entry, location, coversVersion to auto) {
                                    value = withContext(Dispatchers.IO) {
                                        runCatching { cover(entry, location, auto)?.asImageBitmap() }.getOrNull()
                                    }
                                }
                                LibraryCard(entry, bitmap, ready) { openLibrary(entry) }
                            }
                        }
                    Column(Modifier.fillMaxWidth().heightIn(max = messageHeight).verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        if (tree == null) GlassAction(onClick = { chooseTree.launch(null) }) { Text("Elegir carpeta de emuladores") }
                        storageMessage?.let { Text(it) }
                        if (settings) SettingsDialog(false) { settings = false }
                        if (lanMenuOpen) AlertDialog(shape = RoundedCornerShape(32.dp), containerColor = Color.White, onDismissRequest = { lanMenuOpen = false },
                            title = { Text("Sala LAN") }, text = { Text(flow.selected?.name.orEmpty()) },
                            confirmButton = { Pill("Crear sala P1") { lanMenuOpen = false; startLan(true, null) } },
                            dismissButton = { Pill("Unirse P2") { lanMenuOpen = false; browseLan() } })
                        if (showCores) CoreManager()
                        confirmCore?.let { core ->
                            AlertDialog(
            shape = RoundedCornerShape(32.dp), containerColor = Color.White,
                                onDismissRequest = { confirmCore = null },
                                title = { Text(core.title) },
                                text = { Text("${core.license}. Se descargará del Buildbot oficial de Libretro para ${coreStore.abi} y se verificará su firma.") },
                                confirmButton = {
                                    GlassAction(onClick = {
                                        confirmCore = null
                                        manageCore(core, remove = false)
                                    }) { Text("Aceptar y descargar") }
                                },
                                dismissButton = {
                                    GlassAction(onClick = { confirmCore = null }) { Text("Cancelar") }
                                },
                            )
                        }
                        BackHandler(enabled = !showRooms && flow.mode != GameMode.MENU) {
                            if (pending != null) stopLan() else stopGame()
                        }
                        val menuGame = flow.menuGame
                        if (ready && reconnectAvailable && flow.mode == GameMode.MENU) {
                                GlassAction(onClick = ::reconnectLan) { Text("Reconectar") }
                        }
                        if (pending != null) {
                            Pill("Salir de LAN", ::stopLan)
                        }
                        lanStatus?.let { Text(it) }
                        lanError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        if (showRooms) {
                            AlertDialog(
            shape = RoundedCornerShape(32.dp), containerColor = Color.White,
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
                                                GlassAction(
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
                                    GlassAction(
                                        enabled = validIp(address.trim()),
                                        onClick = { startLan(false, address.trim()) },
                                    ) { Text("Unirse por IP") }
                                },
                                dismissButton = {
                                    GlassAction(onClick = ::stopBrowsing) { Text("Cerrar") }
                                },
                            )
                        }
                        importError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        selection?.let { batch ->
                            AlertDialog(
            shape = RoundedCornerShape(32.dp), containerColor = Color.White,
                                onDismissRequest = ::discardSelection,
                                title = { Text("Elige una ROM") },
                                text = {
                                    LazyColumn(Modifier.heightIn(max = 280.dp)) {
                                        items(batch.options) { rom ->
                                            GlassAction(
                                                onClick = { openRom(batch, rom) },
                                                modifier = Modifier.fillMaxWidth(),
                                            ) { Text(rom.name) }
                                        }
                                    }
                                },
                                confirmButton = {
                                    GlassAction(onClick = ::discardSelection) { Text("Cancelar") }
                                },
                            )
                        }
                    }
                    HomeDock(ready, ::lanMenu, pick, { if (flow.menuGame == null) pick() else browseLan() }, { settings = true })
                    }
                }
            }
        }
    }

    @Composable
    private fun CoreManager() {
        val links = LocalUriHandler.current
        AlertDialog(
            shape = RoundedCornerShape(32.dp), containerColor = Color.White,
            onDismissRequest = { showCores = false },
            title = { Text("Gestor de cores") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CoreSpec.entries) { core ->
                        val info = cores[core]
                        Text("${core.console.label} · ${core.title}")
                        Text(core.architectures.joinToString())
                        GlassAction(onClick = { links.openUri(core.licenseUrl) }) { Text(core.license) }
                        if (info != null) {
                            Text("Versión ${info.version}")
                            Text("SHA-256 ${info.sha256}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (core.bundled) {
                            Text(if (coreStore.abi in core.architectures) "Incluido en el APK" else "No disponible para ${coreStore.abi}")
                        } else {
                            Row {
                                GlassAction(
                                    enabled = !managingCore && coreStore.abi in core.architectures,
                                    onClick = { confirmCore = core },
                                ) { Text(if (info == null) "Descargar" else "Actualizar") }
                                if (info != null) {
                                    GlassAction(enabled = !managingCore, onClick = { manageCore(core, remove = true) }) {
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
            confirmButton = { GlassAction(onClick = { showCores = false }) { Text("Cerrar") } },
        )
    }

    private var quick by mutableStateOf(false)
    private var settings by mutableStateOf(false)
    private var lanMenuOpen by mutableStateOf(false)
    private val profiles by lazy { Console.entries.associateWith { CoreProfile(it, lanPrefs) } }
    private var filter by mutableStateOf<Console?>(null)
    private val currentProfile get() = profiles.getValue(
        (if (game == null) filter else null) ?: flow.selected?.core?.console ?: Console.NES
    )
    private var metrics by mutableStateOf(false)
    private val keys = mutableMapOf<Int, NesButton>()
    private fun lanMenu() {
        if (flow.menuGame == null) selectRom.launch(arrayOf("*/*")) else lanMenuOpen = true
    }

    private fun inputs() { session?.setButtons(pressed + keys.values) }
    private fun clearInputs() { keys.clear(); pressed.clear(); session?.clearButtons() }
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) clearInputs()
    }

    private fun menu(open: Boolean) {
        clearInputs()
        quick = open
        if (flow.mode == GameMode.LOCAL) session?.setPaused(open || !resumed)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (!resumed || !hasWindowFocus() || game == null || currentFocus is android.widget.EditText) return super.dispatchKeyEvent(event)
        val down = event.action == KeyEvent.ACTION_DOWN
        if (!down && event.action != KeyEvent.ACTION_UP) return super.dispatchKeyEvent(event)
        if (event.keyCode == KeyEvent.KEYCODE_ESCAPE) {
            if (down && event.repeatCount == 0) menu(!quick)
            return true
        }
        if (quick || settings) return super.dispatchKeyEvent(event)
        val button = currentProfile.button(event.keyCode) ?: return super.dispatchKeyEvent(event)
        if (!down || event.repeatCount == 0) {
            if (down) keys[event.keyCode] = button else keys.remove(event.keyCode)
            inputs()
        }
        return true
    }

    @Composable
    private fun PlayScreen(output: GameOutput) {
        DisposableEffect(Unit) {
            val bars = WindowCompat.getInsetsController(window, window.decorView)
            bars.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            bars.hide(WindowInsetsCompat.Type.systemBars())
            onDispose { bars.show(WindowInsetsCompat.Type.systemBars()) }
        }
        val profile = currentProfile
        DisposableEffect(profile.value("orientation")) {
            val previous = requestedOrientation
            requestedOrientation = listOf(-1, 6, 7)[profile.value("orientation")]
            onDispose { requestedOrientation = previous }
        }
        BackHandler { menu(!quick) }
        BoxWithConstraints(Modifier.fillMaxSize().background(Color(0xFF0D1117))) {
            val landscape = maxWidth > maxHeight
            val controlsHeight = minOf(220.dp, maxHeight * (if (landscape) .74f else .45f))
            NesVideo(output.frame, profile, Modifier.fillMaxSize().padding(bottom = if (landscape) 0.dp else controlsHeight))
            Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                if (!quick) Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(controlsHeight)
                    .graphicsLayer { alpha = profile.value("opacity", 78) / 100f }) {
                    Controller(profile.console, profile.value("size", 100) / 100f) { button, down ->
                        if (down) pressed.add(button) else pressed.remove(button)
                        inputs()
                    }
                }
                TextButton(onClick = { menu(true) }, modifier = Modifier.align(Alignment.TopEnd)
                    .semantics { contentDescription = "Menú de juego" }.size(48.dp).padding(2.dp).background(Ink.copy(alpha=.65f), CircleShape).border(1.dp, Cyan, CircleShape)) {
                    Text("Ⅱ", color = Color.White)
                }
                if (metrics && flow.mode == GameMode.LAN) Text(output.metrics, Modifier.padding(end=72.dp)
                    .background(Color.White.copy(alpha=.88f), CircleShape).padding(horizontal=8.dp),
                    style=MaterialTheme.typography.labelSmall)
            }
        }
        if (quick) SettingsDialog(true) { menu(false) }
    }

    @Composable
    private fun SettingsDialog(inGame: Boolean, dismiss: () -> Unit) {
        androidx.compose.ui.window.Dialog(onDismissRequest = dismiss,
            properties = androidx.compose.ui.window.DialogProperties(decorFitsSystemWindows = false)) {
            val focus = remember { FocusRequester() }
            LaunchedEffect(Unit) { focus.requestFocus() }
            Surface(shape=RoundedCornerShape(32.dp), color=Color.White,
                modifier=Modifier.onPreviewKeyEvent { event ->
                    if (event.nativeKeyEvent.keyCode != KeyEvent.KEYCODE_ESCAPE) false else {
                        if (event.nativeKeyEvent.action == KeyEvent.ACTION_DOWN && event.nativeKeyEvent.repeatCount == 0) dismiss()
                        true
                    }
                }.focusRequester(focus).focusable()) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    val profile = currentProfile
                    Text("Ajustes · ${profile.console.label}", style=MaterialTheme.typography.titleLarge)
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("Ver métricas", Modifier.weight(1f))
                        Switch(metrics, { metrics = it })
                    }
                    if (!inGame) Row { Console.entries.forEach { c -> GlassAction({ setLibraryFilter(c) }) { Text(c.label) } } }
                    Text("Opacidad de controles · ${profile.value("opacity", 78)} %")
                    Slider(profile.value("opacity", 78).toFloat(), { profile.set("opacity", it.roundToInt()) }, valueRange=20f..100f)
                    Text("Tamaño de controles · ${profile.value("size", 100)} %")
                    Slider(profile.value("size", 100).toFloat(), { profile.set("size", it.roundToInt()) }, valueRange=65f..125f)
                    ProfileChoice(profile, "aspect", "Proporción", listOf("Nativa", "4:3", "3:2"))
                    ProfileChoice(profile, "orientation", "Orientación", listOf("Automática", "Horizontal", "Vertical"))
                    ProfileChoice(profile, "filter", "Filtro", listOf("Píxel", "Suave"))
                    ProfileChoice(profile, "swap", "Teclas J/K", listOf("B/A", "A/B"))
                    ProfileChoice(profile, "mute", "Audio", listOf("PCM estéreo", "Silencio"))
                    val rates = listOf(0, 48000, 44100)
                    val rate = profile.value("sampleRate")
                    Pill("Frecuencia al iniciar · " + (if (rate == 0) "Del core" else "$rate Hz")) {
                        profile.set("sampleRate", rates[(rates.indexOf(rate) + 1) % rates.size])
                    }
                    Text("emulators/${profile.console.name.lowercase()}/ · bios/")
                    if (!inGame) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Descargar portadas", Modifier.weight(1f))
                            Switch(downloadArt, {
                                downloadArt = it
                                suppressDownload = false
                                lanPrefs.edit().putBoolean("downloadArt", it).apply()
                            })
                        }
                        Pill("Limpiar caché de portadas", ::clearCovers)
                        Pill("Carpeta base de emuladores") { chooseTree.launch(tree) }
                        tree?.let { Text(Uri.decode(it.lastPathSegment.orEmpty())) }
                    } else if (flow.mode == GameMode.LOCAL) {
                        Pill("Guardar partida") { session?.requestState(false) }
                        Pill("Cargar estado") { session?.requestState(true) }
                    }
                    storageMessage?.let { Text(it) }
                    Pill(if (inGame) "Continuar" else "Volver", dismiss)
                    if (inGame) {
                        GlassAction(onClick={ stopLan(); stopGame(); selectRom.launch(arrayOf("*/*")) }) { Text("Cambiar ROM") }
                        GlassAction(onClick={ stopLan(); stopGame() }) {
                            Text(if (flow.mode == GameMode.LAN) "Salir de la sala" else "Volver al menú")
                        }
                    }
                }
            }
        }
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
        refreshLibrary()
        session?.setPaused(quick && flow.mode == GameMode.LOCAL)
    }

    override fun onPause() {
        resumed = false
        clearInputs()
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
            lan.browse(selected.core.console, { rooms = it }, { lanError = it })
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
        if (extension !in setOf("nes", "sfc", "smc", "gba")) return null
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
                if (selected.core.console == Console.GBA) {
                    val link = GbaLink(socket, isHost)
                    link.handshake()
                    // Probe the serial queues before reporting the missing native SIO bridge.
                    val localWord = if (isHost) 0x5031 else 0x5032
                    val peerWord = if (isHost) 0x5032 else 0x5031
                    link.enqueueLocal(GbaLink.Transfer(0L, localWord))
                    link.exchange()
                    check(link.pollRemote() == GbaLink.Transfer(0L, peerWord)) { "Prueba serie GBA incompatible." }
                    runOnUiThread {
                        if (pending === socket) {
                            stopLan()
                            lanStatus = "Sala GBA conectada. El intercambio y combate requieren un puente SIO en el core."
                        }
                    }
                    return@execute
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
        val output = GameOutput(profiles.getValue(selected.core.console), "${selected.core.console.label} P$player") {}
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
        quick = false
        clearInputs()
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
        val output = GameOutput(profiles.getValue(selected.core.console)) {}
        game = output
        session = FceummSession(applicationContext, output, !resumed, { selected.file },
            coreSpec = selected.core, romTitle = selected.name,
            dataFiles = ConsoleFiles(applicationContext, tree, selected.core.console),
            onStorageMessage = { message -> runOnUiThread { storageMessage = message } }) { failure ->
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
                library.keep(SelectedGame(rom.name, rom.file))
            }
            batch.discard()
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                importing = false
                result.onSuccess {
                    suppressDownload = false
                    rememberGame(it)
                    if (filter != null) setLibraryFilter(it.core.console)
                    refreshLibrary()
                }.onFailure {
                    importError = "No se pudo guardar la ROM seleccionada."
                    Log.e("MulTiEmu", "Error al guardar ROM", it)
                }
            }
        }
    }
}

internal fun File.copyAtomicallyTo(destination: File) {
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

private class GameOutput(private val profile: CoreProfile, private val lanLabel: String? = null, private val cleanup: () -> Unit) : NesOutput {
    var frame by mutableStateOf<ImageBitmap?>(null)
        private set
    var error by mutableStateOf<String?>(null)
    private val counters = com.multiemulan.app.lan.core.LanMetrics(lanLabel)
    val metrics get() = counters.metrics
    private var audio: AudioTrack? = null
    private var playback: QueuedAudio? = null


    override fun onLanCheckpoint(rtt: Long, save: Long, hash: Long) = counters.onLanCheckpoint(rtt, save, hash)

    override fun onLanFrame(waitNanos: Long, delayFrames: Int) =
        counters.onLanFrame(waitNanos, delayFrames, audio, playback)

    override fun onVideo(width: Int, height: Int, argb: IntArray) {
        frame = Bitmap.createBitmap(argb, width, height, Bitmap.Config.ARGB_8888).asImageBitmap()
    }

    private var sourceRate = 0
    private var outputRate = 0
    private var remainder = 0L

    override fun onAudioStart(sampleRate: Int) {
        val channels = AudioFormat.CHANNEL_OUT_STEREO
        val encoding = AudioFormat.ENCODING_PCM_16BIT
        val (rate, bufferBytes) = profile.audio(sampleRate)
        outputRate = rate
        sourceRate = sampleRate.takeIf { it in 4000..384000 } ?: rate
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder().setSampleRate(rate)
                    .setChannelMask(channels).setEncoding(encoding).build()
            )
            .setBufferSizeInBytes(bufferBytes)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        audio = track
        playback = QueuedAudio(track, rate).also { it.start() }
    }

    override fun onAudio(samples: ShortArray, frames: Int) {
        val queue = playback ?: return
        if (profile.value("mute") == 1) return
        if (sourceRate == outputRate) {
            queue.enqueue(samples, frames * 2)
            return
        }
        val converted = ShortArray(((remainder + frames.toLong() * outputRate) / sourceRate).toInt() * 2)
        var index = 0
        for (frame in 0 until frames) {
            remainder += outputRate
            while (remainder >= sourceRate) {
                converted[index++] = samples[frame * 2]
                converted[index++] = samples[frame * 2 + 1]
                remainder -= sourceRate
            }
        }
        queue.enqueue(converted, index)
    }

    override fun onPause() { playback?.pause() }
    override fun onResume() { playback?.start() }

    override fun onClosed() {
        try {
            playback?.pause()
            audio?.release()
        } finally {
            audio = null
            cleanup()
        }
    }
}

@Composable
private fun ProfileChoice(profile: CoreProfile, key: String, label: String, options: List<String>) {
    val index = profile.value(key)
    Pill("$label · ${options[index]}") { profile.set(key, (index + 1) % options.size) }
}

@Composable
private fun NesVideo(frame: ImageBitmap?, profile: CoreProfile, modifier: Modifier) {
    Canvas(modifier.background(Color(0xFF0D1117))) {
        if (frame != null) {
            val ratio = when (profile.value("aspect")) {
                1 -> 4f / 3
                2 -> 1.5f
                else -> frame.width.toFloat() / frame.height
            }
            val height = minOf(size.width / ratio, size.height).roundToInt()
            val width = (height * ratio).roundToInt()
            drawImage(
                image = frame,
                dstSize = IntSize(width, height),
                dstOffset = IntOffset(
                    ((size.width - width) / 2).roundToInt(),
                    ((size.height - height) / 2).roundToInt()
                ),
                filterQuality = if (profile.value("filter") == 1) FilterQuality.Low else FilterQuality.None,
            )
        }
    }
}
