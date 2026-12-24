package com.multiemulan.desktop

import java.io.File
import java.util.Properties

/** Small key=value file under %APPDATA%/MulTiEmu-Lan. */
object DesktopSettings {
    private val file = File(DesktopPaths.base, "settings.properties")
    private val values = Properties().apply {
        if (file.isFile) runCatching { file.inputStream().use { stream -> load(stream) } }
    }

    fun get(key: String, default: String = ""): String = values.getProperty(key, default)

    @Synchronized
    fun set(key: String, value: String) {
        values.setProperty(key, value)
        if (DesktopInstance.number == 1) runCatching { file.outputStream().use { stream -> values.store(stream, null) } }
    }
}
