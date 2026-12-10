package com.example.dota2esportstracker.data.api

import retrofit2.http.GET

/**
 * OpenDota REST API. Base URL is `https://api.opendota.com/api/`.
 *
 * No API key is needed for these endpoints, but the service is rate limited,
 * so callers should not poll it more often than necessary.
 */
interface OpenDotaApi {

    /** Most recent professional matches, newest first. Returns 100 matches. */
    @GET("proMatches")
    suspend fun getProMatches(): List<ProMatchDto>
}
