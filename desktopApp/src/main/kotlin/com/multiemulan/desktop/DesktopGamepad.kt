package com.multiemulan.desktop

import com.multiemulan.shared.NesButton
import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Structure
import kotlin.concurrent.thread
import kotlin.math.abs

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

/** JOYINFOEX of the Windows multimedia API: every gamepad that shows up in "Set up USB game controllers". */
@Structure.FieldOrder("dwSize", "dwFlags", "dwXpos", "dwYpos", "dwZpos", "dwRpos", "dwUpos", "dwVpos",
    "dwButtons", "dwButtonNumber", "dwPOV", "dwReserved1", "dwReserved2")
class JoyInfoEx : Structure() {
    @JvmField var dwSize: Int = 0
    @JvmField var dwFlags: Int = 0
    @JvmField var dwXpos: Int = 0
    @JvmField var dwYpos: Int = 0
    @JvmField var dwZpos: Int = 0
    @JvmField var dwRpos: Int = 0
    @JvmField var dwUpos: Int = 0
    @JvmField var dwVpos: Int = 0
    @JvmField var dwButtons: Int = 0
    @JvmField var dwButtonNumber: Int = 0
    @JvmField var dwPOV: Int = 0
    @JvmField var dwReserved1: Int = 0
    @JvmField var dwReserved2: Int = 0
}

interface WinMm : Library {
    fun joyGetPosEx(joyId: Int, info: JoyInfoEx): Int

    companion object {
        fun load(): WinMm? = runCatching { Native.load("winmm", WinMm::class.java) }.getOrNull()
    }
}

/**
 * Xbox controllers through XInput and any other gamepad (Bluetooth or USB, PlayStation, Switch, 8BitDo...) through the
 * Windows joystick API, merged into one set of buttons for the local player. Generic pads report buttons by number, so
 * their layout can be learned with [learning] and saved by [setMapping]. Both bound Start and Select pressed together call [onMenu].
 */
class DesktopGamepad(
    private val onButtons: (Set<NesButton>) -> Unit,
    private val onMenu: () -> Unit,
    private val onStatus: (String) -> Unit,
    private val onLearn: (Int) -> Unit,
    private val onHotkey: (String) -> Unit = {},
) {
    @Volatile var learning = false
    @Volatile private var mapping: Map<NesButton, Int> = loadMapping()

    fun setMapping(value: Map<NesButton, Int>) {
        mapping = value
        DesktopSettings.set("padMap", value.entries.joinToString(",") { "${it.key.name}=${it.value}" })
    }

    private fun loadMapping(): Map<NesButton, Int> {
        val saved = DesktopSettings.get("padMap").split(',').mapNotNull { part ->
            val (name, index) = part.split('=').takeIf { it.size == 2 } ?: return@mapNotNull null
            val button = NesButton.entries.firstOrNull { it.name == name } ?: return@mapNotNull null
            val number = index.toIntOrNull()?.takeIf { it in 0..31 } ?: return@mapNotNull null
            button to number
        }.toMap()
        return DEFAULT + saved
    }

    fun start() {
        val xinput = XInputLib.load()
        val winmm = WinMm.load()
        if (xinput == null && winmm == null) {
            onStatus("Mandos no disponibles en este sistema")
            return
        }
        thread(name = "Gamepad", isDaemon = true) {
            val xState = XInputState()
            val jState = JoyInfoEx()
            val xOn = BooleanArray(4)
            var xPrevious = 0
            val jOn = BooleanArray(JOY_SLOTS)
            val previous = IntArray(JOY_SLOTS)
            var lastScan = 0L
            var last = emptySet<NesButton>()
            var comboHeld = false
            while (true) {
                val now = System.nanoTime()
                val scan = now - lastScan > SCAN_NANOS
                if (scan) lastScan = now
                val held = mutableSetOf<NesButton>()
                var xConnected = 0
                var jConnected = 0
                var learned = -1

                if (xinput != null) for (index in 0..3) {
                    if (!xOn[index] && !scan) continue
                    if (xinput.XInputGetState(index, xState) == 0) {
                        xOn[index] = true
                        xConnected++
                        held += fromXInput(xState.buttons.toInt() and 0xffff, xState.thumbLX.toInt(), xState.thumbLY.toInt())
                        val xMask = xState.buttons.toInt() and 0xffff
                        val xFresh = xMask and xPrevious.inv()
                        xPrevious = xMask
                        if (!learning) {
                            if ((xFresh and 0x0040) != 0) onHotkey("save")
                            if ((xFresh and 0x0080) != 0) onHotkey("load")
                        }
                    } else {
                        xOn[index] = false
                    }
                }

                if (winmm != null) for (id in 0 until JOY_SLOTS) {
                    if (!jOn[id] && !scan) continue
                    jState.dwSize = 52
                    jState.dwFlags = 0xFF
                    if (winmm.joyGetPosEx(id, jState) == 0) {
                        jOn[id] = true
                        jConnected++
                        val raw = jState.dwButtons
                        val fresh = raw and previous[id].inv()
                        previous[id] = raw
                        if (fresh != 0 && learned < 0) learned = Integer.numberOfTrailingZeros(fresh)
                        if (!learning) for (action in HOTKEY_ACTIONS) {
                            val number = hotkeyIndex(action)
                            if (number in 0..31 && ((fresh ushr number) and 1) != 0) onHotkey(action)
                        }
                        for ((button, number) in mapping) if (((raw ushr number) and 1) != 0) held += button
                        held += fromAxes(jState.dwXpos, jState.dwYpos, jState.dwPOV)
                    } else {
                        jOn[id] = false
                        previous[id] = 0
                    }
                }

                if (scan) {
                    val parts = buildList {
                        if (xConnected > 0) add("$xConnected Xbox (XInput)")
                        if (jConnected > 0) add("$jConnected genérico${if (jConnected == 1) "" else "s"}")
                    }
                    onStatus(if (parts.isEmpty()) "ningún mando conectado" else parts.joinToString(" · "))
                }

                if (learning) {
                    if (learned >= 0) onLearn(learned)
                    if (last.isNotEmpty()) {
                        last = emptySet()
                        onButtons(last)
                    }
                } else {
                    val combo = NesButton.START in held && NesButton.SELECT in held
                    if (combo && !comboHeld) onMenu()
                    comboHeld = combo
                    if (combo) {
                        held -= NesButton.START
                        held -= NesButton.SELECT
                    }
                    if (held != last) {
                        last = held.toSet()
                        onButtons(last)
                    }
                }
                Thread.sleep(if (xOn.any { it } || jOn.any { it }) 4L else 250L)
            }
        }
    }

    private fun fromXInput(mask: Int, lx: Int, ly: Int): Set<NesButton> {
        val buttons = mutableSetOf<NesButton>()
        fun on(bit: Int, button: NesButton) {
            if ((mask and bit) != 0) buttons += button
        }
        on(0x0001, NesButton.UP)
        on(0x0002, NesButton.DOWN)
        on(0x0004, NesButton.LEFT)
        on(0x0008, NesButton.RIGHT)
        on(0x0010, NesButton.START)
        on(0x0020, NesButton.SELECT)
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

    /** Hat switch and left stick of a generic pad. Axes run 0..65535 with the center near 32767. */
    private fun fromAxes(x: Int, y: Int, pov: Int): Set<NesButton> {
        val buttons = mutableSetOf<NesButton>()
        if (pov in 0..35999) {
            if (pov >= 29250 || pov <= 6750) buttons += NesButton.UP
            if (pov in 2250..15750) buttons += NesButton.RIGHT
            if (pov in 11250..24750) buttons += NesButton.DOWN
            if (pov in 20250..33750) buttons += NesButton.LEFT
        }
        val dx = x - 32767
        val dy = y - 32767
        if (abs(dx) > AXIS) buttons += if (dx < 0) NesButton.LEFT else NesButton.RIGHT
        if (abs(dy) > AXIS) buttons += if (dy < 0) NesButton.UP else NesButton.DOWN
        return buttons
    }

    private companion object {
        val STICK: Int get() = (DesktopSettings.get("padDeadzone", "37").toIntOrNull() ?: 37).coerceIn(5, 90) * 32767 / 100
        val AXIS: Int get() = STICK
        const val JOY_SLOTS = 16
        const val SCAN_NANOS = 1_000_000_000L
        val DEFAULT = mapOf(
            NesButton.B to 0, NesButton.A to 1, NesButton.Y to 2, NesButton.X to 3,
            NesButton.L to 4, NesButton.R to 5, NesButton.SELECT to 8, NesButton.START to 9,
        )
    }
}
