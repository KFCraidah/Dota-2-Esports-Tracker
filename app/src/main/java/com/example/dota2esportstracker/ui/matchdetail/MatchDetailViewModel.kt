package com.example.dota2esportstracker.ui.matchdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dota2esportstracker.data.repository.MatchDetailRepository
import com.example.dota2esportstracker.util.toUserMessageRes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Loads one game's scoreboard. A new instance is created for every match the
 * user opens, so the match id is a constructor parameter.
 */
class MatchDetailViewModel(
    private val repository: MatchDetailRepository,
    private val matchId: Long,
) : ViewModel() {

    private val _uiState = MutableStateFlow<MatchDetailUiState>(MatchDetailUiState.Loading)
    val uiState: StateFlow<MatchDetailUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = MatchDetailUiState.Loading
            _uiState.value = try {
                val match = repository.getMatchDetail(matchId)
                if (match.radiantPlayers.isEmpty() && match.direPlayers.isEmpty()) {
                    MatchDetailUiState.Empty
                } else {
                    MatchDetailUiState.Success(match)
                }
            } catch (cancellation: CancellationException) {
                // Never swallow cancellation: it is how coroutines shut down.
                throw cancellation
            } catch (error: Exception) {
                MatchDetailUiState.Error(error.toUserMessageRes())
            }
        }
    }

    companion object {
        /** Builds the ViewModel with its repository and the match to load. */
        fun factory(repository: MatchDetailRepository, matchId: Long) = viewModelFactory {
            initializer { MatchDetailViewModel(repository, matchId) }
        }
    }
}
