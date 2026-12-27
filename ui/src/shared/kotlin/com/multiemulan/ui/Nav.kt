package com.multiemulan.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager

/**
 * Lets something other than the keyboard (a gamepad) move the focus of the interface. Each window of the app
 * registers with [NavTarget]; the PC app asks for a move and the handler of the window that has the focus does it.
 */
object UiNav {
    class Handler(val root: Boolean, val move: (FocusDirection) -> Boolean)

    private val handlers = mutableListOf<Handler>()

    @Synchronized fun add(handler: Handler) {
        handlers += handler
    }

    @Synchronized fun remove(handler: Handler) {
        handlers -= handler
    }

    /** Moves the focus in [direction] in the main window ([mainFocused]) or in the newest dialog. False if nobody could. */
    fun move(direction: FocusDirection, mainFocused: Boolean): Boolean {
        val handler = synchronized(this) {
            if (mainFocused) handlers.firstOrNull { it.root } else handlers.lastOrNull { !it.root }
        } ?: return false
        return handler.move(direction)
    }
}

/** Registers the window that contains it. The first move also gives the focus to the first element if nothing had it. */
@Composable
fun NavTarget(root: Boolean = false) {
    val focus = LocalFocusManager.current
    DisposableEffect(focus) {
        var engaged = false
        val handler = UiNav.Handler(root) { direction ->
            val moved = focus.moveFocus(direction) || (!engaged && focus.moveFocus(FocusDirection.Next))
            engaged = true
            if (moved) UiSounds.move()
            moved
        }
        UiNav.add(handler)
        onDispose { UiNav.remove(handler) }
    }
}
