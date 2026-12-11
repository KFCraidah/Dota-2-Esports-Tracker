package com.example.dota2esportstracker

import android.app.Application
import com.example.dota2esportstracker.notifications.createNotificationChannels
import com.example.dota2esportstracker.work.scheduleLiveMatchChecks
import com.example.dota2esportstracker.work.scheduleTeamChangeChecks

/**
 * Owns the [AppContainer] so that repositories live as long as the process and
 * are not rebuilt on every screen rotation.
 *
 * Registered in AndroidManifest.xml with `android:name`.
 */
class Dota2EsportsTrackerApplication : Application() {

    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        // Channels must exist before the first notification is posted, and
        // creating one that already exists does nothing.
        createNotificationChannels(this)
        // Both use a unique work name, so this does not pile up schedules.
        scheduleLiveMatchChecks(this)
        scheduleTeamChangeChecks(this)
    }
}
