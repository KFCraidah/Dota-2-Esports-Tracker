package com.example.dota2esportstracker.data.repository

import com.example.dota2esportstracker.data.api.OpenDotaApi
import kotlinx.coroutines.CancellationException

/**
 * Games being played right now.
 *
 * The live games themselves are never cached: the whole point of the screen is
 * to be current, and the user decides when to refresh. What is cached is the
 * recent match list from [MatchesRepository], which is used both to name the
 * tournament and to drop games that have already finished.
 */
class LiveRepository(
    private val api: OpenDotaApi,
    private val matchesRepository: MatchesRepository,
) {

    /** Throws on network or HTTP failures; the caller maps that to UI state. */
    suspend fun getLiveProMatches(): List<LiveMatch> {
        val matches = api.getLiveMatches().toLiveProMatches()
        if (matches.isEmpty()) return matches

        // The recent matches answer two questions at once: what a league is
        // called, and which of these "live" games are in fact over. Failing
        // to get them is not worth failing the screen over, so the raw list
        // is shown instead.
        val recent = try {
            matchesRepository.getRecentProMatches()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            return matches
        }

        return matches
            .filterNot { match -> recent.finishedMatchIds.contains(match.matchId) }
            .map { match -> match.copy(leagueName = recent.leagueNames[match.leagueId]) }
    }
}
