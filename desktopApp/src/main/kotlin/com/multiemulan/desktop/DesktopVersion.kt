package com.multiemulan.desktop

import java.util.Properties

/** versionCode and versionName of the Android app, copied from app/build.gradle.kts at build time. */
object DesktopVersion {
    private val values = Properties().apply {
        DesktopVersion::class.java.getResourceAsStream("/appversion.properties")?.use { load(it) }
    }
    val code: Int = values.getProperty("versionCode")?.toIntOrNull() ?: 0
    val name: String = values.getProperty("versionName") ?: "?"
}
