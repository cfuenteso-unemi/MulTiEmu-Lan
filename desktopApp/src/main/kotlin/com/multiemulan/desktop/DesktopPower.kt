package com.multiemulan.desktop

import com.multiemulan.ui.UiStatus
import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Structure
import kotlin.concurrent.thread

@Structure.FieldOrder("acLineStatus", "batteryFlag", "batteryLifePercent", "systemStatusFlag", "batteryLifeTime", "batteryFullLifeTime")
class SystemPowerStatus : Structure() {
    @JvmField var acLineStatus: Byte = 0
    @JvmField var batteryFlag: Byte = 0
    @JvmField var batteryLifePercent: Byte = 0
    @JvmField var systemStatusFlag: Byte = 0
    @JvmField var batteryLifeTime: Int = 0
    @JvmField var batteryFullLifeTime: Int = 0
}

interface PowerLib : Library {
    fun GetSystemPowerStatus(status: SystemPowerStatus): Boolean
}

/** Battery and Wi-Fi data of this PC for the status icons of the top bar. A desktop PC has no battery, so no battery icon shows. */
object DesktopPower {
    @Volatile private var batteryLines = emptyList<String>()
    @Volatile private var ssid: String? = null

    private fun openSettings(uri: String) {
        runCatching { ProcessBuilder("cmd", "/c", "start", "", uri).start() }
    }

    private fun windowsSsid(): String? = runCatching {
        val process = ProcessBuilder("netsh", "wlan", "show", "interfaces").redirectErrorStream(true).start()
        val text = process.inputStream.bufferedReader().readText()
        process.waitFor()
        text.lineSequence().map { it.trim() }
            .firstOrNull { it.startsWith("SSID") && it.substringAfter("SSID").trimStart().startsWith(":") }
            ?.substringAfter(':')?.trim()?.ifEmpty { null }
    }.getOrNull()

    fun start() {
        UiStatus.wifiName = { ssid }
        UiStatus.batteryInfo = { batteryLines }
        UiStatus.openNetwork = { openSettings("ms-settings:network-wifi") }
        UiStatus.openPower = { openSettings("ms-settings:powersleep") }
        val lib = runCatching { Native.load("kernel32", PowerLib::class.java) }.getOrNull()
        thread(name = "Power", isDaemon = true) {
            val status = SystemPowerStatus()
            while (true) {
                if (lib != null) {
                    val ok = runCatching { lib.GetSystemPowerStatus(status) }.getOrDefault(false)
                    val percent = status.batteryLifePercent.toInt() and 0xff
                    val noBattery = (status.batteryFlag.toInt() and 128) != 0
                    UiStatus.battery = if (ok && !noBattery && percent in 0..100) percent else null
                    batteryLines = if (!ok || noBattery) emptyList() else buildList {
                        add(if (status.acLineStatus.toInt() == 1) "Estado: conectado a la corriente" else "Estado: funcionando con batería")
                        val seconds = status.batteryLifeTime
                        if (seconds > 0) add("Tiempo restante: ${seconds / 3600} h ${seconds % 3600 / 60} min")
                    }
                }
                ssid = windowsSsid()
                Thread.sleep(30_000)
            }
        }
    }
}
