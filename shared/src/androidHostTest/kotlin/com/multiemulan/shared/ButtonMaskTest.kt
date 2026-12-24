package com.multiemulan.shared

import com.multiemulan.shared.lan.snes.buttonMask
import dev.kotlinds.libretrokmp.JoypadButton
import org.junit.Assert.assertEquals
import org.junit.Test

class ButtonMaskTest {
    @Test
    fun mapsEveryButtonToItsLibretroId() {
        val expected = mapOf(
            NesButton.UP to JoypadButton.UP,
            NesButton.DOWN to JoypadButton.DOWN,
            NesButton.LEFT to JoypadButton.LEFT,
            NesButton.RIGHT to JoypadButton.RIGHT,
            NesButton.A to JoypadButton.A,
            NesButton.B to JoypadButton.B,
            NesButton.SELECT to JoypadButton.SELECT,
            NesButton.START to JoypadButton.START,
            NesButton.X to JoypadButton.X,
            NesButton.Y to JoypadButton.Y,
            NesButton.L to JoypadButton.L,
            NesButton.R to JoypadButton.R,
        )
        for ((button, id) in expected) assertEquals(button.name, 1 shl id, buttonMask(setOf(button)))
    }
}
