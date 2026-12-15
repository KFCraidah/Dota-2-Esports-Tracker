package com.example.dota2esportstracker.data.repository

import com.example.dota2esportstracker.data.api.OpenDotaApi
import com.example.dota2esportstracker.data.api.ProPlayerDto
import com.example.dota2esportstracker.data.api.TeamDto
import com.example.dota2esportstracker.data.db.FavoritePlayerDao
import com.example.dota2esportstracker.data.db.FavoritePlayerEntity
import com.example.dota2esportstracker.data.db.FavoriteTeamDao
import com.example.dota2esportstracker.data.db.FavoriteTeamEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.format.DateTimeParseException

/** A pro team as the app shows it. */
data class Team(
    val teamId: Long,
    val name: String,
    val tag: String? = null,
    val logoUrl: String? = null,
)

/**
 * A pro player as the app shows it.
 *
 * [teamName] is what OpenDota associates with the account, which is not the
 * same thing as a current roster: it is often the team the player was on when
 * the record was last touched. [lastProMatchEpochSeconds] is how the app tells
 * the two apart, since a player who has not played in a year is not a current
 * member of anything.
 */
data class ProPlayer(
    val accountId: Long,
    val name: String,
    val teamId: Long? = null,
    val teamName: String? = null,
    val lastProMatchEpochSeconds: Long? = null,
) {
    /**
     * Whether the team above can be believed, given a moment to compare to.
     *
     * A player with no professional game in half a year has either retired or
     * moved on quietly, and either way the team on the record is history.
     */
    fun isActiveAt(nowEpochSeconds: Long): Boolean {
        val lastMatch = lastProMatchEpochSeconds ?: return false
        return nowEpochSeconds - lastMatch <= INACTIVE_AFTER_SECONDS
    }
}

/** Half a year without a professional game. */
const val INACTIVE_AFTER_SECONDS = 180L * 24 * 60 * 60

/**
 * A player OpenDota counts as a current member of one team.
 *
 * [gamesPlayed] is how many games the player has played *for that team*, and
 * it is the most useful thing the membership endpoint gives: it tells a
 * regular apart from a coach who has stood in a handful of times. It is null
 * when the number could not be fetched and the app fell back to the players'
 * own records.
 */
data class TeamMember(
    val player: ProPlayer,
    val gamesPlayed: Int?,
)

/** How many search results are shown at most, so the list stays quick. */
private const val MAX_SEARCH_RESULTS = 40

/**
 * Favourite teams and players: the saved ones come from Room, and the ones to
 * choose from come from OpenDota.
 *
 * Both OpenDota lists are fetched once and kept in memory, the same trick as
 * with the hero names: searching must not fire a request on every keystroke.
 * This matters most for the player list, which has about 5800 entries and is
 * slow to download.
 */
class FavoritesRepository(
    private val api: OpenDotaApi,
    private val teamDao: FavoriteTeamDao,
    private val playerDao: FavoritePlayerDao,
    /** Replaceable so that tests do not depend on the real calendar. */
    private val nowEpochSeconds: () -> Long = { System.currentTimeMillis() / 1000 },
) {

    /** Saved teams, in alphabetical order. Updates itself on every change. */
    val favoriteTeams: Flow<List<Team>> =
        teamDao.observeAll().map { rows -> rows.map(FavoriteTeamEntity::toTeam) }

    /** Just the team ids, which is all the match list needs for its hearts. */
    val favoriteTeamIds: Flow<Set<Long>> =
        teamDao.observeIds().map { it.toSet() }

    val favoritePlayers: Flow<List<ProPlayer>> =
        playerDao.observeAll().map { rows -> rows.map(FavoritePlayerEntity::toProPlayer) }

    val favoritePlayerIds: Flow<Set<Long>> =
        playerDao.observeIds().map { it.toSet() }

    private var cachedTeams: List<Team>? = null
    private var cachedPlayers: List<ProPlayer>? = null

    /**
     * Teams whose name or tag contains [query], best rated first.
     *
     * Throws on network failures; the caller turns that into an error message.
     */
    suspend fun searchTeams(query: String): List<Team> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        return allTeams()
            .filter { team ->
                team.name.contains(trimmed, ignoreCase = true) ||
                    team.tag?.contains(trimmed, ignoreCase = true) == true
            }
            .take(MAX_SEARCH_RESULTS)
    }

    /**
     * Players whose nickname or current team name contains [query].
     *
     * OpenDota's list contains several accounts sharing a nickname, so the
     * results are ordered to put the most likely one on top: an exact nickname
     * match first, then players who are currently on a team, then the rest
     * alphabetically.
     */
    suspend fun searchPlayers(query: String): List<ProPlayer> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        return allPlayers()
            .filter { player ->
                player.name.contains(trimmed, ignoreCase = true) ||
                    player.teamName?.contains(trimmed, ignoreCase = true) == true
            }
            .sortedWith(
                compareByDescending<ProPlayer> { it.name.equals(trimmed, ignoreCase = true) }
                    // Someone who still plays is far more likely to be the
                    // player being looked for than a namesake who stopped in
                    // 2021 but is still on the list.
                    .thenByDescending { it.isActiveAt(nowEpochSeconds()) }
                    .thenByDescending { it.teamName != null }
                    .thenBy { it.name.lowercase() }
            )
            .take(MAX_SEARCH_RESULTS)
    }

    /**
     * The current members of [teamId], the most established first.
     *
     * `/teams/{id}/players` is the one place OpenDota states membership
     * instead of leaving it to be inferred from each player's own record, so
     * this list is far closer to the truth than filtering `/proPlayers` by
     * team id. It is still not a line-up: the response has no position or
     * role, it includes coaches who have stood in, and a player borrowed from
     * another team is missing from it because the loan is not membership.
     *
     * [TeamMember.gamesPlayed] is what separates the five who play from the
     * rest, which is why the list is ordered by it: on Team Liquid the
     * regulars have hundreds of games and the coach has seven.
     */
    suspend fun teamMembers(teamId: Long): List<TeamMember> {
        val knownPlayers = allPlayers().associateBy { it.accountId }

        val members = try {
            api.getTeamPlayers(teamId).filter { it.isCurrentTeamMember == true }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            // The membership endpoint is the better answer, not the only one.
            // Falling back to each player's own record keeps the screen
            // working when that request fails.
            return knownPlayers.values
                .filter { it.teamId == teamId }
                .sortedByDescending { it.lastProMatchEpochSeconds ?: 0 }
                .map { TeamMember(player = it, gamesPlayed = null) }
        }

        return members
            .mapNotNull { member ->
                // The player's own record is preferred, because it is the one
                // the team change notification compares against later. Using
                // the team being browsed instead would make a borrowed player
                // look like a transfer the moment the worker next runs.
                val player = knownPlayers[member.accountId]
                    ?: ProPlayer(
                        accountId = member.accountId,
                        name = member.name?.takeIf { it.isNotBlank() } ?: return@mapNotNull null,
                        teamId = teamId,
                    )
                TeamMember(player = player, gamesPlayed = member.gamesPlayed)
            }
            .sortedByDescending { it.gamesPlayed ?: 0 }
    }

    suspend fun addFavoriteTeam(team: Team) {
        teamDao.insert(
            FavoriteTeamEntity(
                teamId = team.teamId,
                name = team.name,
                tag = team.tag,
                logoUrl = team.logoUrl,
            )
        )
    }

    suspend fun removeFavoriteTeam(teamId: Long) = teamDao.delete(teamId)

    /**
     * Saves the player together with the team they are in right now, which is
     * the baseline the team change notification will compare against later.
     */
    suspend fun addFavoritePlayer(player: ProPlayer) {
        playerDao.insert(
            FavoritePlayerEntity(
                accountId = player.accountId,
                name = player.name,
                lastKnownTeamId = player.teamId,
                lastKnownTeamName = player.teamName,
                lastProMatchEpochSeconds = player.lastProMatchEpochSeconds,
            )
        )
    }

    suspend fun removeFavoritePlayer(accountId: Long) = playerDao.delete(accountId)

    /**
     * Records the team a favourite player is in now.
     *
     * The team change notification calls this after telling the user about a
     * transfer, so the next comparison starts from the new team.
     */
    suspend fun updateLastKnownTeam(accountId: Long, teamId: Long?, teamName: String?) =
        playerDao.updateTeam(accountId, teamId, teamName)

    /**
     * Copies the dates from a fresh player list onto the saved favourites.
     *
     * The favourites list is read straight from the database so the screen
     * opens without downloading 5800 players first. That means the row has to
     * carry the date itself, and this is what keeps it current.
     */
    suspend fun refreshFavoritePlayerDates(currentPlayers: List<ProPlayer>) {
        val byAccountId = currentPlayers.associateBy { it.accountId }
        favoritePlayers.first().forEach { favorite ->
            val current = byAccountId[favorite.accountId] ?: return@forEach
            if (current.lastProMatchEpochSeconds != favorite.lastProMatchEpochSeconds) {
                playerDao.updateLastProMatch(
                    accountId = favorite.accountId,
                    lastProMatch = current.lastProMatchEpochSeconds,
                )
            }
        }
    }

    /**
     * Downloads the pro player list again and replaces what is cached.
     *
     * The background team change check needs this: the cached list can be
     * hours old, and a stale list would hide exactly the transfer it is
     * looking for.
     */
    suspend fun refreshProPlayers(): List<ProPlayer> {
        val players = api.getProPlayers().mapNotNull(ProPlayerDto::toProPlayerOrNull)
        cachedPlayers = players
        return players
    }

    private suspend fun allTeams(): List<Team> {
        cachedTeams?.let { return it }
        // The API keeps rows for disbanded teams that never got a name; those
        // cannot be shown or searched, so they are dropped here.
        val teams = api.getTeams().mapNotNull(TeamDto::toTeamOrNull)
        cachedTeams = teams
        return teams
    }

    private suspend fun allPlayers(): List<ProPlayer> = cachedPlayers ?: refreshProPlayers()
}

private fun TeamDto.toTeamOrNull(): Team? {
    val teamName = name?.takeIf { it.isNotBlank() } ?: return null
    return Team(
        teamId = teamId,
        name = teamName,
        tag = tag?.takeIf { it.isNotBlank() },
        logoUrl = logoUrl?.takeIf { it.isNotBlank() },
    )
}

private fun ProPlayerDto.toProPlayerOrNull(): ProPlayer? {
    // Fall back to the Steam name so a player is never shown without a label.
    val playerName = name?.takeIf { it.isNotBlank() }
        ?: personaName?.takeIf { it.isNotBlank() }
        ?: return null
    return ProPlayer(
        accountId = accountId,
        name = playerName,
        teamId = teamId,
        teamName = teamName?.takeIf { it.isNotBlank() },
        lastProMatchEpochSeconds = lastMatchTime?.toEpochSecondsOrNull(),
    )
}

/**
 * Reads OpenDota's ISO-8601 timestamps, for example `2026-12-14T20:09:40.000Z`.
 *
 * A value the app cannot read is treated as no value at all. Losing one
 * player's date is better than failing the whole list over it.
 */
private fun String.toEpochSecondsOrNull(): Long? =
    try {
        Instant.parse(this).epochSecond
    } catch (_: DateTimeParseException) {
        null
    }

private fun FavoriteTeamEntity.toTeam() = Team(
    teamId = teamId,
    name = name,
    tag = tag,
    logoUrl = logoUrl,
)

private fun FavoritePlayerEntity.toProPlayer() = ProPlayer(
    accountId = accountId,
    name = name,
    teamId = lastKnownTeamId,
    teamName = lastKnownTeamName,
    lastProMatchEpochSeconds = lastProMatchEpochSeconds,
)
