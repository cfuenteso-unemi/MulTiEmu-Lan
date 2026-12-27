package com.multiemulan.app

import com.multiemulan.shared.CoreSpec
import java.io.File

internal data class SelectedGame(val name: String, val file: File) {
    val core = when (file.extension.lowercase()) {
        "gba" -> CoreSpec.MGBA
        "nes" -> CoreSpec.FCEUMM
        "sfc", "smc" -> CoreSpec.SNES9X
        "zip" -> CoreSpec.FBNEO
        else -> error("Formato de ROM no admitido.")
    }
}

internal enum class GameMode { MENU, LOCAL, CONNECTING, LAN }

internal data class GameFlow(val selected: SelectedGame? = null, val mode: GameMode = GameMode.MENU) {
    val menuGame: SelectedGame? get() = selected.takeIf { mode == GameMode.MENU }

    fun select(game: SelectedGame) = GameFlow(game)

    fun start(mode: GameMode): GameFlow {
        check(selected != null && this.mode == GameMode.MENU)
        require(mode == GameMode.LOCAL || mode == GameMode.CONNECTING)
        return copy(mode = mode)
    }

    fun connected(): GameFlow {
        check(mode == GameMode.CONNECTING)
        return copy(mode = GameMode.LAN)
    }

    fun exit() = copy(mode = GameMode.MENU)
}
