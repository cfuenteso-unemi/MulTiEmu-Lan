package com.multiemulan.shared

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract as Docs
import android.util.AtomicFile
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

/** A session keeps the same tree until it closes. All document operations run off the UI thread. */
class ConsoleFiles(private val context: Context, val tree: Uri?, private val console: Console) {
    private val resolver = context.contentResolver
    private val key = console.name.lowercase()
    private fun childFile(parent: Uri, name: String, type: String): Uri =
        SafDirectories.files(resolver, parent)[name] ?: Docs.createDocument(resolver, parent, type, name)
            ?: throw IOException("No se pudo crear $name.")

    private fun folder(name: String): Uri {
        val base = SafDirectories.root(requireNotNull(tree))
        val emulators = SafDirectories.directory(resolver, base, "emulators")
        val consoleRoot = SafDirectories.directory(resolver, emulators, key)
        return SafDirectories.directory(resolver, consoleRoot, name)
    }

    fun initialize() {
        for (name in listOf("roms", "saves", "savestates", "backups", "bios", "cache", "covers", "shaders", "logs")) folder(name)
    }

    private fun local(dir: String): File = if (dir == "covers") File(context.cacheDir, "covers/$key")
        else File(context.filesDir, "emulators/$key/$dir")

    fun names(dir: String): Set<String> = if (tree == null) local(dir).list().orEmpty().toSet()
        else SafDirectories.files(resolver, folder(dir)).keys

    private fun checked(name: String): String {
        require(name.isNotBlank() && name != "." && name != ".." && '/' !in name && '\\' !in name)
        return name
    }

    fun read(dir: String, name: String, limit: Int = MAX_READ_BYTES): ByteArray? {
        checked(name)
        val stream = if (tree == null) {
            val file = File(local(dir), name)
            if (!file.exists()) return null
            AtomicFile(file).openRead()
        } else {
            val uri = SafDirectories.files(resolver, folder(dir))[name] ?: return null
            resolver.openInputStream(uri) ?: throw IOException("No se pudo abrir $name.")
        }
        return readBytes(stream, limit, name)
    }

    /** Recover a displaced save only after the session has checked both names in the canonical folder. */
    internal fun readDisplacedSave(primary: String, alternate: String, capacity: Long): Pair<String, ByteArray>? {
        if (capacity <= 0) return null
        val base = tree?.let(SafDirectories::root) ?: return null
        val limit = minOf(capacity, MAX_READ_BYTES.toLong()).toInt()
        val duplicates = SafDirectories.directories(resolver, base).entries.mapNotNull { (name, uri) ->
            val number = duplicateEmulators.matchEntire(name)?.groupValues?.get(1)?.toIntOrNull()
            number?.let { Triple(it, name, uri) }
        }.sortedBy { it.first }

        for ((_, name, duplicate) in duplicates) {
            val consoleRoot = SafDirectories.directories(resolver, duplicate)[key] ?: continue
            val saves = SafDirectories.directories(resolver, consoleRoot)["saves"] ?: continue
            val files = SafDirectories.files(resolver, saves)
            for (candidate in listOf(primary, alternate)) {
                val file = files[candidate]?.let { candidate }
                    ?: files.keys.firstOrNull { it.equals(candidate, ignoreCase = true) }
                    ?: continue
                val stream = resolver.openInputStream(files.getValue(file))
                    ?: throw IOException("No se pudo abrir $file.")
                return "$name/$key/saves/$file" to readBytes(stream, limit, file)
            }
        }
        return null
    }

    private fun readBytes(stream: InputStream, limit: Int, name: String): ByteArray =
        stream.use { input ->
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                check(count <= limit - out.size()) { "Archivo demasiado grande: $name." }
                out.write(buffer, 0, count)
            }
            out.toByteArray()
        }

    /** Copies a large file (a Neo Geo ZIP) to [target] without holding it in memory. */
    fun copyTo(dir: String, name: String, target: File) {
        checked(name)
        val stream = if (tree == null) {
            val file = File(local(dir), name)
            if (!file.isFile) throw IOException("No se encontró $name.")
            file.inputStream()
        } else {
            val uri = SafDirectories.files(resolver, folder(dir))[name] ?: throw IOException("No se encontró $name.")
            resolver.openInputStream(uri) ?: throw IOException("No se pudo abrir $name.")
        }
        stream.use { input -> target.outputStream().use { input.copyTo(it) } }
    }

    fun write(dir: String, name: String, data: ByteArray) {
        checked(name)
        if (tree == null) {
            val atomic = AtomicFile(File(local(dir).apply { mkdirs() }, name))
            val out = atomic.startWrite()
            try {
                out.write(data)
                atomic.finishWrite(out)
            } catch (error: Exception) {
                atomic.failWrite(out)
                throw error
            }
        } else {
            val uri = childFile(folder(dir), name, if (dir == "covers") "image/png" else "application/octet-stream")
            resolver.openOutputStream(uri, "wt")?.use { it.write(data) } ?: throw IOException("No se pudo guardar $name.")
        }
    }

    fun remove(dir: String, name: String) {
        checked(name)
        if (tree == null) check(File(local(dir), name).delete())
        else SafDirectories.files(resolver, folder(dir))[name]?.let { check(Docs.deleteDocument(resolver, it)) }
    }

    internal fun openLanLog(name: String): OutputStream {
        checked(name)
        if (tree == null) return File(local("logs").apply { mkdirs() }, name).outputStream()
        val uri = childFile(folder("logs"), name, "text/plain")
        return resolver.openOutputStream(uri, "wt") ?: throw IOException("No se pudo abrir $name.")
    }

    internal fun rotateLanLogs() {
        names("logs").filter { it.startsWith("lan_") && it.endsWith(".log") }
            .sortedDescending().drop(5).forEach { remove("logs", it) }
    }

    fun replaceSave(name: String, data: ByteArray) {
        val previous = read("saves", name)
        if (previous != null && previous.contentEquals(data)) return
        if (previous != null) {
            val prefix = "$name."
            val backup = "$prefix${System.currentTimeMillis()}.bak"
            write("backups", backup, previous)
            check(read("backups", backup)?.contentEquals(previous) == true)
            try {
                write("saves", name, data)
                check(read("saves", name)?.contentEquals(data) == true) { "El proveedor no confirmó el guardado." }
            } catch (error: Exception) {
                runCatching { write("saves", name, previous) }.onFailure(error::addSuppressed)
                throw error
            }
            names("backups").filter { it.startsWith(prefix) && it.endsWith(".bak") &&
                it.removePrefix(prefix).removeSuffix(".bak").toLongOrNull() != null
            }.sortedDescending().drop(5).forEach { remove("backups", it) }
        } else write("saves", name, data)
    }

    companion object {
        private const val MAX_READ_BYTES = 32 * 1024 * 1024
        private val duplicateEmulators = Regex("emulators \\(([1-9][0-9]*)\\)")
        const val FLAGS = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
    }
}
