package com.example.dota2esportstracker.data.repository

import com.example.dota2esportstracker.data.api.OpenDotaApi
import kotlinx.coroutines.CancellationException

/**
 * Games being played right now.
 *
 * The live games themselves are never cached: the whole point of the screen is
 * to be current, and the user decides when to refresh. The league names are a
 * different matter and come from [MatchesRepository], which keeps them.
 */
class LiveRepository(
    private val api: OpenDotaApi,
    private val matchesRepository: MatchesRepository,
) {

    /** Throws on network or HTTP failures; the caller maps that to UI state. */
    suspend fun getLiveProMatches(): List<LiveMatch> {
        val matches = api.getLiveMatches().toLiveProMatches()
        if (matches.isEmpty()) return matches

        // `/live` gives a league id but no name, and the name is what decides
        // which stream channel to offer. Failing to look it up is not worth
        // failing the screen over: the games are shown either way.
        val leagueNames = try {
            matchesRepository.getLeagueNames()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            return matches
        }

        return matches.map { match -> match.copy(leagueName = leagueNames[match.leagueId]) }
    }
}
