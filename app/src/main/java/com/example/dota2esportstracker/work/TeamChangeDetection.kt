package com.example.dota2esportstracker.work

import com.example.dota2esportstracker.data.repository.ProPlayer

/** A favourite player is listed in a different team than the one we stored. */
data class TeamChangeEvent(
    /** Stable id stored in the database so this never fires twice. */
    val eventId: String,
    val accountId: Long,
    val playerName: String,
    val previousTeamId: Long?,
    val previousTeamName: String?,
    val newTeamId: Long?,
    val newTeamName: String?,
)

/** The id used to remember that this transfer has already been announced. */
fun teamChangeEventId(accountId: Long, newTeamId: Long?): String =
    "team_change:$accountId:${newTeamId ?: "free_agent"}"

/**
 * Picks the favourite players whose team has changed since it was last stored.
 *
 * Like the live match check this is a plain function with no Android or
 * database types, because the comparison is the part that is easy to get
 * wrong. The rules are:
 *
 *  - A player OpenDota no longer lists is skipped. A missing row says nothing
 *    about a transfer, and treating it as "left the team" would produce a
 *    false alarm every time the API trims its list.
 *  - The team *id* decides, not the name: teams rename themselves without
 *    anybody moving.
 *  - Leaving a team without joining another one counts as a change, because
 *    that is how a player becomes a free agent.
 *  - A player who has not played a professional match in half a year is
 *    skipped. OpenDota's player records are edited long after the fact, and
 *    on an account that stopped playing years ago a changed team id is far
 *    more likely to be the database catching up than a transfer that just
 *    happened. Announcing those would mean announcing old news as news.
 *
 * One limitation worth knowing: the event id contains the new team, so a
 * player who returns to a team they left is only announced again once the old
 * row has been cleaned out of the database.
 */
fun newTeamChangeEvents(
    favoritePlayers: List<ProPlayer>,
    currentPlayers: List<ProPlayer>,
    alreadyNotifiedIds: Set<String>,
    nowEpochSeconds: Long = System.currentTimeMillis() / 1000,
): List<TeamChangeEvent> {
    if (favoritePlayers.isEmpty()) return emptyList()

    val currentByAccountId = currentPlayers.associateBy { it.accountId }

    return favoritePlayers.mapNotNull { favorite ->
        val current = currentByAccountId[favorite.accountId] ?: return@mapNotNull null
        if (current.teamId == favorite.teamId) return@mapNotNull null
        if (!current.isActiveAt(nowEpochSeconds)) return@mapNotNull null

        val eventId = teamChangeEventId(favorite.accountId, current.teamId)
        if (alreadyNotifiedIds.contains(eventId)) return@mapNotNull null

        TeamChangeEvent(
            eventId = eventId,
            accountId = favorite.accountId,
            // The fresh list has the nickname the player uses now.
            playerName = current.name,
            previousTeamId = favorite.teamId,
            previousTeamName = favorite.teamName,
            newTeamId = current.teamId,
            newTeamName = current.teamName,
        )
    }
}
