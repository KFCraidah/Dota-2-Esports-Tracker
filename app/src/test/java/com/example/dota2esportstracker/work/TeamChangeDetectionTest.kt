package com.example.dota2esportstracker.work

import com.example.dota2esportstracker.data.repository.ProPlayer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The "did this player move?" comparison. It runs unattended every few hours,
 * so a wrong answer either spams the user or hides a real transfer.
 */
class TeamChangeDetectionTest {

    /** A moment to measure "recently" against, so the tests do not drift. */
    private val now = 1_797_000_000L
    private val yesterday = now - 24 * 60 * 60
    private val twoYearsAgo = now - 2 * 365 * 24 * 60 * 60

    private fun player(
        accountId: Long,
        name: String,
        teamId: Long?,
        teamName: String?,
        lastProMatch: Long? = yesterday,
    ) = ProPlayer(
        accountId = accountId,
        name = name,
        teamId = teamId,
        teamName = teamName,
        lastProMatchEpochSeconds = lastProMatch,
    )

    private fun eventsFor(
        stored: List<ProPlayer>,
        current: List<ProPlayer>,
        alreadyNotifiedIds: Set<String> = emptySet(),
    ) = newTeamChangeEvents(
        favoritePlayers = stored,
        currentPlayers = current,
        alreadyNotifiedIds = alreadyNotifiedIds,
        nowEpochSeconds = now,
    )

    private val storedBoxi = player(100, "Boxi", 2163, "Team Liquid")

    @Test
    fun `a changed team on a player who stopped playing is not a transfer`() {
        // OpenDota edits old records, and on an account whose last pro match
        // was two years ago a new team id is the database catching up.
        val events = eventsFor(
            stored = listOf(storedBoxi),
            current = listOf(
                player(100, "Boxi", 7119388, "Team Spirit", lastProMatch = twoYearsAgo),
            ),
        )

        assertTrue(events.isEmpty())
    }

    @Test
    fun `a player with no pro matches on record is not a transfer either`() {
        val events = eventsFor(
            stored = listOf(storedBoxi),
            current = listOf(player(100, "Boxi", 7119388, "Team Spirit", lastProMatch = null)),
        )

        assertTrue(events.isEmpty())
    }

    @Test
    fun `a player who is still playing is reported normally`() {
        val events = eventsFor(
            stored = listOf(storedBoxi),
            current = listOf(
                player(100, "Boxi", 7119388, "Team Spirit", lastProMatch = yesterday),
            ),
        )

        assertEquals(1, events.size)
    }

    @Test
    fun `no event when the team is unchanged`() {
        val events = newTeamChangeEvents(
            favoritePlayers = listOf(storedBoxi),
            currentPlayers = listOf(player(100, "Boxi", 2163, "Team Liquid")),
            alreadyNotifiedIds = emptySet(),
        )

        assertTrue(events.isEmpty())
    }

    @Test
    fun `a move to another team is reported with both teams`() {
        val events = newTeamChangeEvents(
            favoritePlayers = listOf(storedBoxi),
            currentPlayers = listOf(player(100, "Boxi", 7119388, "Team Spirit")),
            alreadyNotifiedIds = emptySet(),
        )

        assertEquals(1, events.size)
        val event = events.single()
        assertEquals("Boxi", event.playerName)
        assertEquals("Team Liquid", event.previousTeamName)
        assertEquals("Team Spirit", event.newTeamName)
        assertEquals(7119388L, event.newTeamId)
    }

    @Test
    fun `joining a first team is reported`() {
        val events = newTeamChangeEvents(
            favoritePlayers = listOf(player(100, "Boxi", null, null)),
            currentPlayers = listOf(player(100, "Boxi", 2163, "Team Liquid")),
            alreadyNotifiedIds = emptySet(),
        )

        assertEquals(1, events.size)
        assertEquals(null, events.single().previousTeamId)
        assertEquals(2163L, events.single().newTeamId)
    }

    @Test
    fun `leaving a team without joining another is reported`() {
        val events = newTeamChangeEvents(
            favoritePlayers = listOf(storedBoxi),
            currentPlayers = listOf(player(100, "Boxi", null, null)),
            alreadyNotifiedIds = emptySet(),
        )

        assertEquals(1, events.size)
        assertEquals(null, events.single().newTeamId)
        assertEquals("Team Liquid", events.single().previousTeamName)
    }

    @Test
    fun `a team that only renamed itself is not a transfer`() {
        val events = newTeamChangeEvents(
            favoritePlayers = listOf(storedBoxi),
            currentPlayers = listOf(player(100, "Boxi", 2163, "Liquid")),
            alreadyNotifiedIds = emptySet(),
        )

        assertTrue(events.isEmpty())
    }

    @Test
    fun `a player missing from the API is skipped instead of reported as free`() {
        val events = newTeamChangeEvents(
            favoritePlayers = listOf(storedBoxi),
            currentPlayers = listOf(player(200, "Yatoro", 7119388, "Team Spirit")),
            alreadyNotifiedIds = emptySet(),
        )

        assertTrue(events.isEmpty())
    }

    @Test
    fun `an already notified transfer is not repeated`() {
        val current = listOf(player(100, "Boxi", 7119388, "Team Spirit"))
        val first = newTeamChangeEvents(listOf(storedBoxi), current, emptySet())

        val second = newTeamChangeEvents(
            favoritePlayers = listOf(storedBoxi),
            currentPlayers = current,
            alreadyNotifiedIds = setOf(first.single().eventId),
        )

        assertTrue(second.isEmpty())
    }

    @Test
    fun `the event id identifies the player and the new team`() {
        assertEquals("team_change:100:7119388", teamChangeEventId(100, 7119388))
        assertEquals("team_change:100:free_agent", teamChangeEventId(100, null))
    }

    @Test
    fun `no favorites means no work`() {
        val events = newTeamChangeEvents(
            favoritePlayers = emptyList(),
            currentPlayers = listOf(player(100, "Boxi", 7119388, "Team Spirit")),
            alreadyNotifiedIds = emptySet(),
        )

        assertTrue(events.isEmpty())
    }

    @Test
    fun `every moved favorite gets its own event`() {
        val events = newTeamChangeEvents(
            favoritePlayers = listOf(storedBoxi, player(200, "Yatoro", 7119388, "Team Spirit")),
            currentPlayers = listOf(
                player(100, "Boxi", 8255888, "BetBoom Team"),
                player(200, "Yatoro", 8255888, "BetBoom Team"),
            ),
            alreadyNotifiedIds = emptySet(),
        )

        assertEquals(2, events.size)
        assertEquals(listOf("Boxi", "Yatoro"), events.map { it.playerName })
    }

    @Test
    fun `the nickname comes from the fresh list`() {
        val events = newTeamChangeEvents(
            favoritePlayers = listOf(storedBoxi),
            currentPlayers = listOf(player(100, "Boxi-", 8255888, "BetBoom Team")),
            alreadyNotifiedIds = emptySet(),
        )

        assertEquals("Boxi-", events.single().playerName)
    }
}
