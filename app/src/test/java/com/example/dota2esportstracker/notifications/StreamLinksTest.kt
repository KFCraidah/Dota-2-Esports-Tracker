package com.example.dota2esportstracker.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StreamLinksTest {

    // The tests below deliberately avoid naming a channel address. Which
    // channel broadcasts a tournament changes; what must keep working is the
    // matching itself.

    @Test
    fun `finds the channel by league name`() {
        // 20635 is DreamLeague Season 30, checked against a real response.
        assertNotEquals(
            StreamLinks.DOTA_DIRECTORY_URL,
            StreamLinks.urlFor(leagueId = 20635, leagueName = "DreamLeague Season 30"),
        )
    }

    @Test
    fun `the keyword survives a new season with a new id`() {
        assertEquals(
            StreamLinks.urlFor(leagueId = 20635, leagueName = "DreamLeague Season 30"),
            StreamLinks.urlFor(leagueId = 99999, leagueName = "DreamLeague Season 31"),
        )
    }

    @Test
    fun `the match is case insensitive`() {
        assertEquals(
            StreamLinks.urlFor(leagueId = 1, leagueName = "DreamLeague Season 31"),
            StreamLinks.urlFor(leagueId = 1, leagueName = "DREAMLEAGUE SEASON 31"),
        )
    }

    @Test
    fun `a keyword with a space matches the name as OpenDota writes it`() {
        // Guards against writing "eslone": the comparison is a plain
        // `contains`, so a missing space makes the entry dead code.
        assertNotEquals(
            StreamLinks.DOTA_DIRECTORY_URL,
            StreamLinks.urlFor(leagueId = 1, leagueName = "ESL One Raleigh 2026"),
        )
    }

    @Test
    fun `matches the name OpenDota registers, not the one the broadcast uses`() {
        // The CIS Battle tournaments are registered as "PREMIER SERIES", so
        // that is the keyword; "cis battle" would never appear in the data.
        assertNotEquals(
            StreamLinks.DOTA_DIRECTORY_URL,
            StreamLinks.urlFor(leagueId = 19635, leagueName = "PREMIER SERIES 2"),
        )
    }

    @Test
    fun `a known tournament without a name falls back to the directory`() {
        // The name lookup is allowed to fail; the notification still works,
        // only its link is less precise.
        assertEquals(StreamLinks.DOTA_DIRECTORY_URL, StreamLinks.urlFor(leagueId = 20635))
    }

    @Test
    fun `falls back to the Dota directory for an unknown tournament`() {
        assertEquals(
            StreamLinks.DOTA_DIRECTORY_URL,
            StreamLinks.urlFor(leagueId = 18631, leagueName = "护鼠宝"),
        )
    }

    @Test
    fun `falls back when there is no league at all`() {
        assertEquals(StreamLinks.DOTA_DIRECTORY_URL, StreamLinks.urlFor(null, null))
    }

    @Test
    fun `a tournament with parallel channels offers all of them`() {
        // EPL runs two English channels so two matches can be shown at once.
        val channels = StreamLinks.channelsFor(leagueId = 19944, leagueName = "EPL Masters 2026")

        assertEquals(2, channels.size)
        assertEquals(listOf("EN1", "EN2"), channels.map { it.label })
    }

    @Test
    fun `the labels of parallel channels are distinct`() {
        val channels = StreamLinks.channelsFor(leagueId = 19944, leagueName = "EPL Masters 2026")

        assertEquals(channels.size, channels.map { it.label }.distinct().size)
        assertEquals(channels.size, channels.map { it.url }.distinct().size)
    }

    @Test
    fun `one YouTube streams page covers a tournament on its own`() {
        val channels = StreamLinks.channelsFor(
            leagueId = 20635,
            leagueName = "DreamLeague Season 30",
        )

        assertEquals(1, channels.size)
    }

    @Test
    fun `the first channel is the one a single link points at`() {
        val channels = StreamLinks.channelsFor(leagueId = 19944, leagueName = "EPL Masters 2026")

        assertEquals(
            channels.first().url,
            StreamLinks.urlFor(leagueId = 19944, leagueName = "EPL Masters 2026"),
        )
    }

    @Test
    fun `an unknown tournament still has exactly one channel to open`() {
        val channels = StreamLinks.channelsFor(leagueId = 18631, leagueName = "护鼠宝")

        assertEquals(1, channels.size)
        assertEquals(StreamLinks.DOTA_DIRECTORY_URL, channels.single().url)
    }

    @Test
    fun `knows whether the link is the real tournament channel`() {
        assertTrue(StreamLinks.isKnownTournament(20635, "DreamLeague Season 30"))
        assertFalse(StreamLinks.isKnownTournament(18631, "护鼠宝"))
    }
}
