package com.multiemulan.desktop

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.multiemulan.shared.Console
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.text.Normalizer
import javax.imageio.ImageIO
import kotlin.math.roundToInt

/** Box art from the libretro-thumbnails repositories, cached under %APPDATA%/MulTiEmu-Lan/covers. */
object DesktopCovers {
    private fun folder(console: Console): File = DesktopStorage.dir(console, "covers")
    private val tags = Regex("""\[[^]]*]|\([^)]*\)""")
    private val catalogs = mutableMapOf<String, List<String>>()
    private val aliases = mapOf("esmeralda" to "emerald", "rojo fuego" to "firered",
        "verde hoja" to "leafgreen", "rubi" to "ruby", "zafiro" to "sapphire")

    fun clear() {
        if (DesktopStorage.root == null) return
        Console.entries.forEach { console ->
            folder(console).listFiles().orEmpty().filter { it.name.startsWith("box-") }.forEach { it.delete() }
        }
    }

    private fun words(title: String): Set<String> {
        var normalized = Normalizer.normalize(title.replace(tags, " "), Normalizer.Form.NFD)
            .replace(Regex("""\p{M}+"""), "").lowercase().replace(Regex("[^a-z0-9]+"), " ").trim()
        for ((alias, english) in aliases) normalized = normalized.replace(Regex("\\b$alias\\b"), english)
        return normalized.split(' ').filter { it.isNotEmpty() && it !in setOf("version", "edicion", "edition") }.toSet()
    }

    private fun fetch(url: String, limit: Int): ByteArray? {
        val connection = URL(url).openConnection() as HttpURLConnection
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
        } finally {
            connection.disconnect()
        }
    }

    private fun encode(name: String) = URLEncoder.encode(name, "UTF-8").replace("+", "%20")

    private fun unescape(raw: String): String = Regex("""\\u([0-9a-fA-F]{4})""")
        .replace(raw) { it.groupValues[1].toInt(16).toChar().toString() }
        .replace("\\\"", "\"").replace("\\/", "/").replace("\\\\", "\\")

    @Synchronized
    fun load(game: LibraryGame, download: Boolean): ImageBitmap? {
        val title = DesktopLibrary.title(game)
        val hash = MessageDigest.getInstance("SHA-256").digest(title.toByteArray()).joinToString("") { "%02x".format(it) }
        val cached = File(folder(game.console), "box-$hash.png")
        val limit = 4 * 1024 * 1024
        if (cached.isFile) decode(cached.readBytes())?.let { return it }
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
        var bytes = fetch(raw + encode("$clean.png"), limit)
        if (bytes == null) {
            val catalog = catalogs.getOrPut(repo) {
                val index = fetch("https://api.github.com/repos/$repo/git/trees/master:Named_Boxarts", 24 * 1024 * 1024)
                    ?: throw IOException("Catálogo no disponible")
                val json = index.toString(Charsets.UTF_8)
                if (Regex(""""truncated"\s*:\s*true""").containsMatchIn(json)) throw IOException("Catálogo incompleto")
                Regex(""""path"\s*:\s*"((?:[^"\\]|\\.)*\.png)"""").findAll(json).map { unescape(it.groupValues[1]) }.toList()
            }
            val wanted = words(clean)
            if (wanted.isEmpty()) return null
            val best = catalog.mapNotNull { filename ->
                val tokens = words(filename.removeSuffix(".png"))
                if (!tokens.containsAll(wanted)) null else filename to (tokens.size - wanted.size)
            }.minWithOrNull(compareBy<Pair<String, Int>> { it.second }.thenBy { it.first.length }.thenBy { it.first })
                ?.first ?: return null
            bytes = fetch(raw + encode(best), limit) ?: return null
        }
        val image = decode(bytes) ?: throw IOException("Imagen no válida")
        val temp = File(cached.parentFile, cached.name + ".tmp")
        temp.writeBytes(bytes)
        Files.move(temp.toPath(), cached.toPath(), StandardCopyOption.REPLACE_EXISTING)
        return image
    }

    private fun decode(bytes: ByteArray): ImageBitmap? {
        val image = ImageIO.read(ByteArrayInputStream(bytes)) ?: return null
        if (image.width !in 1..8192 || image.height !in 1..8192) return null
        val scale = 512.0 / maxOf(image.width, image.height)
        if (scale >= 1.0) return image.toComposeImageBitmap()
        val width = (image.width * scale).roundToInt().coerceAtLeast(1)
        val height = (image.height * scale).roundToInt().coerceAtLeast(1)
        val small = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
        val graphics = small.createGraphics()
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
        graphics.drawImage(image, 0, 0, width, height, null)
        graphics.dispose()
        return small.toComposeImageBitmap()
    }
}
