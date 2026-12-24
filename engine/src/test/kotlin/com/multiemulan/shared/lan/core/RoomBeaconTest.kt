package com.multiemulan.shared.lan.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RoomBeaconTest {
    @Test
    fun serviceNamesMatchWithAndWithoutLocalSuffix() {
        assertEquals("_multiemu._tcp", beaconService("_multiemu._tcp.local."))
        assertEquals("_multiemu._tcp", beaconService("_multiemu._tcp"))
        assertEquals("_multiemu-snes._tcp", beaconService(" _MultiEmu-SNES._tcp. "))
    }

    @Test
    fun roundTripKeepsFieldsAndUsesSenderAddress() {
        val bytes = encodeBeacon("_multiemu._tcp.local.", "Pixel 8", "NES", "Tag Team\nWrestling", 4000)
        val (service, room) = checkNotNull(parseBeacon(bytes, bytes.size, "192.168.1.20"))
        assertEquals("_multiemu._tcp", service)
        assertEquals(BeaconRoom("Pixel 8", "Tag Team Wrestling", "192.168.1.20", "NES", 4000), room)
    }

    @Test
    fun rejectsForeignOrBrokenPackets() {
        val other = "HOLA\nx".toByteArray()
        assertNull(parseBeacon(other, other.size, "10.0.0.2"))
        val short = encodeBeacon("_multiemu._tcp", "a", "NES", "g", null).copyOf(10)
        assertNull(parseBeacon(short, short.size, "10.0.0.2"))
    }

    @Test
    fun missingEchoPortIsNull() {
        val bytes = encodeBeacon("_multiemu._tcp", "a", "SNES", "g", null)
        assertNull(checkNotNull(parseBeacon(bytes, bytes.size, "10.0.0.2")).second.echo)
    }
}
