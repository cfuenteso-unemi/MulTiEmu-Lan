package com.multiemulan.shared.lan.snes

import com.multiemulan.shared.NesButton

const val SNES_SERVICE = "_multiemu-snes._tcp"

/** libretro RETRO_DEVICE_ID_JOYPAD_* ids, so this module needs no libretro frontend. */
fun buttonMask(buttons: Set<NesButton>) = buttons.fold(0) { mask, button ->
    val id = when (button) {
        NesButton.B -> 0
        NesButton.Y -> 1
        NesButton.SELECT -> 2
        NesButton.START -> 3
        NesButton.UP -> 4
        NesButton.DOWN -> 5
        NesButton.LEFT -> 6
        NesButton.RIGHT -> 7
        NesButton.A -> 8
        NesButton.X -> 9
        NesButton.L -> 10
        NesButton.R -> 11
    }
    mask or (1 shl id)
}
