package com.example.dota2esportstracker.work

import com.example.dota2esportstracker.data.repository.LiveMatch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val SPIRIT_ID = 7119388L
private const val LGD_ID = 15L
private const val FALCONS_ID = 9247354L

private fun liveMatch(
    matchId: Long,
    radiantTeamId: Long? = SPIRIT_ID,
    radiantName: String? = "Team Spirit",
    direTeamId: Long? = LGD_ID,
    direName: String? = "LGD Gaming",
) = LiveMatch(
    matchId = matchId,
    leagueId = 20635,
    radiantName = radiantName,
    direName = direName,
    radiantTeamId = radiantTeamId,
    direTeamId = direTeamId,
    radiantScore = 0,
    direScore = 0,
    radiantLead = 0,
    gameTimeSeconds = 120,
    spectators = 10,
    delaySeconds = 900,
)

class MatchStartedDetectionTest {

    @Test
    fun `notifies about a favorite team playing`() {
        val events = newMatchStartedEvents(
            liveMatches = listOf(liveMatch(matchId = 1)),
            favoriteTeamIds = setOf(SPIRIT_ID),
            alreadyNotifiedIds = emptySet(),
        )

        assertEquals(1, events.size)
        assertEquals("Team Spirit", events.single().favoriteTeamName)
        assertEquals("LGD Gaming", events.single().opponentName)
    }

    @Test
    fun `does not notify twice about the same match`() {
        val match = liveMatch(matchId = 1)

        val events = newMatchStartedEvents(
            liveMatches = listOf(match),
            favoriteTeamIds = setOf(SPIRIT_ID),
            alreadyNotifiedIds = setOf(matchStartedEventId(match.matchId)),
        )

        assertTrue(events.isEmpty())
    }

    @Test
    fun `ignores matches without a favorite team`() {
        val events = newMatchStartedEvents(
            liveMatches = listOf(liveMatch(matchId = 1)),
            favoriteTeamIds = setOf(FALCONS_ID),
            alreadyNotifiedIds = emptySet(),
        )

        assertTrue(events.isEmpty())
    }

    @Test
    fun `finds the favorite team on the dire side too`() {
        val events = newMatchStartedEvents(
            liveMatches = listOf(liveMatch(matchId = 1)),
            favoriteTeamIds = setOf(LGD_ID),
            alreadyNotifiedIds = emptySet(),
        )

        assertEquals("LGD Gaming", events.single().favoriteTeamName)
        assertEquals("Team Spirit", events.single().opponentName)
    }

    @Test
    fun `sends only one notification when both teams are favorites`() {
        val events = newMatchStartedEvents(
            liveMatches = listOf(liveMatch(matchId = 1)),
            favoriteTeamIds = setOf(SPIRIT_ID, LGD_ID),
            alreadyNotifiedIds = emptySet(),
        )

        assertEquals(1, events.size)
        // Radiant is named first when both sides qualify.
        assertEquals("Team Spirit", events.single().favoriteTeamName)
    }

    @Test
    fun `notifies about a second game of the same series`() {
        val alreadyNotified = setOf(matchStartedEventId(1))

        val events = newMatchStartedEvents(
            liveMatches = listOf(liveMatch(matchId = 1), liveMatch(matchId = 2)),
            favoriteTeamIds = setOf(SPIRIT_ID),
            alreadyNotifiedIds = alreadyNotified,
        )

        assertEquals(listOf(2L), events.map { it.matchId })
    }

    @Test
    fun `does nothing when the user has no favorite teams`() {
        val events = newMatchStartedEvents(
            liveMatches = listOf(liveMatch(matchId = 1)),
            favoriteTeamIds = emptySet(),
            alreadyNotifiedIds = emptySet(),
        )

        assertTrue(events.isEmpty())
    }

    @Test
    fun `ignores a team that has no registered id`() {
        val events = newMatchStartedEvents(
            liveMatches = listOf(
                liveMatch(matchId = 1, radiantTeamId = null, radiantName = null)
            ),
            favoriteTeamIds = setOf(SPIRIT_ID),
            alreadyNotifiedIds = emptySet(),
        )

        assertTrue(events.isEmpty())
    }

    @Test
    fun `still reports a favorite whose opponent is unnamed`() {
        val events = newMatchStartedEvents(
            liveMatches = listOf(
                liveMatch(matchId = 1, direTeamId = null, direName = null)
            ),
            favoriteTeamIds = setOf(SPIRIT_ID),
            alreadyNotifiedIds = emptySet(),
        )

        assertEquals("Team Spirit", events.single().favoriteTeamName)
        assertNull(events.single().opponentName)
    }
}
