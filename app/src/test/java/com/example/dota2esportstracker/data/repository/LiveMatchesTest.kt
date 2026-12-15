package com.example.dota2esportstracker.data.repository

import com.example.dota2esportstracker.data.api.LiveMatchDto
import com.example.dota2esportstracker.data.api.openDotaJson
import kotlinx.serialization.builtins.ListSerializer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Shaped like a real `/live` response: one public game (no league, no team
 * names), two tournament games, and one tournament game whose `match_id` is
 * unusable. Note that `match_id` is a string here, which is what this endpoint
 * really returns.
 */
private const val LIVE_JSON = """
[
  {
    "match_id": "9134899627",
    "league_id": 0,
    "team_name_radiant": "",
    "team_name_dire": "",
    "team_id_radiant": 0,
    "team_id_dire": 0,
    "radiant_score": 0,
    "dire_score": 17,
    "game_time": 2320,
    "spectators": 2,
    "average_mmr": 7278
  },
  {
    "match_id": "9134937879",
    "league_id": 19944,
    "team_name_radiant": "Kalmychata",
    "team_name_dire": "Inner Circle x Insanity",
    "team_id_radiant": 10370704,
    "team_id_dire": 10251974,
    "radiant_score": 40,
    "dire_score": 12,
    "radiant_lead": 23150,
    "game_time": 1924,
    "spectators": 353,
    "delay": 900
  },
  {
    "match_id": "9135075814",
    "league_id": 20635,
    "team_name_radiant": "Team Spirit",
    "team_name_dire": "LGD Gaming",
    "team_id_radiant": 7119388,
    "team_id_dire": 15,
    "radiant_score": 39,
    "dire_score": 39,
    "radiant_lead": -2450,
    "game_time": 3692,
    "spectators": 822,
    "delay": 900
  },
  {
    "match_id": "not-a-number",
    "league_id": 123,
    "team_name_radiant": "Broken",
    "team_name_dire": "Entry",
    "spectators": 9999
  }
]
"""

class LiveMatchesTest {

    private fun parse(): List<LiveMatchDto> =
        openDotaJson.decodeFromString(ListSerializer(LiveMatchDto.serializer()), LIVE_JSON)

    @Test
    fun `reads the match id even though it is a string`() {
        // Declaring it as a Long would make parsing fail outright.
        assertEquals("9134899627", parse().first().matchId)
        assertEquals(9134937879L, parse().toLiveProMatches().last().matchId)
    }

    @Test
    fun `drops public games that belong to no league`() {
        val live = parse().toLiveProMatches()

        assertTrue(live.none { it.leagueId == 0L })
        assertEquals(2, live.size)
    }

    @Test
    fun `drops an entry whose match id is not a number`() {
        val live = parse().toLiveProMatches()

        assertTrue(live.none { it.spectators == 9999 })
    }

    @Test
    fun `puts the most watched game first`() {
        val live = parse().toLiveProMatches()

        assertEquals("Team Spirit", live.first().radiantName)
        assertEquals(822, live.first().spectators)
    }

    @Test
    fun `names the side that is ahead in net worth`() {
        val live = parse().toLiveProMatches()
        val spirit = live.first { it.matchId == 9135075814L }
        val kalmychata = live.first { it.matchId == 9134937879L }

        // A negative radiant lead means Dire is the one in front.
        assertEquals("LGD Gaming", spirit.leadingTeamName)
        assertEquals("Kalmychata", kalmychata.leadingTeamName)
    }

    @Test
    fun `treats a zero team id as no team`() {
        val dto = openDotaJson.decodeFromString(
            ListSerializer(LiveMatchDto.serializer()),
            """[{"match_id":"1","league_id":5,"team_id_radiant":0,"team_id_dire":0,
                "team_name_dire":"Navi"}]""",
        )

        val match = dto.toLiveProMatches().single()

        assertNull(match.radiantTeamId)
        assertNull(match.direTeamId)
        assertNull(match.radiantName)
        assertNull(match.leadingTeamName)
    }

    @Test
    fun `drops a tournament game whose teams are both unnamed`() {
        val dto = openDotaJson.decodeFromString(
            ListSerializer(LiveMatchDto.serializer()),
            """[{"match_id":"1","league_id":5,"team_name_radiant":"","team_name_dire":""},
                {"match_id":"2","league_id":5,"team_name_radiant":"Navi"}]""",
        )

        // Showing "Unknown team vs Unknown team" would tell the user nothing,
        // but one named side is enough: the other is its opponent.
        val live = dto.toLiveProMatches()

        assertEquals(1, live.size)
        assertEquals(2L, live.single().matchId)
    }
}
