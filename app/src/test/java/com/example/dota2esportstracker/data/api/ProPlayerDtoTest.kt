package com.example.dota2esportstracker.data.api

import kotlinx.serialization.builtins.ListSerializer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Shaped like a real `/proPlayers` response: the first player is complete, the
 * second has no team, and the third has only a Steam name. The response has
 * many more fields than the app uses; `steamid` and `avatar` stand in for them.
 */
private const val PRO_PLAYERS_JSON = """
[
  {
    "account_id": 321580662,
    "name": "Yatoro",
    "personaname": "YATORO",
    "country_code": "ua",
    "team_id": 7119388,
    "team_name": "Team Spirit",
    "team_tag": "TSpirit",
    "last_match_time": "2026-12-14T20:09:40.000Z",
    "steamid": "76561198281846390",
    "avatar": "https://avatars.steamstatic.com/example.jpg"
  },
  {
    "account_id": 86745912,
    "name": "Cr1t-",
    "personaname": "Cr1t-",
    "team_id": null,
    "team_name": null,
    "team_tag": null
  },
  {
    "account_id": 123456789,
    "name": "",
    "personaname": "Just A Steam Name"
  }
]
"""

class ProPlayerDtoTest {

    private fun parse(): List<ProPlayerDto> =
        openDotaJson.decodeFromString(ListSerializer(ProPlayerDto.serializer()), PRO_PLAYERS_JSON)

    @Test
    fun `parses a complete player and ignores unused fields`() {
        val player = parse().first()

        assertEquals(321580662L, player.accountId)
        assertEquals("Yatoro", player.name)
        assertEquals("YATORO", player.personaName)
        assertEquals(7119388L, player.teamId)
        assertEquals("Team Spirit", player.teamName)
        assertEquals("TSpirit", player.teamTag)
        assertEquals("ua", player.countryCode)
    }

    @Test
    fun `survives a player with no team`() {
        val player = parse()[1]

        assertEquals("Cr1t-", player.name)
        assertNull(player.teamId)
        assertNull(player.teamName)
        assertNull(player.teamTag)
    }

    @Test
    fun `reads when the player last played, and copes without it`() {
        // This is what tells a current team apart from a team the player left
        // years ago, so it has to survive being missing.
        assertEquals("2026-12-14T20:09:40.000Z", parse().first().lastMatchTime)
        assertNull(parse()[1].lastMatchTime)
    }

    @Test
    fun `survives a player with only a steam name`() {
        val player = parse()[2]

        assertEquals("", player.name)
        assertEquals("Just A Steam Name", player.personaName)
        assertNull(player.teamId)
    }
}
