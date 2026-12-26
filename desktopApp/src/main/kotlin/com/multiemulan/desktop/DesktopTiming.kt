package com.multiemulan.desktop

import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.Structure
import java.util.concurrent.locks.LockSupport

@Structure.FieldOrder("version", "controlMask", "stateMask")
class PowerThrottlingState : Structure() {
    @JvmField var version: Int = 1
    @JvmField var controlMask: Int = 0
    @JvmField var stateMask: Int = 0
}

interface TimerLib : Library {
    fun timeBeginPeriod(milliseconds: Int): Int
}

interface ProcessLib : Library {
    fun GetCurrentProcess(): Pointer
    fun SetProcessInformation(process: Pointer, informationClass: Int, information: PowerThrottlingState, size: Int): Boolean
}

/**
 * Frame pacing that does not depend on the Windows timer. A window that is behind another one gets a coarse timer and
 * efficiency mode, which turns 16.7 ms sleeps into 31 ms and makes emulation slow and the audio choppy.
 */
object DesktopTiming {
    init {
        runCatching { Native.load("winmm", TimerLib::class.java).timeBeginPeriod(1) }
        runCatching {
            val process = Native.load("kernel32", ProcessLib::class.java)
            val state = PowerThrottlingState().apply {
                controlMask = EXECUTION_SPEED or IGNORE_TIMER_RESOLUTION
                stateMask = 0
            }
            process.SetProcessInformation(process.GetCurrentProcess(), PROCESS_POWER_THROTTLING, state, state.size())
        }
    }

    /** Sleeps until [deadline] (System.nanoTime) and spins for the last two milliseconds. */
    fun sleepUntil(deadline: Long) {
        while (true) {
            val remaining = deadline - System.nanoTime()
            if (remaining <= 0) return
            if (remaining > SPIN_NANOS) LockSupport.parkNanos(remaining - SPIN_NANOS / 2) else Thread.onSpinWait()
        }
    }

    private const val SPIN_NANOS = 2_000_000L
    private const val PROCESS_POWER_THROTTLING = 4
    private const val EXECUTION_SPEED = 0x1
    private const val IGNORE_TIMER_RESOLUTION = 0x4
}
