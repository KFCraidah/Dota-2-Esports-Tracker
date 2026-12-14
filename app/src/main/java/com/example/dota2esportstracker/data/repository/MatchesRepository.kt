package com.example.dota2esportstracker.data.repository

import com.example.dota2esportstracker.data.api.OpenDotaApi

/**
 * Single source of pro match data for the UI layer.
 *
 * OpenDota returns individual games, but teams play Bo1, Bo3 and Bo5 series,
 * so the games are grouped into series here. Caching in Room is added later,
 * and keeping the ViewModel behind this class means that change will not
 * touch the UI layer.
 */
class MatchesRepository(private val api: OpenDotaApi) {

    /** Throws on network or HTTP failures; the caller maps that to UI state. */
    suspend fun getProMatchSeries(): List<MatchSeries> =
        api.getProMatches().groupIntoSeries()

    /**
     * League id to league name, read from the recent pro matches.
     *
     * The `/live` endpoint only gives a league id, and those ids change with
     * every new season. Recent matches are the one place in the data the app
     * already uses where the id and the human readable name appear together,
     * so the notification can look the name up and recognise a tournament by
     * what it is called rather than by this season's number.
     */
    suspend fun getLeagueNames(): Map<Long, String> {
        cachedLeagueNames?.let { return it }

        val names = api.getProMatches()
            .mapNotNull { match ->
                val id = match.leagueId ?: return@mapNotNull null
                val name = match.leagueName?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                id to name
            }
            .toMap()
        cachedLeagueNames = names
        return names
    }

    /**
     * Kept for the lifetime of the process. Tournament names do not change,
     * and the only thing a stale map can miss is a tournament that started
     * after the app did, which would not be in the stream link map either.
     */
    private var cachedLeagueNames: Map<Long, String>? = null
}
