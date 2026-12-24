package com.multiemulan.desktop

import com.multiemulan.shared.Console
import java.io.File
import java.io.IOException

/**
 * Same layout as the Android app: <root>/emulators/<nes|snes|gba>/<roms, saves, savestates, backups, bios, cache, covers, shaders, logs>.
 * Cores stay under %APPDATA%/MulTiEmu-Lan/cores.
 */
object DesktopStorage {
    private val folders = listOf("roms", "saves", "savestates", "backups", "bios", "cache", "covers", "shaders", "logs")

    @Volatile
    var root: File? = DesktopSettings.get("storageRoot").takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.isDirectory }
        private set

    init {
        root?.let { runCatching { create(it) } }
    }

    fun dir(console: Console, name: String): File {
        val base = checkNotNull(root) { "Configura tu carpeta primero." }
        return File(base, "emulators/${console.name.lowercase()}/$name").apply { mkdirs() }
    }

    fun configure(folder: File) {
        if (!folder.isDirectory) throw IOException("La carpeta no existe.")
        create(folder)
        root = folder
        DesktopSettings.set("storageRoot", folder.absolutePath)
    }

    private fun create(base: File) {
        for (console in Console.entries) for (name in folders) {
            val dir = File(base, "emulators/${console.name.lowercase()}/$name")
            if (!dir.isDirectory && !dir.mkdirs()) throw IOException("No se pudo crear $dir")
        }
    }
}
