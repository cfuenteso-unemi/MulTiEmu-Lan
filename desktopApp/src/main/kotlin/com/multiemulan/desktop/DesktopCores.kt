package com.multiemulan.desktop

import com.multiemulan.shared.Console
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.ZipInputStream

/** Windows x64 cores from the official libretro Buildbot. The signature is not verified yet. */
object DesktopCores {
    private const val MAX_DOWNLOAD = 32L * 1024 * 1024

    private fun baseName(console: Console) = when (console) {
        Console.NES -> "fceumm"
        Console.SNES -> "snes9x"
        Console.GBA -> "mgba"
    }

    fun file(console: Console) = File(DesktopPaths.cores, "${baseName(console)}_libretro.dll")

    fun ensure(console: Console, status: (String) -> Unit): File {
        val target = file(console)
        if (target.isFile) return target
        val system = System.getProperty("os.name").orEmpty()
        val arch = System.getProperty("os.arch").orEmpty()
        if (!system.startsWith("Windows", ignoreCase = true) || (arch != "amd64" && arch != "x86_64")) {
            throw IOException("Por ahora solo hay cores de Windows x64. Copia el core a ${DesktopPaths.cores}.")
        }
        status("Descargando ${target.name}…")
        val temp = Files.createTempFile(DesktopPaths.cores.toPath(), "core-", ".part")
        try {
            val url = URL("https://buildbot.libretro.com/nightly/windows/x86_64/latest/${target.name}.zip")
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 8000
            connection.readTimeout = 20000
            try {
                if (connection.responseCode != 200) throw IOException("El Buildbot respondió ${connection.responseCode}.")
                ZipInputStream(connection.inputStream.buffered()).use { zip ->
                    while (true) {
                        val entry = zip.nextEntry ?: throw IOException("El archivo descargado no contiene ${target.name}.")
                        if (entry.name.equals(target.name, ignoreCase = true)) {
                            Files.newOutputStream(temp).use { out -> copyLimited(zip, out) }
                            break
                        }
                    }
                }
            } finally {
                connection.disconnect()
            }
            Files.move(temp, target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        } finally {
            Files.deleteIfExists(temp)
        }
        return target
    }

    private fun copyLimited(input: InputStream, output: OutputStream) {
        val buffer = ByteArray(16384)
        var total = 0L
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            total += count
            if (total > MAX_DOWNLOAD) throw IOException("La descarga es demasiado grande.")
            output.write(buffer, 0, count)
        }
    }
}
