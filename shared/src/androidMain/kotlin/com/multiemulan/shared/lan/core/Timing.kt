package com.multiemulan.shared.lan.core

import kotlin.math.abs

internal class Timing {
    @Volatile var rtt = -1L
        private set
    @Volatile var jitter = 0L
        private set

    fun observe(elapsed: Long, updateDelay: (Long) -> Unit) {
        if (rtt >= 0) jitter = abs(elapsed - rtt)
        updateDelay(elapsed)
        rtt = elapsed
    }
}
