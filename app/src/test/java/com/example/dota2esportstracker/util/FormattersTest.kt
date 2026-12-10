package com.example.dota2esportstracker.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.util.Locale

class FormattersTest {

    @Test
    fun `formats duration as minutes and padded seconds`() {
        assertEquals("27:05", formatDuration(1625))
        assertEquals("0:00", formatDuration(0))
        assertEquals("41:20", formatDuration(2480))
        assertEquals("100:01", formatDuration(6001))
    }

    @Test
    fun `treats a negative duration as zero`() {
        assertEquals("0:00", formatDuration(-10))
    }

    @Test
    fun `formats start time in the given zone`() {
        // 1796934611 is 2026-12-10 20:30:11 UTC.
        val formatted = formatStartTime(
            epochSeconds = 1796934611,
            zoneId = ZoneId.of("UTC"),
            locale = Locale.UK,
        )

        assertEquals("10/12/2026, 20:30", formatted)
    }
}
