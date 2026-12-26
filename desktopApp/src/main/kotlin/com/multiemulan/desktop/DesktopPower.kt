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

/** Battery level for the top bar. A desktop PC has no battery, so nothing shows there. */
object DesktopPower {
    fun start() {
        val lib = runCatching { Native.load("kernel32", PowerLib::class.java) }.getOrNull() ?: return
        thread(name = "Power", isDaemon = true) {
            val status = SystemPowerStatus()
            while (true) {
                val ok = runCatching { lib.GetSystemPowerStatus(status) }.getOrDefault(false)
                val percent = status.batteryLifePercent.toInt() and 0xff
                val noBattery = (status.batteryFlag.toInt() and 128) != 0
                UiStatus.battery = if (ok && !noBattery && percent in 0..100) percent else null
                Thread.sleep(30_000)
            }
        }
    }
}
