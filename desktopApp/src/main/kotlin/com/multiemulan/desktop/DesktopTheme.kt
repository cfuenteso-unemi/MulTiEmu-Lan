package com.multiemulan.desktop

import androidx.compose.runtime.Composable
import com.multiemulan.shared.Console
import com.multiemulan.ui.UiConsole

/** The look lives in the shared :ui module; this keeps the app's console type out of it. */
internal typealias ConsoleThemeSpec = com.multiemulan.ui.ConsoleThemeSpec

@Composable
internal fun consoleTheme(console: Console?): ConsoleThemeSpec =
    com.multiemulan.ui.consoleTheme(console?.let { UiConsole.valueOf(it.name) })
