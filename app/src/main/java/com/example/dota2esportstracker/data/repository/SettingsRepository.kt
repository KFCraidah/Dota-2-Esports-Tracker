package com.example.dota2esportstracker.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/**
 * One DataStore file for the whole app. The delegate makes sure only a single
 * instance is ever opened, which DataStore requires.
 */
private val Context.settingsDataStore by preferencesDataStore(name = "settings")

private val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")

/**
 * The user's settings, stored on disk with DataStore.
 *
 * DataStore hands the value out as a [Flow], so a change made on the settings
 * screen reaches everyone who is listening without anybody having to reload
 * anything.
 */
class SettingsRepository(private val context: Context) {

    /** Notifications are on until the user turns them off. */
    val notificationsEnabled: Flow<Boolean> = context.settingsDataStore.data
        .catch { error ->
            // A damaged or unreadable file should not crash the app; falling
            // back to the defaults is good enough for a setting like this.
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences -> preferences[NOTIFICATIONS_ENABLED] != false }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[NOTIFICATIONS_ENABLED] = enabled
        }
    }
}
