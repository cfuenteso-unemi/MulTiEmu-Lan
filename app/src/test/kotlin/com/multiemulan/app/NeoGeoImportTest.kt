package com.multiemulan.app

import com.multiemulan.shared.CoreSpec
import com.multiemulan.shared.NeoGeoSets
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class NeoGeoImportTest {
    @get:Rule val temporary = TemporaryFolder()

    private fun zip(vararg files: Pair<String, ByteArray>): ByteArray {
        val output = ByteArrayOutputStream()
        ZipOutputStream(output).use { zip ->
            for ((name, bytes) in files) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(bytes)
                zip.closeEntry()
            }
        }
        return output.toByteArray()
    }

    @Test
    fun arcadeZipIsKeptWholeAndUsesFbneo() {
        val bytes = zip("ms2_p1.p1" to ByteArray(64) { it.toByte() }, "ms2_c1.c1" to ByteArray(64), "readme.txt" to byteArrayOf(1))
        val result = NesRomImporter.import(bytes.inputStream(), "mslug2.zip", temporary.newFolder())
        val kept = result.options.single()
        assertEquals("mslug2.zip", kept.name)
        assertEquals("zip", kept.file.extension)
        assertArrayEquals(bytes, kept.file.readBytes())
        assertEquals(CoreSpec.FBNEO, SelectedGame(kept.name, kept.file).core)
        result.discard()
    }

    @Test
    fun knownTitlesAndBiosSets() {
        assertEquals("Metal Slug 2", NeoGeoSets.title("MSLUG2"))
        assertEquals("kf2k2zzz", NeoGeoSets.title("kf2k2zzz"))
        assertTrue(NeoGeoSets.isBios("neogeo"))
        assertFalse(NeoGeoSets.isBios("mslug"))
    }
}
