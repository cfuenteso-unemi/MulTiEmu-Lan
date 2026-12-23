package com.multiemulan.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GbaAudioRateTest {
    @Test fun detectsRateFromPcmPerVideoFrame() {
        assertEquals(32768, detectGbaSourceRate(549L * 8, 8))
        assertEquals(65536, detectGbaSourceRate(1097L * 8, 8))
    }

    @Test fun ignoresIncompleteWindows() {
        assertNull(detectGbaSourceRate(200, 8))
        assertNull(detectGbaSourceRate(0, 0))
    }
}
