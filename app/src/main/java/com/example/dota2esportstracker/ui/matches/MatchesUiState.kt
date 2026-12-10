package com.example.dota2esportstracker.ui.matches

import androidx.annotation.StringRes
import com.example.dota2esportstracker.data.repository.MatchSeries

/**
 * Everything the match list screen needs to draw itself.
 *
 * Modelling the screen as a sealed interface makes the three required states
 * explicit: the compiler forces the UI to handle each one.
 */
sealed interface MatchesUiState {

    data object Loading : MatchesUiState

    data object Empty : MatchesUiState

    data class Error(@param:StringRes val messageRes: Int) : MatchesUiState

    data class Success(val series: List<MatchSeries>) : MatchesUiState
}
