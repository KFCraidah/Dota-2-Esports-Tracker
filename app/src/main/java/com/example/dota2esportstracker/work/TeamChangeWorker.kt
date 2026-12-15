package com.example.dota2esportstracker.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.dota2esportstracker.Dota2EsportsTrackerApplication
import com.example.dota2esportstracker.data.db.NotifiedEventEntity
import com.example.dota2esportstracker.notifications.canPostNotifications
import com.example.dota2esportstracker.notifications.showTeamChangeNotification
import kotlinx.coroutines.flow.first

/**
 * Checks now and then whether a favourite player has moved to another team.
 *
 * This runs far less often than the live match check on purpose: `/proPlayers`
 * returns the whole pro scene in one response, and roster moves happen over
 * days, not minutes.
 *
 * Old rows in the notified events table are not pruned here; the live match
 * worker already does that every quarter of an hour.
 */
class TeamChangeWorker(
    context: Context,
    parameters: WorkerParameters,
) : CoroutineWorker(context, parameters) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as Dota2EsportsTrackerApplication).container
        val favoritesRepository = container.favoritesRepository

        // Nothing to do if the user never allowed notifications, or turned
        // them off on the settings screen.
        if (!canPostNotifications(applicationContext)) return Result.success()
        if (!container.settingsRepository.notificationsEnabled.first()) return Result.success()

        val favoritePlayers = favoritesRepository.favoritePlayers.first()
        if (favoritePlayers.isEmpty()) return Result.success()

        val currentPlayers = try {
            favoritesRepository.refreshProPlayers()
        } catch (_: Exception) {
            // A failed network call is normal on a phone; try again next time.
            return Result.retry()
        }

        // The saved rows carry their own dates, so this run is also the one
        // chance to keep them from going stale. It is unrelated to the
        // notification and happens whether or not anything is announced.
        favoritesRepository.refreshFavoritePlayerDates(currentPlayers)

        val notifiedEventDao = container.notifiedEventDao
        val alreadyNotified = notifiedEventDao.allIds().toSet()
        val events = newTeamChangeEvents(favoritePlayers, currentPlayers, alreadyNotified)

        val shown = events.filter { showTeamChangeNotification(applicationContext, it) }
        if (shown.isEmpty()) return Result.success()

        val now = System.currentTimeMillis()
        notifiedEventDao.insertAll(
            shown.map { NotifiedEventEntity(eventId = it.eventId, notifiedAtMillis = now) }
        )
        // Move the baseline forward only for transfers the user was actually
        // told about, so a notification that failed is still pending.
        shown.forEach { event ->
            favoritesRepository.updateLastKnownTeam(
                accountId = event.accountId,
                teamId = event.newTeamId,
                teamName = event.newTeamName,
            )
        }
        return Result.success()
    }
}
