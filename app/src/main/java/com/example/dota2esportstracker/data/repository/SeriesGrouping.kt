package com.example.dota2esportstracker.data.repository

import com.example.dota2esportstracker.data.api.ProMatchDto

/**
 * Groups individual games into the Bo1/Bo3/Bo5 series they belong to.
 *
 * Two details of the OpenDota data drive this code:
 *
 * 1. `series_id` is 0 or null for a game that is not part of a series. Those
 *    games must each become their own entry, otherwise they would all merge
 *    into one nonsensical series.
 * 2. Teams swap between the radiant and dire side between games, so wins have
 *    to be counted per team identity, never per side of the map.
 *
 * The returned series keep the order in which their first game appeared in the
 * input, so a list that is newest first stays newest first.
 */
fun List<ProMatchDto>.groupIntoSeries(): List<MatchSeries> {
    val grouped = LinkedHashMap<String, MutableList<ProMatchDto>>()
    for (game in this) {
        grouped.getOrPut(seriesKeyOf(game)) { mutableListOf() }.add(game)
    }
    return grouped.map { (key, games) -> buildSeries(key, games) }
}

private fun seriesKeyOf(game: ProMatchDto): String {
    val seriesId = game.seriesId
    return if (seriesId == null || seriesId == 0L) {
        "game-${game.matchId}"
    } else {
        "series-$seriesId"
    }
}

private fun buildSeries(id: String, games: List<ProMatchDto>): MatchSeries {
    val ordered = games.sortedBy { it.startTimeEpochSeconds }
    val firstGame = ordered.first()

    // The sides of the first game define which team is A and which is B.
    val teamAKey = identityKeyOf(firstGame.radiantTeamId, firstGame.radiantName)
    val teamBKey = identityKeyOf(firstGame.direTeamId, firstGame.direName)
    // One known team is enough: the other side of a game is then its opponent.
    // Only when neither team is registered do the games become unscorable.
    val teamsAreIdentifiable =
        (teamAKey != null || teamBKey != null) && teamAKey != teamBKey

    var teamAWins = 0
    var teamBWins = 0
    for (game in ordered) {
        when (winnerSideOf(game, teamAKey, teamBKey, teamsAreIdentifiable, ordered.size)) {
            SeriesSide.TEAM_A -> teamAWins++
            SeriesSide.TEAM_B -> teamBWins++
            null -> Unit
        }
    }

    return MatchSeries(
        id = id,
        format = formatOf(firstGame.seriesType, ordered.size, teamsAreIdentifiable),
        leagueName = firstGame.leagueName,
        teamA = SeriesTeam(
            teamId = firstGame.radiantTeamId,
            name = firstGame.radiantName,
            wins = teamAWins,
        ),
        teamB = SeriesTeam(
            teamId = firstGame.direTeamId,
            name = firstGame.direName,
            wins = teamBWins,
        ),
        games = ordered,
    )
}

private fun formatOf(
    seriesType: Int?,
    gameCount: Int,
    teamsAreIdentifiable: Boolean,
): SeriesFormat {
    // Without identifiable teams the win counts of a multi game series cannot
    // be trusted, so the format is reported as unknown and no winner is shown.
    if (gameCount > 1 && !teamsAreIdentifiable) return SeriesFormat.UNKNOWN

    return when (seriesType) {
        0 -> SeriesFormat.BEST_OF_ONE
        1 -> SeriesFormat.BEST_OF_THREE
        2 -> SeriesFormat.BEST_OF_FIVE
        // series_type is sometimes missing; a lone game is still a lone game.
        else -> if (gameCount == 1) SeriesFormat.BEST_OF_ONE else SeriesFormat.UNKNOWN
    }
}

/** Identifies a team across games. Team id is preferred, name is the fallback. */
private fun identityKeyOf(teamId: Long?, teamName: String?): String? =
    teamId?.toString() ?: teamName

private enum class SeriesSide {
    TEAM_A,
    TEAM_B;

    fun opposite(): SeriesSide = if (this == TEAM_A) TEAM_B else TEAM_A
}

private fun winnerSideOf(
    game: ProMatchDto,
    teamAKey: String?,
    teamBKey: String?,
    teamsAreIdentifiable: Boolean,
    gameCount: Int,
): SeriesSide? {
    val radiantWon = game.radiantWin ?: return null

    if (!teamsAreIdentifiable) {
        // A single game needs no identity: its own sides are the two teams.
        // A longer series cannot be scored without knowing who is who.
        return if (gameCount == 1) {
            if (radiantWon) SeriesSide.TEAM_A else SeriesSide.TEAM_B
        } else {
            null
        }
    }

    val radiantSide = sideOf(identityKeyOf(game.radiantTeamId, game.radiantName), teamAKey, teamBKey)
    val direSide = sideOf(identityKeyOf(game.direTeamId, game.direName), teamAKey, teamBKey)

    // If only one side of this game is named, the other one must be its
    // opponent, so the game can still be scored.
    val resolvedRadiant = radiantSide ?: direSide?.opposite()
    val resolvedDire = direSide ?: radiantSide?.opposite()

    return if (radiantWon) resolvedRadiant else resolvedDire
}

private fun sideOf(key: String?, teamAKey: String?, teamBKey: String?): SeriesSide? = when (key) {
    null -> null
    teamAKey -> SeriesSide.TEAM_A
    teamBKey -> SeriesSide.TEAM_B
    else -> null
}
