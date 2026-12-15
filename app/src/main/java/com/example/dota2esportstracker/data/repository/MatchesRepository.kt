package com.example.dota2esportstracker.data.repository

import com.example.dota2esportstracker.data.api.OpenDotaApi

/** How long the recent matches are reused before they are fetched again. */
private const val RECENT_MATCHES_CACHE_MILLIS = 5 * 60 * 1000L

/**
 * What the recent pro matches tell us about everything that is not the match
 * list itself.
 *
 * Both answers come out of the same `/proMatches` response, so they are kept
 * together and fetched once.
 */
data class RecentProMatches(
    /**
     * League id to league name. The `/live` endpoint only gives an id, and
     * those ids change with every new season, so the name is what lets the
     * app recognise a tournament.
     */
    val leagueNames: Map<Long, String>,
    /**
     * Ids of games that are over. `/live` keeps finished games on its list
     * with their score and clock frozen, which is how the same two teams can
     * appear to be playing two games at once. A game that has reached
     * `/proMatches` has certainly ended, so it does not belong on a live list.
     */
    val finishedMatchIds: Set<Long>,
)

/**
 * Single source of pro match data for the UI layer.
 *
 * OpenDota returns individual games, but teams play Bo1, Bo3 and Bo5 series,
 * so the games are grouped into series here. Caching in Room is added later,
 * and keeping the ViewModel behind this class means that change will not
 * touch the UI layer.
 */
class MatchesRepository(
    private val api: OpenDotaApi,
    /** Replaceable so that tests can control the cache without waiting. */
    private val nowMillis: () -> Long = System::currentTimeMillis,
) {

    /**
     * Throws on network or HTTP failures; the caller maps that to UI state.
     *
     * Series in which neither side is a registered team are dropped, see
     * [MatchSeries.hasNamedTeam].
     */
    suspend fun getProMatchSeries(): List<MatchSeries> =
        api.getProMatches()
            .groupIntoSeries()
            .filter { it.hasNamedTeam }

    /**
     * The recent pro matches, fetched at most once every five minutes.
     *
     * The short lifetime matters for [RecentProMatches.finishedMatchIds]: a
     * game that ends while the app is open has to be noticed. Keeping the
     * result for five minutes still means the live screen, which refreshes
     * every 30 seconds, makes one extra request per ten refreshes.
     */
    suspend fun getRecentProMatches(): RecentProMatches {
        cached?.let { snapshot ->
            if (nowMillis() - snapshot.fetchedAtMillis < RECENT_MATCHES_CACHE_MILLIS) {
                return snapshot.value
            }
        }

        val matches = api.getProMatches()
        val value = RecentProMatches(
            leagueNames = matches
                .mapNotNull { match ->
                    val id = match.leagueId ?: return@mapNotNull null
                    val name = match.leagueName?.takeIf { it.isNotBlank() }
                        ?: return@mapNotNull null
                    id to name
                }
                .toMap(),
            finishedMatchIds = matches.map { it.matchId }.toSet(),
        )
        cached = CachedProMatches(value, nowMillis())
        return value
    }

    private var cached: CachedProMatches? = null

    private class CachedProMatches(
        val value: RecentProMatches,
        val fetchedAtMillis: Long,
    )
}
