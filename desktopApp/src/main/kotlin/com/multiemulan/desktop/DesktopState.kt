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
import com.multiemulan.shared.lan.core.LanPeerDisconnected
import com.multiemulan.shared.lan.core.LanProtocolException
import com.multiemulan.shared.lan.gba.GbaLink
import com.multiemulan.shared.lan.gba.GbaMultiPak
import com.multiemulan.shared.lan.gba.GbaWireless
import com.multiemulan.shared.lan.snes.NesLockstep
import java.io.File
import java.net.ConnectException
import java.net.ServerSocket
import java.net.SocketTimeoutException
import java.net.UnknownHostException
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

private fun networkMessage(failure: Throwable): String = when (failure) {
    is LanPeerDisconnected, is LanProtocolException -> failure.message.orEmpty()
    is SocketTimeoutException -> "El otro equipo no respondió. Comprueba la IP y que ambos estén en la misma red."
    is ConnectException -> "No se pudo conectar. Comprueba la IP y que el anfitrión ya haya creado la sala."
    is UnknownHostException -> "La dirección no es válida."
    else -> "Error: ${failure.message ?: failure.javaClass.simpleName}"
}

class DesktopState {
    val windowState = WindowState(size = DpSize(1100.dp, 720.dp))

    var games by mutableStateOf(emptyList<LibraryGame>())
    var filter by mutableStateOf(Console.entries.find { it.name == DesktopSettings.get("filter") })
    var root by mutableStateOf(DesktopStorage.root)
    var downloadArt by mutableStateOf(DesktopSettings.get("downloadArt", "true") == "true")
    val aspect: Int get() = DesktopStore.store.get("aspect", 0).coerceIn(0, 2)
    val smooth: Boolean get() = DesktopStore.store.get("filter", 0) == 1
    var coversVersion by mutableIntStateOf(0)
    var artStatus by mutableStateOf<String?>(null)
    var downloading by mutableStateOf(false)

    var frame by mutableStateOf<ImageBitmap?>(null)
    var status by mutableStateOf<String?>(null)
    var busy by mutableStateOf(false)
    var playing by mutableStateOf(false)
    var playingConsole by mutableStateOf<Console?>(null)
    var localGame by mutableStateOf(false)
    var menuOpen by mutableStateOf(false)
    var settingsOpen by mutableStateOf(false)
    var welcome by mutableStateOf(DesktopSettings.get("welcomeDone") != "true" && DesktopStorage.root == null)

    var menuGame by mutableStateOf<LibraryGame?>(null)
    var lanAddress by mutableStateOf(DesktopInstance.guestIp ?: DesktopSettings.get("lanAddress"))
    var lanStatus by mutableStateOf<String?>(null)
    var coresOpen by mutableStateOf(false)
    var cores by mutableStateOf(emptyList<DesktopCoreInfo>())
    var coreBusy by mutableStateOf<Console?>(null)
    var coreMessage by mutableStateOf<String?>(null)
    var rooms by mutableStateOf(emptyList<DesktopRoom>())
    var browsing by mutableStateOf(false)
    var roomsWireless by mutableStateOf(false)

    private var playKey: String? = null
    private var playStartedAt = 0L
    @Volatile private var session: DesktopSession? = null
    @Volatile private var pendingSocket: DesktopSocket? = null
    @Volatile private var pendingServer: ServerSocket? = null
    @Volatile private var discovery: DesktopDiscovery? = null
    @Volatile private var advertiser: DesktopDiscovery? = null
    private val pressed = ConcurrentHashMap.newKeySet<NesButton>()
    @Volatile private var pad = emptySet<NesButton>()
    var padStatus by mutableStateOf("Buscando mandos…")
    var padStep by mutableIntStateOf(-1)
    var hotLearn by mutableStateOf<String?>(null)

    // What the status icons of the top bar show about the controller, and the actions of its sheet.
    private val statusHooks = com.multiemulan.ui.UiStatus.let { status ->
        status.gamepadInfo = {
            listOf("Estado: $padStatus") +
                HOTKEY_ACTIONS.map { "Atajo ${hotkeyLabel(it)}: ${hotkeyButtonName(hotkeyIndex(it))}" }
        }
        status.gamepadActions = {
            listOf(com.multiemulan.ui.SheetAction("Configurar los 8 botones del juego", "✥") {
                com.multiemulan.ui.UiStatus.sheet = null
                startPadConfig()
            }) + HOTKEY_ACTIONS.map { action ->
                com.multiemulan.ui.SheetAction("Asignar atajo: ${hotkeyLabel(action)}", "◈") {
                    com.multiemulan.ui.UiStatus.sheet = null
                    startHotkeyLearn(action)
                }
            }
        }
    }
    private val gamepad = DesktopGamepad(
        onButtons = ::onPad, onMenu = ::onPadMenu, onStatus = {
            padStatus = it
            val connected = !it.startsWith("ningún") && !it.startsWith("Mandos no") && !it.startsWith("Buscando")
            val was = com.multiemulan.ui.UiStatus.gamepad == true
            com.multiemulan.ui.UiStatus.gamepad = connected
            if (connected != was) com.multiemulan.ui.UiNotices.show("gamepad",
                if (connected) "Mando conectado" else "Mando desconectado", if (connected) "Jugador 1 · $it" else "")
        }, onLearn = ::onPadLearn, onHotkey = ::onHotkey,
    ).also { it.start() }

    init {
        refreshLibrary()
    }

    /** Manual reload: shows the result so the user knows the folder was read again. */
    fun reloadLibrary() {
        val folder = root
        if (folder == null) {
            status = "Configura tu carpeta primero."
            return
        }
        status = "Buscando ROMs…"
        thread(name = "Scan ROMs", isDaemon = true) {
            val found = runCatching { DesktopLibrary.scan() }
            found.onSuccess {
                if (folder == root) {
                    games = it
                    status = "Biblioteca actualizada · ${it.size} ${if (it.size == 1) "juego" else "juegos"}."
                }
            }.onFailure { status = "No se pudo leer la carpeta: ${it.message ?: it.javaClass.simpleName}" }
        }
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
        com.multiemulan.ui.UiSounds.toggle()
        downloadArt = value
        DesktopSettings.set("downloadArt", value.toString())
        coversVersion++
    }

    fun cycleAspect() {
        DesktopStore.store.set("aspect", (aspect + 1) % 3)
        // El valor se guarda en DesktopStore.
    }

    fun toggleSmooth() {
        DesktopStore.store.set("filter", if (smooth) 0 else 1)
        // El valor se guarda en DesktopStore.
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

    fun open(game: LibraryGame) {
        closeMenu()
        launch(game.file, game.console, copy = false)
    }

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
                begin(rom, console, core, null)
            } catch (error: Exception) {
                com.multiemulan.ui.UiSounds.error()
                status = "Error: ${error.message ?: error.javaClass.simpleName}"
            } finally {
                busy = false
            }
        }
    }

    private fun begin(rom: File, console: Console, core: File, lockstep: NesLockstep?, multiPak: GbaMultiPak? = null, radio: GbaWireless? = null) {
        lateinit var next: DesktopSession
        next = DesktopSession(console, core, rom, lockstep, multiPak, radio, { frame = it }, { status = it }) { failure ->
            if (session === next) {
                session = null
                playing = false
                menuOpen = false
                frame = null
                trackStop()
                status = failure?.let { networkMessage(it) }
            }
        }
        session = next
        playingConsole = console
        trackStart(rom, console)
        localGame = lockstep == null && multiPak == null && radio == null
        next.setButtons(pressed.toSet() + pad)
        playing = true
        status = null
        next.start()
    }

    /** NES and SNES by IP. The host listens on the LAN port and is P1; the guest connects and is P2. */
    fun startLan(game: LibraryGame, isHost: Boolean, address: String, wireless: Boolean = false) {
        if (root == null) {
            status = "Configura tu carpeta primero."
            return
        }
        if (wireless && !DesktopCores.gpspAvailable()) {
            status = "Falta el puente inalámbrico de GBA (multiemu_gpsp_rfu.dll). Compílalo con desktop-native/build-gpsp-bridge.ps1."
            return
        }
        if (game.console == Console.GBA && !wireless && !DesktopCores.bridgeAvailable()) {
            status = "Falta el puente de cable de GBA (multiemu_mgba_sio.dll). Compílalo con desktop-native/build-gba-bridge.ps1."
            return
        }
        if (!isHost && !validIp(address)) {
            status = "Escribe la IP del anfitrión, por ejemplo 192.168.1.20."
            return
        }
        stop()
        cancelLan()
        closeMenu()
        busy = true
        status = null
        lanStatus = if (isHost) "Creando sala…" else "Conectando con $address…"
        if (!isHost) DesktopSettings.set("lanAddress", address)
        val socket = DesktopSocket()
        pendingSocket = socket
        thread(name = "LAN connect", isDaemon = true) {
            try {
                val core = if (wireless) DesktopCores.gpsp() else if (game.console == Console.GBA) DesktopCores.bridge() else DesktopCores.ensure(game.console) { lanStatus = it }
                if (isHost) {
                    val listener = openRoomServer()
                    pendingServer = listener
                    val announce = DesktopDiscovery()
                    advertiser = announce
                    thread(name = "mDNS advertise", isDaemon = true) {
                        runCatching { announce.advertise(game.console, game.file.nameWithoutExtension, wireless) }
                    }
                    lanStatus = "${game.console.label} · IP del anfitrión: ${lanAddresses().ifBlank { "sin IPv4 local" }} " +
                        "· Esperando jugador 2…"
                    listener.use { socket.accept(it) }
                    pendingServer = null
                    advertiser?.close()
                    advertiser = null
                } else {
                    socket.connect(address)
                }
                if (pendingSocket !== socket) {
                    socket.close()
                    return@thread
                }
                if (wireless) {
                    val radio = GbaWireless.handshake(socket, isHost)
                    begin(game.file, game.console, core, null, null, radio)
                } else if (game.console == Console.GBA) {
                    val multiPak = GbaLink(socket, isHost).handshake()
                    begin(game.file, game.console, core, null, multiPak)
                } else {
                    begin(game.file, game.console, core, NesLockstep(socket, isHost))
                }
            } catch (failure: Exception) {
                socket.close()
                runCatching { pendingServer?.close() }
                if (pendingSocket === socket) status = networkMessage(failure)
            } finally {
                if (pendingSocket === socket) {
                    pendingSocket = null
                    pendingServer = null
                    lanStatus = null
                    busy = false
                }
            }
        }
    }

    fun browseRooms(game: LibraryGame, wireless: Boolean = false) {
        stopBrowsing()
        roomsWireless = wireless
        browsing = true
        val search = DesktopDiscovery()
        discovery = search
        thread(name = "mDNS browse", isDaemon = true) {
            try {
                search.browse(game.console, wireless) { found -> if (discovery === search) rooms = found }
            } catch (failure: Exception) {
                if (discovery === search) status = "No se pudieron buscar salas: ${failure.message ?: failure.javaClass.simpleName}. Usa la IP."
            }
        }
    }

    fun stopBrowsing() {
        discovery?.close()
        discovery = null
        browsing = false
        rooms = emptyList()
    }

    fun openCores() {
        coresOpen = true
        coreMessage = null
        refreshCores()
    }

    fun refreshCores() {
        thread(name = "Cores", isDaemon = true) { cores = Console.entries.map { DesktopCores.info(it) } }
    }

    fun installCore(console: Console) {
        if (coreBusy != null) return
        coreBusy = console
        coreMessage = "Instalando…"
        thread(name = "Install core", isDaemon = true) {
            try {
                DesktopCores.install(console) { coreMessage = it }
                coreMessage = "Listo."
            } catch (failure: Exception) {
                coreMessage = "Error: ${failure.message ?: failure.javaClass.simpleName}"
            } finally {
                coreBusy = null
                cores = Console.entries.map { DesktopCores.info(it) }
            }
        }
    }

    fun deleteCore(console: Console) {
        if (playing) {
            coreMessage = "Sal de la partida antes de borrar un core."
            return
        }
        coreMessage = try {
            DesktopCores.delete(console)
            "Core borrado."
        } catch (failure: Exception) {
            "Error: ${failure.message ?: failure.javaClass.simpleName}"
        }
        refreshCores()
    }

    fun closeMenu() {
        menuGame = null
        stopBrowsing()
    }

    fun cancelLan() {
        val socket = pendingSocket
        val server = pendingServer
        pendingSocket = null
        pendingServer = null
        runCatching { server?.close() }
        socket?.close()
        advertiser?.close()
        advertiser = null
        if (lanStatus != null) {
            lanStatus = null
            busy = false
        }
    }

    fun stop() {
        trackStop()
        val current = session
        session = null
        playing = false
        menuOpen = false
        frame = null
        current?.stop()
    }

    fun toggleMenu() {
        menuOpen = !menuOpen
        com.multiemulan.ui.UiSounds.menu(menuOpen)
        pressed.clear()
        session?.setButtons(emptySet())
        session?.paused = menuOpen
        if (!menuOpen) push()
    }

    fun saveState() {
        session?.requestState(false)
        toast("Estado guardado")
    }

    fun loadState() {
        session?.requestState(true)
        toast("Cargando estado…")
    }

    private fun toast(message: String) {
        status = message
        thread(name = "Toast", isDaemon = true) {
            Thread.sleep(2500)
            if (status == message) status = null
        }
    }

    private fun trackStart(rom: File, console: Console) {
        trackStop()
        val key = "${console.name}/${DesktopLibrary.titleOf(rom, console)}"
        playKey = key
        playStartedAt = System.currentTimeMillis()
        com.multiemulan.ui.LibraryUi.meta.started(key)
    }

    private fun trackStop() {
        val key = playKey ?: return
        playKey = null
        com.multiemulan.ui.LibraryUi.meta.addSeconds(key, (System.currentTimeMillis() - playStartedAt) / 1000)
    }

    fun releaseKeys() {
        pressed.clear()
        session?.setButtons(emptySet())
    }

    /** Opens another process of the app to test LAN on one PC: host in one window, join 127.0.0.1 in the other. */
    fun openSecondWindow() {
        try {
            DesktopInstance.openAnother()
            status = "Segunda ventana abierta. Crea la sala en una y únete en la otra con 127.0.0.1."
        } catch (error: Exception) {
            status = "No se pudo abrir otra ventana: ${error.message ?: error.javaClass.simpleName}"
        }
    }

    val padSteps = listOf(
        NesButton.A to "A (derecha)", NesButton.B to "B (abajo)", NesButton.X to "X (arriba)",
        NesButton.Y to "Y (izquierda)", NesButton.L to "L (gatillo izquierdo)", NesButton.R to "R (gatillo derecho)",
        NesButton.START to "Start", NesButton.SELECT to "Select",
    )
    private val learned = mutableMapOf<NesButton, Int>()

    fun startPadConfig() {
        settingsOpen = false
        learned.clear()
        padStep = 0
        gamepad.learning = true
    }

    fun startHotkeyLearn(action: String) {
        hotLearn = action
        gamepad.learning = true
        com.multiemulan.ui.UiNotices.show("gamepad", "Pulsa un botón del mando", "para ${hotkeyLabel(action)}")
    }

    fun cancelPadConfig() {
        padStep = -1
        gamepad.learning = false
    }

    private fun onPadLearn(index: Int) {
        val step = padStep
        hotLearn?.let { action ->
            DesktopSettings.set("padHot.$action", index.toString())
            hotLearn = null
            gamepad.learning = false
            com.multiemulan.ui.UiNotices.show("gamepad", "Atajo asignado", "${hotkeyLabel(action)}: ${hotkeyButtonName(index)}")
            return
        }
        if (step !in padSteps.indices) return
        learned[padSteps[step].first] = index
        if (step + 1 < padSteps.size) {
            padStep = step + 1
        } else {
            gamepad.setMapping(learned.toMap())
            padStep = -1
            gamepad.learning = false
        }
    }

    @Volatile var windowFocused = true

    // padStatus lo actualiza el sondeo de mandos.

    /** Keyboard and gamepad buttons together. Nothing while a dialog is open; the gamepad only counts in the focused window. */
    fun push() {
        val current = session ?: return
        if (menuOpen || settingsOpen || menuGame != null) {
            current.setButtons(emptySet())
            return
        }
        current.setButtons(if (windowFocused) pressed.toSet() + pad else pressed.toSet())
    }

    private fun onPad(buttons: Set<NesButton>) {
        pad = buttons
        DesktopNav.update(buttons, !playing || menuOpen)
        push()
    }

    private fun onPadMenu() {
        if (playing && windowFocused) toggleMenu()
    }

    private fun onHotkey(action: String) {
        if (!windowFocused || !playing) {
            if (action == "fullscreen") toggleFullscreen()
            return
        }
        when (action) {
            "menu" -> toggleMenu()
            "save" -> if (localGame && !menuOpen) saveState()
            "load" -> if (localGame && !menuOpen) loadState()
            "fullscreen" -> toggleFullscreen()
        }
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
        if (!playing) {
            if (event.type == KeyEventType.KeyDown && (event.key == Key.DirectionUp || event.key == Key.DirectionDown ||
                    event.key == Key.DirectionLeft || event.key == Key.DirectionRight || event.key == Key.Tab)) {
                com.multiemulan.ui.UiSounds.move()
            }
            return false
        }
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
        push()
        return true
    }
}
