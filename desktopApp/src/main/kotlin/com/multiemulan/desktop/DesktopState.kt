package com.multiemulan.desktop

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowState
import com.multiemulan.shared.Console
import com.multiemulan.shared.NesButton
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlin.concurrent.thread

private val KEYS = mapOf(
    Key.W to NesButton.UP, Key.DirectionUp to NesButton.UP,
    Key.S to NesButton.DOWN, Key.DirectionDown to NesButton.DOWN,
    Key.A to NesButton.LEFT, Key.DirectionLeft to NesButton.LEFT,
    Key.D to NesButton.RIGHT, Key.DirectionRight to NesButton.RIGHT,
    Key.J to NesButton.B, Key.Z to NesButton.B,
    Key.K to NesButton.A, Key.X to NesButton.A,
    Key.U to NesButton.Y, Key.C to NesButton.Y,
    Key.I to NesButton.X, Key.V to NesButton.X,
    Key.Q to NesButton.L, Key.E to NesButton.R,
    Key.Enter to NesButton.START,
    Key.ShiftLeft to NesButton.SELECT, Key.ShiftRight to NesButton.SELECT,
    Key.Tab to NesButton.SELECT, Key.Backspace to NesButton.SELECT,
)

class DesktopState {
    val windowState = WindowState(size = DpSize(1100.dp, 720.dp))

    var games by mutableStateOf(emptyList<LibraryGame>())
    var filter by mutableStateOf(Console.entries.find { it.name == DesktopSettings.get("filter") })
    var root by mutableStateOf(DesktopStorage.root)
    var downloadArt by mutableStateOf(DesktopSettings.get("downloadArt", "true") == "true")
    var aspect by mutableIntStateOf(DesktopSettings.get("aspect", "0").toIntOrNull()?.coerceIn(0, 2) ?: 0)
    var smooth by mutableStateOf(DesktopSettings.get("smooth", "false") == "true")
    var coversVersion by mutableIntStateOf(0)
    var artStatus by mutableStateOf<String?>(null)
    var downloading by mutableStateOf(false)

    var frame by mutableStateOf<ImageBitmap?>(null)
    var status by mutableStateOf<String?>(null)
    var busy by mutableStateOf(false)
    var playing by mutableStateOf(false)
    var playingConsole by mutableStateOf<Console?>(null)
    var menuOpen by mutableStateOf(false)
    var settingsOpen by mutableStateOf(false)

    @Volatile private var session: DesktopSession? = null
    private val pressed = ConcurrentHashMap.newKeySet<NesButton>()

    init {
        refreshLibrary()
    }

    fun refreshLibrary() {
        val folder = root
        if (folder == null) {
            games = emptyList()
            return
        }
        thread(name = "Scan ROMs", isDaemon = true) {
            val found = runCatching { DesktopLibrary.scan() }.getOrDefault(emptyList())
            if (folder == root) games = found
        }
    }

    fun configure(folder: File) {
        try {
            DesktopStorage.configure(folder)
            root = DesktopStorage.root
            status = null
            artStatus = null
            coversVersion++
            refreshLibrary()
        } catch (error: Exception) {
            status = "No se pudo preparar la carpeta: ${error.message ?: error.javaClass.simpleName}"
        }
    }

    fun selectFilter(console: Console?) {
        filter = console
        DesktopSettings.set("filter", console?.name.orEmpty())
    }

    fun chooseDownloadArt(value: Boolean) {
        downloadArt = value
        DesktopSettings.set("downloadArt", value.toString())
        coversVersion++
    }

    fun cycleAspect() {
        aspect = (aspect + 1) % 3
        DesktopSettings.set("aspect", aspect.toString())
    }

    fun toggleSmooth() {
        smooth = !smooth
        DesktopSettings.set("smooth", smooth.toString())
    }

    fun clearCovers() {
        DesktopCovers.clear()
        coversVersion++
        artStatus = "Caché de portadas vacía."
    }

    fun downloadCovers(entries: List<LibraryGame>) {
        if (downloading) return
        downloading = true
        artStatus = "Descargando portadas…"
        thread(name = "Covers", isDaemon = true) {
            var found = 0
            var missing = 0
            var errors = 0
            var detail = ""
            for ((index, entry) in entries.withIndex()) {
                artStatus = "Descargando · ${index + 1}/${entries.size} · ${entry.name}"
                try {
                    if (DesktopCovers.load(entry, true) == null) missing++ else found++
                } catch (failure: Exception) {
                    errors++
                    detail = failure.message.orEmpty()
                }
            }
            downloading = false
            coversVersion++
            artStatus = "Encontradas: $found · No encontradas: $missing" +
                (if (errors > 0) " · Error: $errors" else "") + (if (detail.isNotBlank()) " ($detail)" else "")
        }
    }

    fun open(game: LibraryGame) = launch(game.file, game.console, copy = false)

    /** A ROM picked with "Archivo": it is copied into the library first, like on Android. */
    fun openExternal(rom: File) {
        val console = DesktopLibrary.consoleOf(rom)
        if (console == null) {
            status = "Formato no admitido: .${rom.extension}"
            return
        }
        launch(rom, console, copy = true)
    }

    private fun launch(source: File, console: Console, copy: Boolean) {
        if (root == null) {
            status = "Configura tu carpeta primero."
            return
        }
        stop()
        busy = true
        status = "Preparando ${console.label}…"
        thread(name = "Open ROM", isDaemon = true) {
            try {
                val core = DesktopCores.ensure(console) { status = it }
                val rom = if (copy) DesktopLibrary.keep(source).file.also { refreshLibrary() } else source
                lateinit var next: DesktopSession
                next = DesktopSession(console, core, rom, { frame = it }, { status = it }) { failure ->
                    if (session === next) {
                        session = null
                        playing = false
                        menuOpen = false
                        frame = null
                        status = failure?.let { "Error: ${it.message ?: it.javaClass.simpleName}" }
                    }
                }
                session = next
                playingConsole = console
                next.setButtons(pressed.toSet())
                playing = true
                next.start()
            } catch (error: Exception) {
                status = "Error: ${error.message ?: error.javaClass.simpleName}"
            } finally {
                busy = false
            }
        }
    }

    fun stop() {
        val current = session
        session = null
        playing = false
        menuOpen = false
        frame = null
        current?.stop()
    }

    fun toggleMenu() {
        menuOpen = !menuOpen
        pressed.clear()
        session?.setButtons(emptySet())
        session?.paused = menuOpen
    }

    fun toggleFullscreen() {
        windowState.placement = if (windowState.placement == WindowPlacement.Fullscreen) {
            WindowPlacement.Floating
        } else WindowPlacement.Fullscreen
    }

    fun onKey(event: KeyEvent): Boolean {
        if (event.type == KeyEventType.KeyDown && event.key == Key.F11) {
            toggleFullscreen()
            return true
        }
        if (!playing) return false
        if (event.key == Key.Escape) {
            if (event.type == KeyEventType.KeyDown) toggleMenu()
            return true
        }
        if (menuOpen || settingsOpen) return false
        val button = KEYS[event.key] ?: return false
        when (event.type) {
            KeyEventType.KeyDown -> pressed.add(button)
            KeyEventType.KeyUp -> pressed.remove(button)
            else -> return false
        }
        session?.setButtons(pressed.toSet())
        return true
    }
}
