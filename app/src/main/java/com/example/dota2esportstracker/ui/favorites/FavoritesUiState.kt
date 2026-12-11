package com.example.dota2esportstracker.ui.favorites

import androidx.annotation.StringRes
import com.example.dota2esportstracker.data.repository.ProPlayer
import com.example.dota2esportstracker.data.repository.Team

/** The two halves of the favourites screen. */
enum class FavoritesTab { TEAMS, PLAYERS }

/**
 * The favourites screen shows two things at once: the entries already saved,
 * and the search results for the current query. A plain data class fits that
 * better than a sealed interface, because the states are not mutually
 * exclusive.
 */
data class FavoritesUiState(
    val tab: FavoritesTab = FavoritesTab.TEAMS,
    val query: String = "",
    val favoriteTeams: List<Team> = emptyList(),
    val teamResults: List<Team> = emptyList(),
    val favoritePlayers: List<ProPlayer> = emptyList(),
    val playerResults: List<ProPlayer> = emptyList(),
    val isSearching: Boolean = false,
    @param:StringRes val errorRes: Int? = null,
) {
    val isSearchActive: Boolean get() = query.isNotBlank()

    /** Derived rather than stored, so it can never disagree with the lists. */
    val favoriteTeamIds: Set<Long> get() = favoriteTeams.mapTo(mutableSetOf()) { it.teamId }

    val favoritePlayerIds: Set<Long>
        get() = favoritePlayers.mapTo(mutableSetOf()) { it.accountId }
}
