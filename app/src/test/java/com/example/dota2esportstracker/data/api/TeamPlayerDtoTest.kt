package com.example.dota2esportstracker.data.api

import kotlinx.serialization.builtins.ListSerializer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Shaped like a real `/teams/{id}/players` response, using Team Liquid's own
 * numbers. The list holds everyone who ever played for the team, so most rows
 * are former players; note that the coach is a current member with seven
 * games, and that old accounts can have an empty name and no membership flag
 * at all rather than a false one.
 */
private const val TEAM_PLAYERS_JSON = """
[
  {
    "account_id": 152962063,
    "name": "m1CKe",
    "games_played": 1809,
    "wins": 1047,
    "is_current_team_member": true
  },
  {
    "account_id": 60943014,
    "name": "Jabbz",
    "games_played": 7,
    "wins": 2,
    "is_current_team_member": true
  },
  {
    "account_id": 54580962,
    "name": "Insania",
    "games_played": 1422,
    "wins": 808,
    "is_current_team_member": false
  },
  {
    "account_id": 72312627,
    "name": "",
    "games_played": 1022,
    "wins": 655
  }
]
"""

class TeamPlayerDtoTest {

    private fun parse(): List<TeamPlayerDto> =
        openDotaJson.decodeFromString(
            ListSerializer(TeamPlayerDto.serializer()),
            TEAM_PLAYERS_JSON,
        )

    @Test
    fun `parses a current member`() {
        val member = parse().first()

        assertEquals(152962063L, member.accountId)
        assertEquals("m1CKe", member.name)
        assertEquals(1809, member.gamesPlayed)
        assertEquals(1047, member.wins)
        assertEquals(true, member.isCurrentTeamMember)
    }

    @Test
    fun `keeps former players apart from current ones`() {
        val current = parse().filter { it.isCurrentTeamMember == true }

        assertEquals(2, current.size)
        assertTrue(current.any { it.name == "Insania" }.not())
    }

    @Test
    fun `a missing membership flag is not a false one`() {
        // The field is simply absent on some old rows. Defaulting it to false
        // would be a guess; null says what the response actually says.
        assertNull(parse().last().isCurrentTeamMember)
    }

    @Test
    fun `games played separates a regular from a stand-in coach`() {
        // The response has no role field at all, so this number is the only
        // thing that tells the two apart.
        val coach = parse().first { it.name == "Jabbz" }

        assertEquals(7, coach.gamesPlayed)
        assertEquals(true, coach.isCurrentTeamMember)
    }
}
