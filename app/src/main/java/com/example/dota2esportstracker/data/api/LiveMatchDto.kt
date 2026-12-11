package com.example.dota2esportstracker.data.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One game that is being played right now, from OpenDota `/live`.
 *
 * Two things about this endpoint were checked against a real response and are
 * easy to get wrong:
 *
 * 1. It returns 100 games sorted by viewer interest, and most of them are high
 *    MMR public games, not pro matches. Only entries with a [leagueId] other
 *    than zero belong to a tournament.
 * 2. [matchId] arrives as a JSON **string**, unlike every other endpoint where
 *    it is a number, so it has to be declared as a String here.
 */
@Serializable
data class LiveMatchDto(
    @SerialName("match_id") val matchId: String = "",
    @SerialName("league_id") val leagueId: Long = 0,
    @SerialName("team_name_radiant") val radiantName: String? = null,
    @SerialName("team_name_dire") val direName: String? = null,
    @SerialName("team_id_radiant") val radiantTeamId: Long = 0,
    @SerialName("team_id_dire") val direTeamId: Long = 0,
    @SerialName("radiant_score") val radiantScore: Int = 0,
    @SerialName("dire_score") val direScore: Int = 0,
    /** Radiant's net worth lead in gold. Negative when Dire is ahead. */
    @SerialName("radiant_lead") val radiantLead: Int = 0,
    /** Seconds of game clock played so far. */
    @SerialName("game_time") val gameTimeSeconds: Int = 0,
    @SerialName("spectators") val spectators: Int = 0,
    /** Broadcast delay in seconds; pro games are typically delayed 900. */
    @SerialName("delay") val delaySeconds: Int = 0,
    @SerialName("series_id") val seriesId: Long = 0,
)
