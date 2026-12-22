package com.multiemulan.app

import com.multiemulan.shared.Console

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class NesRomImporterTest {
    @get:Rule val temporary = TemporaryFolder()
    private val rom = byteArrayOf(0x4e, 0x45, 0x53, 0x1a) + ByteArray(12)

    @Test
    fun copiesUncompressedRom() {
        val result = import(rom, "game.NES")
        assertEquals("game.NES", result.options.single().name)
        assertArrayEquals(rom, result.options.single().file.readBytes())
        result.discard()
        assertFalse(result.directory.exists())
    }

    @Test
    fun zipListsOnlyNesAndKeepsCopiesWithSameBasename() {
        val bytes = zip("docs/readme.txt" to byteArrayOf(1), "a/game.nes" to rom, "b/game.NES" to rom)
        val result = import(bytes, null)
        assertEquals(listOf("a/game.nes", "b/game.NES"), result.options.map { it.name })
        assertEquals(setOf("0.nes", "1.nes"), result.directory.list()!!.toSet())
        result.options.forEach { assertArrayEquals(rom, it.file.readBytes()) }
    }

    @Test
    fun importsSnesFromPlainFileAndMixedZip() {
        val snes = ByteArray(32 * 1024)
        val direct = import(snes, "game.SFC")
        assertEquals("sfc", direct.options.single().file.extension)
        assertArrayEquals(snes, direct.options.single().file.readBytes())
        val result = import(zip("a/game.nes" to rom, "b/game.smc" to snes), "games.zip")
        assertEquals(listOf("nes", "smc"), result.options.map { it.file.extension })
        assertArrayEquals(snes, result.options.last().file.readBytes())
        assertFailure("truncada", byteArrayOf(1), "short.sfc")
    }

    @Test
    fun largeGbaCartridgeCanBeImportedDirectlyOrFromZip() {
        val gba = ByteArray(16 * 1024 * 1024)
        for (result in listOf(import(gba, "game.GBA"), import(zip("folder/game.gba" to gba), "game.zip"))) {
            val copy = result.options.single()
            assertEquals("gba", copy.file.extension)
            assertEquals(gba.size.toLong(), copy.file.length())
            assertEquals(Console.GBA, SelectedGame(copy.name, copy.file).core.console)
            result.discard()
        }
    }

    @Test
    fun zipRejectsUnsafePathsAndRemovesPartialCopies() {
        for (path in listOf("../escaped.nes", "a/../../escaped.nes", "a\\..\\escaped.nes", "/absolute.nes", "C:/drive.nes")) {
            assertFailure("ruta insegura", zip("good.nes" to rom, path to rom), "roms.zip")
        }
    }

    @Test
    fun zipReportsEmptySelection() {
        assertFailure("no contiene", zip("readme.txt" to rom, "folder.nes/" to byteArrayOf()), "roms.zip")
    }

    @Test
    fun zipWithTruncatedDirectoryIsDamaged() {
        val bytes = zip("game.nes" to rom)
        assertFailure("dañado", bytes.copyOf(bytes.size - 8), "roms.zip")
    }

    @Test
    fun zipWithWrongPayloadCrcIsDamaged() {
        val bytes = zip("game.nes" to rom, stored = true)
        bytes[30 + "game.nes".length + rom.lastIndex] = 1
        assertFailure("dañado", bytes, "roms.zip")
    }

    @Test
    fun zipWithEncryptedFlagReportsPassword() {
        val bytes = zip("game.nes" to rom)
        val centralHeader = bytes.indices.first { index ->
            bytes.copyOfRange(index, minOf(bytes.size, index + 4))
                .contentEquals(byteArrayOf(0x50, 0x4b, 0x01, 0x02))
        }
        bytes[6] = (bytes[6].toInt() or 1).toByte()
        bytes[centralHeader + 8] = (bytes[centralHeader + 8].toInt() or 1).toByte()
        assertFailure("contraseña", bytes, "roms.zip")
    }

    @Test
    fun rejectsTruncatedNesAndUnsupportedInput() {
        assertFailure("cabecera iNES", rom.copyOf(4), "game.nes")
        assertFailure("Selecciona", byteArrayOf(0x42), "game.bin")
    }

    @Test
    fun zipRejectsEntryOverSizeLimit() {
        val oversized = rom.copyOf(8 * 1024 * 1024 + 1)
        assertFailure("límites", zip("large.nes" to oversized), "roms.zip")
    }

    @Test
    fun zipRejectsCombinedExpansionOverLimit() {
        val large = rom.copyOf(8 * 1024 * 1024)
        val entries = Array(5) { "game-$it.nes" to large }
        assertFailure("límites", zip(*entries), "roms.zip")
    }

    @Test
    fun zipRejectsTooManyFilesAndCandidates() {
        val entries = Array(513) { "file-$it.txt" to byteArrayOf() }
        assertFailure("límites", zip(*entries), "roms.zip")
        val candidates = Array(33) { "game-$it.nes" to rom }
        assertFailure("límites", zip(*candidates), "roms.zip")
    }

    @Test
    fun rejectsPlainRomAndArchiveOverInputSizeLimit() {
        for ((label, limit) in listOf("game.nes" to 8 * 1024 * 1024, "games.zip" to 64 * 1024 * 1024)) {
            val root = temporary.newFolder()
            val input = object : InputStream() {
                private var index = 0
                override fun read(): Int =
                    if (index > limit) -1 else rom.getOrElse(index++) { 0 }.toInt()
            }
            val error = assertThrows(RomImportException::class.java) {
                NesRomImporter.import(input, label, root)
            }
            assertTrue(error.message.orEmpty().contains("límites"))
            assertEquals(emptyList<File>(), root.listFiles()!!.toList())
        }
    }

    private fun import(bytes: ByteArray, name: String?): ImportedRoms =
        NesRomImporter.import(bytes.inputStream(), name, temporary.newFolder())

    private fun assertFailure(expected: String, bytes: ByteArray, name: String) {
        val root = temporary.newFolder()
        val error = assertThrows(RomImportException::class.java) {
            NesRomImporter.import(bytes.inputStream(), name, root)
        }
        assertTrue(error.message, error.message.orEmpty().contains(expected))
        assertEquals(emptyList<File>(), root.listFiles()!!.toList())
    }

    private fun zip(vararg files: Pair<String, ByteArray>, stored: Boolean = false): ByteArray {
        val output = ByteArrayOutputStream()
        ZipOutputStream(output).use { zip ->
            for ((name, bytes) in files) {
                val entry = ZipEntry(name)
                if (stored) {
                    entry.method = ZipEntry.STORED
                    entry.size = bytes.size.toLong()
                    entry.crc = CRC32().apply { update(bytes) }.value
                }
                zip.putNextEntry(entry)
                zip.write(bytes)
                zip.closeEntry()
            }
        }
        return output.toByteArray()
    }
}
