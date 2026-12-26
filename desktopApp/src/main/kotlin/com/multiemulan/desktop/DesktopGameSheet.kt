package com.multiemulan.desktop

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import com.multiemulan.shared.Console
import com.multiemulan.ui.GameSheet
import com.multiemulan.ui.HomeMenu
import com.multiemulan.ui.SheetAction
import com.multiemulan.ui.UiGame
import com.multiemulan.ui.UiSound
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Game page of the PC app: same look as on Android, with the LAN options of this platform. */
@Composable
internal fun GameSheetDialog(state: DesktopState, theme: ConsoleThemeSpec, game: LibraryGame) {
    val cover by produceState<ImageBitmap?>(null, game) {
        value = withContext(Dispatchers.IO) { runCatching { DesktopCovers.load(game, false) }.getOrNull() }
    }
    val gba = game.console == Console.GBA
    val cable = !gba || DesktopCores.bridgeAvailable()
    val notes = buildList {
        if (gba && !DesktopCores.bridgeAvailable()) {
            add("GBA por red necesita el puente de cable (multiemu_mgba_sio.dll). Compílalo con desktop-native/build-gba-bridge.ps1.")
        }
        if (gba && !DesktopCores.gpspAvailable()) {
            add("La unión inalámbrica necesita el puente multiemu_gpsp_rfu.dll. Compílalo con desktop-native/build-gpsp-bridge.ps1.")
        }
    }
    val actions = buildList {
        add(SheetAction("Jugar local", "▶", sound = UiSound.Start) { state.open(game) })
        if (cable) {
            add(SheetAction("Crear sala (anfitrión · P1)", "♟") { state.startLan(game, true, "") })
            add(SheetAction("Unirse a la sala (invitado · P2)", "☍") { state.startLan(game, false, state.lanAddress.trim()) })
            add(SheetAction(if (state.browsing && !state.roomsWireless) "Buscando salas… (toca para repetir)" else "Buscar salas en la red", "◎") {
                state.browseRooms(game)
            })
            state.rooms.filter { (it.console == null || it.console == game.console) && !state.roomsWireless }.forEach { room ->
                add(SheetAction("${room.name} · ${room.game.ifBlank { "?" }} · ${room.address}", "⇢") {
                    state.startLan(game, false, room.address)
                })
            }
        }
        if (gba && DesktopCores.gpspAvailable()) {
            add(SheetAction("Crear sala inalámbrica (anfitrión · P1)", "✦") { state.startLan(game, true, "", wireless = true) })
            add(SheetAction("Unirse a la sala inalámbrica (invitado · P2)", "✧") {
                state.startLan(game, false, state.lanAddress.trim(), wireless = true)
            })
            add(SheetAction(if (state.browsing && state.roomsWireless) "Buscando salas… (toca para repetir)" else "Buscar salas inalámbricas", "◎") {
                state.browseRooms(game, wireless = true)
            })
            state.rooms.filter { state.roomsWireless }.forEach { room ->
                add(SheetAction("${room.name} · ${room.game.ifBlank { "?" }} · ${room.address}", "⇢") {
                    state.startLan(game, false, room.address, wireless = true)
                })
            }
        }
    }
    GameSheet(theme, UiGame(game.file.nameWithoutExtension, game.console.toUi()), cover, notes, actions,
        onDismiss = { state.closeMenu() }) {
        OutlinedTextField(
            value = state.lanAddress, onValueChange = { state.lanAddress = it },
            singleLine = true, label = { Text("IP del anfitrión") }, modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** In-game menu of the PC app. */
@Composable
internal fun DesktopHomeMenu(state: DesktopState, theme: ConsoleThemeSpec) {
    HomeMenu(
        theme, "Menú rápido · ${state.playingConsole?.label.orEmpty()}",
        actions = buildList {
            add(SheetAction("Continuar", "▶", sound = null) { state.toggleMenu() })
            if (state.localGame) {
                add(SheetAction("Guardar estado", "⬇") { state.saveState(); state.toggleMenu() })
                add(SheetAction("Cargar estado", "⬆") { state.loadState(); state.toggleMenu() })
            }
            add(SheetAction("Pantalla completa (F11)", "⛶") { state.toggleFullscreen() })
            add(SheetAction("Proporción · " + listOf("Nativa", "4:3", "3:2")[state.aspect], "▭") { state.cycleAspect() })
            add(SheetAction("Filtro · " + if (state.smooth) "Suave" else "Píxel", "◌") { state.toggleSmooth() })
            add(SheetAction("Salir al menú", "⏏", sound = UiSound.Back) { state.stop() })
        },
        onDismiss = { state.toggleMenu() },
    )
}
