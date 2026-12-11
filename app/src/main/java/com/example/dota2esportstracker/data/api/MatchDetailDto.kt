package com.example.dota2esportstracker.data.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One game from OpenDota `/matches/{match_id}`.
 *
 * The real response has over fifty top level fields; only the ones the detail
 * screen uses are declared here, and `ignoreUnknownKeys` drops the rest.
 */
@Serializable
data class MatchDetailDto(
    @SerialName("match_id") val matchId: Long,
    @SerialName("duration") val durationSeconds: Int = 0,
    @SerialName("start_time") val startTimeEpochSeconds: Long = 0,
    @SerialName("radiant_name") val radiantName: String? = null,
    @SerialName("dire_name") val direName: String? = null,
    @SerialName("radiant_score") val radiantScore: Int = 0,
    @SerialName("dire_score") val direScore: Int = 0,
    @SerialName("radiant_win") val radiantWin: Boolean? = null,
    @SerialName("players") val players: List<MatchPlayerDto> = emptyList(),
)

/**
 * One of the ten players in a game.
 *
 * Checked against real responses: every stat below is present even for matches
 * OpenDota has not parsed yet, but [proName] is null for roughly a third of
 * players, so the display name has to fall back to [personaName].
 */
@Serializable
data class MatchPlayerDto(
    @SerialName("account_id") val accountId: Long? = null,
    @SerialName("personaname") val personaName: String? = null,
    @SerialName("name") val proName: String? = null,
    @SerialName("hero_id") val heroId: Int = 0,
    /** 0..4 is radiant, 128..132 is dire. Always present, unlike `isRadiant`. */
    @SerialName("player_slot") val playerSlot: Int = 0,
    @SerialName("kills") val kills: Int = 0,
    @SerialName("deaths") val deaths: Int = 0,
    @SerialName("assists") val assists: Int = 0,
    @SerialName("gold_per_min") val goldPerMin: Int = 0,
    @SerialName("xp_per_min") val xpPerMin: Int = 0,
    @SerialName("net_worth") val netWorth: Int = 0,
    @SerialName("level") val level: Int = 0,
)
