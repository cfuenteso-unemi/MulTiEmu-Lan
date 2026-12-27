package com.multiemulan.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.multiemulan.shared.update.AppUpdate
import com.multiemulan.shared.update.ReleaseInfo
import com.multiemulan.ui.UpdateActions
import com.multiemulan.ui.UpdateDialog
import com.multiemulan.ui.UpdateModel
import com.multiemulan.ui.UpdateState
import java.io.File
import java.io.IOException
import java.util.concurrent.Executors
import java.util.zip.ZipFile
import kotlin.system.exitProcess

/**
 * Same flow as the Android app: look for a newer GitHub release, download the zip, verify its SHA-256 and, when the user
 * agrees, close the app, copy the new files over the install folder and open it again. That only works for a copy that
 * came from the release zip (it has MulTiEmu-Lan.bat); from the IDE the release page opens instead.
 */
object DesktopUpdater {
    val model = UpdateModel()
    private val worker = Executors.newSingleThreadExecutor { task -> Thread(task, "Updater").apply { isDaemon = true } }
    @Volatile private var cancelled = false
    private var release: ReleaseInfo? = null
    private var archive: File? = null
    private var stopApp: () -> Unit = {}

    private val folder get() = File(DesktopPaths.base.toString(), "updates")

    fun actions(stop: () -> Unit): UpdateActions {
        stopApp = stop
        return UpdateActions(
            download = ::download, install = ::install, openPermission = {},
            later = { model.state = UpdateState.Hidden }, cancel = { cancelled = true }, retry = ::retry,
        )
    }

    fun checkAutomatically() {
        worker.execute { runCatching { folder.listFiles()?.forEach { it.deleteRecursively() } } }
        val last = DesktopSettings.get("updateCheck", "0").toLongOrNull() ?: 0L
        if (System.currentTimeMillis() - last < 12 * 3_600_000L) return
        check(manual = false)
    }

    fun checkNow() = check(manual = true)

    private fun check(manual: Boolean) {
        if (manual) model.state = UpdateState.Checking
        worker.execute {
            try {
                val found = AppUpdate.fetchLatest(DesktopVersion.name, AppUpdate.PC_SUFFIX)
                DesktopSettings.set("updateCheck", System.currentTimeMillis().toString())
                release = found
                if (found != null) model.state = UpdateState.Available(found.version, DesktopVersion.name, found.notes)
                else if (manual) model.state = UpdateState.UpToDate(DesktopVersion.name)
            } catch (failure: Exception) {
                if (manual) model.state = UpdateState.Failed(failure.message ?: "No se pudo consultar GitHub.")
            }
        }
    }

    private fun download() {
        val info = release ?: return
        val asset = info.asset(AppUpdate.PC_SUFFIX) ?: return
        cancelled = false
        model.state = UpdateState.Downloading(info.version, 0)
        worker.execute {
            try {
                val target = File(folder, asset.name)
                AppUpdate.download(info, asset, target, { model.state = UpdateState.Downloading(info.version, it) }) { cancelled }
                archive = target
                model.state = UpdateState.Ready(info.version)
            } catch (failure: Exception) {
                model.state = if (cancelled) UpdateState.Hidden
                else UpdateState.Failed(failure.message ?: "No se pudo descargar la actualización.")
            }
        }
    }

    private fun retry() {
        when {
            archive?.isFile == true -> model.state = UpdateState.Ready(release?.version.orEmpty())
            release != null -> download()
            else -> checkNow()
        }
    }

    /** The folder that holds MulTiEmu-Lan.bat, found from the running jar. Null when this copy cannot replace itself. */
    private fun installRoot(): File? {
        val location = runCatching { File(DesktopUpdater::class.java.protectionDomain.codeSource.location.toURI()) }.getOrNull()
        var current: File? = if (location != null && location.isFile) location.parentFile else null
        for (level in 0..2) {
            if (current != null && File(current, "MulTiEmu-Lan.bat").isFile) return current
            current = current?.parentFile
        }
        return null
    }

    private fun install() {
        val info = release
        val zip = archive?.takeIf { it.isFile }
        if (info == null || zip == null) {
            model.state = UpdateState.Failed("No se encontró la descarga. Vuelve a descargarla.")
            return
        }
        val root = installRoot()
        val windows = System.getProperty("os.name").orEmpty().startsWith("Windows", ignoreCase = true)
        if (root == null || !windows) {
            runCatching { java.awt.Desktop.getDesktop().browse(java.net.URI(info.pageUrl)) }
            model.state = UpdateState.Failed(
                "Esta copia no viene del zip de la release (no hay MulTiEmu-Lan.bat junto a la app), así que no puede reemplazarse sola. " +
                    "Se abrió la página de la release para que descargues el zip.",
            )
            return
        }
        try {
            val stage = File(folder, "stage-${info.version}")
            stage.deleteRecursively()
            stage.mkdirs()
            unzip(zip, stage)
            if (!File(stage, "MulTiEmu-Lan.bat").isFile) throw IOException("El zip no contiene MulTiEmu-Lan.bat.")
            val script = File(folder, "apply-update.ps1")
            script.writeText(SCRIPT.replace('§', '$'), Charsets.UTF_8)
            val process = ProcessBuilder(
                "powershell.exe", "-NoProfile", "-ExecutionPolicy", "Bypass", "-WindowStyle", "Hidden", "-File", script.absolutePath,
            )
            process.environment()["MULTIEMU_PID"] = ProcessHandle.current().pid().toString()
            process.environment()["MULTIEMU_SRC"] = stage.absolutePath
            process.environment()["MULTIEMU_DST"] = root.absolutePath
            process.start()
        } catch (failure: Exception) {
            model.state = UpdateState.Failed(failure.message ?: "No se pudo preparar la instalación.")
            return
        }
        stopApp()
        exitProcess(0)
    }

    private fun unzip(zip: File, target: File) {
        val base = target.canonicalFile
        ZipFile(zip).use { source ->
            for (entry in source.entries()) {
                val out = File(target, entry.name).canonicalFile
                if (!out.path.startsWith(base.path + File.separator)) throw IOException("El zip contiene una ruta insegura.")
                if (entry.isDirectory) {
                    out.mkdirs()
                } else {
                    out.parentFile.mkdirs()
                    source.getInputStream(entry).use { input -> out.outputStream().use { input.copyTo(it) } }
                }
            }
        }
    }

    // § stands for the dollar sign of PowerShell, which Kotlin would try to interpolate.
    private const val SCRIPT = """
§ErrorActionPreference = 'Continue'
§log = Join-Path (Split-Path -Parent §PSCommandPath) 'update.log'
function Log(§message) { ('[' + (Get-Date -Format s) + '] ' + §message) | Out-File -FilePath §log -Append -Encoding utf8 }
try {
    §running = Get-Process -Id ([int]§env:MULTIEMU_PID) -ErrorAction SilentlyContinue
    if (§running) { [void]§running.WaitForExit(30000) }
    Start-Sleep -Milliseconds 700
    §source = §env:MULTIEMU_SRC
    §target = §env:MULTIEMU_DST
    §done = §false
    for (§attempt = 1; §attempt -le 15 -and -not §done; §attempt++) {
        try {
            Copy-Item -Path (Join-Path §source '*') -Destination §target -Recurse -Force -ErrorAction Stop
            §done = §true
        } catch {
            Log ('Intento ' + §attempt + ': ' + §_.Exception.Message)
            Start-Sleep -Seconds 1
        }
    }
    if (§done) {
        Remove-Item -LiteralPath §source -Recurse -Force -ErrorAction SilentlyContinue
        Log 'Actualizado.'
    }
    Start-Process -FilePath (Join-Path §target 'MulTiEmu-Lan.bat') -WorkingDirectory §target
} catch {
    Log §_.Exception.Message
}
"""
}

@Composable
internal fun UpdateHost(state: DesktopState, theme: ConsoleThemeSpec) {
    val actions = remember(state) { DesktopUpdater.actions { state.stop() } }
    UpdateDialog(DesktopUpdater.model, actions, theme.shape, theme.surface, theme.label)
}
