package com.example.dota2esportstracker.data.repository

import com.example.dota2esportstracker.data.api.HeroDto
import com.example.dota2esportstracker.data.api.LiveMatchDto
import com.example.dota2esportstracker.data.api.MatchDetailDto
import com.example.dota2esportstracker.data.api.OpenDotaApi
import com.example.dota2esportstracker.data.api.ProMatchDto
import com.example.dota2esportstracker.data.api.ProPlayerDto
import com.example.dota2esportstracker.data.api.TeamDto
import com.example.dota2esportstracker.data.api.TeamPlayerDto
import com.example.dota2esportstracker.data.api.openDotaJson
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.builtins.ListSerializer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Two games of the same series between the same two teams, both listed as
 * live at the same time. This is what OpenDota really returns: a finished
 * game stays on the list with its score and clock frozen.
 */
private const val LIVE_JSON = """
[
  {
    "match_id": "9142613548",
    "league_id": 19635,
    "team_name_radiant": "Team Synapse",
    "team_name_dire": "4Pirates",
    "team_id_radiant": 10212329,
    "team_id_dire": 9586122,
    "radiant_score": 7,
    "dire_score": 38,
    "radiant_lead": -35328,
    "game_time": 2030,
    "spectators": 184,
    "delay": 900
  },
  {
    "match_id": "9142686573",
    "league_id": 19635,
    "team_name_radiant": "Team Synapse",
    "team_name_dire": "4Pirates",
    "team_id_radiant": 10212329,
    "team_id_dire": 9586122,
    "radiant_score": 37,
    "dire_score": 13,
    "radiant_lead": 32162,
    "game_time": 1995,
    "spectators": 233,
    "delay": 900
  }
]
"""

/** The older of the two games has finished and reached `/proMatches`. */
private const val PRO_MATCHES_JSON = """
[
  {
    "match_id": 9142613548,
    "duration": 2030,
    "start_time": 1797146343,
    "leagueid": 19635,
    "league_name": "PREMIER SERIES 2",
    "radiant_name": "Team Synapse",
    "dire_name": "4Pirates",
    "radiant_win": false
  }
]
"""

class LiveRepositoryTest {

    /**
     * Counts its calls, because the point of the cache is that the live
     * screen's 30 second refresh does not fetch the recent matches every
     * time.
     */
    private class FakeApi : OpenDotaApi {
        var proMatchCalls = 0

        override suspend fun getProMatches(): List<ProMatchDto> {
            proMatchCalls++
            return openDotaJson.decodeFromString(
                ListSerializer(ProMatchDto.serializer()),
                PRO_MATCHES_JSON,
            )
        }

        override suspend fun getLiveMatches(): List<LiveMatchDto> =
            openDotaJson.decodeFromString(
                ListSerializer(LiveMatchDto.serializer()),
                LIVE_JSON,
            )

        override suspend fun getMatch(matchId: Long): MatchDetailDto = unused()
        override suspend fun getHeroes(): List<HeroDto> = unused()
        override suspend fun getTeams(): List<TeamDto> = unused()
        override suspend fun getTeamPlayers(teamId: Long): List<TeamPlayerDto> = unused()
        override suspend fun getProPlayers(): List<ProPlayerDto> = unused()

        private fun unused(): Nothing = throw UnsupportedOperationException()
    }

    /** An api that cannot answer the `/proMatches` call at all. */
    private class FailingProMatchesApi : OpenDotaApi by FakeApi() {
        override suspend fun getProMatches(): List<ProMatchDto> =
            throw IllegalStateException("no network")
    }

    private var clock = 0L

    private fun repository(api: OpenDotaApi) =
        LiveRepository(
            api = api,
            matchesRepository = MatchesRepository(api = api, nowMillis = { clock }),
        )

    @Test
    fun `drops a live game that has already finished`() = runBlocking {
        val live = repository(FakeApi()).getLiveProMatches()

        // Only the game that is not yet in /proMatches is still being played.
        assertEquals(1, live.size)
        assertEquals(9142686573L, live.single().matchId)
    }

    @Test
    fun `names the tournament of the games that are kept`() = runBlocking {
        val live = repository(FakeApi()).getLiveProMatches()

        assertEquals("PREMIER SERIES 2", live.single().leagueName)
    }

    @Test
    fun `shows every game when the recent matches cannot be fetched`() = runBlocking {
        val live = repository(FailingProMatchesApi()).getLiveProMatches()

        // Losing the filter is better than failing the screen, but then there
        // is no league name either.
        assertEquals(2, live.size)
        assertNull(live.first().leagueName)
    }

    @Test
    fun `reuses the recent matches instead of fetching them on every refresh`() = runBlocking {
        val api = FakeApi()
        val repository = repository(api)

        repository.getLiveProMatches()
        clock += 30_000 // one auto refresh later
        repository.getLiveProMatches()

        assertEquals(1, api.proMatchCalls)
    }

    @Test
    fun `fetches the recent matches again once they are stale`() = runBlocking {
        val api = FakeApi()
        val repository = repository(api)

        repository.getLiveProMatches()
        clock += 6 * 60 * 1000 // six minutes later
        repository.getLiveProMatches()

        assertEquals(2, api.proMatchCalls)
    }

    @Test
    fun `keeps the list empty rather than inventing games`() = runBlocking {
        val empty = object : OpenDotaApi by FakeApi() {
            override suspend fun getLiveMatches(): List<LiveMatchDto> = emptyList()
        }

        assertTrue(repository(empty).getLiveProMatches().isEmpty())
    }
}
