package com.example.dota2esportstracker.ui.favorites

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dota2esportstracker.data.repository.FavoritesRepository
import com.example.dota2esportstracker.data.repository.ProPlayer
import com.example.dota2esportstracker.data.repository.TeamMember
import com.example.dota2esportstracker.util.toUserMessageRes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** What the team roster screen can show. */
sealed interface TeamRosterUiState {

    data object Loading : TeamRosterUiState

    /** OpenDota knows the team but lists no current members for it. */
    data object Empty : TeamRosterUiState

    data class Error(@param:StringRes val messageRes: Int) : TeamRosterUiState

    data class Success(val members: List<TeamMember>) : TeamRosterUiState
}

/**
 * The current players of one team, so they can be saved as favourites without
 * having to search for each one by name.
 */
class TeamRosterViewModel(
    private val repository: FavoritesRepository,
    private val teamId: Long,
) : ViewModel() {

    private val _uiState = MutableStateFlow<TeamRosterUiState>(TeamRosterUiState.Loading)
    val uiState: StateFlow<TeamRosterUiState> = _uiState.asStateFlow()

    /** Comes from the database, so a tapped heart fills in immediately. */
    val favoritePlayerIds: StateFlow<Set<Long>> = repository.favoritePlayerIds
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptySet(),
        )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = TeamRosterUiState.Loading
            _uiState.value = try {
                val members = repository.teamMembers(teamId)
                if (members.isEmpty()) {
                    TeamRosterUiState.Empty
                } else {
                    TeamRosterUiState.Success(members)
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                TeamRosterUiState.Error(error.toUserMessageRes())
            }
        }
    }

    fun toggleFavoritePlayer(player: ProPlayer) {
        viewModelScope.launch {
            if (favoritePlayerIds.value.contains(player.accountId)) {
                repository.removeFavoritePlayer(player.accountId)
            } else {
                repository.addFavoritePlayer(player)
            }
        }
    }

    companion object {
        fun factory(repository: FavoritesRepository, teamId: Long) = viewModelFactory {
            initializer { TeamRosterViewModel(repository, teamId) }
        }
    }
}
