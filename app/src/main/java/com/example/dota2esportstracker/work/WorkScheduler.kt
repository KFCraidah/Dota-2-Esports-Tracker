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

/**
 * 15 minutes is WorkManager's shortest allowed period for repeating work, and
 * also as often as it is polite to poll OpenDota.
 */
private const val CHECK_INTERVAL_MINUTES = 15L

/** Starts the repeating check for live matches of favourite teams. */
fun scheduleLiveMatchChecks(context: Context) {
    val request = PeriodicWorkRequestBuilder<LiveMatchWorker>(
        CHECK_INTERVAL_MINUTES,
        TimeUnit.MINUTES,
    )
        .setConstraints(
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
        )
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
