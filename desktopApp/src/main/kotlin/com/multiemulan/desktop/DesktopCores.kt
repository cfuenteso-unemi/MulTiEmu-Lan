package com.multiemulan.desktop

import com.multiemulan.shared.BuildbotSignature
import com.multiemulan.shared.Console
import com.multiemulan.shared.CoreSpec
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.file.FileSystemException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.zip.ZipInputStream

data class DesktopCoreInfo(
    val console: Console,
    val title: String,
    val license: String,
    val licenseUrl: String,
    val needsConsent: Boolean,
    val installed: Boolean,
    val verified: Boolean,
    val buildTime: Long?,
    val sizeBytes: Long,
)

/**
 * Windows x64 cores from the official libretro Buildbot. Every core is checked against its RACSIG01 sidecar with the
 * same production keys as the Android app, on download and on every launch. Setting verifyCores=false in
 * settings.properties turns the check off, for example for a core you built yourself.
 */
object DesktopCores {
    private const val BASE = "https://buildbot.libretro.com/nightly/windows/x86_64/latest/"
    private const val MAX_ZIP = 128 * 1024 * 1024
    private const val MAX_SIGNATURE = 512

    private fun baseName(console: Console) = when (console) {
        Console.NES -> "fceumm"
        Console.SNES -> "snes9x"
        Console.GBA -> "mgba"
        Console.NEOGEO -> "fbneo"
    }

    fun file(console: Console) = File(DesktopPaths.cores, "${baseName(console)}_libretro.dll")

    /** mGBA with the in-memory link cable, built from your own mGBA tree by desktop-native/build-gba-bridge.ps1. */
    fun bridge() = File(DesktopPaths.cores, "multiemu_mgba_sio.dll")

    fun bridgeAvailable() = bridge().isFile

    /** gpSP with the GBA Wireless Adapter, built by desktop-native/build-gpsp-bridge.ps1. */
    fun gpsp() = File(DesktopPaths.cores, "multiemu_gpsp_rfu.dll")

    fun gpspAvailable() = gpsp().isFile

    private fun sidecar(target: File) = File(target.path + ".sig")

    private val verifying get() = DesktopSettings.get("verifyCores", "true") != "false"

    private fun checkPlatform() {
        val system = System.getProperty("os.name").orEmpty()
        val arch = System.getProperty("os.arch").orEmpty()
        if (!system.startsWith("Windows", ignoreCase = true) || (arch != "amd64" && arch != "x86_64")) {
            throw IOException("Por ahora solo hay cores de Windows x64. Copia el core a ${DesktopPaths.cores}.")
        }
    }

    private fun spec(console: Console) = CoreSpec.entries.first { it.console == console }

    fun info(console: Console): DesktopCoreInfo {
        val spec = spec(console)
        val target = file(console)
        val signature = sidecar(target)
        var buildTime: Long? = null
        var verified = false
        if (target.isFile && signature.isFile) {
            runCatching { BuildbotSignature.verify(signature.readBytes(), target.name, sha256(target)) }
                .onSuccess {
                    buildTime = it
                    verified = true
                }
        }
        return DesktopCoreInfo(console, spec.title, spec.license, spec.licenseUrl, !spec.bundled,
            target.isFile, verified, buildTime, if (target.isFile) target.length() else 0L)
    }

    /** Explicit install or update from the Cores screen. Pressing the button is the user's consent to the license. */
    fun install(console: Console, status: (String) -> Unit) {
        checkPlatform()
        val target = file(console)
        status("Descargando ${target.name}…")
        fetchAndInstall(target, sidecar(target))
    }

    fun delete(console: Console) {
        val target = file(console)
        try {
            Files.deleteIfExists(target.toPath())
        } catch (failure: FileSystemException) {
            throw IOException("El core está en uso por otra ventana. Ciérrala y vuelve a intentarlo.", failure)
        }
        sidecar(target).delete()
    }

    fun ensure(console: Console, status: (String) -> Unit): File {
        val target = file(console)
        checkPlatform()
        if (!target.isFile && !spec(console).bundled) {
            val core = spec(console)
            throw IOException("Instala ${core.title} desde Cores (licencia: ${core.license}).")
        }
        val signature = sidecar(target)
        if (target.isFile) {
            if (!verifying) return target
            if (signature.isFile && isValid(target, signature.readBytes())) return target
            if (!signature.isFile) {
                status("Verificando ${target.name}…")
                val fetched = runCatching { download("$BASE${target.name}.sig", MAX_SIGNATURE) }.getOrNull()
                if (fetched != null && isValid(target, fetched)) {
                    signature.writeBytes(fetched)
                    return target
                }
            }
            status("Actualizando ${target.name}…")
        } else {
            status("Descargando ${target.name}…")
        }
        fetchAndInstall(target, signature)
        return target
    }

    private fun isValid(target: File, sidecar: ByteArray): Boolean =
        runCatching { BuildbotSignature.verify(sidecar, target.name, sha256(target)) }.isSuccess

    private fun fetchAndInstall(target: File, signature: File) {
        val zip = download("$BASE${target.name}.zip", MAX_ZIP)
        val sidecarBytes = if (verifying) download("$BASE${target.name}.sig", MAX_SIGNATURE) else null
        val temp = Files.createTempFile(DesktopPaths.cores.toPath(), "core-", ".part")
        try {
            ZipInputStream(ByteArrayInputStream(zip)).use { archive ->
                while (true) {
                    val entry = archive.nextEntry ?: throw IOException("El archivo descargado no contiene ${target.name}.")
                    if (entry.name.equals(target.name, ignoreCase = true)) {
                        Files.newOutputStream(temp).use { out -> copyLimited(archive, out) }
                        break
                    }
                }
            }
            if (sidecarBytes != null) {
                try {
                    BuildbotSignature.verify(sidecarBytes, target.name, sha256(temp.toFile()))
                } catch (failure: IOException) {
                    throw IOException("${failure.message} Si usas un core compilado por ti, pon verifyCores=false en settings.properties.", failure)
                }
            }
            try {
                Files.move(temp, target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
            } catch (failure: FileSystemException) {
                throw IOException("El core está en uso por otra ventana. Ciérrala y vuelve a intentarlo.", failure)
            }
            if (sidecarBytes != null) signature.writeBytes(sidecarBytes) else signature.delete()
        } finally {
            Files.deleteIfExists(temp)
        }
    }

    private fun download(url: String, limit: Int): ByteArray {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 8000
            connection.readTimeout = 20000
            connection.setRequestProperty("User-Agent", "MulTiEmu-Lan")
            if (connection.responseCode != 200) throw IOException("El Buildbot respondió ${connection.responseCode} para ${url.substringAfterLast('/')}.")
            return connection.inputStream.use { input ->
                val output = java.io.ByteArrayOutputStream()
                copyLimited(input, output, limit.toLong())
                output.toByteArray()
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun sha256(file: File): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { stream ->
            val bytes = ByteArray(8192)
            while (true) {
                val count = stream.read(bytes)
                if (count == -1) break
                digest.update(bytes, 0, count)
            }
        }
        return digest.digest()
    }

    private fun copyLimited(input: InputStream, output: OutputStream, limit: Long = 256L * 1024 * 1024) {
        val buffer = ByteArray(16384)
        var total = 0L
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            total += count
            if (total > limit) throw IOException("La descarga es demasiado grande.")
            output.write(buffer, 0, count)
        }
    }
}
