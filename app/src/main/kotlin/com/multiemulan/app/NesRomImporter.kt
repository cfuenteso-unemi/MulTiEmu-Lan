package com.multiemulan.app

import me.zhanghai.android.libarchive.Archive
import me.zhanghai.android.libarchive.ArchiveEntry
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.file.Files
import java.util.zip.CRC32
import java.util.zip.ZipFile

private const val MAX_ROM_BYTES = 8L * 1024 * 1024
private const val MAX_ARCHIVE_BYTES = 64L * 1024 * 1024
private const val MAX_EXTRACTED_BYTES = 32L * 1024 * 1024
private const val MAX_ENTRIES = 512
private const val MAX_ROMS = 32
private const val ARCADE_ARCHIVE_BYTES = 256L * 1024 * 1024
private const val BUFFER_SIZE = 8192
private const val TOO_LARGE = "El archivo supera los límites de importación."
private const val ENCRYPTED = "El archivo está protegido con contraseña."
private const val DAMAGED = "El archivo está dañado o usa un formato de compresión incompatible."
private val NES_MAGIC = byteArrayOf(0x4e, 0x45, 0x53, 0x1a)
private val RAR_MAGIC = byteArrayOf(0x52, 0x61, 0x72, 0x21, 0x1a, 0x07)

internal class RomImportException(message: String, cause: Throwable? = null) : IOException(message, cause)

internal data class ImportedRom(val name: String, val file: File)

internal class ImportedRoms(val directory: File, val options: List<ImportedRom>) {
    fun discard() {
        directory.deleteRecursively()
    }
}

internal object NesRomImporter {
    fun import(input: InputStream, name: String?, privateRoot: File): ImportedRoms {
        Files.createDirectories(privateRoot.toPath())
        val directory = Files.createTempDirectory(privateRoot.toPath(), "nes-").toFile()
        var successful = false
        try {
            val source = input.buffered()
            source.mark(8)
            val magic = source.readNBytesCompat(8)
            source.reset()

            val roms = RomCollector(directory)
            when {
                magic.startsWith(NES_MAGIC) -> {
                    val label = name?.takeIf { it.endsWith(".nes", ignoreCase = true) } ?: "ROM.nes"
                    roms.add(label) { output -> source.copyLimited(output, MAX_ROM_BYTES) }
                }
                magic.startsWith(RAR_MAGIC) || name.hasExtension(".rar") ->
                    withArchive(source, directory, MAX_ARCHIVE_BYTES) { readRar(it, roms) }
                magic.startsWith(byteArrayOf(0x50, 0x4b)) || name.hasExtension(".zip") ->
                    withArchive(source, directory, ARCADE_ARCHIVE_BYTES) {
                        readZip(it, roms)
                        if (roms.options.isEmpty()) roms.addArchive(it, name)
                    }
                name?.romExtension() in setOf(".sfc", ".smc", ".gba") ->
                    roms.add(checkNotNull(name)) { output -> source.copyLimited(output, romLimit(name)) }
                name.hasExtension(".nes") -> throw RomImportException("La ROM NES está dañada o no tiene cabecera iNES.")
                else -> throw RomImportException("Selecciona un archivo .nes, .sfc, .smc, .gba, .zip o .rar.")
            }

            if (roms.options.isEmpty()) throw RomImportException("El archivo no contiene ninguna ROM .nes, .sfc, .smc o .gba.")
            return ImportedRoms(directory, roms.options.toList()).also { successful = true }
        } catch (failure: RomImportException) {
            throw failure
        } catch (failure: IOException) {
            val detail = failure.message.orEmpty()
            val message = when {
                listOf("encrypt", "passphrase", "password").any { detail.contains(it, ignoreCase = true) } ->
                    ENCRYPTED
                detail.contains("Invalid ZIP entry name", ignoreCase = true) ->
                    "El archivo contiene una ruta insegura."
                else -> DAMAGED
            }
            throw RomImportException(message, failure)
        } finally {
            if (!successful) directory.deleteRecursively()
        }
    }

    private fun withArchive(
        source: InputStream,
        directory: File,
        limit: Long,
        read: (File) -> Unit,
    ) {
        val archive = File(directory, "archive.tmp")
        try {
            archive.outputStream().use { source.copyLimited(it, limit) }
            read(archive)
        } finally {
            archive.delete()
        }
    }

    private fun readZip(file: File, roms: RomCollector) {
        ZipFile(file).use { zip ->
            if (zip.size() > MAX_ENTRIES) throw RomImportException(TOO_LARGE)
            val entries = zip.entries()
            while (entries.hasMoreElements()) {
                val entry = entries.nextElement()
                val label = safeArchivePath(entry.name)
                if (entry.isDirectory || label.romExtension() == null) continue
                if (entry.size > romLimit(label)) throw RomImportException(TOO_LARGE)

                roms.add(label) { output ->
                    val crc = CRC32()
                    val size = zip.getInputStream(entry).use { input ->
                        input.copyLimited(output, romLimit(label), crc)
                    }
                    if (size != entry.size || crc.value != entry.crc) throw RomImportException(DAMAGED)
                }
            }
        }
    }

    private fun readRar(file: File, roms: RomCollector) {
        val archive = Archive.readNew()
        var failure: Throwable? = null
        try {
            Archive.readSupportFormatRar(archive)
            Archive.readSupportFormatRar5(archive)
            Archive.readOpenFileName(archive, file.absolutePath.toByteArray(Charsets.UTF_8), BUFFER_SIZE.toLong())
            var entryCount = 0
            var declaredBytes = 0L
            val buffer = ByteBuffer.allocate(BUFFER_SIZE)
            while (true) {
                val entry = Archive.readNextHeader(archive)
                if (entry == 0L) break
                if (++entryCount > MAX_ENTRIES) throw RomImportException(TOO_LARGE)
                if (ArchiveEntry.isEncrypted(entry)) throw RomImportException(ENCRYPTED)
                val name = ArchiveEntry.pathnameUtf8(entry)
                    ?: ArchiveEntry.pathname(entry)?.toString(Charsets.UTF_8)
                    ?: throw RomImportException(DAMAGED)
                val label = safeArchivePath(name)
                val regular = ArchiveEntry.filetype(entry) == ArchiveEntry.AE_IFREG
                val declared = ArchiveEntry.size(entry)
                if (regular) {
                    // Incluso omitir entradas de un RAR sólido puede requerir descomprimirlas.
                    if (!ArchiveEntry.sizeIsSet(entry) || declared < 0) throw RomImportException(DAMAGED)
                    if (declared > MAX_EXTRACTED_BYTES - declaredBytes) throw RomImportException(TOO_LARGE)
                    declaredBytes += declared
                }
                if (!regular || ArchiveEntry.hardlinkIsSet(entry) || label.romExtension() == null) {
                    Archive.readDataSkip(archive)
                    continue
                }
                if (declared > romLimit(label)) throw RomImportException(TOO_LARGE)

                roms.add(label) { output ->
                    var size = 0L
                    while (true) {
                        buffer.clear()
                        Archive.readData(archive, buffer)
                        val count = buffer.position()
                        if (count == 0) break
                        size += count
                        if (size > romLimit(label)) throw RomImportException(TOO_LARGE)
                        output.write(buffer.array(), 0, count)
                    }
                    if (size != declared) throw RomImportException(DAMAGED)
                }
            }
        } catch (problem: Throwable) {
            failure = problem
            throw problem
        } finally {
            try {
                Archive.readFree(archive)
            } catch (closeFailure: IOException) {
                if (failure == null) throw closeFailure
                failure.addSuppressed(closeFailure)
            }
        }
    }
}

private class RomCollector(private val directory: File) {
    val options = mutableListOf<ImportedRom>()
    private var totalBytes = 0L

    fun add(label: String, write: (OutputStream) -> Unit) {
        if (options.size == MAX_ROMS) throw RomImportException(TOO_LARGE)
        val extension = checkNotNull(label.romExtension())
        val destination = File(directory, "${options.size}$extension")
        destination.outputStream().buffered().use { file ->
            val bounded = object : OutputStream() {
                override fun write(value: Int) {
                    reserve(1)
                    file.write(value)
                }

                override fun write(bytes: ByteArray, offset: Int, length: Int) {
                    reserve(length)
                    file.write(bytes, offset, length)
                }
            }
            write(bounded)
        }
        if (extension == ".nes" && (destination.length() < 16 ||
            !destination.inputStream().use { it.readNBytesCompat(4).contentEquals(NES_MAGIC) })
        ) {
            throw RomImportException("Una ROM .nes está dañada o no tiene cabecera iNES.")
        }
        if (extension != ".nes" && destination.length() < 512) {
            throw RomImportException("La ROM está vacía o truncada.")
        }
        options.add(ImportedRom(label, destination))
    }

    /** A ZIP without NES, SNES or GBA ROMs is an arcade or Neo Geo set: FBNeo reads the ZIP itself, so it is kept whole. */
    fun addArchive(file: File, name: String?) {
        val ignored = setOf("txt", "nfo", "md", "url", "htm", "html", "jpg", "jpeg", "png", "gif", "diz", "pdf")
        val isSet = ZipFile(file).use { zip ->
            zip.entries().asSequence().any { !it.isDirectory && it.name.substringAfterLast('.', "").lowercase() !in ignored }
        }
        if (!isSet) return
        if (options.size == MAX_ROMS) throw RomImportException(TOO_LARGE)
        val label = name?.takeIf { it.endsWith(".zip", ignoreCase = true) } ?: "ROM.zip"
        val destination = File(directory, "${options.size}.zip")
        file.copyTo(destination)
        options.add(ImportedRom(label, destination))
    }

    private fun reserve(count: Int) {
        totalBytes += count
        if (totalBytes > MAX_EXTRACTED_BYTES) throw RomImportException(TOO_LARGE)
    }
}

private fun safeArchivePath(path: String): String {
    val normalized = path.replace('\\', '/')
    if (normalized.startsWith('/') || ':' in normalized ||
        normalized.any { it.isISOControl() } || normalized.split('/').any { it == ".." }
    ) {
        throw RomImportException("El archivo contiene una ruta insegura.")
    }
    return normalized
}

private fun romLimit(name: String) = if (name.hasExtension(".gba")) 32L * 1024 * 1024 else MAX_ROM_BYTES

private fun String.romExtension(): String? =
    listOf(".nes", ".sfc", ".smc", ".gba").firstOrNull { endsWith(it, ignoreCase = true) }

private fun String?.hasExtension(extension: String) = this?.endsWith(extension, ignoreCase = true) == true

private fun InputStream.copyLimited(output: OutputStream, limit: Long, crc: CRC32? = null): Long {
    val buffer = ByteArray(BUFFER_SIZE)
    var total = 0L
    while (true) {
        val count = read(buffer)
        if (count == -1) return total
        total += count
        if (total > limit) throw RomImportException(TOO_LARGE)
        output.write(buffer, 0, count)
        crc?.update(buffer, 0, count)
    }
}

private fun InputStream.readNBytesCompat(size: Int): ByteArray {
    val buffer = ByteArray(size)
    var offset = 0
    while (offset < size) {
        val count = read(buffer, offset, size - offset)
        if (count == -1) break
        offset += count
    }
    return buffer.copyOf(offset)
}

private fun ByteArray.startsWith(prefix: ByteArray): Boolean =
    size >= prefix.size && prefix.indices.all { this[it] == prefix[it] }
