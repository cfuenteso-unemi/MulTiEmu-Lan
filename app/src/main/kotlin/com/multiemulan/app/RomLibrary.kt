package com.multiemulan.app

import android.content.Context
import android.net.Uri
import com.multiemulan.shared.Console
import com.multiemulan.shared.ConsoleFiles
import java.io.File

internal data class LibraryGame(val name: String, val console: Console, val local: File?)

internal class RomLibrary(private val context: Context) {
    private fun folder(console: Console) = File(context.filesDir, "emulators/${console.name.lowercase()}/roms")

    @Synchronized fun keep(game: SelectedGame): SelectedGame {
        val dir = folder(game.core.console).apply { mkdirs() }
        val ext = game.file.extension.lowercase()
        val leaf = game.name.substringAfterLast('/').substringAfterLast('\\')
        val stem = leaf.substringBeforeLast('.').take(100).ifBlank { "ROM" }
        var target = File(dir, "$stem.$ext")
        var suffix = 1
        while (target.exists()) {
            if (target == game.file || sameContent(target, game.file)) return SelectedGame(target.name, target)
            suffix++
            target = File(dir, "$stem ($suffix).$ext")
        }
        game.file.copyAtomicallyTo(target)
        return SelectedGame(target.name, target)
    }

    private fun sameContent(first: File, second: File): Boolean {
        if (first.length() != second.length()) return false
        first.inputStream().use { left ->
            second.inputStream().use { right ->
                val a = ByteArray(8192)
                val b = ByteArray(8192)
                while (true) {
                    val n = left.read(a)
                    if (n < 0) break
                    if (right.read(b) != n || !a.contentEquals(b)) return false
                }
            }
        }
        return true
    }

    fun scan(tree: Uri?, onError: (String) -> Unit): List<LibraryGame> = buildList<LibraryGame> {
        for (console in Console.entries) {
            val dir = folder(console)
            val files = dir.listFiles().orEmpty().filter { it.isFile }.associateBy { it.name }
            val external = if (tree == null) emptySet() else runCatching {
                ConsoleFiles(context, tree, console).names("roms")
            }.getOrElse { onError(it.message ?: "Error al leer la carpeta"); emptySet() }
            for (name in files.keys + external) {
                val supported = when (console) {
                    Console.NES -> setOf("nes")
                    Console.SNES -> setOf("sfc", "smc")
                    Console.GBA -> setOf("gba")
                    Console.NEOGEO -> setOf("zip")
                }
                if (name.substringAfterLast('.').lowercase() in supported &&
                    !(console == Console.NEOGEO && com.multiemulan.shared.NeoGeoSets.isBios(name.substringBeforeLast('.'))))
                    add(LibraryGame(name, console, files[name]))
            }
        }
    }.sortedBy { it.name.lowercase() }

    fun open(entry: LibraryGame, tree: Uri?): SelectedGame {
        entry.local?.let { return SelectedGame(entry.name, it) }
        if (entry.console == Console.NEOGEO) {
            val dir = folder(Console.NEOGEO).apply { mkdirs() }
            val target = File(dir, entry.name)
            if (!target.isFile) {
                val temp = File(dir, entry.name + ".tmp")
                try {
                    ConsoleFiles(context, requireNotNull(tree), entry.console).copyTo("roms", entry.name, temp)
                    check(temp.renameTo(target)) { "No se pudo guardar el juego." }
                } finally {
                    temp.delete()
                }
            }
            return SelectedGame(entry.name, target)
        }
        val bytes = checkNotNull(ConsoleFiles(context, requireNotNull(tree), entry.console).read("roms", entry.name)) {
            "La ROM ya no está en la carpeta."
        }
        val batch = NesRomImporter.import(bytes.inputStream(), entry.name, File(context.cacheDir, "nes-import"))
        try { return keep(SelectedGame(entry.name, batch.options.single().file)) }
        finally { batch.discard() }
    }
}
