package com.multiemulan.app

import com.multiemulan.shared.Console
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GameFlowTest {
    private val nes = SelectedGame("NES", File("active.nes"))
    private val snes = SelectedGame("SNES", File("active.sfc"))

    @Test
    fun openingEitherRomWaitsForAnExplicitChoice() {
        for ((game, console) in listOf(nes to Console.NES, snes to Console.SNES)) {
            val menu = GameFlow().select(game)
            assertEquals(GameMode.MENU, menu.mode)
            assertEquals(console, menu.menuGame?.core?.console)
            val local = menu.start(GameMode.LOCAL)
            assertNull(local.menuGame)
            assertEquals(game, local.exit().menuGame)
        }
    }

    @Test
    fun cancellingOrLeavingLanRestoresTheMenuAndAnotherRomStartsFresh() {
        for (game in listOf(nes, snes)) {
            val connecting = GameFlow().select(game).start(GameMode.CONNECTING)
            assertNull(connecting.menuGame)
            assertEquals(game, connecting.exit().menuGame)
            val connected = connecting.connected()
            assertNull(connected.menuGame)
            assertEquals(game, connected.exit().menuGame)
            val next = if (game == nes) snes else nes
            assertEquals(GameFlow(next), connected.select(next))
        }
    }
}
