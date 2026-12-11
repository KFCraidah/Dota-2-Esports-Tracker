package com.example.dota2esportstracker.data.api

import retrofit2.http.GET
import retrofit2.http.Path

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

    /** Everything OpenDota knows about one game, including its ten players. */
    @GET("matches/{matchId}")
    suspend fun getMatch(@Path("matchId") matchId: Long): MatchDetailDto

    /** All heroes in the game. Rarely changes, so the result can be cached. */
    @GET("heroes")
    suspend fun getHeroes(): List<HeroDto>

    /** The 1000 highest rated pro teams, best first. Used for picking favourites. */
    @GET("teams")
    suspend fun getTeams(): List<TeamDto>

    /**
     * Every known professional player, about 5800 of them. This is a large and
     * slow response, so it must be fetched once and cached.
     */
    @GET("proPlayers")
    suspend fun getProPlayers(): List<ProPlayerDto>

    /**
     * The 100 games currently being played that Valve considers interesting.
     * Mostly high MMR public games; the pro ones have to be filtered out.
     */
    @GET("live")
    suspend fun getLiveMatches(): List<LiveMatchDto>
}
