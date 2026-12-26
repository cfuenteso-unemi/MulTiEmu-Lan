package com.multiemulan.desktop

import com.multiemulan.shared.NesButton
import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Structure
import kotlin.concurrent.thread

@Structure.FieldOrder("packet", "buttons", "leftTrigger", "rightTrigger", "thumbLX", "thumbLY", "thumbRX", "thumbRY")
class XInputState : Structure() {
    @JvmField var packet: Int = 0
    @JvmField var buttons: Short = 0
    @JvmField var leftTrigger: Byte = 0
    @JvmField var rightTrigger: Byte = 0
    @JvmField var thumbLX: Short = 0
    @JvmField var thumbLY: Short = 0
    @JvmField var thumbRX: Short = 0
    @JvmField var thumbRY: Short = 0
}

interface XInputLib : Library {
    fun XInputGetState(userIndex: Int, state: XInputState): Int

    companion object {
        fun load(): XInputLib? = listOf("XInput1_4", "xinput1_3", "XInput9_1_0").firstNotNullOfOrNull { name ->
            runCatching { Native.load(name, XInputLib::class.java) }.getOrNull()
        }
    }
}

/**
 * Xbox-compatible controllers through XInput, merged into one set of buttons for the local player. Position decides the
 * mapping: Xbox A/B/X/Y are the bottom/right/left/top buttons, like SNES B/A/Y/X. Back+Start together call [onMenu].
 */
class DesktopGamepad(
    private val onButtons: (Set<NesButton>) -> Unit,
    private val onMenu: () -> Unit,
) {
    @Volatile var status = "sin comprobar"
        private set

    fun start() {
        val xinput = XInputLib.load()
        if (xinput == null) {
            status = "XInput no disponible"
            return
        }
        thread(name = "Gamepad", isDaemon = true) {
            val state = XInputState()
            val connected = BooleanArray(4)
            var lastScan = 0L
            var last = emptySet<NesButton>()
            var comboHeld = false
            while (true) {
                val now = System.nanoTime()
                val scan = now - lastScan > SCAN_NANOS
                if (scan) lastScan = now
                var mask = 0
                var lx = 0
                var ly = 0
                var count = 0
                for (index in 0..3) {
                    if (!connected[index] && !scan) continue
                    if (xinput.XInputGetState(index, state) == 0) {
                        connected[index] = true
                        count++
                        mask = mask or (state.buttons.toInt() and 0xffff)
                        if (kotlin.math.abs(state.thumbLX.toInt()) > kotlin.math.abs(lx)) lx = state.thumbLX.toInt()
                        if (kotlin.math.abs(state.thumbLY.toInt()) > kotlin.math.abs(ly)) ly = state.thumbLY.toInt()
                    } else {
                        connected[index] = false
                    }
                }
                if (scan) status = if (count == 0) "ningún mando conectado" else "$count conectado${if (count == 1) "" else "s"} (XInput)"
                val combo = (mask and START) != 0 && (mask and BACK) != 0
                if (combo && !comboHeld) onMenu()
                comboHeld = combo
                val next = map(if (combo) mask and (START or BACK).inv() else mask, lx, ly)
                if (next != last) {
                    last = next
                    onButtons(next)
                }
                Thread.sleep(if (connected.any { it }) 4L else 250L)
            }
        }
    }

    private fun map(mask: Int, lx: Int, ly: Int): Set<NesButton> {
        val buttons = mutableSetOf<NesButton>()
        fun on(bit: Int, button: NesButton) {
            if ((mask and bit) != 0) buttons += button
        }
        on(0x0001, NesButton.UP)
        on(0x0002, NesButton.DOWN)
        on(0x0004, NesButton.LEFT)
        on(0x0008, NesButton.RIGHT)
        on(START, NesButton.START)
        on(BACK, NesButton.SELECT)
        on(0x0100, NesButton.L)
        on(0x0200, NesButton.R)
        on(0x1000, NesButton.B)
        on(0x2000, NesButton.A)
        on(0x4000, NesButton.Y)
        on(0x8000, NesButton.X)
        if (lx < -STICK) buttons += NesButton.LEFT
        if (lx > STICK) buttons += NesButton.RIGHT
        if (ly > STICK) buttons += NesButton.UP
        if (ly < -STICK) buttons += NesButton.DOWN
        return buttons
    }

    private companion object {
        const val START = 0x0010
        const val BACK = 0x0020
        const val STICK = 12000
        const val SCAN_NANOS = 1_000_000_000L
    }
}
