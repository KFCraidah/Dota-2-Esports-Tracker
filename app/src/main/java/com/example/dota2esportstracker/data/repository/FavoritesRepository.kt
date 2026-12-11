package com.example.dota2esportstracker.data.repository

import com.example.dota2esportstracker.data.api.OpenDotaApi
import com.example.dota2esportstracker.data.api.TeamDto
import com.example.dota2esportstracker.data.db.FavoriteTeamDao
import com.example.dota2esportstracker.data.db.FavoriteTeamEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** A pro team as the app shows it. */
data class Team(
    val teamId: Long,
    val name: String,
    val tag: String? = null,
    val logoUrl: String? = null,
)

/** How many search results are shown at most, so the list stays quick. */
private const val MAX_SEARCH_RESULTS = 40

/**
 * Favourite teams: the saved ones come from Room, and the teams to choose from
 * come from OpenDota.
 *
 * The 1000 team list is fetched once and kept in memory, the same trick as with
 * the hero names: searching must not fire a request on every keystroke.
 */
class FavoritesRepository(
    private val api: OpenDotaApi,
    private val dao: FavoriteTeamDao,
) {

    /** Saved favourites, in alphabetical order. Updates itself on every change. */
    val favoriteTeams: Flow<List<Team>> =
        dao.observeAll().map { rows -> rows.map(FavoriteTeamEntity::toTeam) }

    /** Just the ids, which is all the match list needs to draw its stars. */
    val favoriteTeamIds: Flow<Set<Long>> =
        dao.observeIds().map { it.toSet() }

    private var cachedTeams: List<Team>? = null

    /**
     * Teams whose name or tag contains [query], best rated first.
     *
     * Throws on network failures; the caller turns that into an error message.
     */
    suspend fun searchTeams(query: String): List<Team> {
        val teams = allTeams()
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        return teams
            .filter { team ->
                team.name.contains(trimmed, ignoreCase = true) ||
                    team.tag?.contains(trimmed, ignoreCase = true) == true
            }
            .take(MAX_SEARCH_RESULTS)
    }

    suspend fun addFavorite(team: Team) {
        dao.insert(
            FavoriteTeamEntity(
                teamId = team.teamId,
                name = team.name,
                tag = team.tag,
                logoUrl = team.logoUrl,
            )
        )
    }

    suspend fun removeFavorite(teamId: Long) = dao.delete(teamId)

    private suspend fun allTeams(): List<Team> {
        cachedTeams?.let { return it }
        // The API keeps rows for disbanded teams that never got a name; those
        // cannot be shown or searched, so they are dropped here.
        val teams = api.getTeams().mapNotNull(TeamDto::toTeamOrNull)
        cachedTeams = teams
        return teams
    }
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

private fun FavoriteTeamEntity.toTeam() = Team(
    teamId = teamId,
    name = name,
    tag = tag,
    logoUrl = logoUrl,
)
