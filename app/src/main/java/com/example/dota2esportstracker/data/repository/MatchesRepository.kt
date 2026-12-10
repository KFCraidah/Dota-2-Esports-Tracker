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
}
