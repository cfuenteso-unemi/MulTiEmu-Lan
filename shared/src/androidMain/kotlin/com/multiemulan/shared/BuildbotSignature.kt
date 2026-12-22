package com.multiemulan.shared

import java.io.IOException
import java.math.BigInteger
import java.nio.ByteBuffer
import java.security.KeyFactory
import java.security.MessageDigest
import java.security.Signature
import java.security.spec.X509EncodedKeySpec

// Production Android keys and sidecar format from Libretro RetroArch core_signing_keys.h
// and tools/core_sign.py. The upstream test key is deliberately excluded.
internal object BuildbotSignature {
    private val keys = listOf(
        "04f534748b009c942ec76a9ada57866b03c4768aaabeb6c29de039bd12c4405c1564454a94b2fbe94fe8ae48606a629961360508d0b87b37e8c7d3343c6ea15e2b",
        "0495f969445ab4ec4fb6b10ccc18ae3184f93c9a2567a5c0fb795cebff642cb7ee6ed8a586d19299878e7bfbb5d9c085d938bf0cd62a6ec96e1b5eb758a518ce04",
    ).map { value -> value.chunked(2).map { it.toInt(16).toByte() }.toByteArray() }

    fun verify(sidecar: ByteArray, library: String, digest: ByteArray): Long {
        fun invalid(): Nothing = throw IOException("Firma del Buildbot inválida o no reconocida.")
        val name = library.encodeToByteArray()
        val headerSize = 57 + name.size
        if (sidecar.size != headerSize + 64 ||
            !sidecar.copyOfRange(0, 8).contentEquals("RACSIG01".encodeToByteArray()) ||
            sidecar[56].toInt() and 255 != name.size ||
            !sidecar.copyOfRange(57, headerSize).contentEquals(name) ||
            !sidecar.copyOfRange(24, 56).contentEquals(digest)
        ) invalid()

        val keyId = sidecar.copyOfRange(8, 16)
        val point = keys.firstOrNull {
            MessageDigest.getInstance("SHA-256").digest(it).copyOf(8).contentEquals(keyId)
        } ?: invalid()
        val prefix = byteArrayOf(0x30, 0x59, 0x30, 0x13, 0x06, 0x07, 0x2a, 0x86.toByte(), 0x48,
            0xce.toByte(), 0x3d, 0x02, 0x01, 0x06, 0x08, 0x2a, 0x86.toByte(), 0x48,
            0xce.toByte(), 0x3d, 0x03, 0x01, 0x07, 0x03, 0x42, 0)
        val publicKey = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(prefix + point))
        val r = derInteger(sidecar.copyOfRange(headerSize, headerSize + 32))
        val s = derInteger(sidecar.copyOfRange(headerSize + 32, sidecar.size))
        val verifier = Signature.getInstance("SHA256withECDSA")
        verifier.initVerify(publicKey)
        verifier.update(sidecar, 0, headerSize)
        if (!verifier.verify(byteArrayOf(0x30, (r.size + s.size).toByte()) + r + s)) invalid()
        return ByteBuffer.wrap(sidecar, 16, 8).long.takeIf { it > 0 } ?: invalid()
    }

    private fun derInteger(raw: ByteArray): ByteArray {
        val bytes = BigInteger(1, raw).toByteArray()
        return byteArrayOf(2, bytes.size.toByte()) + bytes
    }
}
