package com.example.dota2esportstracker.data.repository

import com.example.dota2esportstracker.data.api.OpenDotaApi

/**
 * Loads a single game and the hero names it needs.
 *
 * The hero list is the same for every match and only changes when Valve adds a
 * hero, so it is fetched once and then kept in memory for the lifetime of the
 * process. That keeps us well inside OpenDota's rate limits.
 */
class MatchDetailRepository(private val api: OpenDotaApi) {

    /**
     * Not guarded by a lock: the UI only ever opens one detail screen at a
     * time, so at worst a second call would refetch the list once.
     */
    private var cachedHeroNames: Map<Int, String>? = null

    /** Throws on network or HTTP failures; the caller maps that to UI state. */
    suspend fun getMatchDetail(matchId: Long): MatchDetail {
        val heroNames = heroNames()
        return api.getMatch(matchId).toMatchDetail(heroNames)
    }

    private suspend fun heroNames(): Map<Int, String> {
        cachedHeroNames?.let { return it }
        val names = api.getHeroes()
            .filter { it.localizedName.isNotBlank() }
            .associate { it.id to it.localizedName }
        cachedHeroNames = names
        return names
    }
}
