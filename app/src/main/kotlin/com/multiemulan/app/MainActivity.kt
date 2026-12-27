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
import com.multiemulan.shared.AppLog
import com.multiemulan.shared.LanOutputStats
import com.multiemulan.shared.LanPerformance
import com.multiemulan.shared.FceummSession
import com.multiemulan.shared.GpspSession
import com.multiemulan.shared.Console
import com.multiemulan.shared.CoreSpec
import com.multiemulan.shared.CoreStore
import com.multiemulan.shared.InstalledCore
import com.multiemulan.shared.lan.core.LAN_PORT
import com.multiemulan.shared.lan.core.LanDiscovery
import com.multiemulan.shared.lan.core.LanHost
import com.multiemulan.shared.lan.core.LanPeerDisconnected
import com.multiemulan.shared.lan.core.LanRoom
import com.multiemulan.shared.lan.core.LanSocket
import com.multiemulan.shared.lan.gba.GbaLink
import com.multiemulan.shared.lan.gba.GbaMultiPak
import com.multiemulan.shared.lan.gba.GbaSioUnavailable
import com.multiemulan.shared.lan.gba.GbaWireless
import com.multiemulan.shared.lan.snes.NesLockstep
import com.multiemulan.shared.lan.snes.LAN_PROTOCOL
import com.multiemulan.shared.lan.core.lanAddresses
import com.multiemulan.shared.NesButton
import com.multiemulan.shared.NesOutput
import com.multiemulan.shared.NesSession
import com.multiemulan.ui.SheetAction
import com.multiemulan.ui.UiSound
import com.multiemulan.ui.ActionItem
import com.multiemulan.ui.ChoiceItem
import com.multiemulan.ui.CustomItem
import com.multiemulan.ui.SettingItem
import com.multiemulan.ui.SettingsCategory
import com.multiemulan.ui.SettingsPanel
import com.multiemulan.ui.SettingsStore
import com.multiemulan.ui.SliderItem
import com.multiemulan.ui.ToggleItem
import com.multiemulan.ui.UiSounds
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
                AppLog.setTree(uri)
                AppLog.record("APP", "Carpeta SAF preparada")
                runOnUiThread { tree = uri; refreshLibrary(); storageMessage = "Carpeta preparada." }
            }.onFailure {
                AppLog.record("ERR", "Preparación de carpeta SAF", it)
                if (uri != tree) runCatching { contentResolver.releasePersistableUriPermission(uri, ConsoleFiles.FLAGS) }
                runOnUiThread { storageMessage = "No se pudo preparar la carpeta: ${it.message}" }
            }
        }
    }

    private var dynamicTheme by mutableStateOf(true)
    private val library by lazy { RomLibrary(applicationContext) }
    private val updater by lazy { AppUpdater(applicationContext) }
    private var libraryGames by mutableStateOf(emptyList<LibraryGame>())
    private var artStatus by mutableStateOf<String?>(null)
    private var downloading by mutableStateOf(false)

    private fun setLibraryFilter(console: Console?) {
        AppLog.record("UI", "Consola ${console?.label ?: "Todas"}")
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
                library.scan(root) { message ->
                    AppLog.record("ERR", "Biblioteca SAF: $message")
                    runOnUiThread { storageMessage = message }
                }
            }
            runOnUiThread {
                if (!isDestroyed && root == tree) result.onSuccess { libraryGames = it }
                    .onFailure {
                        AppLog.record("ERR", "Lectura de biblioteca", it)
                        storageMessage = it.message
                    }
            }
        }
    }

    private fun rememberGame(selected: SelectedGame) {
        AppLog.record("ROM", "Seleccionada ${selected.core.console.label} · ${selected.name}")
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
                }.onFailure {
                    AppLog.record("ERR", "Apertura de ${entry.name}", it)
                    com.multiemulan.ui.UiSounds.error()
                    importError = it.message
                }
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
        AppLog.start(applicationContext, tree)
        val info = packageManager.getPackageInfo(packageName, 0)
        val code = androidx.core.content.pm.PackageInfoCompat.getLongVersionCode(info)
        AppLog.record("APP", "Inicio v${info.versionName} ($code)")
        updater.checkAutomatically()
        dynamicTheme = lanPrefs.getBoolean("dynamicTheme", true)
        downloadArt = lanPrefs.getBoolean("downloadArt", true)
        com.multiemulan.ui.UiPrefs.fontLevel = lanPrefs.getInt("fontLevel", 0).coerceIn(0, 2)
        com.multiemulan.ui.UiPrefs.reduceMotion = lanPrefs.getBoolean("reduceMotion", false)
        com.multiemulan.ui.UiPrefs.wallpaper = lanPrefs.getInt("wallpaper", 0).coerceIn(0, 2)
        com.multiemulan.ui.UiPrefs.onChanged = {
            lanPrefs.edit().putInt("fontLevel", com.multiemulan.ui.UiPrefs.fontLevel)
                .putBoolean("reduceMotion", com.multiemulan.ui.UiPrefs.reduceMotion)
                .putInt("wallpaper", com.multiemulan.ui.UiPrefs.wallpaper).apply()
        }
        welcome = !lanPrefs.getBoolean("welcomeDone", false) && tree == null
        setupStatusHooks()
        watchGamepads()
        watchBattery()
        com.multiemulan.ui.LibraryUi.meta = com.multiemulan.ui.LibraryMeta(
            { lanPrefs.getString("meta.$it", null) }, { key, value -> lanPrefs.edit().putString("meta.$key", value).apply() })
        com.multiemulan.ui.UiSounds.enabled = lanPrefs.getBoolean("uiSounds", true)
        com.multiemulan.ui.UiSounds.volume = lanPrefs.getFloat("uiSoundsVolume", .7f)
        com.multiemulan.ui.UiSounds.onChanged = {
            lanPrefs.edit().putBoolean("uiSounds", com.multiemulan.ui.UiSounds.enabled)
                .putFloat("uiSoundsVolume", com.multiemulan.ui.UiSounds.volume).apply()
        }
        com.multiemulan.ui.UiSounds.install(AndroidUiSounds(applicationContext))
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
            val neogeo = coreStore.installed(CoreSpec.FBNEO)
            runOnUiThread {
                cores = listOfNotNull(
                    bundled?.let { CoreSpec.FCEUMM to it },
                    gba?.let { CoreSpec.MGBA to it },
                    snes?.let { CoreSpec.SNES9X to it },
                    neogeo?.let { CoreSpec.FBNEO to it },
                ).toMap()
            }
        }
        setContent {
            val activeConsole = if (game != null || lanMenuOpen || showRooms || pending != null) flow.selected?.core?.console else filter
            val theme = consoleTheme(activeConsole.takeIf { dynamicTheme })
            com.multiemulan.ui.AppTheme(colorScheme = lightColorScheme(primary = theme.accent, surface = Color.White,
                onSurface = Ink, secondary = Blue, surfaceContainerHigh = Color.White)) {
                val output = game
                if (output != null) PlayScreen(output) else BoxWithConstraints(Modifier.fillMaxSize()) {
                    Waves(theme)
                    val ready = !importing && !managingCore && selection == null && pending == null
                    val pick = { selectRom.launch(arrayOf("*/*")) }
                    val location = tree
                    val messageHeight = maxHeight * .25f
                    val games = com.multiemulan.ui.arrangeLibrary(libraryGames.filter { filter == null || it.console == filter },
                        { "${it.console.name}/${libraryTitle(it)}" }, { libraryTitle(it) })
                    Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                        Column(Modifier.fillMaxWidth().weight(1f)) {
                        LibraryHeader(theme, filter, libraryGames, lanMenuOpen || showRooms || lanStatus != null || flow.mode == GameMode.LAN, ready, downloading, ::setLibraryFilter,
                            { showCores = true }, { downloadCovers(games) }, unionLabel = wirelessMode, compact = this@BoxWithConstraints.maxHeight < 480.dp)
                        artStatus?.let { Text(it, Modifier.align(Alignment.CenterHorizontally).padding(4.dp), color = Ink, style = theme.label) }
                        com.multiemulan.ui.GameGrid(theme, games.size, { "${games[it].console}/${games[it].name}" },
                            Modifier.fillMaxWidth().weight(1f)) { index, tileModifier ->
                            val entry = games[index]
                            val auto = downloadArt && !suppressDownload
                            val bitmap by produceState<ImageBitmap?>(null, entry, location, coversVersion to auto) {
                                value = withContext(Dispatchers.IO) {
                                    runCatching { cover(entry, location, auto)?.asImageBitmap() }.getOrNull()
                                }
                            }
                            LibraryCard(theme, entry, bitmap, ready, tileModifier) { sheetGame = entry }
                        }
                    Column(Modifier.fillMaxWidth().heightIn(max = messageHeight).verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        if (tree == null) GlassAction(onClick = { chooseTree.launch(null) }) { Text("Elegir carpeta de emuladores") }
                        storageMessage?.let { Text(it) }
                        if (settings) SettingsDialog(false) { settings = false }
                        sheetGame?.let { GameSheetHost(it, theme) }
                        if (welcome) WelcomeHost(theme)
                        com.multiemulan.ui.UpdateDialog(updater.model, updater.actions, theme.shape, theme.surface, theme.label)
                        if (lanMenuOpen) AlertDialog(shape = theme.shape, containerColor = theme.surface,
                            onDismissRequest = { lanMenuOpen = false },
                            title = { Text(if (wirelessMode) "Sala Unión · inalámbrico" else "Salas multijugador LAN") },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(theme.spacing)) {
                                    Text(flow.selected?.name.orEmpty())
                                    PanelAction(theme, "Crear sala · Host P1") { lanMenuOpen = false; startLan(true, null) }
                                    PanelAction(theme, "Unirse · P2") { lanMenuOpen = false; browseLan() }
                                }
                            },
                            confirmButton = { TextButton(onClick = { lanMenuOpen = false }) { Text("Cerrar") } })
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
                                    GlassAction(onClick = { confirmCore = null }, sound = com.multiemulan.ui.UiSound.Back) { Text("Cancelar") }
                                },
                            )
                        }
                        BackHandler(enabled = !showRooms && flow.mode != GameMode.MENU) {
                            if (pending != null) stopLan() else stopGame()
                        }
                        val menuGame = flow.menuGame
                        if (ready && reconnectAvailable && flow.mode == GameMode.MENU) {
                                GlassAction(onClick = ::reconnectLan) {
                                Text(if (lanPrefs.getBoolean("wireless", false)) "Reconectar · Unión" else "Reconectar")
                            }
                        }
                        if (pending != null) {
                            PanelAction(theme, "Desconectar", ::stopLan)
                        }
                        lanStatus?.let { Text(it, color = Ink, style = theme.label) }
                        lanError?.let {
                            Text(it, color = MaterialTheme.colorScheme.error, style = theme.label, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            if (!showRooms && pending == null) PanelAction(theme, "Reintentar", ::lanMenu)
                        }
                        if (showRooms) {
                            AlertDialog(
                                shape = theme.shape, containerColor = theme.surface,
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
                                        if (rooms.isEmpty() && lanError == null) Text("Buscando salas en la red local…")
                                        LazyColumn(Modifier.heightIn(max = 160.dp)) {
                                            items(rooms) { room ->
                                                OutlinedButton(modifier = Modifier.fillMaxWidth(), shape = theme.shape,
                                                    enabled = room.console == menuGame?.core?.console,
                                                    onClick = { startLan(false, room.address) },
                                                ) {
                                                    Column {
                                                        Text("${room.console?.label ?: "Versión anterior"} · ${room.name} · ${room.game}")
                                                        val latency = when {
                                                            room.measuring -> "Midiendo RTT…"
                                                            room.rttMs != null -> "RTT %.1f ms".format(room.rttMs)
                                                            else -> "RTT no disponible"
                                                        }
                                                        Text("Host · ${room.address} · $latency", style = theme.label)
                                                    }
                                                }
                                            }
                                        }
                                        lanError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                                        TextButton(onClick = { stopBrowsing(); browseLan() }) { Text("Reintentar búsqueda") }
                                    }
                                },
                                confirmButton = {
                                    GlassAction(
                                        enabled = validIp(address.trim()),
                                        onClick = { startLan(false, address.trim()) },
                                    ) { Text("Unirse por IP") }
                                },
                                dismissButton = {
                                    GlassAction(onClick = ::stopBrowsing, sound = com.multiemulan.ui.UiSound.Back) { Text("Cerrar") }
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
                                    GlassAction(onClick = ::discardSelection, sound = com.multiemulan.ui.UiSound.Back) { Text("Cancelar") }
                                },
                            )
                        }
                    }
                    }
                    HomeDock(theme, ready, ::lanMenu, pick,
                        { if (flow.menuGame == null) pick() else { wirelessMode = false; browseLan() } },
                        { settings = true },
                        union = if (flow.menuGame?.core?.console == Console.GBA) ({ wirelessMenu() }) else null)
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
            confirmButton = { GlassAction(onClick = { showCores = false }, sound = com.multiemulan.ui.UiSound.Back) { Text("Cerrar") } },
        )
    }

    private fun selectLibrary(entry: LibraryGame, then: () -> Unit) {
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
                    then()
                }.onFailure {
                    AppLog.record("ERR", "Apertura de ${entry.name}", it)
                    importError = it.message
                }
            }
        }
    }

    @Composable
    private fun GameSheetHost(entry: LibraryGame, theme: ConsoleThemeSpec) {
        val root = tree
        val art by produceState<ImageBitmap?>(null, entry, root, coversVersion) {
            value = withContext(Dispatchers.IO) { runCatching { cover(entry, root, false)?.asImageBitmap() }.getOrNull() }
        }
        val ready = !importing && !managingCore && selection == null && pending == null
        val close = { sheetGame = null }
        com.multiemulan.ui.GameSheet(theme, com.multiemulan.ui.UiGame(entry.name, entry.console.toUi()), art,
            actions = buildList {
                add(SheetAction("Jugar", "▶", ready, UiSound.Start) { close(); openLibrary(entry) })
                add(SheetAction("Crear sala LAN (anfitrión · P1)", "♟", ready) {
                    close()
                    selectLibrary(entry) { wirelessMode = false; startLan(true, null) }
                })
                add(SheetAction("Unirse a una sala LAN (P2)", "☍", ready) {
                    close()
                    selectLibrary(entry) { wirelessMode = false; browseLan() }
                })
                if (entry.console == Console.GBA) add(SheetAction("Unión inalámbrica (GBA)", "✦", ready) {
                    close()
                    selectLibrary(entry) { wirelessMenu() }
                })
            }, onDismiss = close)
    }

    @Composable
    private fun SettingsDialog(inGame: Boolean, dismiss: () -> Unit) {
        val profile = currentProfile
        val theme = consoleTheme((if (inGame) profile.console else filter).takeIf { dynamicTheme })
        val store = remember(profile) {
            SettingsStore({ key -> profile.value(key, Int.MIN_VALUE).takeIf { it != Int.MIN_VALUE } },
                { key, value -> profile.set(key, value) })
        }
        val categories = buildList {
            add(SettingsCategory("Apariencia", "◐", buildList<SettingItem> {
                if (!inGame) add(CustomItem {
                    Text("Consola a configurar")
                    Row { Console.entries.forEach { c -> GlassAction({ setLibraryFilter(c) }) { Text(c.label) } } }
                })
                add(CustomItem {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Tema dinámico por consola", Modifier.weight(1f))
                        Switch(dynamicTheme, {
                            UiSounds.toggle()
                            dynamicTheme = it
                            lanPrefs.edit().putBoolean("dynamicTheme", it).apply()
                        })
                    }
                })
                if (!inGame) add(CustomItem {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Descargar portadas", Modifier.weight(1f))
                        Switch(downloadArt, {
                            UiSounds.toggle()
                            downloadArt = it
                            suppressDownload = false
                            lanPrefs.edit().putBoolean("downloadArt", it).apply()
                        })
                    }
                    Pill("Limpiar caché de portadas", ::clearCovers)
                })
                add(CustomItem {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Ver métricas", Modifier.weight(1f))
                        Switch(metrics, { UiSounds.toggle(); metrics = it })
                    }
                })
                add(CustomItem { com.multiemulan.ui.WallpaperSettings(theme) })
                add(CustomItem { com.multiemulan.ui.SoundSettings() })
            }))
            add(SettingsCategory("Video", "▭", listOf(
                ChoiceItem("aspect", "Proporción", listOf("Nativa", "4:3", "3:2")),
                ChoiceItem("orientation", "Orientación", listOf("Automática", "Horizontal", "Vertical")),
                ChoiceItem("filter", "Filtro", listOf("Píxel", "Suave")),
                ToggleItem("intscale", "Escalado entero (píxeles nítidos)"),
                ToggleItem("scanlines", "Líneas de escaneo (efecto CRT)"),
            )))
            add(SettingsCategory("Audio", "♪", listOf(
                ChoiceItem("mute", "Audio", listOf("PCM estéreo", "Silencio")),
                ChoiceItem("sampleRate", "Frecuencia al iniciar", listOf("Del core", "48000 Hz", "44100 Hz"), values = listOf(0, 48000, 44100)),
                SliderItem("volume", "Volumen del juego (al abrirlo)", 0, 100, 100),
            )))
            add(SettingsCategory("Controles", "✥", listOf(
                SliderItem("opacity", "Opacidad de controles", 20, 100, 78),
                SliderItem("size", "Tamaño de controles", 65, 125, 100),
                ToggleItem("haptics", "Vibración háptica"),
                ChoiceItem("swap", "Teclas J/K", listOf("B/A", "A/B")),
            )))
            add(SettingsCategory("Accesibilidad", "◎", listOf(CustomItem { com.multiemulan.ui.AccessibilitySettings(theme) })))
            add(SettingsCategory("Guardado", "▤", buildList<SettingItem> {
                if (!inGame && profile.console == Console.GBA) {
                    add(ChoiceItem("saveFormat", "Formato de guardado GBA", listOf(".sav", ".srm")))
                }
                add(CustomItem { Text("emulators/${profile.console.name.lowercase()}/ · bios/") })
                if (!inGame) {
                    add(ActionItem("Gestionar cores", "◈") { dismiss(); showCores = true })
                    add(ActionItem("Buscar actualizaciones", "⟳") { dismiss(); updater.checkNow() })
                    add(CustomItem {
                        Pill("Carpeta base de emuladores") { chooseTree.launch(tree) }
                        tree?.let { Text(Uri.decode(it.lastPathSegment.orEmpty())) }
                    })
                }
                add(CustomItem { storageMessage?.let { Text(it) } })
            }))
        }
        SettingsPanel(theme, "Ajustes · ${profile.console.label}", store, categories, dismiss)
    }

    private var playKey: String? = null
    private var playStartedAt = 0L

    private fun trackStart() {
        trackStop()
        val selected = flow.selected ?: return
        val key = "${selected.core.console.name}/${selected.name}"
        playKey = key
        playStartedAt = System.currentTimeMillis()
        com.multiemulan.ui.LibraryUi.meta.started(key)
    }

    private fun trackStop() {
        val key = playKey ?: return
        playKey = null
        com.multiemulan.ui.LibraryUi.meta.addSeconds(key, (System.currentTimeMillis() - playStartedAt) / 1000)
    }

    @Composable
    private fun WelcomeHost(theme: ConsoleThemeSpec) {
        com.multiemulan.ui.WelcomeWizard(theme, listOf(
            com.multiemulan.ui.WelcomeStep("Bienvenido a MulTiEmu-Lan",
                "Juega NES, SNES y GBA en tu teléfono, solo o por red local con otros jugadores. Esta guía tiene cuatro pasos cortos."),
            com.multiemulan.ui.WelcomeStep("Tu carpeta de emuladores",
                "Elige una carpeta para ROMs, partidas y portadas. Se crea una subcarpeta por consola.",
                "Elegir carpeta") { chooseTree.launch(null) },
            com.multiemulan.ui.WelcomeStep("Controles",
                "En pantalla tienes los botones táctiles, y puedes conectar un mando Bluetooth. El tamaño, la opacidad y la vibración se cambian en Ajustes, Controles."),
            com.multiemulan.ui.WelcomeStep("Juega en red",
                "Toca un juego y elige Crear sala o Unirse a una sala. Los dos jugadores deben estar en la misma red Wi-Fi."),
        )) {
            lanPrefs.edit().putBoolean("welcomeDone", true).apply()
            welcome = false
        }
    }

    private var quick by mutableStateOf(false)
    private var settings by mutableStateOf(false)
    private var sheetGame by mutableStateOf<LibraryGame?>(null)
    private var welcome by mutableStateOf(false)
    private var batteryLines: List<String> = emptyList()

    private fun setupStatusHooks() {
        val status = com.multiemulan.ui.UiStatus
        status.wifiName = {
            runCatching {
                val wifi = applicationContext.getSystemService(android.content.Context.WIFI_SERVICE) as android.net.wifi.WifiManager
                wifi.connectionInfo?.ssid?.trim('"')?.takeIf { it.isNotBlank() && it != "<unknown ssid>" }
            }.getOrNull()
        }
        status.batteryInfo = { batteryLines }
        status.gamepadInfo = {
            val names = android.view.InputDevice.getDeviceIds().toList().mapNotNull { android.view.InputDevice.getDevice(it) }
                .filter {
                    (it.sources and android.view.InputDevice.SOURCE_GAMEPAD) == android.view.InputDevice.SOURCE_GAMEPAD ||
                        (it.sources and android.view.InputDevice.SOURCE_JOYSTICK) == android.view.InputDevice.SOURCE_JOYSTICK
                }.map { it.name }
            if (names.isEmpty()) listOf("No hay mandos conectados.")
            else names.mapIndexed { index, name -> "Mando ${index + 1}: $name" } +
                "Atajos en partida: botón central abre el menú, L3 guarda el estado y R3 lo carga."
        }
        status.gamepadActions = {
            listOf(SheetAction("Ajustes de controles", "✥") {
                com.multiemulan.ui.UiStatus.sheet = null
                settings = true
            })
        }
        status.openNetwork = {
            runCatching { startActivity(android.content.Intent(android.provider.Settings.ACTION_WIFI_SETTINGS)) }
        }
        status.openPower = {
            runCatching { startActivity(android.content.Intent(android.provider.Settings.ACTION_BATTERY_SAVER_SETTINGS)) }
        }
    }

    private var gamepadListener: android.hardware.input.InputManager.InputDeviceListener? = null

    private fun refreshGamepad() {
        val was = com.multiemulan.ui.UiStatus.gamepad == true
        scanGamepad()
        val now = com.multiemulan.ui.UiStatus.gamepad == true
        if (was != now) com.multiemulan.ui.UiNotices.show("gamepad",
            if (now) "Mando conectado" else "Mando desconectado", if (now) "Jugador 1" else "")
    }

    private fun scanGamepad() {
        com.multiemulan.ui.UiStatus.gamepad = android.view.InputDevice.getDeviceIds().any { id ->
            val sources = android.view.InputDevice.getDevice(id)?.sources ?: 0
            (sources and android.view.InputDevice.SOURCE_GAMEPAD) == android.view.InputDevice.SOURCE_GAMEPAD ||
                (sources and android.view.InputDevice.SOURCE_JOYSTICK) == android.view.InputDevice.SOURCE_JOYSTICK
        }
    }

    private fun watchGamepads() {
        val manager = getSystemService(INPUT_SERVICE) as android.hardware.input.InputManager
        val listener = object : android.hardware.input.InputManager.InputDeviceListener {
            override fun onInputDeviceAdded(deviceId: Int) = refreshGamepad()
            override fun onInputDeviceRemoved(deviceId: Int) = refreshGamepad()
            override fun onInputDeviceChanged(deviceId: Int) = refreshGamepad()
        }
        gamepadListener = listener
        manager.registerInputDeviceListener(listener, null)
        refreshGamepad()
    }

    private var batteryReceiver: android.content.BroadcastReceiver? = null

    private fun watchBattery() {
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(context: android.content.Context, intent: android.content.Intent) = readBattery(intent)
        }
        batteryReceiver = receiver
        readBattery(registerReceiver(receiver, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED)))
    }

    private fun readBattery(intent: android.content.Intent?) {
        val level = intent?.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, -1) ?: -1
        com.multiemulan.ui.UiStatus.battery = if (level >= 0 && scale > 0) level * 100 / scale else null
        val plugged = intent?.getIntExtra(android.os.BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val state = intent?.getIntExtra(android.os.BatteryManager.EXTRA_STATUS, -1) ?: -1
        val tenths = intent?.getIntExtra(android.os.BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        batteryLines = buildList {
            add(when (state) {
                android.os.BatteryManager.BATTERY_STATUS_FULL -> "Estado: completa"
                android.os.BatteryManager.BATTERY_STATUS_CHARGING -> "Estado: cargando" + when (plugged) {
                    android.os.BatteryManager.BATTERY_PLUGGED_AC -> " (cargador)"
                    android.os.BatteryManager.BATTERY_PLUGGED_USB -> " (USB)"
                    android.os.BatteryManager.BATTERY_PLUGGED_WIRELESS -> " (inalámbrico)"
                    else -> ""
                }
                else -> "Estado: funcionando con batería"
            })
            if (tenths > 0) add("Temperatura: ${tenths / 10} °C")
        }
    }
    private var lanMenuOpen by mutableStateOf(false)
    private val profiles by lazy { Console.entries.associateWith { CoreProfile(it, lanPrefs) } }
    private var filter by mutableStateOf<Console?>(null)
    private val currentProfile get() = profiles.getValue(
        (if (game == null) filter else null) ?: flow.selected?.core?.console ?: Console.NES
    )
    private var metrics by mutableStateOf(false)
    private val keys = mutableMapOf<Int, NesButton>()
    private var wirelessMode by mutableStateOf(false)

    private fun wirelessMenu() {
        AppLog.record("UI", "Menú Unión inalámbrico")
        val selected = flow.menuGame ?: return
        if (selected.core.console != Console.GBA) return
        if (!File(applicationInfo.nativeLibraryDir, "libmultiemu_gpsp_rfu.so").isFile) {
            lanError = "El modo inalámbrico no está incluido en esta compilación."
            return
        }
        lanError = null
        wirelessMode = true
        lanMenuOpen = true
    }

    private fun lanMenu() {
        AppLog.record("UI", "Menú LAN")
        wirelessMode = false
        if (flow.menuGame == null) selectRom.launch(arrayOf("*/*")) else lanMenuOpen = true
    }

    private fun inputs() { session?.setButtons(pressed + keys.values) }
    private fun clearInputs() { keys.clear(); pressed.clear(); session?.clearButtons() }
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) clearInputs()
    }

    private fun menu(open: Boolean) {
        AppLog.record("UI", if (open) "Abre menú rápido" else "Cierra menú rápido")
        com.multiemulan.ui.UiSounds.menu(open)
        clearInputs()
        quick = open
        if (flow.mode == GameMode.LOCAL) session?.setPaused(open || !resumed)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (game == null && !quick) {
            if (event.action == KeyEvent.ACTION_DOWN && (event.keyCode == KeyEvent.KEYCODE_DPAD_UP ||
                    event.keyCode == KeyEvent.KEYCODE_DPAD_DOWN || event.keyCode == KeyEvent.KEYCODE_DPAD_LEFT ||
                    event.keyCode == KeyEvent.KEYCODE_DPAD_RIGHT)) {
                com.multiemulan.ui.UiSounds.move()
            }
            val mapped = when (event.keyCode) {
                KeyEvent.KEYCODE_BUTTON_A -> KeyEvent.KEYCODE_DPAD_CENTER
                KeyEvent.KEYCODE_BUTTON_B -> KeyEvent.KEYCODE_BACK
                else -> null
            }
            if (mapped != null) return super.dispatchKeyEvent(KeyEvent(event.downTime, event.eventTime, event.action, mapped,
                event.repeatCount, event.metaState, event.deviceId, event.scanCode, event.flags, event.source))
        }
        if (!resumed || !hasWindowFocus() || game == null || currentFocus is android.widget.EditText) return super.dispatchKeyEvent(event)
        if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_BUTTON_MODE -> {
                    menu(!quick)
                    return true
                }
                KeyEvent.KEYCODE_BUTTON_THUMBL -> if (flow.mode == GameMode.LOCAL && !quick) {
                    session?.requestState(false)
                    return true
                }
                KeyEvent.KEYCODE_BUTTON_THUMBR -> if (flow.mode == GameMode.LOCAL && !quick) {
                    session?.requestState(true)
                    return true
                }
            }
        }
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
            NesVideo(output, profile, Modifier.fillMaxSize().padding(bottom = if (landscape) 0.dp else controlsHeight))
            Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                if (!quick) Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(if (landscape) this@BoxWithConstraints.maxHeight else controlsHeight)
                    .graphicsLayer { alpha = profile.value("opacity", 78) / 100f }) {
                    Controller(profile.console, profile.value("size", 100) / 100f) { button, down ->
                        if (down) {
                            if (pressed.add(button) && profile.value("haptics") == 1) {
                                window.decorView.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                            }
                        } else pressed.remove(button)
                        inputs()
                    }
                }
                TextButton(onClick = { menu(true) }, modifier = Modifier.align(Alignment.TopEnd)
                    .semantics { contentDescription = "Menú de juego" }.size(48.dp).padding(2.dp).background(Ink.copy(alpha=.65f), CircleShape).border(1.dp, Cyan, CircleShape)) {
                    Text("Ⅱ", color = Color.White)
                }
                if (flow.mode == GameMode.LAN) {
                    val label = if (profile.console == Console.GBA) lanStatus else "Métricas LAN"
                    if (label != null) LanHud(output, label, metrics, Modifier.align(Alignment.TopCenter).padding(horizontal = 50.dp))
                }
            }
        }
        if (quick) {
            var options by remember { mutableStateOf(false) }
            if (options) SettingsDialog(true) { options = false }
            else {
                val theme = consoleTheme(profile.console.takeIf { dynamicTheme })
                com.multiemulan.ui.HomeMenu(theme, "Menú rápido · ${profile.console.label}",
                    info = if (flow.mode == GameMode.LAN) {
                        listOf(if (player == 1) "Conectado · Host · P1" else "Conectado · P2", output.metrics)
                    } else emptyList(),
                    note = if (flow.mode == GameMode.LOCAL) storageMessage else null,
                    onDismiss = { menu(false) },
                    actions = buildList {
                        add(SheetAction("Continuar", "▶", sound = null) { menu(false) })
                        if (flow.mode == GameMode.LOCAL) {
                            add(SheetAction("Guardar estado", "⬇") { session?.requestState(false) })
                            add(SheetAction("Cargar estado", "⬆") { session?.requestState(true) })
                            add(SheetAction("Reiniciar", "↻") { flow.selected?.let { stopGame(); startLocal(it) } })
                        }
                        add(SheetAction("Editar controles", "✥") { menu(false); ControlsEditor.start() })
                        add(SheetAction("Ajustes", "⚙") { options = true })
                        add(SheetAction("Cambiar ROM", "▤") { stopLan(); stopGame(); selectRom.launch(arrayOf("*/*")) })
                        add(SheetAction(if (flow.mode == GameMode.LAN) "Desconectar y salir" else "Salir", "⏏", sound = UiSound.Back) {
                            stopLan(); stopGame()
                        })
                    })
            }
        }
    }

    @Composable
    private fun PanelAction(theme: ConsoleThemeSpec, label: String, click: () -> Unit) {
        Surface(onClick = { com.multiemulan.ui.UiSounds.play(com.multiemulan.ui.UiSounds.forLabel(label)); click() }, modifier = Modifier.fillMaxWidth(), shape = theme.shape,
            color = theme.middle.copy(alpha = .55f), contentColor = Ink) {
            Text(label, Modifier.padding(14.dp), style = theme.label)
        }
    }

    private fun manageCore(core: CoreSpec, remove: Boolean) {
        if (managingCore) return
        AppLog.record("CORE", "${if (remove) "Eliminar" else "Instalar"} ${core.title}")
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
                    AppLog.record("ERR", "Gestor de cores", it)
                    Log.e("MulTiEmu", "Error en gestor de cores", it)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        AppLog.record("APP", "Actividad en primer plano")
        refreshGamepad()
        resumed = true
        refreshLibrary()
        session?.setPaused(quick && flow.mode == GameMode.LOCAL)
    }

    override fun onPause() {
        AppLog.record("APP", "Pausa de actividad")
        resumed = false
        clearInputs()
        session?.setPaused(true)
        super.onPause()
    }

    override fun onStop() {
        AppLog.record("APP", "Actividad detenida")
        if (showRooms || pending != null) stopLan()
        super.onStop()
    }

    override fun onDestroy() {
        AppLog.record("APP", "Cierre de actividad")
        batteryReceiver?.let { runCatching { unregisterReceiver(it) } }
        gamepadListener?.let {
            runCatching { (getSystemService(INPUT_SERVICE) as android.hardware.input.InputManager).unregisterInputDeviceListener(it) }
        }
        discardSelection()
        stopLan()
        stopGame()
        super.onDestroy()
    }

    private fun browseLan() {
        val selected = flow.menuGame ?: return
        if (!ensureCore(selected, forLan = true)) return
        lanError = null
        rooms = emptyList()
        showRooms = true
        try {
            AppLog.record("LAN", "Buscar salas ${selected.core.console.label}")
            lan.browse(selected.core.console, { rooms = it }, {
                AppLog.record("ERR", "Búsqueda LAN: $it")
                lanError = it
            }, wirelessMode)
        } catch (failure: RuntimeException) {
            AppLog.record("ERR", "Búsqueda LAN", failure)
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
        if (!ensureCore(previous, forLan = true)) return
        AppLog.record("LAN", "Reconectar ${previous.core.console.label} · ${previous.name}")
        stopLan()
        stopGame()
        flow = flow.select(previous)
        wirelessMode = lanPrefs.getBoolean("wireless", false)
        startLan(isHost, remote, reconnect = true)
    }

    private fun startLan(isHost: Boolean, remote: String?, reconnect: Boolean = false) {
        val selected = flow.menuGame ?: return
        if (!ensureCore(selected, forLan = true)) return
        stopBrowsing()
        lanError = null
        val socket = LanSocket(applicationContext)
        val listener = if (isHost) LanHost() else null
        pending = socket
        host = listener
        flow = flow.start(GameMode.CONNECTING)
        lanStatus = if (isHost) "Creando sala…" else "Conectando…"
        AppLog.record("LAN", "${if (isHost) "Crear sala" else "Conectar a $remote:$LAN_PORT"} " +
            "${selected.core.console.label} · ${selected.name}")
        lanThread.execute {
            try {
                if (listener != null) {
                    listener.bind()
                    val ips = lanAddresses().ifBlank { "sin IPv4 local" }
                    AppLog.record("LAN", "Sala lista · IP $ips · puerto ${listener.server.localPort}")
                    runOnUiThread {
                        if (pending === socket) {
                            lanStatus = "${selected.core.console.label} · IP del host: $ips · Esperando jugador 2"
                            try {
                                lan.advertise(selected.core.console, selected.name, listener.probePort, wirelessMode) {
                                    AppLog.record("ERR", "Anuncio LAN: $it")
                                    if (pending === socket) lanError = it
                                }
                            } catch (failure: RuntimeException) {
                                AppLog.record("ERR", "Anuncio LAN", failure)
                                lanError = "No se pudo anunciar la sala. Usa la IP."
                            }
                        }
                    }
                    listener.use { socket.accept(it.server) }
                } else {
                    socket.connect(checkNotNull(remote))
                }
                AppLog.record("LAN", "${if (isHost) "Jugador unido" else "Conectado"} · ${socket.peerEndpoint}")
                val radio = if (wirelessMode) GbaWireless.handshake(socket, isHost) else null
                val multiPak = if (selected.core.console == Console.GBA && radio == null) {
                    GbaLink(socket, isHost).handshake()
                } else null
                runOnUiThread {
                    if (pending === socket) {
                        lan.stop()
                        startLanGame(socket, isHost, remote, selected, reconnect, multiPak, radio)
                    } else socket.close()
                }
            } catch (failure: Exception) {
                if (failure is LanPeerDisconnected) AppLog.record("LAN", networkMessage(failure))
                else AppLog.record("ERR", "Conexión LAN", failure)
                listener?.close()
                socket.close()
                runOnUiThread {
                    if (pending === socket) {
                        stopLan()
                        lanError = if (selected.core.console == Console.GBA && failure !is LanPeerDisconnected) {
                            (if (wirelessMode) "Error inalámbrico · " else "Error SIO · ") + networkMessage(failure)
                        } else networkMessage(failure)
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
        multiPak: GbaMultiPak?,
        radio: GbaWireless? = null,
    ) {
        player = if (isHost) 1 else 2
        val output = GameOutput(profiles.getValue(selected.core.console), "${selected.core.console.label} P$player",
            keepCoreRunning = true || radio != null) {}
        val sioRtt = multiPak?.let { "%.1f".format(it.rttNanos / 1e6) }
        fun showGame() {
            AppLog.record("LAN", "Inicio P$player · ${socket.peerEndpoint} · ${selected.name}")
            flow = flow.connected()
            trackStart()
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            lanStatus = sioRtt?.let { "SIO activo · RTT $it ms" } ?: radio?.let { "Unión inalámbrica · P$player" }
            game = output
        }
        if (multiPak == null) showGame()
        else lanStatus = "Conectando SIO… · RTT $sioRtt ms"
        if (radio != null) {
            session = GpspSession(applicationContext, output, {
                if (!reconnect) {
                    val extension = selected.file.extension
                    val destination = File(romDir, "last-lan.$extension")
                    if (selected.file != destination) selected.file.copyAtomicallyTo(destination)
                    lanPrefs.edit().putBoolean("host", isHost).putString("address", remote)
                        .putBoolean("wireless", true).putString("game", selected.name)
                        .putString("lastExtension", extension).apply()
                    runOnUiThread { reconnectAvailable = true }
                }
                selected.file
            }, radio,
                dataFiles = ConsoleFiles(applicationContext, tree, Console.GBA),
                gbaUsesSrm = profiles.getValue(Console.GBA).value("saveFormat") == 1,
                romTitle = selected.name,
                onStorageMessage = { message -> runOnUiThread { storageMessage = message } },
            ) { failure ->
                runOnUiThread {
                    if (pending === socket) {
                        stopLan()
                        lanError = "Unión inalámbrica · ${networkMessage(failure)}"
                    }
                }
            }
            return
        }
        session = FceummSession(applicationContext, output, false, {
            if (!reconnect && selected.core.console != Console.NEOGEO) {
                val extension = selected.file.extension
                val destination = File(romDir, "last-lan.$extension")
                if (selected.file != destination) selected.file.copyAtomicallyTo(destination)
                lanPrefs.edit().putBoolean("host", isHost).putString("address", remote)
                    .putBoolean("wireless", false).putString("game", selected.name).putString("lastExtension", extension).apply()
                runOnUiThread { reconnectAvailable = true }
            }
            selected.file
        }, lockstep = if (multiPak == null) NesLockstep(socket, isHost) else null,
            appVersion = LAN_PROTOCOL, coreSpec = selected.core,
            dataFiles = multiPak?.let { ConsoleFiles(applicationContext, tree, Console.GBA) },
            gbaUsesSrm = profiles.getValue(Console.GBA).value("saveFormat") == 1,
            romTitle = selected.name, multiPak = multiPak,
            lanLogTree = tree, lanLogPeer = "role=P$player peer=${socket.peerEndpoint}",
            onSioActive = { runOnUiThread { if (pending === socket) showGame() } },
        ) { failure ->
            runOnUiThread {
                if (pending === socket) {
                    stopLan()
                    when {
                        failure is LanPeerDisconnected -> lanError = networkMessage(failure)
                        failure is GbaSioUnavailable -> lanStatus = "${failure.message} · RTT $sioRtt ms"
                        multiPak != null -> lanError = "Error SIO · ${networkMessage(failure)}"
                        else -> lanError = networkMessage(failure)
                    }
                }
            }
        }
    }

    private fun stopLan() {
        val socket = pending
        val listener = host
        if (socket != null || showRooms) AppLog.record("LAN", "Salir de sala o búsqueda · ${socket?.peerEndpoint ?: "NSD"}")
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
        if (session != null) AppLog.record("APP", "Cerrar partida ${flow.selected?.name.orEmpty()}")
        quick = false
        clearInputs()
        session?.stop()
        session = null
        game = null
        pressed.clear()
        trackStop()
        flow = flow.exit()
    }

    private fun ensureCore(selected: SelectedGame, forLan: Boolean = false): Boolean {
        val core = selected.core
        importError = when {
            coreStore.abi !in core.architectures -> "${core.title} no está disponible para ${coreStore.abi}."
            forLan && core.console == Console.GBA -> null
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
        AppLog.record("ROM", "Inicio local · ${selected.core.console.label} · ${selected.name}")
        flow = flow.start(GameMode.LOCAL)
        trackStart()
        val output = GameOutput(profiles.getValue(selected.core.console)) {}
        game = output
        session = FceummSession(applicationContext, output, !resumed, { selected.file },
            coreSpec = selected.core, romTitle = selected.name,
            dataFiles = ConsoleFiles(applicationContext, tree, selected.core.console),
            gbaUsesSrm = profiles.getValue(Console.GBA).value("saveFormat") == 1,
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
        is LanPeerDisconnected -> failure.message.orEmpty()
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
        AppLog.record("ROM", "Importación desde selector Android")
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
                    AppLog.record("ERR", "Importación ROM o lectura SAF", failure)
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
                    AppLog.record("ERR", "Guardar ROM importada", it)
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

private data class GameVideoFrame(val image: ImageBitmap, val number: Long)

private class GameOutput(
    private val profile: CoreProfile,
    private val lanLabel: String? = null,
    private val keepCoreRunning: Boolean = false,
    private val cleanup: () -> Unit,
) : NesOutput {
    var frame by mutableStateOf<GameVideoFrame?>(null)
        private set
    var performance by mutableStateOf<LanPerformance?>(null)
        private set
    private var produced = 0L
    private var lastDrawn = 0L
    @Volatile private var rendered = 0L
    @Volatile private var renderDrops = 0L

    fun onDrawn(number: Long) {
        if (lanLabel != null && number > lastDrawn) {
            renderDrops += number - lastDrawn - 1
            rendered++
            lastDrawn = number
        }
    }

    override fun lanOutputStats() = LanOutputStats(
        rendered, renderDrops, playback?.bufferMs ?: 0, audio?.underrunCount ?: 0,
        (playback?.droppedSamples ?: 0L) / 2, playback?.sourceUnderruns ?: 0,
        sourceRate, outputRate, sourceFrames,
    )

    override fun onLanPerformance(performance: LanPerformance) {
        this.performance = performance
    }
    var error by mutableStateOf<String?>(null)
    private val counters = com.multiemulan.app.lan.core.LanMetrics(lanLabel)
    val metrics get() = counters.metrics
    private var audio: AudioTrack? = null
    private var playback: QueuedAudio? = null


    override fun onLanCheckpoint(rtt: Long, save: Long, hash: Long) = counters.onLanCheckpoint(rtt, save, hash)

    override fun onLanFrame(waitNanos: Long, delayFrames: Int) =
        counters.onLanFrame(waitNanos, delayFrames, audio, playback)

    private var windowPcm = 0L
    private var windowVideo = 0

    // mGBA can switch its PCM rate while a game runs (Pokemon uses 65536 Hz),
    // but the rate reported at load time stays the same. Measure the real one.
    private fun trackGbaSourceRate() {
        if (profile.console != Console.GBA || ++windowVideo < 8) return
        val measured = detectGbaSourceRate(windowPcm, windowVideo)
        windowPcm = 0
        windowVideo = 0
        if (measured != null && measured != sourceRate) {
            AppLog.record("CORE", "Audio GBA: frecuencia real $measured Hz (antes $sourceRate Hz)")
            sourceRate = measured
            remainder = 0
            havePreviousPcm = false
        }
    }

    override fun onVideo(width: Int, height: Int, argb: IntArray) {
        trackGbaSourceRate()
        frame = GameVideoFrame(Bitmap.createBitmap(argb, width, height, Bitmap.Config.ARGB_8888).asImageBitmap(), ++produced)
    }

    private var sourceRate = 0
    private var outputRate = 0
    private var remainder = 0L
    private var sourceFrames = 0L
    private var converted = ShortArray(0)
    private var previousLeft = 0
    private var previousRight = 0
    private var havePreviousPcm = false
    private var nudge = 0.0
    private val adaptive = keepCoreRunning && profile.console == Console.GBA

    override fun onAudioStart(sampleRate: Int) {
        val channels = AudioFormat.CHANNEL_OUT_STEREO
        val encoding = AudioFormat.ENCODING_PCM_16BIT
        val (rate, bufferBytes) = profile.audio(sampleRate)
        sourceRate = sampleRate.takeIf { it in 4000..384000 } ?: rate
        // mGBA delivers audio per emulated frame (~59.73 Hz).
        val gbaFrame = if (profile.console == Console.GBA) kotlin.math.ceil(rate / 59.73).toInt() else 0
        val trackBytes = if (gbaFrame > 0 && !keepCoreRunning) {
            val minimum = AudioTrack.getMinBufferSize(rate, channels, encoding)
            if (minimum > 0) ((maxOf(minimum, gbaFrame * 8) + 3) / 4) * 4 else bufferBytes
        } else bufferBytes
        val track = AudioTrack.Builder()
            .apply { if (gbaFrame > 0 && !keepCoreRunning) setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY) }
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
            .setBufferSizeInBytes(trackBytes)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        audio = track
        track.setVolume(profile.value("volume", 100) / 100f)
        check(track.state == AudioTrack.STATE_INITIALIZED) { "AudioTrack no se pudo inicializar." }
        outputRate = track.sampleRate
        AppLog.record("CORE", "Audio ${profile.console} fuente=$sourceRate Hz salida=$outputRate Hz " +
            "trackFrames=${track.bufferSizeInFrames} lan=${lanLabel != null}")
        playback = QueuedAudio(track, outputRate, gbaFrame, keepCoreRunning).also { it.start() }
    }

    override fun onAudio(samples: ShortArray, frames: Int) {
        sourceFrames += frames
        windowPcm += frames
        val queue = playback ?: return
        if (profile.value("mute") == 1) return
        if (sourceRate == outputRate && !adaptive) {
            queue.enqueue(samples, frames * 2)
            return
        }
        // LAN GBA keeps the core running, so nothing else holds the queue at its length. Stretch or squeeze the audio
        // by at most 0.5 % to keep it near the target instead of letting it grow into delay or run dry into clicks.
        if (adaptive) nudge = nextNudge(queue.bufferMs, nudge)
        val step = (outputRate * (1.0 - nudge)).toLong()
        val required = ((remainder + frames.toLong() * step) / sourceRate).toInt() * 2 + 4
        if (converted.size < required) converted = ShortArray(required)
        var index = 0
        for (frame in 0 until frames) {
            val left = samples[frame * 2]
            val right = samples[frame * 2 + 1]
            if (!havePreviousPcm) {
                previousLeft = left.toInt()
                previousRight = right.toInt()
                havePreviousPcm = true
            }
            remainder += step
            while (remainder >= sourceRate) {
                remainder -= sourceRate
                if (keepCoreRunning || profile.console == Console.GBA) {
                    val gain = step - remainder
                    converted[index++] = (previousLeft + (left - previousLeft) * gain / step).toShort()
                    converted[index++] = (previousRight + (right - previousRight) * gain / step).toShort()
                } else {
                    converted[index++] = left
                    converted[index++] = right
                }
            }
            previousLeft = left.toInt()
            previousRight = right.toInt()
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
private fun LanHud(output: GameOutput, label: String, showMetrics: Boolean, modifier: Modifier) {
    var expanded by remember(output, showMetrics) { mutableStateOf(showMetrics) }
    Column(modifier.background(Ink.copy(alpha = .8f), RoundedCornerShape(8.dp))
        .clickable { expanded = !expanded }.padding(horizontal = 8.dp, vertical = 4.dp)) {
        Text(label, color = Color.White, style = MaterialTheme.typography.labelSmall)
        if (expanded) output.performance?.let { p ->
            fun value(number: Double) = String.format(java.util.Locale.ROOT, "%.1f", number)
            val heap = Runtime.getRuntime().run { (totalMemory() - freeMemory()) / (1024 * 1024) }
            val native = android.os.Debug.getNativeHeapAllocatedSize() / (1024 * 1024)
            val audio = p.output
            val rtt = if (p.rttMs >= 0) value(p.rttMs) else "—"
            Text(
                "coreFPS ${value(p.coreFps)} · realFPS ${value(p.realFps)} · drops ${audio.renderDrops}\n" +
                    "workMs ${value(p.workMs)} · frameMs ${value(p.frameMs)} · RAM $heap/$native MiB\n" +
                    "audio bufMs ${audio.audioBufferMs} · underruns ${audio.audioUnderruns}" +
                    " · cola vacía ${audio.audioStarvations} · drops ${audio.audioDrops}\n" +
                    "RTT $rtt ms · SIO/s ${value(p.sioPerSecond)} · pend ${if (p.pending) 1 else 0} · ${p.mode}\n" +
                    p.errors,
                color = Color.White, style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@Composable
private fun NesVideo(output: GameOutput, profile: CoreProfile, modifier: Modifier) {
    Canvas(modifier.background(Color(0xFF0D1117))) {
        val video = output.frame
        if (video != null && size.width > 0f && size.height > 0f) {
            val frame = video.image
            val ratio = when (profile.value("aspect")) {
                1 -> 4f / 3
                2 -> 1.5f
                else -> frame.width.toFloat() / frame.height
            }
            val fit = minOf(size.width / ratio, size.height)
            val steps = (fit / frame.height).toInt()
            val height = if (profile.value("intscale") == 1 && steps >= 1) steps * frame.height else fit.roundToInt()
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
            if (profile.value("scanlines") == 1) {
                val rowHeight = height / frame.height.toFloat()
                val left = (size.width - width) / 2f
                val top = (size.height - height) / 2f
                for (row in 0 until frame.height) drawRect(
                    Color.Black.copy(alpha = .22f),
                    androidx.compose.ui.geometry.Offset(left, top + row * rowHeight + rowHeight * .5f),
                    androidx.compose.ui.geometry.Size(width.toFloat(), rowHeight * .5f),
                )
            }
            output.onDrawn(video.number)
        }
    }
}
