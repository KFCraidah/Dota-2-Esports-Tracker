package com.example.dota2esportstracker.data.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One team from OpenDota `/teams`, which returns the 1000 highest rated pro
 * teams. Checked against a real response: `tag` and `logo_url` are empty or
 * missing for some teams, and a few teams have no name at all.
 */
@Serializable
data class TeamDto(
    @SerialName("team_id") val teamId: Long,
    @SerialName("name") val name: String? = null,
    @SerialName("tag") val tag: String? = null,
    @SerialName("logo_url") val logoUrl: String? = null,
    @SerialName("rating") val rating: Double = 0.0,
    @SerialName("wins") val wins: Int = 0,
    @SerialName("losses") val losses: Int = 0,
)
