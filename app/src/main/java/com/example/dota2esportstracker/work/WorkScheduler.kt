package com.example.dota2esportstracker.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * A unique name means the work is registered once, no matter how many times
 * the app is started.
 */
private const val LIVE_MATCH_WORK_NAME = "live_match_check"
private const val TEAM_CHANGE_WORK_NAME = "team_change_check"

/**
 * 15 minutes is WorkManager's shortest allowed period for repeating work, and
 * also as often as it is polite to poll OpenDota.
 */
private const val LIVE_MATCH_INTERVAL_MINUTES = 15L

/**
 * Roster moves take days, and `/proPlayers` returns the whole pro scene at
 * once, so four checks a day is both plenty and polite.
 */
private const val TEAM_CHANGE_INTERVAL_HOURS = 6L

private val networkRequired = Constraints.Builder()
    .setRequiredNetworkType(NetworkType.CONNECTED)
    .build()

/** Starts the repeating check for live matches of favourite teams. */
fun scheduleLiveMatchChecks(context: Context) {
    val request = PeriodicWorkRequestBuilder<LiveMatchWorker>(
        LIVE_MATCH_INTERVAL_MINUTES,
        TimeUnit.MINUTES,
    )
        .setConstraints(networkRequired)
        .build()

    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        LIVE_MATCH_WORK_NAME,
        // KEEP leaves an already running schedule alone, so restarting the app
        // does not reset the timer and delay the next check.
        ExistingPeriodicWorkPolicy.KEEP,
        request,
    )
}

/** Stops the repeating check, for when the user turns notifications off. */
fun cancelLiveMatchChecks(context: Context) {
    WorkManager.getInstance(context).cancelUniqueWork(LIVE_MATCH_WORK_NAME)
}

/** Starts the repeating check for transfers of favourite players. */
fun scheduleTeamChangeChecks(context: Context) {
    val request = PeriodicWorkRequestBuilder<TeamChangeWorker>(
        TEAM_CHANGE_INTERVAL_HOURS,
        TimeUnit.HOURS,
    )
        .setConstraints(networkRequired)
        .build()

    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        TEAM_CHANGE_WORK_NAME,
        ExistingPeriodicWorkPolicy.KEEP,
        request,
    )
}

/** Stops the repeating transfer check. */
fun cancelTeamChangeChecks(context: Context) {
    WorkManager.getInstance(context).cancelUniqueWork(TEAM_CHANGE_WORK_NAME)
}
