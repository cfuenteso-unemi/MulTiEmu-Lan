package com.multiemulan.app

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.multiemulan.shared.Console
import com.multiemulan.shared.ConsoleFiles
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.net.URL
import java.security.MessageDigest
import java.text.Normalizer
import javax.net.ssl.HttpsURLConnection
import org.json.JSONObject

internal class CoverStorageException(cause: Exception) : IOException(cause.localizedMessage, cause)

internal object BoxArt {
    private val tags = Regex("""\[[^]]*]|\([^)]*\)""")
    private val managed = Regex("""box-[a-f0-9]{64}\.png""")
    private val catalogs = mutableMapOf<String, List<String>>()
    private val aliases = mapOf("esmeralda" to "emerald", "rojo fuego" to "firered",
        "verde hoja" to "leafgreen", "rubi" to "ruby", "zafiro" to "sapphire")

    @Synchronized fun clear(files: ConsoleFiles) {
        files.names("covers").filter(managed::matches).forEach { files.remove("covers", it) }
    }

    private fun words(title: String): Set<String> {
        var normalized = Normalizer.normalize(title.replace(tags, " "), Normalizer.Form.NFD)
            .replace(Regex("""\p{M}+"""), "").lowercase().replace(Regex("[^a-z0-9]+"), " ").trim()
        for ((alias, english) in aliases) normalized = normalized.replace(Regex("\\b$alias\\b"), english)
        return normalized.split(' ').filter { it.isNotEmpty() && it !in setOf("version", "edicion", "edition") }.toSet()
    }

    private fun fetch(url: String, limit: Int): ByteArray? {
        val connection = URL(url).openConnection() as HttpsURLConnection
        try {
            connection.instanceFollowRedirects = true
            connection.connectTimeout = 6000
            connection.readTimeout = 10000
            connection.setRequestProperty("User-Agent", "MulTiEmu-Lan")
            val status = connection.responseCode
            if (status == 404) return null
            if (status != 200) throw IOException("HTTP $status")
            return connection.inputStream.use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(16384)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    if (output.size() + count > limit) throw IOException("Respuesta demasiado grande")
                    output.write(buffer, 0, count)
                }
                output.toByteArray()
            }
        } finally { connection.disconnect() }
    }

    @Synchronized fun load(game: LibraryGame, files: ConsoleFiles, fallback: ConsoleFiles, download: Boolean): Bitmap? {
        val title = File(game.name).nameWithoutExtension.let { if (game.console == Console.NEOGEO) com.multiemulan.shared.NeoGeoSets.title(it) else it }
        val hash = MessageDigest.getInstance("SHA-256").digest(title.toByteArray()).joinToString("") { "%02x".format(it) }
        val name = "box-$hash.png"
        val limit = 4 * 1024 * 1024
        val stored = runCatching { files.read("covers", name, limit) }.getOrNull()
            ?: if (files.tree != null) fallback.read("covers", name, limit) else null
        stored?.let { decode(it) }?.let { return it }
        if (!download) return null
        val system = when (game.console) {
            Console.GBA -> "Nintendo_-_Game_Boy_Advance"
            Console.SNES -> "Nintendo_-_Super_Nintendo_Entertainment_System"
            Console.NES -> "Nintendo_-_Nintendo_Entertainment_System"
            Console.NEOGEO -> "SNK_-_Neo_Geo"
        }
        val repo = "libretro-thumbnails/$system"
        val raw = "https://raw.githubusercontent.com/$repo/master/Named_Boxarts/"
        val clean = title.replace(tags, " ").replace('_', ' ').replace(Regex("\\s+"), " ").trim()
        var bytes = fetch(raw + Uri.encode("$clean.png"), limit)
        if (bytes == null) {
            val catalog = catalogs.getOrPut(repo) {
                val index = fetch("https://api.github.com/repos/$repo/git/trees/master:Named_Boxarts", 24 * 1024 * 1024)
                    ?: throw IOException("Catálogo no disponible")
                val json = JSONObject(index.toString(Charsets.UTF_8))
                if (json.optBoolean("truncated")) throw IOException("Catálogo incompleto")
                val entries = json.getJSONArray("tree")
                buildList {
                    for (i in 0 until entries.length()) {
                        val path = entries.getJSONObject(i).getString("path")
                        if (path.endsWith(".png")) add(path)
                    }
                }
            }
            val wanted = words(clean)
            if (wanted.isEmpty()) return null
            val best = catalog.mapNotNull { filename ->
                val tokens = words(filename.removeSuffix(".png"))
                if (!tokens.containsAll(wanted)) null else filename to (tokens.size - wanted.size)
            }.minWithOrNull(compareBy<Pair<String,Int>> { it.second }.thenBy { it.first.length }.thenBy { it.first })
                ?.first ?: return null
            bytes = fetch(raw + Uri.encode(best), limit) ?: return null
        }
        val image = decode(bytes) ?: throw IOException("Imagen no válida")
        try { files.write("covers", name, bytes) } catch (failure: Exception) {
            if (files.tree == null) throw CoverStorageException(failure)
            try { fallback.write("covers", name, bytes) }
            catch (storage: Exception) { throw CoverStorageException(storage) }
        }
        return image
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
