package com.multiemulan.shared

import android.content.Context
import android.os.Build
import android.util.AtomicFile
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.URL
import java.net.UnknownHostException
import java.net.ConnectException
import java.net.SocketTimeoutException
import javax.net.ssl.SSLException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.ZipInputStream
import javax.net.ssl.HttpsURLConnection
import org.json.JSONObject

data class InstalledCore(val version: String, val sha256: String, val buildTime: Long = 0)

class CoreStore(context: Context) {
    private val app = context.applicationContext
    val abi: String = when (File(app.applicationInfo.nativeLibraryDir).name) {
        "arm64" -> "arm64-v8a"
        "x86_64" -> "x86_64"
        else -> Build.SUPPORTED_ABIS.first()
    }

    private fun directory(core: CoreSpec) = File(app.noBackupFilesDir, "cores/${core.name}/$abi")
    private fun metadata(core: CoreSpec) = AtomicFile(File(directory(core), "installed.json"))

    fun installed(core: CoreSpec): InstalledCore? {
        return try {
            val json = JSONObject(metadata(core).readFully().decodeToString())
            val info = InstalledCore(json.getString("version"), json.getString("sha256"), json.optLong("buildTime"))
            if (!info.sha256.matches(Regex("[0-9a-f]{64}"))) return null
            info.takeIf { core.bundled || binary(core, it).isFile }
        } catch (_: Exception) {
            null
        }
    }

    fun bundledFile(core: CoreSpec): File = File(app.applicationInfo.nativeLibraryDir, core.library)

    fun recordBundled(core: CoreSpec): InstalledCore? {
        val file = bundledFile(core)
        if (!file.isFile) return null
        val digest = file.sha256().hex()
        installed(core)?.takeIf { it.sha256 == digest }?.let { return it }
        return InstalledCore(probeCoreVersion(file), digest).also { save(core, it) }
    }

    fun verifiedFile(core: CoreSpec): File {
        if (core.bundled) return bundledFile(core)
        val installed = installed(core) ?: throw IOException("Descarga ${core.title} desde el gestor de cores.")
        val file = binary(core, installed)
        if (file.sha256().hex() != installed.sha256) {
            throw IOException("El core instalado está dañado. Actualízalo desde el gestor de cores.")
        }
        return file
    }

    fun install(core: CoreSpec, progress: (Int?) -> Unit): InstalledCore {
        require(!core.bundled)
        if (abi !in core.architectures) throw IOException("Arquitectura no admitida: $abi.")
        val directory = directory(core).apply { mkdirs() }
        val temporary = Files.createTempDirectory(directory.toPath(), "install-").toFile()
        val previous = installed(core)
        try {
            val url = "https://buildbot.libretro.com/nightly/android/latest/$abi/${core.library}"
            val archive = File(temporary, "core.zip")
            archive.outputStream().use { retrieve("$url.zip", it, if (core == CoreSpec.FBNEO) 64L * 1024 * 1024 else 8L * 1024 * 1024, progress) }
            val sidecar = File(temporary, "core.sig")
            sidecar.outputStream().use { retrieve("$url.sig", it, 512) {} }
            progress(null)
            val candidate = File(temporary, core.library)
            ZipInputStream(archive.inputStream().buffered()).use { zip ->
                val entry = zip.nextEntry
                if (entry == null || entry.isDirectory || entry.name != core.library) {
                    throw IOException("El ZIP del Buildbot no contiene el core esperado.")
                }
                candidate.outputStream().use { copyBounded(zip, it, if (core == CoreSpec.FBNEO) 192L * 1024 * 1024 else 16L * 1024 * 1024) }
                zip.closeEntry()
                if (zip.nextEntry != null) throw IOException("El ZIP del core contiene entradas inesperadas.")
            }

            CoreBinary.checkArchitecture(candidate, abi)
            val digest = candidate.sha256()
            val time = BuildbotSignature.verify(sidecar.readBytes(), core.library, digest)
            if (previous != null && time < previous.buildTime) {
                throw IOException("El Buildbot devolvió una compilación anterior a la instalada.")
            }
            if (!candidate.setReadOnly()) throw IOException("No se pudo proteger el binario instalado.")
            val version = probeCoreVersion(candidate)
            val info = InstalledCore(version, digest.hex(), time)
            val destination = binary(core, info)
            Files.move(candidate.toPath(), destination.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            save(core, info)
            previous?.takeIf { it.sha256 != info.sha256 }?.let { binary(core, it).delete() }
            return info
        } finally {
            temporary.deleteRecursively()
        }
    }

    fun delete(core: CoreSpec) {
        require(!core.bundled)
        val directory = directory(core)
        if (directory.exists() && !directory.deleteRecursively()) {
            throw IOException("No se pudo borrar el core.")
        }
    }

    private fun binary(core: CoreSpec, info: InstalledCore) = File(directory(core), "${info.sha256}.so")

    private fun save(core: CoreSpec, info: InstalledCore) {
        val bytes = JSONObject().put("version", info.version).put("sha256", info.sha256)
            .put("buildTime", info.buildTime).toString().encodeToByteArray()
        val file = metadata(core)
        val stream = file.startWrite()
        try {
            stream.write(bytes)
            file.finishWrite(stream)
        } catch (failure: Exception) {
            file.failWrite(stream)
            throw failure
        }
    }
}

internal object CoreBinary {
    fun checkArchitecture(file: File, abi: String) {
        val expected = when (abi) {
            "arm64-v8a" -> 183
            "x86_64" -> 62
            else -> throw IOException("Arquitectura no admitida: $abi.")
        }
        val header = ByteArray(64)
        java.io.DataInputStream(file.inputStream()).use { it.readFully(header) }
        if (header[0] != 0x7f.toByte() || header.copyOfRange(1, 4).decodeToString() != "ELF" ||
            header[4] != 2.toByte() || header[5] != 1.toByte() ||
            header[16] != 3.toByte() || header[17] != 0.toByte() ||
            header[18].toInt() and 255 != expected || header[19] != 0.toByte()
        ) throw IOException("El binario del core no corresponde a $abi.")
    }
}

private fun retrieve(url: String, output: OutputStream, limit: Long, progress: (Int?) -> Unit) {
    val connection = URL(url).openConnection() as HttpsURLConnection
    connection.instanceFollowRedirects = false
    connection.connectTimeout = 12000
    connection.readTimeout = 15000
    try {
        if (connection.responseCode != 200) {
            throw IOException("El Buildbot respondió HTTP ${connection.responseCode}.")
        }
        val length = connection.contentLengthLong
        if (length > limit) throw IOException("La descarga supera el tamaño permitido.")
        var last = -1
        connection.inputStream.use { input ->
            copyBounded(input, output, limit) { bytes ->
                if (length > 0) {
                    val percent = (bytes * 100 / length).toInt().coerceAtMost(100)
                    if (percent != last) {
                        last = percent
                        progress(percent)
                    }
                }
            }
        }
    } catch (failure: UnknownHostException) {
        throw IOException("No se pudo localizar el Buildbot. Comprueba la conexión a internet.", failure)
    } catch (failure: ConnectException) {
        throw IOException("No se pudo conectar al Buildbot. Comprueba la conexión a internet.", failure)
    } catch (failure: SocketTimeoutException) {
        throw IOException("El Buildbot tardó demasiado en responder. Inténtalo de nuevo.", failure)
    } catch (failure: SSLException) {
        throw IOException("No se pudo verificar la conexión HTTPS con el Buildbot.", failure)
    } finally {
        connection.disconnect()
    }
}

private fun copyBounded(input: InputStream, output: OutputStream, limit: Long, progress: (Long) -> Unit = {}) {
    val buffer = ByteArray(8192)
    var count = 0L
    while (true) {
        val read = input.read(buffer)
        if (read < 0) return
        count += read
        if (count > limit) throw IOException("El archivo supera el tamaño permitido.")
        output.write(buffer, 0, read)
        progress(count)
    }
}

private fun ByteArray.hex(): String = joinToString("") { "%02x".format(it) }
