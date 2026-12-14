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
import kotlinx.coroutines.Job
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

    private var loadJob: Job? = null

    init {
        refresh()
    }

    /** The user asked for new data, so showing a spinner is expected. */
    fun refresh() = load(showLoading = true)

    /**
     * Called on a timer while the screen is open.
     *
     * This one must not blank the screen: replacing the games with a spinner
     * every half minute would make the list flicker and throw away the user's
     * scroll position. A failed silent update keeps the previous games on
     * screen too, since stale scores are more useful than an error page the
     * user never asked for.
     */
    fun autoRefresh() = load(showLoading = false)

    private fun load(showLoading: Boolean) {
        // A refresh that is still running would otherwise overwrite this one.
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (showLoading) loaded.value = LiveUiState.Loading

            val newState = try {
                val matches = repository.getLiveProMatches()
                if (matches.isEmpty()) LiveUiState.Empty else LiveUiState.Success(matches)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                LiveUiState.Error(error.toUserMessageRes())
            }

            val silentFailure = !showLoading && newState is LiveUiState.Error
            if (!silentFailure) loaded.value = newState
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
