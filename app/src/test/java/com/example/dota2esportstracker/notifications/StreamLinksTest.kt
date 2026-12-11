package com.example.dota2esportstracker.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StreamLinksTest {

    @Test
    fun `finds the channel by league id`() {
        // 20635 is DreamLeague Season 30, checked against a real response.
        assertEquals("https://www.twitch.tv/dreamleague", StreamLinks.urlFor(20635))
    }

    @Test
    fun `finds the channel by league name when the id is new`() {
        // A future season has a different id but the same name.
        assertEquals(
            "https://www.twitch.tv/dreamleague",
            StreamLinks.urlFor(leagueId = 99999, leagueName = "DreamLeague Season 31"),
        )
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
        assertTrue(StreamLinks.isKnownTournament(20635))
        assertFalse(StreamLinks.isKnownTournament(18631))
    }
}
