package com.multiemulan.app

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.nio.file.Files

class RarRomImporterTest {
    private lateinit var root: File
    private val syntheticHeader = byteArrayOf(0x4e, 0x45, 0x53, 0x1a) + ByteArray(12)

    @Before
    fun createImportDirectory() {
        val cache = InstrumentationRegistry.getInstrumentation().targetContext.cacheDir
        root = Files.createTempDirectory(cache.toPath(), "rar-test-").toFile()
    }

    @After
    fun removeImportDirectory() {
        root.deleteRecursively()
    }

    @Test
    fun importsRar4() = assertImported(rar4(syntheticHeader))

    @Test
    fun importsRar5() = assertImported(rar5(syntheticHeader))

    @Test
    fun reportsCorruptRarPayload() {
        val corrupt = syntheticHeader.copyOf().apply { this[lastIndex] = 1 }
        assertRejected(rar4(corrupt), "dañado")
        assertRejected(rar5(corrupt), "dañado")
    }

    @Test
    fun reportsMissingNesInRar() {
        assertRejected(
            hex(
                "526172211A0701003392B5E50A010506000501018080002F12091F2602030B840004840020C7A78B3B" +
                    "8000000A726561646D652E7478740A03026BC95790B791DD01746578741D77565103050400"
            ),
            "no contiene",
        )
    }

    @Test
    fun reportsPasswordForEncryptedRarHeaders() {
        assertRejected(
            hex(
                "526172211A070100C17AF4EB21040000010FA679AC1B58F751BA3B1E4061D7BC0572C96F92A1932774B" +
                    "8505025E89BAC947D08EEE9AB180E53FE9F9F05FBE1CE196F64E840032ED479B5DBF6D8BFA02AC9F5" +
                    "1126E7FD805697F69E2396D742EA310B4BE1326F12F7E36BC45CF3A470A9D3D53CA41AEA3479963B" +
                    "689E6CC06D6471D427449FA9293604A7D00817A0D7477FEDCD2587741A605F8DC2FB9C763896A651" +
                    "891D051202DFCCB207121ED9F7990FF749115ED444016FE8B81D3394AA7C0D6B76A9FD4CA04F2BE6" +
                    "CE3942102768A7D35A6EEAA1183FEAECD5713EB805AF140B53F87AE6E8D7B76F3CF41451"
            ),
            "contraseña",
        )
    }

    private fun assertImported(bytes: ByteArray) {
        val result = NesRomImporter.import(bytes.inputStream(), "sample.rar", root)
        val option = result.options.single()
        assertEquals("sample.nes", option.name)
        assertArrayEquals(syntheticHeader, option.file.readBytes())
    }

    private fun assertRejected(bytes: ByteArray, reason: String) {
        val error = assertThrows(RomImportException::class.java) {
            NesRomImporter.import(bytes.inputStream(), "sample.rar", root)
        }
        assertTrue(error.message, error.message.orEmpty().contains(reason))
        assertTrue(root.listFiles()!!.isEmpty())
    }

    // Archive headers and footers from WinRAR -m0 -ep. The payload is a synthetic iNES header.
    private fun rar4(payload: ByteArray) = hex(
        "526172211A0700CF907300000D000000000000000C5E7420902F0010000000100000000248A009CE" +
            "E4A6955D14300A002000000073616D706C652E6E657300F0C64B81"
    ) + payload + hex("C43D7B00400700")

    private fun rar5(payload: ByteArray) = hex(
        "526172211A0701003392B5E50A0105060005010180800000DB38422602030B90000490002048A009CE" +
            "8000000A73616D706C652E6E65730A03024648BD79B791DD01"
    ) + payload + hex("1D77565103050400")

    private fun hex(value: String): ByteArray =
        value.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}
