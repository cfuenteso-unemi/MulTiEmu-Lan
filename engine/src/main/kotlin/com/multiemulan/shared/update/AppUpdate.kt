package com.multiemulan.shared.update

import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest

/** One file of a GitHub release. [sha256] comes from the digest GitHub computes for the upload, when it has one. */
data class ReleaseAsset(val name: String, val url: String, val size: Long, val sha256: String?)

data class ReleaseInfo(
    val tag: String,
    val version: String,
    val title: String,
    val notes: String,
    val prerelease: Boolean,
    val pageUrl: String,
    val assets: List<ReleaseAsset>,
) {
    fun asset(suffix: String): ReleaseAsset? = assets.firstOrNull { it.name.endsWith(suffix, ignoreCase = true) }
}

/**
 * Looks for a newer published release of MulTiEmu-Lan on GitHub and downloads its file for this platform.
 * Drafts are never visible here: a release only reaches the apps once it is published. Prereleases count.
 * Everything downloaded is checked against its SHA-256 before it is handed to the installer.
 */
object AppUpdate {
    const val REPO = "cfuenteso-unemi/MulTiEmu-Lan"
    const val ANDROID_SUFFIX = "-android.apk"
    const val PC_SUFFIX = "-pc.zip"
    private const val MAX_DOWNLOAD = 400L * 1024 * 1024
    private val trustedHosts = listOf("github.com", "githubusercontent.com")
    private val sha = Regex("[0-9a-f]{64}")

    fun versionParts(text: String): List<Int>? {
        val match = Regex("""^v?(\d+)\.(\d+)(?:\.(\d+))?""").find(text.trim()) ?: return null
        val major = match.groupValues[1].toIntOrNull() ?: return null
        val minor = match.groupValues[2].toIntOrNull() ?: return null
        return listOf(major, minor, match.groupValues[3].toIntOrNull() ?: 0)
    }

    fun compare(first: String, second: String): Int {
        val a = versionParts(first) ?: return 0
        val b = versionParts(second) ?: return 0
        for (i in 0..2) if (a[i] != b[i]) return a[i].compareTo(b[i])
        return 0
    }

    /** False when either version cannot be read, so an unknown local version never asks for an update. */
    fun isNewer(candidate: String, current: String): Boolean {
        if (versionParts(candidate) == null || versionParts(current) == null) return false
        return compare(candidate, current) > 0
    }

    fun parseReleases(json: String): List<ReleaseInfo> {
        val root = MiniJson.parse(json) as? List<*> ?: return emptyList()
        return root.mapNotNull { item ->
            val release = item as? Map<*, *> ?: return@mapNotNull null
            if (release["draft"] == true) return@mapNotNull null
            val tag = release["tag_name"] as? String ?: return@mapNotNull null
            if (versionParts(tag) == null) return@mapNotNull null
            val assets = (release["assets"] as? List<*>).orEmpty().mapNotNull { entry ->
                val asset = entry as? Map<*, *> ?: return@mapNotNull null
                val name = asset["name"] as? String ?: return@mapNotNull null
                val url = asset["browser_download_url"] as? String ?: return@mapNotNull null
                val state = asset["state"] as? String
                if (state != null && state != "uploaded") return@mapNotNull null
                val digest = (asset["digest"] as? String)?.removePrefix("sha256:")?.lowercase()?.takeIf { sha.matches(it) }
                ReleaseAsset(name, url, (asset["size"] as? Number)?.toLong() ?: -1L, digest)
            }
            ReleaseInfo(
                tag, tag.trimStart('v', 'V'), (release["name"] as? String).orEmpty().ifBlank { tag },
                (release["body"] as? String).orEmpty(), release["prerelease"] == true,
                (release["html_url"] as? String).orEmpty(), assets,
            )
        }
    }

    fun newest(releases: List<ReleaseInfo>, current: String, assetSuffix: String): ReleaseInfo? =
        releases.filter { isNewer(it.version, current) && it.asset(assetSuffix) != null }
            .maxWithOrNull(Comparator { x, y -> compare(x.version, y.version) })

    fun fetchLatest(current: String, assetSuffix: String): ReleaseInfo? =
        newest(parseReleases(text("https://api.github.com/repos/$REPO/releases?per_page=20", 2 * 1024 * 1024)), current, assetSuffix)

    fun download(release: ReleaseInfo, asset: ReleaseAsset, target: File, progress: (Int) -> Unit, cancelled: () -> Boolean) {
        if (!asset.url.startsWith("https://github.com/$REPO/releases/download/")) {
            throw IOException("La release apunta a una dirección inesperada.")
        }
        if (asset.size > MAX_DOWNLOAD) throw IOException("La descarga supera el tamaño permitido.")
        val expected = asset.sha256 ?: checksumFromSums(release, asset.name)
            ?: throw IOException("La release no incluye la suma de verificación de ${asset.name}.")
        target.parentFile?.mkdirs()
        target.delete()
        val partial = File(target.parentFile, target.name + ".part")
        val digest = MessageDigest.getInstance("SHA-256")
        val connection = open(asset.url)
        try {
            val total = if (asset.size > 0) asset.size else connection.contentLengthLong
            var done = 0L
            var last = -1
            connection.inputStream.use { input ->
                partial.outputStream().use { output ->
                    val buffer = ByteArray(32768)
                    while (true) {
                        if (cancelled()) throw IOException("Descarga cancelada.")
                        val count = input.read(buffer)
                        if (count < 0) break
                        done += count
                        if (done > MAX_DOWNLOAD) throw IOException("La descarga supera el tamaño permitido.")
                        digest.update(buffer, 0, count)
                        output.write(buffer, 0, count)
                        if (total > 0) {
                            val percent = (done * 100 / total).toInt().coerceAtMost(100)
                            if (percent != last) {
                                last = percent
                                progress(percent)
                            }
                        }
                    }
                }
            }
            if (asset.size > 0 && done != asset.size) throw IOException("La descarga quedó incompleta.")
            val actual = digest.digest().joinToString("") { "%02x".format(it) }
            if (!actual.equals(expected, ignoreCase = true)) throw IOException("La suma SHA-256 no coincide. Se descartó el archivo.")
            Files.move(partial.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
        } finally {
            connection.disconnect()
            partial.delete()
        }
    }

    private fun checksumFromSums(release: ReleaseInfo, name: String): String? {
        val sums = release.asset("SHA256SUMS.txt") ?: return null
        if (!sums.url.startsWith("https://github.com/$REPO/releases/download/")) return null
        val line = Regex("""^([0-9a-fA-F]{64})\s+\*?(.+?)\s*$""")
        return text(sums.url, 64 * 1024).lineSequence()
            .mapNotNull { line.find(it.trim()) }
            .firstOrNull { it.groupValues[2] == name }?.groupValues?.get(1)?.lowercase()
    }

    private fun trusted(url: URL) =
        url.protocol == "https" && trustedHosts.any { url.host == it || url.host.endsWith(".$it") }

    private fun open(start: String): HttpURLConnection {
        var url = URL(start)
        repeat(6) {
            if (!trusted(url)) throw IOException("Dirección no permitida: ${url.host}.")
            val connection = url.openConnection() as HttpURLConnection
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 10000
            connection.readTimeout = 20000
            connection.setRequestProperty("User-Agent", "MulTiEmu-Lan")
            connection.setRequestProperty("Accept", "application/vnd.github+json, application/octet-stream")
            val code = connection.responseCode
            if (code in 300..399) {
                val next = connection.getHeaderField("Location")
                connection.disconnect()
                url = URL(url, next ?: throw IOException("Redirección sin destino."))
            } else if (code == 200) {
                return connection
            } else {
                connection.disconnect()
                throw IOException("GitHub respondió HTTP $code.")
            }
        }
        throw IOException("Demasiadas redirecciones.")
    }

    private fun text(url: String, limit: Int): String {
        val connection = open(url)
        try {
            val output = java.io.ByteArrayOutputStream()
            connection.inputStream.use { input ->
                val buffer = ByteArray(8192)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    if (output.size() + count > limit) throw IOException("Respuesta demasiado grande.")
                    output.write(buffer, 0, count)
                }
            }
            return output.toString(Charsets.UTF_8.name())
        } finally {
            connection.disconnect()
        }
    }
}

/** Small JSON reader: objects become Map, arrays List, numbers Long or Double. Enough for the GitHub releases API. */
object MiniJson {
    fun parse(text: String): Any? {
        val parser = Parser(text)
        val value = parser.value()
        parser.skip()
        if (parser.index != text.length) throw IllegalArgumentException("JSON inválido")
        return value
    }

    private class Parser(private val s: String) {
        var index = 0

        fun skip() {
            while (index < s.length && s[index].isWhitespace()) index++
        }

        private fun fail(): Nothing = throw IllegalArgumentException("JSON inválido en $index")

        private fun peek(): Char {
            skip()
            if (index >= s.length) fail()
            return s[index]
        }

        fun value(): Any? = when (val c = peek()) {
            '{' -> obj()
            '[' -> arr()
            '"' -> str()
            't' -> word("true", true)
            'f' -> word("false", false)
            'n' -> word("null", null)
            else -> if (c == '-' || c.isDigit()) num() else fail()
        }

        private fun word(text: String, result: Any?): Any? {
            if (!s.startsWith(text, index)) fail()
            index += text.length
            return result
        }

        private fun num(): Any {
            val start = index
            while (index < s.length && (s[index].isDigit() || s[index] in "+-.eE")) index++
            val text = s.substring(start, index)
            return text.toLongOrNull() ?: text.toDoubleOrNull() ?: fail()
        }

        private fun str(): String {
            index++
            val out = StringBuilder()
            while (true) {
                if (index >= s.length) fail()
                val c = s[index++]
                if (c == '"') return out.toString()
                if (c != '\\') {
                    out.append(c)
                    continue
                }
                if (index >= s.length) fail()
                when (val e = s[index++]) {
                    'n' -> out.append('\n')
                    't' -> out.append('\t')
                    'r' -> out.append('\r')
                    'b' -> out.append('\b')
                    'f' -> out.append('\u000C')
                    'u' -> {
                        if (index + 4 > s.length) fail()
                        out.append(s.substring(index, index + 4).toInt(16).toChar())
                        index += 4
                    }
                    else -> out.append(e)
                }
            }
        }

        private fun arr(): List<Any?> {
            index++
            val list = ArrayList<Any?>()
            if (peek() == ']') {
                index++
                return list
            }
            while (true) {
                list.add(value())
                when (peek()) {
                    ',' -> index++
                    ']' -> {
                        index++
                        return list
                    }
                    else -> fail()
                }
            }
        }

        private fun obj(): Map<String, Any?> {
            index++
            val map = LinkedHashMap<String, Any?>()
            if (peek() == '}') {
                index++
                return map
            }
            while (true) {
                if (peek() != '"') fail()
                val key = str()
                if (peek() != ':') fail()
                index++
                map[key] = value()
                when (peek()) {
                    ',' -> index++
                    '}' -> {
                        index++
                        return map
                    }
                    else -> fail()
                }
            }
        }
    }
}
