package com.example.dota2esportstracker.ui.favorites

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dota2esportstracker.data.repository.FavoritesRepository
import com.example.dota2esportstracker.data.repository.Team
import com.example.dota2esportstracker.util.toUserMessageRes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Waiting a moment after the last keystroke keeps the list from flickering. */
private const val SEARCH_DEBOUNCE_MILLIS = 300L

/** The part of the screen state that only the search box affects. */
private data class SearchState(
    val query: String = "",
    val results: List<Team> = emptyList(),
    val isLoading: Boolean = false,
    @param:StringRes val errorRes: Int? = null,
)

/**
 * Favourite teams: reads the saved ones from Room and searches OpenDota's team
 * list for new ones.
 *
 * The saved teams come in as a [kotlinx.coroutines.flow.Flow] from the
 * database, so the screen updates by itself right after a star is tapped; the
 * ViewModel never has to reload the list.
 */
class FavoritesViewModel(private val repository: FavoritesRepository) : ViewModel() {

    private val search = MutableStateFlow(SearchState())
    private var searchJob: Job? = null

    val uiState: StateFlow<FavoritesUiState> = combine(
        repository.favoriteTeams,
        repository.favoriteTeamIds,
        search,
    ) { favorites, favoriteIds, searchState ->
        FavoritesUiState(
            query = searchState.query,
            favorites = favorites,
            favoriteIds = favoriteIds,
            searchResults = searchState.results,
            isSearching = searchState.isLoading,
            errorRes = searchState.errorRes,
        )
    }.stateIn(
        scope = viewModelScope,
        // Keeps the state alive briefly across rotation instead of restarting.
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FavoritesUiState(),
    )

    fun onQueryChange(newQuery: String) {
        search.update { it.copy(query = newQuery) }
        // Cancel the previous search so only the newest query hits the network.
        searchJob?.cancel()

        if (newQuery.isBlank()) {
            search.update { it.copy(results = emptyList(), isLoading = false, errorRes = null) }
            return
        }

        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MILLIS)
            search.update { it.copy(isLoading = true, errorRes = null) }
            try {
                val results = repository.searchTeams(newQuery)
                search.update { it.copy(results = results, isLoading = false) }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                search.update {
                    it.copy(
                        results = emptyList(),
                        isLoading = false,
                        errorRes = error.toUserMessageRes(),
                    )
                }
            }
        }
    }

    /** Adds the team if it is not saved yet, removes it if it already is. */
    fun toggleFavorite(team: Team) {
        viewModelScope.launch {
            if (uiState.value.favoriteIds.contains(team.teamId)) {
                repository.removeFavorite(team.teamId)
            } else {
                repository.addFavorite(team)
            }
        }
    }

    /** Retries the current query after a network error. */
    fun retry() = onQueryChange(search.value.query)

    companion object {
        fun factory(repository: FavoritesRepository) = viewModelFactory {
            initializer { FavoritesViewModel(repository) }
        }
    }
}
