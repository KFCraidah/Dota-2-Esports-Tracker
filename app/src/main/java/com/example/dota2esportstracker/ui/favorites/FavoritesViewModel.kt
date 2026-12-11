package com.example.dota2esportstracker.ui.favorites

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dota2esportstracker.data.repository.FavoritesRepository
import com.example.dota2esportstracker.data.repository.ProPlayer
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

/** The part of the screen state that only the tabs and search box affect. */
private data class SearchState(
    val tab: FavoritesTab = FavoritesTab.TEAMS,
    val query: String = "",
    val teamResults: List<Team> = emptyList(),
    val playerResults: List<ProPlayer> = emptyList(),
    val isLoading: Boolean = false,
    @param:StringRes val errorRes: Int? = null,
)

/**
 * Favourite teams and players: reads the saved ones from Room and searches
 * OpenDota's lists for new ones.
 *
 * The saved entries come in as a [kotlinx.coroutines.flow.Flow] from the
 * database, so the screen updates by itself right after a heart is tapped; the
 * ViewModel never has to reload anything.
 */
class FavoritesViewModel(private val repository: FavoritesRepository) : ViewModel() {

    private val search = MutableStateFlow(SearchState())
    private var searchJob: Job? = null

    val uiState: StateFlow<FavoritesUiState> = combine(
        repository.favoriteTeams,
        repository.favoritePlayers,
        search,
    ) { favoriteTeams, favoritePlayers, searchState ->
        FavoritesUiState(
            tab = searchState.tab,
            query = searchState.query,
            favoriteTeams = favoriteTeams,
            teamResults = searchState.teamResults,
            favoritePlayers = favoritePlayers,
            playerResults = searchState.playerResults,
            isSearching = searchState.isLoading,
            errorRes = searchState.errorRes,
        )
    }.stateIn(
        scope = viewModelScope,
        // Keeps the state alive briefly across rotation instead of restarting.
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FavoritesUiState(),
    )

    fun onTabSelected(tab: FavoritesTab) {
        if (search.value.tab == tab) return
        search.update { it.copy(tab = tab) }
        // The same query means something different on the other tab, so run it
        // again against the other list.
        startSearch(search.value.query)
    }

    fun onQueryChange(newQuery: String) {
        search.update { it.copy(query = newQuery) }
        startSearch(newQuery)
    }

    /** Retries the current query after a network error. */
    fun retry() = startSearch(search.value.query)

    fun toggleFavoriteTeam(team: Team) {
        viewModelScope.launch {
            if (uiState.value.favoriteTeamIds.contains(team.teamId)) {
                repository.removeFavoriteTeam(team.teamId)
            } else {
                repository.addFavoriteTeam(team)
            }
        }
    }

    fun toggleFavoritePlayer(player: ProPlayer) {
        viewModelScope.launch {
            if (uiState.value.favoritePlayerIds.contains(player.accountId)) {
                repository.removeFavoritePlayer(player.accountId)
            } else {
                repository.addFavoritePlayer(player)
            }
        }
    }

    private fun startSearch(query: String) {
        // Cancel the previous search so only the newest query hits the network.
        searchJob?.cancel()

        if (query.isBlank()) {
            search.update {
                it.copy(
                    teamResults = emptyList(),
                    playerResults = emptyList(),
                    isLoading = false,
                    errorRes = null,
                )
            }
            return
        }

        val tab = search.value.tab
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MILLIS)
            search.update { it.copy(isLoading = true, errorRes = null) }
            try {
                when (tab) {
                    FavoritesTab.TEAMS -> {
                        val results = repository.searchTeams(query)
                        search.update { it.copy(teamResults = results, isLoading = false) }
                    }

                    FavoritesTab.PLAYERS -> {
                        val results = repository.searchPlayers(query)
                        search.update { it.copy(playerResults = results, isLoading = false) }
                    }
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                search.update {
                    it.copy(
                        teamResults = emptyList(),
                        playerResults = emptyList(),
                        isLoading = false,
                        errorRes = error.toUserMessageRes(),
                    )
                }
            }
        }
    }

    companion object {
        fun factory(repository: FavoritesRepository) = viewModelFactory {
            initializer { FavoritesViewModel(repository) }
        }
    }
}
