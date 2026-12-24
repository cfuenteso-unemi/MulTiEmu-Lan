package com.multiemulan.desktop

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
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
    var frame by mutableStateOf<ImageBitmap?>(null)
    var status by mutableStateOf("Abre una ROM (.nes, .sfc, .smc, .gba).")
    var busy by mutableStateOf(false)
    @Volatile private var session: DesktopSession? = null
    private val pressed = ConcurrentHashMap.newKeySet<NesButton>()

    fun open(rom: File) {
        stop()
        val console = when (rom.extension.lowercase()) {
            "nes" -> Console.NES
            "sfc", "smc" -> Console.SNES
            "gba" -> Console.GBA
            else -> {
                status = "Formato no admitido: .${rom.extension}"
                return
            }
        }
        busy = true
        status = "Preparando ${console.label}…"
        thread(name = "Open ROM", isDaemon = true) {
            try {
                val core = DesktopCores.ensure(console) { status = it }
                val next = DesktopSession(console, core, rom, { frame = it }, { status = it }) { failure ->
                    if (failure != null) status = "Error: ${failure.message ?: failure.javaClass.simpleName}"
                }
                session = next
                next.setButtons(pressed.toSet())
                next.start()
            } catch (error: Exception) {
                status = "Error: ${error.message ?: error.javaClass.simpleName}"
            } finally {
                busy = false
            }
        }
    }

    fun stop() {
        session?.stop()
        session = null
        frame = null
    }

    fun onKey(event: KeyEvent): Boolean {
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
