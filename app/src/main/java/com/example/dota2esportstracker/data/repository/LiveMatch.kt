package com.example.dota2esportstracker.data.repository

import com.example.dota2esportstracker.data.api.LiveMatchDto

/** A tournament game that is being played right now. */
data class LiveMatch(
    val matchId: Long,
    val leagueId: Long,
    val radiantName: String?,
    val direName: String?,
    val radiantTeamId: Long?,
    val direTeamId: Long?,
    val radiantScore: Int,
    val direScore: Int,
    /** Radiant's net worth lead in gold. Negative when Dire is ahead. */
    val radiantLead: Int,
    val gameTimeSeconds: Int,
    val spectators: Int,
    val delaySeconds: Int,
    /**
     * Filled in by the repository, because `/live` carries only the id. Null
     * when the name could not be looked up, which costs a less precise
     * stream link and nothing else.
     */
    val leagueName: String? = null,
) {
    /** Null while the teams are even, otherwise the side that is ahead. */
    val leadingTeamName: String?
        get() = when {
            radiantLead > 0 -> radiantName
            radiantLead < 0 -> direName
            else -> null
        }
}

/**
 * Keeps only the tournament games whose teams can be named, and puts the most
 * watched first.
 *
 * Public games make up the bulk of the `/live` response, so without the league
 * filter the screen would be full of anonymous high MMR pubs. A tournament
 * game with no registered team on either side is dropped for the same reason:
 * "Unknown team vs Unknown team" is a row the user cannot use.
 */
fun List<LiveMatchDto>.toLiveProMatches(): List<LiveMatch> =
    filter { it.leagueId != 0L }
        .mapNotNull { it.toLiveMatchOrNull() }
        .filter { it.radiantName != null || it.direName != null }
        .sortedByDescending { it.spectators }

private fun LiveMatchDto.toLiveMatchOrNull(): LiveMatch? {
    // The id is a string here, and an entry without a usable one is of no use.
    val id = matchId.toLongOrNull() ?: return null
    return LiveMatch(
        matchId = id,
        leagueId = leagueId,
        radiantName = radiantName?.takeIf { it.isNotBlank() },
        direName = direName?.takeIf { it.isNotBlank() },
        // Zero means "no registered team", the same as null elsewhere.
        radiantTeamId = radiantTeamId.takeIf { it != 0L },
        direTeamId = direTeamId.takeIf { it != 0L },
        radiantScore = radiantScore,
        direScore = direScore,
        radiantLead = radiantLead,
        gameTimeSeconds = gameTimeSeconds,
        spectators = spectators,
        delaySeconds = delaySeconds,
    )
}
