package com.example.dota2esportstracker.data.repository

import com.example.dota2esportstracker.data.api.OpenDotaApi

/**
 * Games being played right now.
 *
 * Nothing is cached here: the whole point of the screen is to be current, and
 * the user decides when to refresh.
 */
class LiveRepository(private val api: OpenDotaApi) {

    /** Throws on network or HTTP failures; the caller maps that to UI state. */
    suspend fun getLiveProMatches(): List<LiveMatch> =
        api.getLiveMatches().toLiveProMatches()
}
