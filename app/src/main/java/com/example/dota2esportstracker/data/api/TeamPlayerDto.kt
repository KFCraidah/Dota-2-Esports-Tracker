package com.example.dota2esportstracker.data.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One entry of `/teams/{team_id}/players`, which lists everyone who has ever
 * played a game for the team, current members included.
 *
 * Checked against a real response (Team Liquid, 67 entries): [name] is empty
 * for some old accounts, and [isCurrentTeamMember] is missing rather than
 * false on those, which is why it is nullable.
 *
 * There is no position or role in this response. [gamesPlayed] is the closest
 * thing to one: a coach who occasionally stands in has a handful of games
 * where a regular has hundreds.
 */
@Serializable
data class TeamPlayerDto(
    @SerialName("account_id") val accountId: Long,
    @SerialName("name") val name: String? = null,
    @SerialName("games_played") val gamesPlayed: Int = 0,
    @SerialName("wins") val wins: Int = 0,
    @SerialName("is_current_team_member") val isCurrentTeamMember: Boolean? = null,
)
