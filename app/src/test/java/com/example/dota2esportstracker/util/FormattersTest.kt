package com.example.dota2esportstracker.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId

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
    fun `formats start time in Finnish style`() {
        // 1796934611 is 2026-12-10 20:30:11 UTC.
        val formatted = formatStartTime(
            epochSeconds = 1796934611,
            zoneId = ZoneId.of("UTC"),
        )

        assertEquals("10.12.2026 20.30", formatted)
    }

    @Test
    fun `formats start time in the Helsinki zone`() {
        // The same instant is 22:30 in Finland, two hours ahead of UTC in winter.
        val formatted = formatStartTime(
            epochSeconds = 1796934611,
            zoneId = ZoneId.of("Europe/Helsinki"),
        )

        assertEquals("10.12.2026 22.30", formatted)
    }

    @Test
    fun `pads minutes but not hours`() {
        // 1796870705 is 2026-12-10 02:45:05 UTC.
        assertEquals(
            "10.12.2026 2.45",
            formatStartTime(epochSeconds = 1796870705, zoneId = ZoneId.of("UTC")),
        )
    }
}
