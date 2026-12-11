package com.example.dota2esportstracker.ui.favorites

import androidx.annotation.StringRes
import com.example.dota2esportstracker.data.repository.Team

/**
 * The favourites screen shows two things at once: the teams already saved, and
 * the search results for the current query. A plain data class fits that better
 * than a sealed interface, because the states are not mutually exclusive.
 */
data class FavoritesUiState(
    val query: String = "",
    val favorites: List<Team> = emptyList(),
    /** Ids of every saved team, used to decide whether a star is filled. */
    val favoriteIds: Set<Long> = emptySet(),
    val searchResults: List<Team> = emptyList(),
    val isSearching: Boolean = false,
    @param:StringRes val errorRes: Int? = null,
) {
    val isSearchActive: Boolean get() = query.isNotBlank()
}
