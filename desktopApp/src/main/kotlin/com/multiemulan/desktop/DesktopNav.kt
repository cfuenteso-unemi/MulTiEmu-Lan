package com.multiemulan.desktop

import com.multiemulan.shared.NesButton
import java.awt.EventQueue
import java.awt.KeyboardFocusManager
import java.awt.event.KeyEvent
import kotlin.concurrent.thread

/**
 * Lets a gamepad move around the menus of the PC app, with the layout of Xbox and Android pads:
 * the D-pad and the left stick move the focus, the bottom button accepts and the right button goes back.
 * It sends the same keys the keyboard would (arrows, Enter, Escape) to the window that has the focus.
 */
object DesktopNav {
    // On the Xbox layout the bottom button is NesButton.B and the right one NesButton.A.
    private val keys = mapOf(
        NesButton.UP to KeyEvent.VK_UP, NesButton.DOWN to KeyEvent.VK_DOWN,
        NesButton.LEFT to KeyEvent.VK_LEFT, NesButton.RIGHT to KeyEvent.VK_RIGHT,
        NesButton.B to KeyEvent.VK_ENTER, NesButton.A to KeyEvent.VK_ESCAPE,
    )
    private val directions = setOf(NesButton.UP, NesButton.DOWN, NesButton.LEFT, NesButton.RIGHT)

    @Volatile private var held = emptySet<NesButton>()
    @Volatile private var active = false
    @Volatile private var since = 0L
    @Volatile private var lastRepeat = 0L

    init {
        thread(name = "Gamepad navigation", isDaemon = true) {
            while (true) {
                Thread.sleep(40)
                if (!active) continue
                val direction = held.firstOrNull { it in directions } ?: continue
                val now = System.nanoTime()
                if (now - since > 400_000_000L && now - lastRepeat > 110_000_000L) {
                    lastRepeat = now
                    keys[direction]?.let(::send)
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
        val now = System.nanoTime()
        since = now
        lastRepeat = now
        for (button in fresh) keys[button]?.let(::send)
    }

    private fun send(code: Int) {
        EventQueue.invokeLater {
            val target = KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner ?: return@invokeLater
            val time = System.currentTimeMillis()
            val char = if (code == KeyEvent.VK_ENTER) '\n' else KeyEvent.CHAR_UNDEFINED
            target.dispatchEvent(KeyEvent(target, KeyEvent.KEY_PRESSED, time, 0, code, char))
            target.dispatchEvent(KeyEvent(target, KeyEvent.KEY_RELEASED, time, 0, code, char))
        }
    }
}
