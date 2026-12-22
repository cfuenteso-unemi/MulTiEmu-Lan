package com.multiemulan.app

import org.junit.Assert.assertEquals
import org.junit.Test

class PcmBufferTest {
    @Test fun gbaRoundsUpToTheNextStereoFrame() {
        assertEquals(32768 to 13108, choosePcmBuffer(0, 32768) { 4096 })
        assertEquals(32768 to 16004, choosePcmBuffer(0, 32768) { 16001 })
    }

    @Test fun invalidReportSkipsProbeAndUnsupportedRateFallsBack() {
        val probes = mutableListOf<Int>()
        val actual = choosePcmBuffer(0, -1) { rate ->
            probes.add(rate)
            if (rate == 44100) 4096 else -2
        }
        assertEquals(listOf(48000, 44100), probes)
        assertEquals(44100 to 17640, actual)
    }

    @Test fun alignedCoreRateKeepsItsBuffer() {
        assertEquals(32040 to 12816, choosePcmBuffer(0, 32040) { 4096 })
    }
}
