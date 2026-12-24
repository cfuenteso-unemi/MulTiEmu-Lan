package com.multiemulan.desktop

import java.io.File

/** App-owned folders (settings and cores). The user's library lives in [DesktopStorage]. */
object DesktopPaths {
    val base: File = File(System.getenv("APPDATA") ?: System.getProperty("user.home"), "MulTiEmu-Lan").apply { mkdirs() }
    val cores: File = File(base, "cores").apply { mkdirs() }
}
