package com.multiemulan.desktop

import java.io.BufferedWriter
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * One text file per session in the logs folder of the console (emulators/<console>/logs): the setup, then a line per
 * second with fps, time per frame, audio buffer, underruns and RTT. The newest 30 files are kept.
 */
class DesktopSessionLog(dir: File, role: String, title: String) {
    private val started = System.nanoTime()
    private var bytes = 0
    private val writer: BufferedWriter?
    val file: File

    init {
        dir.mkdirs()
        dir.listFiles { entry -> entry.isFile && entry.name.startsWith("session-") && entry.extension == "log" }
            ?.sortedBy { it.name }?.dropLast(29)?.forEach { it.delete() }
        val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.ROOT).format(Date())
        file = File(dir, "session-$stamp-$role.log")
        writer = runCatching { file.bufferedWriter(Charsets.UTF_8) }.getOrNull()
        record("registro $title")
        record("sistema ${System.getProperty("os.name")} ${System.getProperty("os.version")} java ${System.getProperty("java.version")} instancia ${DesktopInstance.number}")
    }

    @Synchronized
    fun record(message: String) {
        val out = writer ?: return
        if (bytes > MAX_BYTES) return
        val line = String.format(Locale.ROOT, "%8d ms  %s", (System.nanoTime() - started) / 1_000_000, message.replace('\n', ' '))
        runCatching {
            out.write(line)
            out.newLine()
            out.flush()
        }
        bytes += line.length + 1
    }

    fun close(reason: String) {
        record("fin: $reason")
        runCatching { writer?.close() }
    }

    private companion object {
        const val MAX_BYTES = 1024 * 1024
    }
}
