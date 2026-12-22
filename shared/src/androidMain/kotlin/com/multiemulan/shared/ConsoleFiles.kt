package com.multiemulan.shared

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract as Docs
import android.provider.DocumentsContract.Document as Doc
import android.util.AtomicFile
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException

/** A session keeps the same tree until it closes. All document operations run off the UI thread. */
class ConsoleFiles(private val context: Context, val tree: Uri?, private val console: Console) {
    private val resolver = context.contentResolver
    private val key = console.name.lowercase()
    private val folders = mutableMapOf<String, Uri>()

    private fun entries(parent: Uri, filesOnly: Boolean = false): Map<String, Uri> {
        val children = Docs.buildChildDocumentsUriUsingTree(parent, Docs.getDocumentId(parent))
        return resolver.query(children, arrayOf(Doc.COLUMN_DISPLAY_NAME, Doc.COLUMN_DOCUMENT_ID, Doc.COLUMN_MIME_TYPE), null, null, null)
            ?.use { cursor -> buildMap {
                while (cursor.moveToNext()) if (!filesOnly || cursor.getString(2) != Doc.MIME_TYPE_DIR) put(cursor.getString(0), Docs.buildDocumentUriUsingTree(parent, cursor.getString(1)))
            } } ?: throw IOException("No se pudo leer la carpeta seleccionada.")
    }

    private fun child(parent: Uri, name: String, type: String): Uri =
        entries(parent)[name] ?: Docs.createDocument(resolver, parent, type, name)
            ?: throw IOException("No se pudo crear $name.")

    private fun folder(name: String): Uri = folders.getOrPut(name) {
        val root = requireNotNull(tree)
        val base = Docs.buildDocumentUriUsingTree(root, Docs.getTreeDocumentId(root))
        val emulators = child(base, "emulators", Doc.MIME_TYPE_DIR)
        child(child(emulators, key, Doc.MIME_TYPE_DIR), name, Doc.MIME_TYPE_DIR)
    }

    fun initialize() {
        for (name in listOf("roms", "saves", "savestates", "backups", "bios", "cache", "covers", "shaders")) folder(name)
    }

    private fun local(dir: String): File = if (dir == "covers") File(context.cacheDir, "covers/$key")
        else File(context.filesDir, "emulators/$key/$dir")

    fun names(dir: String): Set<String> = if (tree == null) local(dir).list().orEmpty().toSet()
        else entries(folder(dir), filesOnly = true).keys

    private fun checked(name: String): String {
        require(name.isNotBlank() && name != "." && name != ".." && '/' !in name && '\\' !in name)
        return name
    }

    fun read(dir: String, name: String, limit: Int = 32 * 1024 * 1024): ByteArray? {
        checked(name)
        val stream = if (tree == null) {
            val file = File(local(dir), name)
            if (!file.exists()) return null
            AtomicFile(file).openRead()
        } else {
            val uri = entries(folder(dir))[name] ?: return null
            resolver.openInputStream(uri) ?: throw IOException("No se pudo abrir $name.")
        }
        return stream.use { input ->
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
            val uri = child(folder(dir), name, if (dir == "covers") "image/png" else "application/octet-stream")
            resolver.openOutputStream(uri, "wt")?.use { it.write(data) } ?: throw IOException("No se pudo guardar $name.")
        }
    }

    fun remove(dir: String, name: String) {
        checked(name)
        if (tree == null) check(File(local(dir), name).delete())
        else entries(folder(dir))[name]?.let { check(Docs.deleteDocument(resolver, it)) }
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
        const val FLAGS = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
    }
}
