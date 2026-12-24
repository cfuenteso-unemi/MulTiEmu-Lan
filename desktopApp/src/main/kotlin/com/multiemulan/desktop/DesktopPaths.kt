package com.multiemulan.desktop

import java.io.File

/** Per-user folders. On Windows they live under %APPDATA%/MulTiEmu-Lan. */
object DesktopPaths {
    val base: File = File(System.getenv("APPDATA") ?: System.getProperty("user.home"), "MulTiEmu-Lan").apply { mkdirs() }
    val cores: File = File(base, "cores").apply { mkdirs() }
    val saves: File = File(base, "saves").apply { mkdirs() }
    val system: File = File(base, "system").apply { mkdirs() }
}
