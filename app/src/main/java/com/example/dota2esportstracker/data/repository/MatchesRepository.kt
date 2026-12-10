package com.example.dota2esportstracker.data.repository

import com.example.dota2esportstracker.data.api.OpenDotaApi
import com.example.dota2esportstracker.data.api.ProMatchDto

/**
 * Single source of pro match data for the UI layer.
 *
 * Right now it only forwards to the API. Caching in Room is added later, and
 * keeping the ViewModel behind this interface means that change will not touch
 * the UI layer.
 */
class MatchesRepository(private val api: OpenDotaApi) {

    /** Throws on network or HTTP failures; the caller maps that to UI state. */
    suspend fun getProMatches(): List<ProMatchDto> = api.getProMatches()
}
