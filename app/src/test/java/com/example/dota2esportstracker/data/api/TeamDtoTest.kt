package com.example.dota2esportstracker.data.api

import kotlinx.serialization.builtins.ListSerializer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Shaped like a real `/teams` response: the first team is complete, the second
 * has an empty tag and logo, and the third has no name at all. `delta` and
 * `match_id` are real fields the app does not use.
 */
private const val TEAMS_JSON = """
[
  {
    "team_id": 9823272,
    "rating": 1629.3047,
    "wins": 261,
    "losses": 152,
    "last_match_time": 1796916480,
    "delta": 7.1726723,
    "match_id": 9132708155,
    "name": "Team Yandex",
    "tag": "TY",
    "logo_url": "https://cdn.example.com/logo.png"
  },
  {
    "team_id": 1234567,
    "rating": 1400.0,
    "wins": 10,
    "losses": 12,
    "name": "No Tag Team",
    "tag": "",
    "logo_url": ""
  },
  {
    "team_id": 7654321,
    "rating": 1100.5,
    "wins": 1,
    "losses": 3
  }
]
"""

class TeamDtoTest {

    private fun parse(): List<TeamDto> =
        openDotaJson.decodeFromString(ListSerializer(TeamDto.serializer()), TEAMS_JSON)

    @Test
    fun `parses a complete team and ignores unused fields`() {
        val team = parse().first()

        assertEquals(9823272L, team.teamId)
        assertEquals("Team Yandex", team.name)
        assertEquals("TY", team.tag)
        assertEquals("https://cdn.example.com/logo.png", team.logoUrl)
        assertEquals(1629.3047, team.rating, 0.0001)
        assertEquals(261, team.wins)
        assertEquals(152, team.losses)
    }

    @Test
    fun `keeps empty tag and logo as they are`() {
        val team = parse()[1]

        assertEquals("", team.tag)
        assertEquals("", team.logoUrl)
    }

    @Test
    fun `survives a team with no name, tag or logo`() {
        val team = parse()[2]

        assertNull(team.name)
        assertNull(team.tag)
        assertNull(team.logoUrl)
        assertEquals(7654321L, team.teamId)
    }
}
