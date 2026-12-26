package com.multiemulan.desktop

import com.multiemulan.ui.SettingsStore

/** The settings of the PC app: same keys and screen as Android, saved in settings.properties. */
object DesktopStore {
    init {
        // Before the settings screen was shared, the filter was saved as smooth=true/false.
        if (DesktopSettings.get("filter").isEmpty() && DesktopSettings.get("smooth") == "true") DesktopSettings.set("filter", "1")
    }

    val store = SettingsStore(
        read = { key ->
            when (val value = DesktopSettings.get(key)) {
                "true" -> 1
                "false" -> 0
                else -> value.toIntOrNull()
            }
        },
        write = { key, value -> DesktopSettings.set(key, value.toString()) },
    )
}
