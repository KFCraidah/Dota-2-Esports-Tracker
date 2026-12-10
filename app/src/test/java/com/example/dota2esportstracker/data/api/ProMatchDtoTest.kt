package com.example.dota2esportstracker.data.api

import kotlinx.serialization.builtins.ListSerializer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Parsing tests for the `/proMatches` response.
 *
 * The JSON below is copied from a real OpenDota response, so the field names
 * here are the ones the API actually sends.
 */
class ProMatchDtoTest {

    private fun parse(json: String): List<ProMatchDto> =
        openDotaJson.decodeFromString(ListSerializer(ProMatchDto.serializer()), json)

    @Test
    fun `parses a complete match`() {
        val json = """
            [
              {
                "match_id": 9133527652,
                "duration": 1625,
                "start_time": 1796934611,
                "radiant_team_id": 10370704,
                "radiant_name": "Kalmychata",
                "dire_team_id": 10323249,
                "dire_name": "Red John",
                "leagueid": 18941,
                "league_name": "EPL Championship 2025-2026",
                "series_id": 1177881,
                "series_type": 1,
                "radiant_score": 47,
                "dire_score": 13,
                "radiant_win": true,
                "version": 22
              }
            ]
        """.trimIndent()

        val match = parse(json).single()

        assertEquals(9133527652L, match.matchId)
        assertEquals(1625, match.durationSeconds)
        assertEquals(1796934611L, match.startTimeEpochSeconds)
        assertEquals("Kalmychata", match.radiantName)
        assertEquals("Red John", match.direName)
        assertEquals("EPL Championship 2025-2026", match.leagueName)
        assertEquals(47, match.radiantScore)
        assertEquals(13, match.direScore)
        assertEquals(true, match.radiantWin)
    }

    @Test
    fun `parses a match without registered teams`() {
        // Roughly one pro match in five has null team ids and names.
        val json = """
            [
              {
                "match_id": 9133527653,
                "duration": 2480,
                "start_time": 1796924611,
                "radiant_team_id": null,
                "radiant_name": null,
                "dire_team_id": null,
                "dire_name": null,
                "leagueid": 18941,
                "league_name": "EPL Championship 2025-2026",
                "radiant_score": 21,
                "dire_score": 38,
                "radiant_win": false
              }
            ]
        """.trimIndent()

        val match = parse(json).single()

        assertNull(match.radiantName)
        assertNull(match.direName)
        assertNull(match.radiantTeamId)
        assertNull(match.direTeamId)
        assertEquals(false, match.radiantWin)
    }

    @Test
    fun `ignores unknown fields the API may add later`() {
        val json = """
            [
              {
                "match_id": 1,
                "a_brand_new_field": "surprise",
                "another_one": { "nested": [1, 2, 3] }
              }
            ]
        """.trimIndent()

        val match = parse(json).single()

        assertEquals(1L, match.matchId)
        // Missing optional fields fall back to their defaults.
        assertEquals(0, match.durationSeconds)
        assertNull(match.leagueName)
    }

    @Test
    fun `parses an empty list`() {
        assertTrue(parse("[]").isEmpty())
    }
}
