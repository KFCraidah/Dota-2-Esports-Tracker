package com.example.dota2esportstracker.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dota2esportstracker.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * The settings screen's state.
 *
 * This screen has no loading or error state to speak of: DataStore reads from
 * a local file and the value is simply the saved one, or the default.
 *
 * Turning the switch off does not cancel the background work here. The
 * ViewModel only writes the preference, and the Application reacts to it; that
 * way there is exactly one place deciding whether the workers are scheduled.
 */
class SettingsViewModel(
    private val repository: SettingsRepository,
) : ViewModel() {

    val notificationsEnabled: StateFlow<Boolean> = repository.notificationsEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = true,
        )

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setNotificationsEnabled(enabled) }
    }

    companion object {
        fun factory(repository: SettingsRepository) = viewModelFactory {
            initializer { SettingsViewModel(repository) }
        }
    }
}
