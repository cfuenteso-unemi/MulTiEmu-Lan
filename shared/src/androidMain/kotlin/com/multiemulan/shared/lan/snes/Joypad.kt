package com.multiemulan.shared.lan.snes

import com.multiemulan.shared.NesButton
import dev.kotlinds.libretrokmp.JoypadButton

const val SNES_SERVICE = "_multiemu-snes._tcp"

internal fun buttonMask(buttons: Set<NesButton>) = buttons.fold(0) { mask, button ->
    val id = when (button) {
        NesButton.UP -> JoypadButton.UP
        NesButton.DOWN -> JoypadButton.DOWN
        NesButton.LEFT -> JoypadButton.LEFT
        NesButton.RIGHT -> JoypadButton.RIGHT
        NesButton.A -> JoypadButton.A
        NesButton.B -> JoypadButton.B
        NesButton.SELECT -> JoypadButton.SELECT
        NesButton.START -> JoypadButton.START
        NesButton.X -> JoypadButton.X
        NesButton.Y -> JoypadButton.Y
        NesButton.L -> JoypadButton.L
        NesButton.R -> JoypadButton.R
    }
    mask or (1 shl id)
}
