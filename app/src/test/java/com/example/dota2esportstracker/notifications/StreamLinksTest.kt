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
    fun `knows whether the link is the real tournament channel`() {
        assertTrue(StreamLinks.isKnownTournament(20635, "DreamLeague Season 30"))
        assertFalse(StreamLinks.isKnownTournament(18631, "护鼠宝"))
    }
}
