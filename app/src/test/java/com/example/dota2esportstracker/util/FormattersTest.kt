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
    fun `splits a series duration into hours and minutes`() {
        // A three game Bo3: 35:45 + 51:10 + 25:31 = 1 h 52 min.
        assertEquals(DurationParts(hours = 1, minutes = 52), durationParts(2145 + 3070 + 1531))
    }

    @Test
    fun `reports zero hours for a short series`() {
        assertEquals(DurationParts(hours = 0, minutes = 27), durationParts(1625))
    }

    @Test
    fun `drops leftover seconds instead of rounding up`() {
        // 7199 seconds is one second short of two hours.
        assertEquals(DurationParts(hours = 1, minutes = 59), durationParts(7199))
    }

    @Test
    fun `treats a negative total as zero`() {
        assertEquals(DurationParts(hours = 0, minutes = 0), durationParts(-5))
    }

    @Test
    fun `groups thousands with a non-breaking space`() {
        assertEquals("15 420", formatThousands(15420))
        assertEquals("999", formatThousands(999))
        assertEquals("1 000", formatThousands(1000))
        assertEquals("0", formatThousands(0))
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
