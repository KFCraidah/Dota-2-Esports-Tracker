package com.example.dota2esportstracker.ui.live

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dota2esportstracker.data.repository.FavoritesRepository
import com.example.dota2esportstracker.data.repository.LiveMatch
import com.example.dota2esportstracker.data.repository.LiveRepository
import com.example.dota2esportstracker.util.toUserMessageRes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * The tournament games running right now.
 *
 * Games involving a favourite team are lifted to the top, which is the whole
 * point of the screen for someone following particular teams.
 */
class LiveViewModel(
    private val repository: LiveRepository,
    favoritesRepository: FavoritesRepository,
) : ViewModel() {

    private val loaded = MutableStateFlow<LiveUiState>(LiveUiState.Loading)

    val favoriteTeamIds: StateFlow<Set<Long>> = favoritesRepository.favoriteTeamIds
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptySet(),
        )

    val uiState: StateFlow<LiveUiState> =
        combine(loaded.asStateFlow(), favoriteTeamIds) { state, favoriteIds ->
            if (state is LiveUiState.Success) {
                LiveUiState.Success(state.matches.sortedWith(favoritesFirst(favoriteIds)))
            } else {
                state
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LiveUiState.Loading,
        )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            loaded.value = LiveUiState.Loading
            loaded.value = try {
                val matches = repository.getLiveProMatches()
                if (matches.isEmpty()) LiveUiState.Empty else LiveUiState.Success(matches)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                LiveUiState.Error(error.toUserMessageRes())
            }
        }
    }

    /** Favourites first, then the most watched games. */
    private fun favoritesFirst(favoriteIds: Set<Long>): Comparator<LiveMatch> =
        compareByDescending<LiveMatch> { match ->
            favoriteIds.contains(match.radiantTeamId) || favoriteIds.contains(match.direTeamId)
        }.thenByDescending { it.spectators }

    companion object {
        fun factory(
            repository: LiveRepository,
            favoritesRepository: FavoritesRepository,
        ) = viewModelFactory {
            initializer { LiveViewModel(repository, favoritesRepository) }
        }
    }
}
