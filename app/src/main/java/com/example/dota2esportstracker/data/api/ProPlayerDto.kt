package com.example.dota2esportstracker.data.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One professional player from OpenDota `/proPlayers`, which returns about
 * 5800 players in a single large response.
 *
 * Checked against a real response: [name] (the pro nickname) was present for
 * every player, while [teamId] was missing for 4 and [teamName] for 23 out of
 * a thousand, so a player can be known without a current team.
 */
@Serializable
data class ProPlayerDto(
    @SerialName("account_id") val accountId: Long,
    @SerialName("name") val name: String? = null,
    @SerialName("personaname") val personaName: String? = null,
    @SerialName("team_id") val teamId: Long? = null,
    @SerialName("team_name") val teamName: String? = null,
    @SerialName("team_tag") val teamTag: String? = null,
    @SerialName("country_code") val countryCode: String? = null,
)
