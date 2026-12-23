package com.multiemulan.shared

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract as Docs
import android.util.Log
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.LinkedBlockingDeque
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

object AppLog {
    private const val MAX_BYTES = 512 * 1024
    private const val KEEP = 8
    private val logName = Regex("app_\\d{8}_\\d{6}\\.log")
    private data class Entry(val millis: Long, val category: String, val message: String, val error: Throwable?)
    private val queue = LinkedBlockingDeque<Entry>(512)
    private val started = AtomicBoolean()
    private val dropped = AtomicInteger()
    @Volatile private var tree: Uri? = null

    fun start(context: Context, root: Uri?) {
        setTree(root)
        if (!started.compareAndSet(false, true)) return
        val app = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, failure ->
            val entry = Entry(System.currentTimeMillis(), "ERR", "Excepción sin controlar en ${thread.name}", failure)
            if (!queue.offerFirst(entry)) {
                queue.pollLast()
                queue.offerFirst(entry)
            }
            Log.e("AppLog", "Excepción sin controlar en ${thread.name}", failure)
            previous?.uncaughtException(thread, failure)
        }
        Thread({ writeLogs(app) }, "App log writer").apply { isDaemon = true }.start()
    }

    fun setTree(root: Uri?) {
        tree = root
    }

    fun record(category: String, message: String, error: Throwable? = null) {
        if (!queue.offer(Entry(System.currentTimeMillis(), category, message, error))) dropped.incrementAndGet()
    }

    private fun writeLogs(context: Context) {
        val timestamp = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", Locale.ROOT)
        val filename = SimpleDateFormat("'app_'yyyyMMdd_HHmmss'.log'", Locale.ROOT)
        var root: Uri? = null
        var usePrivate = false
        var output: OutputStream? = null
        var size = 0
        var lastFlush = System.nanoTime()

        fun close() {
            val stream = output
            output = null
            size = 0
            stream?.close()
        }

        fun uniqueName(existing: Set<String>, millis: Long): String {
            var candidate = millis
            while (true) {
                val name = filename.format(Date(candidate))
                if (name !in existing) return name
                candidate += 1000
            }
        }

        fun open(millis: Long): OutputStream {
            val selected = root
            if (usePrivate || selected == null) {
                val dir = File(context.filesDir, "logs").apply { mkdirs() }
                val files = dir.list().orEmpty().toSet()
                val name = uniqueName(files, millis)
                return File(dir, name).outputStream().buffered().also {
                    rotate(files) { File(dir, it).delete() }
                }
            }
            val resolver = context.contentResolver
            val base = SafDirectories.root(selected)
            val dir = SafDirectories.directory(resolver, base, "logs")
            val entries = SafDirectories.files(resolver, dir)
            val name = uniqueName(entries.keys, millis)
            val uri = Docs.createDocument(resolver, dir, "application/octet-stream", name)
                ?: throw IOException("No se pudo crear $name en SAF.")
            return (resolver.openOutputStream(uri, "wt") ?: throw IOException("No se pudo abrir $name"))
                .buffered().also {
                    rotate(entries.keys) { old -> Docs.deleteDocument(resolver, entries.getValue(old)) }
                }
        }

        fun append(bytes: ByteArray, millis: Long) {
            if (output == null || size + bytes.size > MAX_BYTES) {
                close()
                output = open(millis)
            }
            output?.write(bytes)
            size += bytes.size
        }

        while (true) {
            val entry = queue.poll(250, TimeUnit.MILLISECONDS)
            val selected = tree
            if (selected != root) {
                runCatching { close() }.onFailure { Log.w("AppLog", "Cierre del registro", it) }
                root = selected
                usePrivate = false
            }
            val bytes = entry?.let {
                val lost = dropped.getAndSet(0)
                val message = it.message.replace('\n', ' ').replace('\r', ' ')
                val stack = it.error?.stackTraceToString()?.take(16_384)
                buildString {
                    append(timestamp.format(Date(it.millis)), " [", it.category, "] ", message)
                    if (lost > 0) append(" droppedLogs=", lost)
                    append('\n')
                    if (stack != null) append(stack, '\n')
                }.toByteArray(Charsets.UTF_8)
            }
            try {
                if (bytes != null) append(bytes, entry.millis)
                val now = System.nanoTime()
                if (entry == null || entry.error != null || now - lastFlush >= 1_000_000_000L) {
                    output?.flush()
                    lastFlush = now
                }
            } catch (failure: Exception) {
                runCatching { close() }
                if (!usePrivate && root != null) {
                    usePrivate = true
                    runCatching {
                        val now = System.currentTimeMillis()
                        val message = "${timestamp.format(Date(now))} [ERR] SAF logs: ${failure.message}\n"
                        append(message.toByteArray(Charsets.UTF_8), now)
                        if (bytes != null) append(bytes, entry.millis)
                        output?.flush()
                    }.onFailure { Log.w("AppLog", "Registro privado", it) }
                } else {
                    Log.w("AppLog", "Registro privado", failure)
                }
            }
        }
    }

    private fun rotate(previous: Set<String>, delete: (String) -> Unit) {
        val old = previous.filter { logName.matches(it) }.sortedDescending().drop(KEEP - 1)
        old.forEach { name -> runCatching { delete(name) } }
    }
}
