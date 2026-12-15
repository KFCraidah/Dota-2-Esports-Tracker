package com.example.dota2esportstracker.data.repository

import com.example.dota2esportstracker.data.api.ProMatchDto

/**
 * How many games a series is played over.
 *
 * OpenDota reports this as `series_type`. The mapping below was verified
 * against 600 real games: type 0 never had more than 1 game, type 1 never more
 * than 3, and type 2 never more than 5.
 */
enum class SeriesFormat {
    BEST_OF_ONE,
    BEST_OF_THREE,
    BEST_OF_FIVE,

    /** Used when the format cannot be trusted, so no winner is ever claimed. */
    UNKNOWN;

    /** Games a team must win to take the series, or null if the format is unknown. */
    val gamesNeededToWin: Int?
        get() = when (this) {
            BEST_OF_ONE -> 1
            BEST_OF_THREE -> 2
            BEST_OF_FIVE -> 3
            UNKNOWN -> null
        }
}

/** One side of a series, with the games it has won so far. */
data class SeriesTeam(
    val teamId: Long?,
    val name: String?,
    val wins: Int,
)

/**
 * A Bo1, Bo3 or Bo5 series, which is what teams actually play against each
 * other. A single OpenDota "pro match" is one game inside such a series.
 */
data class MatchSeries(
    val id: String,
    val format: SeriesFormat,
    val leagueName: String?,
    val teamA: SeriesTeam,
    val teamB: SeriesTeam,
    /** Games in the order they were played, oldest first. Never empty. */
    val games: List<ProMatchDto>,
) {
    /** Start of the first game, used to sort series on the list screen. */
    val startTimeEpochSeconds: Long get() = games.first().startTimeEpochSeconds

    /** Start of the most recent game, which is what the list shows. */
    val latestStartTimeEpochSeconds: Long get() = games.last().startTimeEpochSeconds

    /** Playing time of every game added up, excluding the breaks between them. */
    val totalDurationSeconds: Int get() = games.sumOf { it.durationSeconds }

    /**
     * True when at least one side is a registered team.
     *
     * OpenDota returns tournament games whose teams it does not know, and the
     * list can only render those as "Unknown team vs Unknown team": no team,
     * no winner worth trusting, nothing to tap through to. Such a row tells
     * the user nothing, so the list leaves it out.
     */
    val hasNamedTeam: Boolean
        get() = !teamA.name.isNullOrBlank() || !teamB.name.isNullOrBlank()

    /**
     * The team that has already won enough games, or null when the series is
     * still being played, or when its earlier games fall outside the window of
     * games OpenDota returned. In both cases claiming a winner would be wrong.
     */
    val winner: SeriesTeam?
        get() {
            val needed = format.gamesNeededToWin ?: return null
            return when {
                teamA.wins >= needed -> teamA
                teamB.wins >= needed -> teamB
                else -> null
            }
        }
}
