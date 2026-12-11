package com.example.dota2esportstracker.ui.matches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dota2esportstracker.data.repository.FavoritesRepository
import com.example.dota2esportstracker.data.repository.MatchesRepository
import com.example.dota2esportstracker.data.repository.Team
import com.example.dota2esportstracker.util.toUserMessageRes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Loads the pro match list and exposes it as a single [StateFlow] of UI state.
 *
 * The ViewModel survives configuration changes such as rotation, so the list is
 * not refetched every time the screen is recreated.
 */
class MatchesViewModel(
    private val repository: MatchesRepository,
    private val favoritesRepository: FavoritesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<MatchesUiState>(MatchesUiState.Loading)
    val uiState: StateFlow<MatchesUiState> = _uiState.asStateFlow()

    /**
     * Ids of the saved teams, so a card can draw a filled star. Comes straight
     * from the database, so it updates by itself when a star is tapped here or
     * on the favourites screen.
     */
    val favoriteTeamIds: StateFlow<Set<Long>> = favoritesRepository.favoriteTeamIds
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptySet(),
        )

    /**
     * Saves or removes a team straight from a match card. Only the id and the
     * name are known here; the tag and logo are filled in if the same team is
     * later saved from the favourites search.
     */
    fun toggleFavorite(teamId: Long, name: String) {
        viewModelScope.launch {
            if (favoriteTeamIds.value.contains(teamId)) {
                favoritesRepository.removeFavoriteTeam(teamId)
            } else {
                favoritesRepository.addFavoriteTeam(Team(teamId = teamId, name = name))
            }
        }
    }

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = MatchesUiState.Loading
            _uiState.value = try {
                val series = repository.getProMatchSeries()
                if (series.isEmpty()) {
                    MatchesUiState.Empty
                } else {
                    MatchesUiState.Success(series)
                }
            } catch (cancellation: CancellationException) {
                // Never swallow cancellation: it is how coroutines shut down.
                throw cancellation
            } catch (error: Exception) {
                MatchesUiState.Error(error.toUserMessageRes())
            }
        }
    }

    companion object {
        /** Builds the ViewModel with its repositories, since there is no Hilt here. */
        fun factory(
            repository: MatchesRepository,
            favoritesRepository: FavoritesRepository,
        ) = viewModelFactory {
            initializer { MatchesViewModel(repository, favoritesRepository) }
        }
    }
}
