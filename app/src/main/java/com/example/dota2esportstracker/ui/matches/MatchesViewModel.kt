package com.example.dota2esportstracker.ui.matches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dota2esportstracker.data.repository.MatchesRepository
import com.example.dota2esportstracker.util.toUserMessageRes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Loads the pro match list and exposes it as a single [StateFlow] of UI state.
 *
 * The ViewModel survives configuration changes such as rotation, so the list is
 * not refetched every time the screen is recreated.
 */
class MatchesViewModel(private val repository: MatchesRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<MatchesUiState>(MatchesUiState.Loading)
    val uiState: StateFlow<MatchesUiState> = _uiState.asStateFlow()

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
        /** Builds the ViewModel with its repository, since there is no Hilt here. */
        fun factory(repository: MatchesRepository) = viewModelFactory {
            initializer { MatchesViewModel(repository) }
        }
    }
}
