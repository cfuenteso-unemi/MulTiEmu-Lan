package com.multiemulan.desktop

import com.multiemulan.shared.Console
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

data class LibraryGame(val name: String, val console: Console, val file: File)

object DesktopLibrary {
    fun consoleOf(file: File): Console? = when (file.extension.lowercase()) {
        "nes" -> Console.NES
        "sfc", "smc" -> Console.SNES
        "gba" -> Console.GBA
        else -> null
    }

    /** ROMs in each console's roms folder (and one level of subfolders), sorted by name. */
    fun scan(): List<LibraryGame> = Console.entries.flatMap { console ->
        DesktopStorage.dir(console, "roms").walkTopDown().maxDepth(2)
            .filter { it.isFile && consoleOf(it) == console }
            .map { LibraryGame(it.name, console, it) }
            .toList()
    }.sortedBy { it.name.lowercase() }

    /** Copies [source] into the roms folder of its console unless an identical copy is already there. */
    @Synchronized
    fun keep(source: File): LibraryGame {
        val console = checkNotNull(consoleOf(source)) { "Formato no admitido: .${source.extension}" }
        val dir = DesktopStorage.dir(console, "roms")
        val extension = source.extension.lowercase()
        val stem = source.nameWithoutExtension.take(100).ifBlank { "ROM" }
        var target = File(dir, "$stem.$extension")
        var suffix = 1
        while (target.exists()) {
            if (target.canonicalFile == source.canonicalFile || Files.mismatch(target.toPath(), source.toPath()) == -1L) {
                return LibraryGame(target.name, console, target)
            }
            suffix++
            target = File(dir, "$stem ($suffix).$extension")
        }
        val temp = File(dir, target.name + ".tmp")
        Files.copy(source.toPath(), temp.toPath(), StandardCopyOption.REPLACE_EXISTING)
        Files.move(temp.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE)
        return LibraryGame(target.name, console, target)
    }
}
