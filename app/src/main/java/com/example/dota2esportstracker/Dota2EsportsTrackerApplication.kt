package com.example.dota2esportstracker

import android.app.Application
import com.example.dota2esportstracker.notifications.createNotificationChannels
import com.example.dota2esportstracker.work.cancelLiveMatchChecks
import com.example.dota2esportstracker.work.cancelTeamChangeChecks
import com.example.dota2esportstracker.work.scheduleLiveMatchChecks
import com.example.dota2esportstracker.work.scheduleTeamChangeChecks
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Owns the [AppContainer] so that repositories live as long as the process and
 * are not rebuilt on every screen rotation.
 *
 * Registered in AndroidManifest.xml with `android:name`.
 */
class Dota2EsportsTrackerApplication : Application() {

    val container: AppContainer by lazy { AppContainer(this) }

    /**
     * Lives as long as the app itself. Nothing cancels it, which is exactly
     * what is wanted here: the collector below must keep listening for the
     * whole time the process is alive.
     */
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        // Channels must exist before the first notification is posted, and
        // creating one that already exists does nothing.
        createNotificationChannels(this)

        // One place decides whether the background checks run. The settings
        // screen only writes the preference; this collector reacts to it, both
        // at start-up and the moment the switch is flipped.
        applicationScope.launch {
            container.settingsRepository.notificationsEnabled.collect { enabled ->
                if (enabled) {
                    // Both use a unique work name, so this does not pile up
                    // schedules when the app is started again.
                    scheduleLiveMatchChecks(this@Dota2EsportsTrackerApplication)
                    scheduleTeamChangeChecks(this@Dota2EsportsTrackerApplication)
                } else {
                    cancelLiveMatchChecks(this@Dota2EsportsTrackerApplication)
                    cancelTeamChangeChecks(this@Dota2EsportsTrackerApplication)
                }
            }
        }
    }
}
