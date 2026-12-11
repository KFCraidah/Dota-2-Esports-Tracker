package com.example.dota2esportstracker.ui.matchdetail

import androidx.annotation.StringRes
import com.example.dota2esportstracker.data.repository.MatchDetail

/** Everything the match detail screen can show. */
sealed interface MatchDetailUiState {

    data object Loading : MatchDetailUiState

    /** The match exists but OpenDota returned no players for it. */
    data object Empty : MatchDetailUiState

    data class Error(@param:StringRes val messageRes: Int) : MatchDetailUiState

    data class Success(val match: MatchDetail) : MatchDetailUiState
}
