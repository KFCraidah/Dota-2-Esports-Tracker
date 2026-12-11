package com.example.dota2esportstracker.data.repository

import com.example.dota2esportstracker.data.api.MatchDetailDto
import com.example.dota2esportstracker.data.api.MatchPlayerDto

/** The highest slot number that still belongs to the radiant team. */
private const val LAST_RADIANT_SLOT = 127

/** One player of a game, ready to be shown on screen. */
data class MatchPlayer(
    /** Pro nickname when known, otherwise the Steam profile name. */
    val displayName: String?,
    /** Readable hero name, for example "Anti-Mage". Null if the id is unknown. */
    val heroName: String?,
    val kills: Int,
    val deaths: Int,
    val assists: Int,
    val goldPerMin: Int,
    val xpPerMin: Int,
    val netWorth: Int,
    val level: Int,
)

/** One game of a series, with its players split into the two teams. */
data class MatchDetail(
    val matchId: Long,
    val radiantName: String?,
    val direName: String?,
    /** Kills scored by each team, which is what the in-game scoreboard shows. */
    val radiantScore: Int,
    val direScore: Int,
    val radiantWin: Boolean?,
    val durationSeconds: Int,
    val startTimeEpochSeconds: Long,
    val radiantPlayers: List<MatchPlayer>,
    val direPlayers: List<MatchPlayer>,
)

/**
 * Turns the raw API response into the model the UI uses.
 *
 * @param heroNames hero id to readable name, from the `/heroes` endpoint.
 */
fun MatchDetailDto.toMatchDetail(heroNames: Map<Int, String>): MatchDetail {
    val radiant = players.filter { it.playerSlot <= LAST_RADIANT_SLOT }
    val dire = players.filter { it.playerSlot > LAST_RADIANT_SLOT }
    return MatchDetail(
        matchId = matchId,
        radiantName = radiantName,
        direName = direName,
        radiantScore = radiantScore,
        direScore = direScore,
        radiantWin = radiantWin,
        durationSeconds = durationSeconds,
        startTimeEpochSeconds = startTimeEpochSeconds,
        radiantPlayers = radiant.map { it.toMatchPlayer(heroNames) },
        direPlayers = dire.map { it.toMatchPlayer(heroNames) },
    )
}

private fun MatchPlayerDto.toMatchPlayer(heroNames: Map<Int, String>) = MatchPlayer(
    // The pro name is missing for roughly a third of players, so fall back.
    displayName = proName?.takeIf { it.isNotBlank() } ?: personaName?.takeIf { it.isNotBlank() },
    heroName = heroNames[heroId],
    kills = kills,
    deaths = deaths,
    assists = assists,
    goldPerMin = goldPerMin,
    xpPerMin = xpPerMin,
    netWorth = netWorth,
    level = level,
)
