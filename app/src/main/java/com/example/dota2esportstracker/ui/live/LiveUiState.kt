package com.example.dota2esportstracker.ui.live

import androidx.annotation.StringRes
import com.example.dota2esportstracker.data.repository.LiveMatch

/** Everything the live matches screen can show. */
sealed interface LiveUiState {

    data object Loading : LiveUiState

    /** No tournament game is being played at the moment. */
    data object Empty : LiveUiState

    data class Error(@param:StringRes val messageRes: Int) : LiveUiState

    data class Success(val matches: List<LiveMatch>) : LiveUiState
}
