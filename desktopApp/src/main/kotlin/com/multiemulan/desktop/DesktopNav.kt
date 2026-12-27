package com.multiemulan.desktop

import androidx.compose.ui.focus.FocusDirection
import com.multiemulan.shared.NesButton
import com.multiemulan.ui.UiNav
import java.awt.EventQueue
import java.awt.KeyboardFocusManager
import java.awt.Window
import java.awt.event.KeyEvent
import kotlin.concurrent.thread

/**
 * Lets a gamepad move around the menus of the PC app, with the layout of Xbox and Android pads:
 * the D-pad and the left stick move the focus, the bottom button accepts and the right button goes back.
 * Directions go to the focus manager of the window that has the focus (main window or dialog); if that window
 * did not register, Tab and Shift+Tab are sent instead. Accept and back are sent as Enter and Escape.
 */
object DesktopNav {
    @Volatile var main: Window? = null

    private val directions = mapOf(
        NesButton.UP to FocusDirection.Up, NesButton.DOWN to FocusDirection.Down,
        NesButton.LEFT to FocusDirection.Left, NesButton.RIGHT to FocusDirection.Right,
    )

    @Volatile private var held = emptySet<NesButton>()
    @Volatile private var active = false
    @Volatile private var since = 0L
    @Volatile private var lastRepeat = 0L

    init {
        thread(name = "Gamepad navigation", isDaemon = true) {
            while (true) {
                Thread.sleep(40)
                if (!active) continue
                val button = held.firstOrNull { it in directions } ?: continue
                val now = System.nanoTime()
                if (now - since > 400_000_000L && now - lastRepeat > 110_000_000L) {
                    lastRepeat = now
                    go(button)
                }
            }
        }
    }

    /** [buttons] are the ones held now; [uiActive] is true when the menus, not the game, should react. */
    fun update(buttons: Set<NesButton>, uiActive: Boolean) {
        val fresh = buttons - held
        held = buttons.toSet()
        active = uiActive
        if (!uiActive || fresh.isEmpty()) return
        if (KeyboardFocusManager.getCurrentKeyboardFocusManager().focusedWindow == null) return
        val now = System.nanoTime()
        since = now
        lastRepeat = now
        for (button in fresh) go(button)
    }

    private fun go(button: NesButton) {
        when (button) {
            NesButton.B -> key(KeyEvent.VK_ENTER, 0)
            NesButton.A -> key(KeyEvent.VK_ESCAPE, 0)
            else -> directions[button]?.let { direction ->
                EventQueue.invokeLater {
                    val focused = KeyboardFocusManager.getCurrentKeyboardFocusManager().focusedWindow
                    if (!UiNav.move(direction, focused != null && focused === main)) {
                        val back = direction == FocusDirection.Up || direction == FocusDirection.Left
                        sendKey(KeyEvent.VK_TAB, if (back) KeyEvent.SHIFT_DOWN_MASK else 0)
                    }
                }
            }
        }
    }

    private fun key(code: Int, modifiers: Int) = EventQueue.invokeLater { sendKey(code, modifiers) }

    private fun sendKey(code: Int, modifiers: Int) {
        val target = KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner ?: return
        val time = System.currentTimeMillis()
        val char = if (code == KeyEvent.VK_ENTER) '\n' else KeyEvent.CHAR_UNDEFINED
        target.dispatchEvent(KeyEvent(target, KeyEvent.KEY_PRESSED, time, modifiers, code, char))
        target.dispatchEvent(KeyEvent(target, KeyEvent.KEY_RELEASED, time, modifiers, code, char))
    }
}
