package com.example.dota2esportstracker.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.dota2esportstracker.AppContainer
import com.example.dota2esportstracker.Dota2EsportsTrackerApplication
import com.example.dota2esportstracker.data.db.NotifiedEventEntity
import com.example.dota2esportstracker.notifications.canPostNotifications
import com.example.dota2esportstracker.notifications.showMatchStartedNotification
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/** Rows older than this are deleted; those matches ended long ago. */
private val EVENT_RETENTION_MILLIS = TimeUnit.DAYS.toMillis(7)

/**
 * Checks every so often whether a favourite team has started a live match and,
 * if so, posts one notification about it.
 *
 * OpenDota has no schedule of upcoming matches, so "the match started" can
 * only be discovered by polling `/live`. WorkManager's shortest periodic
 * interval is 15 minutes, which means a notification can be up to a quarter of
 * an hour late.
 */
class LiveMatchWorker(
    context: Context,
    parameters: WorkerParameters,
) : CoroutineWorker(context, parameters) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as Dota2EsportsTrackerApplication).container
        val notifiedEventDao = container.notifiedEventDao

        // Nothing to do if the user never allowed notifications, or turned
        // them off on the settings screen. The schedule is cancelled in that
        // case, so this only catches a run that was already under way.
        if (!canPostNotifications(applicationContext)) return Result.success()
        if (!container.settingsRepository.notificationsEnabled.first()) return Result.success()

        val favoriteTeamIds = container.favoritesRepository.favoriteTeamIds.first()
        if (favoriteTeamIds.isEmpty()) return Result.success()

        val liveMatches = try {
            container.liveRepository.getLiveProMatches()
        } catch (_: Exception) {
            // A failed network call is normal on a phone; try again next time.
            return Result.retry()
        }

        val alreadyNotified = notifiedEventDao.allIds().toSet()
        val events = newMatchStartedEvents(liveMatches, favoriteTeamIds, alreadyNotified)

        val now = System.currentTimeMillis()
        // Looking up league names costs a second request, so it only happens
        // when there is actually something to notify about. Most runs find
        // nothing and stop here.
        val named = if (events.isEmpty()) events else withLeagueNames(events, container)
        val shown = named.filter { showMatchStartedNotification(applicationContext, it) }
        if (shown.isNotEmpty()) {
            // Only events that actually reached the user are recorded, so a
            // failed notification is retried rather than silently lost.
            notifiedEventDao.insertAll(
                shown.map { NotifiedEventEntity(eventId = it.eventId, notifiedAtMillis = now) }
            )
        }

        notifiedEventDao.deleteOlderThan(now - EVENT_RETENTION_MILLIS)
        return Result.success()
    }

    /**
     * Adds the tournament name to each event so the notification can pick the
     * right stream channel. A failure here is not worth a retry: the
     * notification is still correct, only its link falls back to the general
     * Dota 2 directory.
     */
    private suspend fun withLeagueNames(
        events: List<MatchStartedEvent>,
        container: AppContainer,
    ): List<MatchStartedEvent> {
        val leagueNames = try {
            container.matchesRepository.getLeagueNames()
        } catch (_: Exception) {
            return events
        }
        return events.map { event -> event.copy(leagueName = leagueNames[event.leagueId]) }
    }
}
