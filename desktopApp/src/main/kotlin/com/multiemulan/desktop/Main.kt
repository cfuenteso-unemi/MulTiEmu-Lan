package com.multiemulan.desktop

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.multiemulan.shared.Console
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import javax.swing.JFileChooser
import kotlin.math.roundToInt

fun main() = application {
    remember { DesktopSounds.start() }
    remember {
        com.multiemulan.ui.LibraryUi.meta = com.multiemulan.ui.LibraryMeta(
            { DesktopSettings.get("meta.$it").ifEmpty { null } }, { key, value -> DesktopSettings.set("meta.$key", value) })
    }
    val state = remember { DesktopState() }
    Window(
        onCloseRequest = {
            state.stop()
            exitApplication()
        },
        state = state.windowState,
        title = if (DesktopInstance.number > 1) "MulTiEmu-Lan · ventana ${DesktopInstance.number}" else "MulTiEmu-Lan",
        onPreviewKeyEvent = state::onKey,
    ) {
        App(state, window)
    }
}

private fun chooseRom(parent: Frame): File? {
    val dialog = FileDialog(parent, "Abrir ROM", FileDialog.LOAD)
    dialog.isVisible = true
    val name = dialog.file ?: return null
    return File(dialog.directory, name)
}

private fun pickFolder(state: DesktopState) {
    val chooser = JFileChooser(state.root).apply {
        fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
        dialogTitle = "Carpeta de MulTiEmu-Lan"
    }
    if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) state.configure(chooser.selectedFile)
}

@Composable
private fun App(state: DesktopState, window: Frame) {
    val theme = consoleTheme(if (state.playing) state.playingConsole else state.filter)
    val focused = LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(focused) {
        state.windowFocused = focused
        if (!focused) state.releaseKeys() else state.push()
    }
    MaterialTheme(colorScheme = lightColorScheme(primary = theme.accent, surface = Color.White,
        onSurface = Ink, secondary = Blue, surfaceContainerHigh = Color.White)) {
        if (state.playing) PlayScreen(state, theme) else LibraryScreen(state, theme, window)
    }
}

@Composable
private fun LibraryScreen(state: DesktopState, theme: ConsoleThemeSpec, window: Frame) {
    val ready = !state.busy
    val active = LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(active) { if (active) state.refreshLibrary() }
    val shown = com.multiemulan.ui.arrangeLibrary(state.games.filter { state.filter == null || it.console == state.filter },
        { "${it.console.name}/${it.file.nameWithoutExtension}" }, { it.file.nameWithoutExtension })
    BoxWithConstraints(Modifier.fillMaxSize()) {
        Waves(theme)
        Column(Modifier.fillMaxSize()) {
            val root = state.root
            if (root != null) {
                LibraryHeader(theme, state.filter, state.games, state.downloading, state::selectFilter,
                    { state.downloadCovers(shown) }, { pickFolder(state) })
                state.artStatus?.let { Text(it, Modifier.align(Alignment.CenterHorizontally), color = Ink) }
            }
            if (root == null) {
                Column(Modifier.weight(1f).fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Configura tu carpeta", color = Ink, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(8.dp))
                    Text("Elige una carpeta y MulTiEmu-Lan creará dentro emulators/nes, snes y gba, cada una con " +
                        "roms, saves, savestates, backups, bios, cache, covers, shaders y logs. " +
                        "Es la misma estructura que usa la app de Android.",
                        color = Ink, style = theme.label, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    Pill("Elegir carpeta") { pickFolder(state) }
                }
            } else if (shown.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text("No hay ROMs. Copia tus juegos a ${File(root, "emulators")} " +
                        "(carpeta de cada consola, subcarpeta roms) o usa Archivo.",
                        color = Ink, style = theme.label, textAlign = TextAlign.Center)
                }
            } else LazyVerticalGrid(
                columns = GridCells.Adaptive(132.dp),
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(8.dp),
            ) {
                items(shown.size, key = { "${shown[it].console}/${shown[it].file.absolutePath}" }) { index ->
                    val game = shown[index]
                    val cover by produceState<ImageBitmap?>(null, game, state.coversVersion, state.downloadArt) {
                        value = withContext(Dispatchers.IO) {
                            runCatching { DesktopCovers.load(game, state.downloadArt) }.getOrNull()
                        }
                    }
                    LibraryCard(theme, game, cover, ready) {
                        state.status = null
                        state.menuGame = game
                    }
                }
            }
            state.status?.let { Text(it, Modifier.align(Alignment.CenterHorizontally).padding(4.dp), color = Ink, style = theme.label) }
            HomeDock(theme, listOf(
                DockItem("Salas", "♟") { state.status = "Toca un juego y elige Crear sala o Unirse a la sala." },
                DockItem("Carpeta", "▤") { pickFolder(state) },
                DockItem("Recargar", "⟳", state.root != null) { state.reloadLibrary() },
                DockItem("Archivo", "◎", ready && state.root != null) { chooseRom(window)?.let { state.openExternal(it) } },
                DockItem("Cores", "◈") { state.openCores() },
                DockItem("2ª ventana", "▣") { state.openSecondWindow() },
                DockItem("Ajustes", "⚙") { state.settingsOpen = true },
            ))
        }
        if (state.settingsOpen) SettingsDialog(state, theme)
        if (state.padStep >= 0) PadConfigDialog(state, theme)
        state.menuGame?.let { GameSheetDialog(state, theme, it) }
        if (state.coresOpen) CoresDialog(state, theme)
        state.lanStatus?.let { LanStatusDialog(state, theme, it) }
    }
}

@Composable
private fun GameMenuDialog(state: DesktopState, theme: ConsoleThemeSpec, game: LibraryGame) {
    AlertDialog(
        shape = theme.shape, containerColor = theme.surface,
        onDismissRequest = { state.closeMenu() },
        title = { Text(game.file.nameWithoutExtension, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(theme.spacing)) {
                PanelAction(theme, "Jugar local") { state.open(game) }
                if (game.console == Console.GBA && !DesktopCores.bridgeAvailable()) {
                    Text("GBA por red necesita el puente de cable (multiemu_mgba_sio.dll). Compílalo con desktop-native/build-gba-bridge.ps1.", style = theme.label)
                } else {
                    PanelAction(theme, "Crear sala (anfitrión · P1)") { state.startLan(game, true, "") }
                    OutlinedTextField(
                        value = state.lanAddress, onValueChange = { state.lanAddress = it },
                        singleLine = true, label = { Text("IP del anfitrión") }, modifier = Modifier.fillMaxWidth(),
                    )
                    PanelAction(theme, "Unirse a la sala (invitado · P2)") { state.startLan(game, false, state.lanAddress.trim()) }
                    PanelAction(theme, if (state.browsing) "Buscando salas… (toca para repetir)" else "Buscar salas en la red") {
                        state.browseRooms(game)
                    }
                    state.rooms.filter { (it.console == null || it.console == game.console) && !state.roomsWireless }.forEach { room ->
                        PanelAction(theme, "${room.name} · ${room.game.ifBlank { "?" }} · ${room.address}") {
                            state.startLan(game, false, room.address)
                        }
                    }
                }
                if (game.console == Console.GBA) {
                    if (!DesktopCores.gpspAvailable()) {
                        Text("La unión inalámbrica necesita el puente multiemu_gpsp_rfu.dll. Compílalo con desktop-native/build-gpsp-bridge.ps1.", style = theme.label)
                    } else {
                        Text("Unión inalámbrica · adaptador inalámbrico de GBA (gpSP)", style = theme.label)
                        if (!DesktopCores.bridgeAvailable()) {
                            OutlinedTextField(
                                value = state.lanAddress, onValueChange = { state.lanAddress = it },
                                singleLine = true, label = { Text("IP del anfitrión") }, modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        PanelAction(theme, "Crear sala inalámbrica (anfitrión · P1)") { state.startLan(game, true, "", wireless = true) }
                        PanelAction(theme, "Unirse a la sala inalámbrica (invitado · P2)") {
                            state.startLan(game, false, state.lanAddress.trim(), wireless = true)
                        }
                        PanelAction(theme, if (state.browsing && state.roomsWireless) "Buscando salas… (toca para repetir)" else "Buscar salas inalámbricas") {
                            state.browseRooms(game, wireless = true)
                        }
                        state.rooms.filter { state.roomsWireless }.forEach { room ->
                            PanelAction(theme, "${room.name} · ${room.game.ifBlank { "?" }} · ${room.address}") {
                                state.startLan(game, false, room.address, wireless = true)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton({ state.closeMenu() }) { Text("Cerrar") } },
    )
}

@Composable
private fun LanStatusDialog(state: DesktopState, theme: ConsoleThemeSpec, text: String) {
    AlertDialog(
        shape = theme.shape, containerColor = theme.surface,
        onDismissRequest = {},
        title = { Text("Sala") },
        text = { Text(text, style = theme.label) },
        confirmButton = { TextButton({ state.cancelLan() }) { Text("Cancelar") } },
    )
}

@Composable
private fun CoresDialog(state: DesktopState, theme: ConsoleThemeSpec) {
    AlertDialog(
        shape = theme.shape, containerColor = theme.surface,
        onDismissRequest = { state.coresOpen = false },
        title = { Text("Cores") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(theme.spacing)) {
                state.cores.forEach { core -> CoreRow(state, theme, core) }
                state.coreMessage?.let { Text(it, style = theme.label) }
            }
        },
        confirmButton = { TextButton({ state.coresOpen = false }) { Text("Cerrar") } },
    )
}

private fun buildDate(time: Long): java.time.LocalDate = java.time.LocalDate.ofInstant(
    if (time > 100_000_000_000L) java.time.Instant.ofEpochMilli(time) else java.time.Instant.ofEpochSecond(time),
    java.time.ZoneId.systemDefault(),
)

@Composable
private fun CoreRow(state: DesktopState, theme: ConsoleThemeSpec, core: DesktopCoreInfo) {
    Column(
        Modifier.fillMaxWidth().background(theme.middle.copy(alpha = .35f), theme.shape).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text("${core.title} · ${core.console.label}", style = theme.label, color = Ink)
        Text("Licencia: ${core.license}", style = theme.label)
        val megabytes = "%.1f MB".format(core.sizeBytes / 1_048_576.0)
        Text(
            when {
                !core.installed -> "No instalado"
                core.verified -> "Instalado · firma verificada · compilación ${core.buildTime?.let { buildDate(it) }} · $megabytes"
                else -> "Instalado · sin firma verificada · $megabytes"
            },
            style = theme.label,
        )
        if (core.needsConsent && !core.installed) {
            Text("Se descarga solo a tu petición, después de aceptar su licencia.", style = theme.label)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(theme.spacing)) {
            Pill(
                when {
                    core.installed -> "Actualizar"
                    core.needsConsent -> "Aceptar licencia e instalar"
                    else -> "Instalar"
                },
            ) { state.installCore(core.console) }
            if (core.installed) Pill("Borrar") { state.deleteCore(core.console) }
            Pill("Ver licencia") { runCatching { java.awt.Desktop.getDesktop().browse(java.net.URI(core.licenseUrl)) } }
        }
    }
}

@Composable
private fun PadConfigDialog(state: DesktopState, theme: ConsoleThemeSpec) {
    val step = state.padStep
    AlertDialog(
        shape = theme.shape, containerColor = theme.surface,
        onDismissRequest = {},
        title = { Text("Configurar mando") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(theme.spacing)) {
                Text("Pulsa en el mando el botón que quieres usar como:", style = theme.label)
                Text(state.padSteps.getOrNull(step)?.second.orEmpty(), color = theme.accent, style = MaterialTheme.typography.titleLarge)
                Text("Paso ${step + 1} de ${state.padSteps.size}. La cruceta y el stick izquierdo ya funcionan solos.", style = theme.label)
            }
        },
        confirmButton = { TextButton({ state.cancelPadConfig() }) { Text("Cancelar") } },
    )
}

@Composable
private fun LegacySettingsDialog(state: DesktopState, theme: ConsoleThemeSpec) {
    AlertDialog(
        shape = theme.shape, containerColor = theme.surface,
        onDismissRequest = { state.settingsOpen = false },
        title = { Text("Ajustes") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(theme.spacing)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Descargar portadas", Modifier.weight(1f))
                    Switch(state.downloadArt, state::chooseDownloadArt)
                }
                Pill("Proporción · " + listOf("Nativa", "4:3", "3:2")[state.aspect], state::cycleAspect)
                Pill("Filtro · " + if (state.smooth) "Suave" else "Píxel", state::toggleSmooth)
                Pill("Limpiar caché de portadas", state::clearCovers)
                com.multiemulan.ui.SoundSettings()
                Text("Carpeta: ${state.root ?: "sin configurar"}", style = theme.label)
                Text("Mando: ${state.padStatus}", style = theme.label)
                Pill("Configurar mando") { state.startPadConfig() }
                Text("Datos: ${DesktopPaths.base}", style = theme.label)
            }
        },
        confirmButton = { TextButton({ state.settingsOpen = false }) { Text("Cerrar") } },
    )
}

@Composable
private fun PlayScreen(state: DesktopState, theme: ConsoleThemeSpec) {
    Box(Modifier.fillMaxSize().background(Color(0xFF0D1117))) {
        Canvas(Modifier.fillMaxSize()) {
            state.frame?.let { drawGame(it, state.aspect, state.smooth) }
        }
        TextButton(onClick = state::toggleMenu, modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
            .size(48.dp).background(Ink.copy(alpha = .65f), CircleShape).border(1.dp, Cyan, CircleShape).clip(CircleShape)) {
            Text("Ⅱ", color = Color.White)
        }
        state.status?.let {
            Text(it, color = Color.White, style = theme.label, modifier = Modifier.align(Alignment.TopStart).padding(8.dp))
        }
        if (state.menuOpen) DesktopHomeMenu(state, theme)
    }
}

private fun DrawScope.drawGame(frame: ImageBitmap, aspect: Int, smooth: Boolean) {
    if (size.width <= 0f || size.height <= 0f) return
    val ratio = when (aspect) {
        1 -> 4f / 3
        2 -> 1.5f
        else -> frame.width.toFloat() / frame.height
    }
    val fit = minOf(size.width / ratio, size.height)
    val steps = (fit / frame.height).toInt()
    val height = if (DesktopStore.store.get("intscale", 0) == 1 && steps >= 1) steps * frame.height else fit.roundToInt()
    val width = (height * ratio).roundToInt()
    drawImage(
        image = frame,
        dstSize = IntSize(width, height),
        dstOffset = IntOffset(((size.width - width) / 2).roundToInt(), ((size.height - height) / 2).roundToInt()),
        filterQuality = if (smooth) FilterQuality.Low else FilterQuality.None,
    )
    if (DesktopStore.store.get("scanlines", 0) == 1) {
        val rowHeight = height / frame.height.toFloat()
        val left = (size.width - width) / 2f
        val top = (size.height - height) / 2f
        for (row in 0 until frame.height) drawRect(
            androidx.compose.ui.graphics.Color.Black.copy(alpha = .22f),
            androidx.compose.ui.geometry.Offset(left, top + row * rowHeight + rowHeight * .5f),
            androidx.compose.ui.geometry.Size(width.toFloat(), rowHeight * .5f),
        )
    }
}
