package com.example.dota2esportstracker.work

import com.example.dota2esportstracker.data.repository.LiveMatch

/** A favourite team was found in a live game the user has not been told about. */
data class MatchStartedEvent(
    /** Stable id stored in the database so this never fires twice. */
    val eventId: String,
    val matchId: Long,
    val leagueId: Long,
    val favoriteTeamName: String?,
    val opponentName: String?,
    /**
     * Filled in after detection, because `/live` does not carry it. Null when
     * the name could not be looked up, which only costs a less precise link.
     */
    val leagueName: String? = null,
)

/** The id used to remember that this match has already been announced. */
fun matchStartedEventId(matchId: Long): String = "match_started:$matchId"

/**
 * Picks the live games that should produce a "match started" notification.
 *
 * This is deliberately a plain function with no Android or database types in
 * it, because it is the one piece of the notification feature that is easy to
 * get wrong: the worker runs every 15 minutes and sees the same game again and
 * again, so "is this new?" has to be exactly right.
 *
 * A game qualifies when one of its teams is a favourite and no notification
 * has been recorded for that match id yet.
 */
fun newMatchStartedEvents(
    liveMatches: List<LiveMatch>,
    favoriteTeamIds: Set<Long>,
    alreadyNotifiedIds: Set<String>,
): List<MatchStartedEvent> {
    if (favoriteTeamIds.isEmpty()) return emptyList()

    return liveMatches.mapNotNull { match ->
        val radiantIsFavorite = match.radiantTeamId != null &&
            favoriteTeamIds.contains(match.radiantTeamId)
        val direIsFavorite = match.direTeamId != null &&
            favoriteTeamIds.contains(match.direTeamId)
        if (!radiantIsFavorite && !direIsFavorite) return@mapNotNull null

        val eventId = matchStartedEventId(match.matchId)
        if (alreadyNotifiedIds.contains(eventId)) return@mapNotNull null

        // When both teams are favourites, radiant is named first; it is still
        // a single notification for a single game.
        MatchStartedEvent(
            eventId = eventId,
            matchId = match.matchId,
            leagueId = match.leagueId,
            favoriteTeamName = if (radiantIsFavorite) match.radiantName else match.direName,
            opponentName = if (radiantIsFavorite) match.direName else match.radiantName,
        )
    }
}
