package com.multiemulan.desktop

internal val HOTKEY_ACTIONS = listOf("menu", "save", "load", "fullscreen")

// Button numbers of a PlayStation 4 pad seen as a generic gamepad: PS 12, L3 10, R3 11, touch pad 13.
private val HOTKEY_DEFAULTS = mapOf("menu" to 12, "save" to 10, "load" to 11, "fullscreen" to 13)

internal fun hotkeyIndex(action: String): Int =
    DesktopSettings.get("padHot.$action").toIntOrNull() ?: HOTKEY_DEFAULTS.getValue(action)

internal fun hotkeyLabel(action: String) = when (action) {
    "menu" -> "menú rápido"
    "save" -> "guardar estado"
    "load" -> "cargar estado"
    else -> "pantalla completa"
}

internal fun hotkeyButtonName(index: Int) = when (index) {
    8 -> "botón 9 (Share)"
    9 -> "botón 10 (Options)"
    10 -> "botón 11 (L3)"
    11 -> "botón 12 (R3)"
    12 -> "botón 13 (PS)"
    13 -> "botón 14 (panel táctil)"
    else -> "botón ${index + 1}"
}
