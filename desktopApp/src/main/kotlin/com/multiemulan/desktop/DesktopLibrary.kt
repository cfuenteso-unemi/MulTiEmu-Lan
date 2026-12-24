package com.multiemulan.desktop

import com.multiemulan.shared.Console
import java.io.File

data class LibraryGame(val name: String, val console: Console, val file: File)

object DesktopLibrary {
    val defaultFolder: File = File(DesktopPaths.base, "roms").apply { mkdirs() }

    fun consoleOf(file: File): Console? = when (file.extension.lowercase()) {
        "nes" -> Console.NES
        "sfc", "smc" -> Console.SNES
        "gba" -> Console.GBA
        else -> null
    }

    /** ROMs in [root] and up to two levels of subfolders, sorted by name. */
    fun scan(root: File): List<LibraryGame> = root.walkTopDown().maxDepth(3)
        .filter { it.isFile }
        .mapNotNull { file -> consoleOf(file)?.let { LibraryGame(file.name, it, file) } }
        .sortedBy { it.name.lowercase() }
        .toList()
}
