package com.multiemulan.app

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.multiemulan.shared.Console
import com.multiemulan.shared.ConsoleFiles
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.URL
import java.security.MessageDigest
import javax.net.ssl.HttpsURLConnection

internal object BoxArt {
    private val cleaned = Regex("""(?:\s*\([^()]*\)|\s*\[[^\[\]]*\])+$""")
    private val managed = Regex("""box-[a-f0-9]{64}\.png""")

    @Synchronized fun clear(files: ConsoleFiles) {
        files.names("covers").filter(managed::matches).forEach { files.remove("covers", it) }
    }

    @Synchronized fun load(game: SelectedGame, files: ConsoleFiles, download: Boolean): Bitmap? {
        val title = File(game.name).nameWithoutExtension
        val key = MessageDigest.getInstance("SHA-256").digest(title.toByteArray()).joinToString("") { "%02x".format(it) }
        val name = "box-$key.png"
        files.read("covers", name, 4 * 1024 * 1024)?.let { bytes -> decode(bytes)?.let { return it } }
        if (!download) return null
        val system = when (game.core.console) {
            Console.NES -> "Nintendo - Nintendo Entertainment System"
            Console.SNES -> "Nintendo - Super Nintendo Entertainment System"
            Console.GBA -> "Nintendo - Game Boy Advance"
        }
        val base = title.replace(cleaned, "").trim()
        for (candidate in listOf(title, base, "$base (USA)", "$base (Europe)", "$base (World)").distinct()) {
            val entry = Uri.encode(candidate.replace('&', '_') + ".png")
            val url = URL("https://thumbnails.libretro.com/${Uri.encode(system)}/Named_Boxarts/$entry")
            val connection = url.openConnection() as HttpsURLConnection
            try {
                connection.connectTimeout = 4000
                connection.readTimeout = 5000
                if (connection.responseCode != 200) continue
                val bytes = connection.inputStream.use { input ->
                    val output = ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        if (output.size() + count > 4 * 1024 * 1024) return null
                        output.write(buffer, 0, count)
                    }
                    output.toByteArray()
                }
                val bitmap = decode(bytes) ?: continue
                files.write("covers", name, bytes)
                return bitmap
            } finally { connection.disconnect() }
        }
        return null
    }

    private fun decode(bytes: ByteArray): Bitmap? {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        if (options.outWidth !in 1..8192 || options.outHeight !in 1..8192) return null
        options.inJustDecodeBounds = false
        while (maxOf(options.outWidth, options.outHeight) / options.inSampleSize.coerceAtLeast(1) > 512)
            options.inSampleSize = options.inSampleSize.coerceAtLeast(1) * 2
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
    }
}
