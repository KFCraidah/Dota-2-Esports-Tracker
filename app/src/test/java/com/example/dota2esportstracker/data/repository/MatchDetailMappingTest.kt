package com.example.dota2esportstracker.data.repository

import com.example.dota2esportstracker.data.api.MatchDetailDto
import com.example.dota2esportstracker.data.api.openDotaJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The JSON below is shaped like a real `/matches/{match_id}` response, cut down
 * to four players and the fields the app reads. The extra `tower_damage` field
 * is there on purpose: it proves unknown keys are ignored.
 */
private const val MATCH_JSON = """
{
  "match_id": 9133527652,
  "duration": 2412,
  "start_time": 1765000000,
  "radiant_name": "Team Spirit",
  "dire_name": "Team Falcons",
  "radiant_score": 41,
  "dire_score": 22,
  "radiant_win": true,
  "leagueid": 18324,
  "players": [
    {
      "account_id": 321580662,
      "personaname": "YATORO",
      "name": "Yatoro",
      "hero_id": 8,
      "player_slot": 0,
      "kills": 12,
      "deaths": 2,
      "assists": 6,
      "gold_per_min": 712,
      "xp_per_min": 824,
      "net_worth": 28450,
      "level": 27,
      "tower_damage": 9123
    },
    {
      "account_id": 302214028,
      "personaname": "miposhka",
      "name": null,
      "hero_id": 111,
      "player_slot": 4,
      "kills": 3,
      "deaths": 6,
      "assists": 23,
      "gold_per_min": 298,
      "xp_per_min": 419,
      "net_worth": 9870,
      "level": 20
    },
    {
      "account_id": 1131792474,
      "personaname": "Malr1ne",
      "name": "Malr1ne",
      "hero_id": 120,
      "player_slot": 128,
      "kills": 8,
      "deaths": 7,
      "assists": 4,
      "gold_per_min": 498,
      "xp_per_min": 601,
      "net_worth": 17300,
      "level": 24
    },
    {
      "account_id": 86745912,
      "personaname": "",
      "name": null,
      "hero_id": 999,
      "player_slot": 132,
      "kills": 2,
      "deaths": 8,
      "assists": 14,
      "gold_per_min": 254,
      "xp_per_min": 341,
      "net_worth": 7930,
      "level": 18
    }
  ]
}
"""

private val heroNames = mapOf(
    8 to "Juggernaut",
    111 to "Oracle",
    120 to "Pangolier",
)

class MatchDetailMappingTest {

    private fun parseMatch(): MatchDetailDto =
        openDotaJson.decodeFromString(MatchDetailDto.serializer(), MATCH_JSON)

    @Test
    fun `parses the fields the detail screen needs`() {
        val match = parseMatch()

        assertEquals(9133527652L, match.matchId)
        assertEquals(2412, match.durationSeconds)
        assertEquals(1765000000L, match.startTimeEpochSeconds)
        assertEquals("Team Spirit", match.radiantName)
        assertEquals("Team Falcons", match.direName)
        assertEquals(41, match.radiantScore)
        assertEquals(22, match.direScore)
        assertEquals(true, match.radiantWin)
        assertEquals(4, match.players.size)
    }

    @Test
    fun `splits players into teams by player slot`() {
        val detail = parseMatch().toMatchDetail(heroNames)

        assertEquals(listOf("Juggernaut", "Oracle"), detail.radiantPlayers.map { it.heroName })
        assertEquals(2, detail.direPlayers.size)
        assertEquals("Pangolier", detail.direPlayers.first().heroName)
    }

    @Test
    fun `falls back to the steam name when the pro name is missing`() {
        val detail = parseMatch().toMatchDetail(heroNames)

        // Has both names: the pro nickname wins.
        assertEquals("Yatoro", detail.radiantPlayers[0].displayName)
        // Pro name is null: the Steam profile name is used instead.
        assertEquals("miposhka", detail.radiantPlayers[1].displayName)
        // Both missing or blank: nothing to show, the UI falls back to a label.
        assertNull(detail.direPlayers[1].displayName)
    }

    @Test
    fun `leaves the hero name null for an unknown hero id`() {
        val detail = parseMatch().toMatchDetail(heroNames)

        assertNull(detail.direPlayers[1].heroName)
    }

    @Test
    fun `copies the player stats as they are`() {
        val player = parseMatch().toMatchDetail(heroNames).radiantPlayers.first()

        assertEquals(12, player.kills)
        assertEquals(2, player.deaths)
        assertEquals(6, player.assists)
        assertEquals(712, player.goldPerMin)
        assertEquals(824, player.xpPerMin)
        assertEquals(28450, player.netWorth)
        assertEquals(27, player.level)
    }

    @Test
    fun `survives a match with no players`() {
        val detail = openDotaJson
            .decodeFromString(MatchDetailDto.serializer(), """{"match_id": 1}""")
            .toMatchDetail(heroNames)

        assertTrue(detail.radiantPlayers.isEmpty())
        assertTrue(detail.direPlayers.isEmpty())
        assertNull(detail.radiantWin)
        assertEquals(0, detail.durationSeconds)
    }
}
