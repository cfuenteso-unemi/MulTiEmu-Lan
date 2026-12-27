package com.multiemulan.app

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.multiemulan.shared.AppLog
import com.multiemulan.shared.update.AppUpdate
import com.multiemulan.shared.update.ReleaseInfo
import com.multiemulan.ui.UpdateActions
import com.multiemulan.ui.UpdateModel
import com.multiemulan.ui.UpdateState
import java.io.File
import java.util.concurrent.Executors

/**
 * Looks for newer GitHub releases, downloads the APK, verifies its SHA-256 and hands it to the system installer.
 * Android always asks the user to confirm the installation; the new APK must be signed with the same key as this one.
 */
internal class AppUpdater(context: Context) {
    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences("update", Context.MODE_PRIVATE)
    private val worker = Executors.newSingleThreadExecutor { task -> Thread(task, "Updater").apply { isDaemon = true } }
    private val main = Handler(Looper.getMainLooper())
    private val folder = File(app.cacheDir, "updates")
    @Volatile private var cancelled = false
    private var release: ReleaseInfo? = null
    private var file: File? = null
    private var receiverRegistered = false

    val model = UpdateModel()
    val actions = UpdateActions(
        download = ::download, install = ::install, openPermission = ::openPermission,
        later = ::later, cancel = ::cancel, retry = ::retry,
    )

    private fun current(): String =
        runCatching { app.packageManager.getPackageInfo(app.packageName, 0).versionName }.getOrNull() ?: "?"

    private fun show(state: UpdateState) {
        main.post { model.state = state }
    }

    /** Once every 12 hours at most, and silent unless there is something new. */
    fun checkAutomatically() {
        worker.execute { folder.listFiles()?.forEach { it.delete() } }
        if (System.currentTimeMillis() - prefs.getLong("lastCheck", 0L) < 12 * 3_600_000L) return
        check(manual = false)
    }

    fun checkNow() = check(manual = true)

    private fun check(manual: Boolean) {
        if (manual) show(UpdateState.Checking)
        worker.execute {
            try {
                val found = AppUpdate.fetchLatest(current(), AppUpdate.ANDROID_SUFFIX)
                prefs.edit().putLong("lastCheck", System.currentTimeMillis()).apply()
                release = found
                if (found != null) {
                    AppLog.record("UPD", "Actualización disponible: ${found.tag}")
                    show(UpdateState.Available(found.version, current(), found.notes))
                } else if (manual) {
                    show(UpdateState.UpToDate(current()))
                }
            } catch (failure: Exception) {
                AppLog.record("UPD", "Búsqueda de actualización: ${failure.message}")
                if (manual) show(UpdateState.Failed(failure.message ?: "No se pudo consultar GitHub."))
            }
        }
    }

    private fun download() {
        val info = release ?: return
        val asset = info.asset(AppUpdate.ANDROID_SUFFIX) ?: return
        cancelled = false
        show(UpdateState.Downloading(info.version, 0))
        worker.execute {
            try {
                val target = File(folder, asset.name)
                AppUpdate.download(info, asset, target, { show(UpdateState.Downloading(info.version, it)) }) { cancelled }
                file = target
                main.post { install() }
            } catch (failure: Exception) {
                if (cancelled) {
                    show(UpdateState.Hidden)
                } else {
                    AppLog.record("ERR", "Descarga de la actualización", failure)
                    show(UpdateState.Failed(failure.message ?: "No se pudo descargar la actualización."))
                }
            }
        }
    }

    private fun install() {
        val apk = file?.takeIf { it.isFile }
        if (apk == null) {
            show(UpdateState.Failed("No se encontró el APK descargado."))
            return
        }
        if (!app.packageManager.canRequestPackageInstalls()) {
            show(UpdateState.NeedsPermission)
            return
        }
        show(UpdateState.Installing)
        worker.execute {
            try {
                register()
                commit(apk)
            } catch (failure: Exception) {
                AppLog.record("ERR", "Instalación de la actualización", failure)
                show(UpdateState.Failed(failure.message ?: "No se pudo iniciar la instalación."))
            }
        }
    }

    private fun commit(apk: File) {
        val installer = app.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
        params.setAppPackageName(app.packageName)
        val id = installer.createSession(params)
        installer.openSession(id).use { session ->
            apk.inputStream().use { input ->
                session.openWrite("MulTiEmu-Lan.apk", 0, apk.length()).use { out ->
                    input.copyTo(out)
                    session.fsync(out)
                }
            }
            val callback = Intent(ACTION).setPackage(app.packageName)
            val pending = PendingIntent.getBroadcast(app, id, callback, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE)
            session.commit(pending.intentSender)
        }
    }

    private fun register() {
        if (receiverRegistered) return
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                when (intent.getIntExtra(PackageInstaller.EXTRA_STATUS, -1)) {
                    PackageInstaller.STATUS_PENDING_USER_ACTION ->
                        confirmIntent(intent)?.let { app.startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                    PackageInstaller.STATUS_SUCCESS -> model.state = UpdateState.Hidden
                    else -> {
                        val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE).orEmpty()
                        AppLog.record("ERR", "Instalación de la actualización: $message")
                        model.state = UpdateState.Failed(explain(message))
                    }
                }
            }
        }
        ContextCompat.registerReceiver(app, receiver, IntentFilter(ACTION), ContextCompat.RECEIVER_NOT_EXPORTED)
        receiverRegistered = true
    }

    @Suppress("DEPRECATION")
    private fun confirmIntent(intent: Intent): Intent? =
        if (Build.VERSION.SDK_INT >= 33) intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
        else intent.getParcelableExtra(Intent.EXTRA_INTENT)

    private fun explain(message: String): String = when {
        message.contains("signature", ignoreCase = true) || message.contains("INSTALL_FAILED_UPDATE_INCOMPATIBLE") ->
            "La firma del APK no coincide con la app instalada. Desinstala MulTiEmu-Lan e instala el APK de la release a mano."
        message.contains("ABORTED", ignoreCase = true) -> "Cancelaste la instalación."
        message.isBlank() -> "Android rechazó la instalación."
        else -> message
    }

    private fun openPermission() {
        val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${app.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { app.startActivity(intent) }
    }

    private fun later() {
        model.state = UpdateState.Hidden
    }

    private fun cancel() {
        cancelled = true
    }

    private fun retry() {
        when {
            file?.isFile == true -> install()
            release != null -> download()
            else -> checkNow()
        }
    }

    private companion object {
        const val ACTION = "com.multiemulan.app.UPDATE_STATUS"
    }
}
