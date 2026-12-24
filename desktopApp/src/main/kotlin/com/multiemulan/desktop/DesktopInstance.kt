package com.multiemulan.desktop

import java.io.File

/**
 * Test helper: a second process of this app on the same PC, so two windows can play LAN over 127.0.0.1.
 * A core library holds global state, so a second window in the same process is not an option.
 */
object DesktopInstance {
    val number: Int = System.getProperty("multiemu.instance")?.toIntOrNull() ?: 1
    val guestIp: String? = System.getProperty("multiemu.guestIp")

    fun openAnother() {
        val windows = System.getProperty("os.name").orEmpty().startsWith("Windows", ignoreCase = true)
        val java = File(System.getProperty("java.home"), if (windows) "bin/java.exe" else "bin/java")
        val command = listOf(
            java.path,
            "-Dmultiemu.instance=${number + 1}",
            "-Dmultiemu.guestIp=127.0.0.1",
            "-cp", System.getProperty("java.class.path"),
            "com.multiemulan.desktop.MainKt",
        )
        ProcessBuilder(command).inheritIO().start()
    }
}
