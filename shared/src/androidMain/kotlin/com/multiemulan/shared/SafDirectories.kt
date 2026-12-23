package com.multiemulan.shared

import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract as Docs
import android.provider.DocumentsContract.Document as Doc
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap

internal object SafDirectories {
    private data class Key(val authority: String?, val tree: String, val parent: String, val name: String)
    private class Slot {
        var known: Uri? = null
        var pending: Uri? = null
    }

    private data class Entry(val name: String, val uri: Uri, val isDirectory: Boolean)

    private val slots = ConcurrentHashMap<Key, Slot>()
    private val columns = arrayOf(Doc.COLUMN_DISPLAY_NAME, Doc.COLUMN_DOCUMENT_ID, Doc.COLUMN_MIME_TYPE)

    fun root(tree: Uri): Uri = Docs.buildDocumentUriUsingTree(tree, Docs.getTreeDocumentId(tree))

    fun directory(resolver: ContentResolver, parent: Uri, name: String): Uri {
        val key = Key(parent.authority, Docs.getTreeDocumentId(parent), Docs.getDocumentId(parent), name)
        val slot = slots.computeIfAbsent(key) { Slot() }
        return synchronized(slot) {
            val existing = exactDirectory(resolver, parent, name)
                ?: (slot.pending ?: slot.known)?.takeIf { hasDirectoryName(resolver, it, name) }
                // Ask the provider for the complete child list again before creating anything.
                ?: exactDirectory(resolver, parent, name)
            if (existing != null) {
                slot.known = existing
                slot.pending = null
                return@synchronized existing
            }

            // A provider can return a URI before the document becomes visible in queries.
            if (slot.pending != null) throw IOException("El proveedor SAF todavía no confirmó la carpeta $name.")
            val document = Docs.createDocument(resolver, parent, Doc.MIME_TYPE_DIR, name)
            slot.pending = document?.let { Docs.buildDocumentUriUsingTree(parent, Docs.getDocumentId(it)) }
            val canonical = slot.pending?.takeIf { hasDirectoryName(resolver, it, name) }
                ?: exactDirectory(resolver, parent, name)
                ?: throw IOException("El proveedor SAF no confirmó la carpeta $name.")
            slot.known = canonical
            slot.pending = null
            canonical
        }
    }

    fun directories(resolver: ContentResolver, parent: Uri): Map<String, Uri> =
        entries(resolver, parent).filter { it.isDirectory }.associate { it.name to it.uri }

    fun files(resolver: ContentResolver, parent: Uri): Map<String, Uri> =
        entries(resolver, parent).filterNot { it.isDirectory }.associate { it.name to it.uri }

    private fun exactDirectory(resolver: ContentResolver, parent: Uri, name: String): Uri? {
        val matches = entries(resolver, parent).filter { it.name == name }
        return matches.firstOrNull { it.isDirectory }?.uri
            ?: if (matches.isNotEmpty()) throw IOException("Ya existe un archivo llamado $name.") else null
    }

    private fun entries(resolver: ContentResolver, parent: Uri): List<Entry> {
        val children = Docs.buildChildDocumentsUriUsingTree(parent, Docs.getDocumentId(parent))
        return resolver.query(children, columns, null, null, null)?.use { cursor ->
            if (cursor.extras.getBoolean(Docs.EXTRA_LOADING)) {
                throw IOException("El proveedor SAF todavía está cargando la carpeta.")
            }
            buildList {
                while (cursor.moveToNext()) {
                    add(Entry(cursor.getString(0), Docs.buildDocumentUriUsingTree(parent, cursor.getString(1)),
                        cursor.getString(2) == Doc.MIME_TYPE_DIR))
                }
            }
        } ?: throw IOException("No se pudo leer la carpeta seleccionada.")
    }

    private fun hasDirectoryName(resolver: ContentResolver, uri: Uri, name: String): Boolean =
        resolver.query(uri, columns, null, null, null)?.use { cursor ->
            cursor.moveToFirst() && cursor.getString(0) == name && cursor.getString(2) == Doc.MIME_TYPE_DIR
        } == true
}
