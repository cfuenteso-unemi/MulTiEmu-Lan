package com.multiemulan.shared

import java.io.IOException
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class BuildbotSignatureTest {
    @get:Rule val temporary = TemporaryFolder()

    // Public Buildbot sidecar for Snes9x ARM64, captured 2026-12-21.
    private val sidecar = (
        "5241435349473031d28989b6af403a92000000006b28cce6" +
        "59a0f4c1c5067467e6ef132a6764da2758f7687e05ee3c2d386cfbade99951c5" +
        "1a736e657339785f6c6962726574726f5f616e64726f69642e736f" +
        "3e9d88fe9aa781572ef761754353112fa4fdb085850115c408be81e05a8dc8bd3403" +
        "98c02668e74458cf9180d2383ae92088b44f348fb320f8e92c208b34db8e"
    ).chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    private val name = "snes9x_libretro_android.so"

    @Test
    fun verifiesOfficialSignatureAndRejectsChangedDigestAndHeader() {
        val digest = sidecar.copyOfRange(24, 56)
        assertTrue(BuildbotSignature.verify(sidecar, name, digest) > 0)
        assertThrows(IOException::class.java) {
            BuildbotSignature.verify(sidecar, name, digest.copyOf().also { it[0] = 0 })
        }
        assertThrows(IOException::class.java) {
            BuildbotSignature.verify(sidecar.copyOf().also { it[23] = 0 }, name, digest)
        }
        assertThrows(IOException::class.java) {
            BuildbotSignature.verify(sidecar, "other.so", digest)
        }
    }

    @Test
    fun rejectsWrongArchitectureAndNonElf() {
        val file = temporary.newFile()
        val elf = ByteArray(64)
        byteArrayOf(0x7f, 0x45, 0x4c, 0x46, 2, 1).copyInto(elf)
        elf[16] = 3
        elf[18] = 183.toByte()
        file.writeBytes(elf)
        CoreBinary.checkArchitecture(file, "arm64-v8a")
        assertThrows(IOException::class.java) { CoreBinary.checkArchitecture(file, "x86_64") }
        elf[0] = 0
        file.writeBytes(elf)
        assertThrows(IOException::class.java) { CoreBinary.checkArchitecture(file, "arm64-v8a") }
    }
}
