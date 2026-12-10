package com.example.dota2esportstracker.data.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One entry of the OpenDota `/proMatches` response.
 *
 * Field names and nullability were checked against a real response. Team ids
 * and team names are null for teams without a registered organisation, which
 * happens for roughly one match in five, so they must stay nullable.
 *
 * Every field except [matchId] has a default so that a missing key in the
 * response cannot break parsing of the whole list.
 */
@Serializable
data class ProMatchDto(
    @SerialName("match_id") val matchId: Long,
    @SerialName("duration") val durationSeconds: Int = 0,
    @SerialName("start_time") val startTimeEpochSeconds: Long = 0,
    @SerialName("radiant_team_id") val radiantTeamId: Long? = null,
    @SerialName("radiant_name") val radiantName: String? = null,
    @SerialName("dire_team_id") val direTeamId: Long? = null,
    @SerialName("dire_name") val direName: String? = null,
    @SerialName("leagueid") val leagueId: Long? = null,
    @SerialName("league_name") val leagueName: String? = null,
    @SerialName("series_id") val seriesId: Long? = null,
    @SerialName("series_type") val seriesType: Int? = null,
    @SerialName("radiant_score") val radiantScore: Int = 0,
    @SerialName("dire_score") val direScore: Int = 0,
    @SerialName("radiant_win") val radiantWin: Boolean? = null,
    @SerialName("version") val version: Int? = null,
)
