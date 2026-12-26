package com.multiemulan.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioNudgeTest {
    @Test
    fun fullQueueSqueezesAndEmptyQueueStretches() {
        assertTrue(nextNudge(160, 0.0) > 0)
        assertTrue(nextNudge(0, 0.0) < 0)
    }

    @Test
    fun neverMovesMoreThanHalfAPercent() {
        var nudge = 0.0
        repeat(1000) { nudge = nextNudge(10_000, nudge) }
        assertEquals(0.005, nudge, 1e-4)
        repeat(1000) { nudge = nextNudge(0, nudge) }
        assertEquals(-0.005, nudge, 1e-4)
    }

    @Test
    fun settlesToZeroOnTarget() {
        var nudge = 0.004
        repeat(200) { nudge = nextNudge(TARGET_BUFFER_MS, nudge) }
        assertEquals(0.0, nudge, 1e-6)
    }
}
