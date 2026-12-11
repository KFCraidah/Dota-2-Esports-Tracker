package com.example.dota2esportstracker

import android.app.Application

/**
 * Owns the [AppContainer] so that repositories live as long as the process and
 * are not rebuilt on every screen rotation.
 *
 * Registered in AndroidManifest.xml with `android:name`.
 */
class Dota2EsportsTrackerApplication : Application() {

    val container: AppContainer by lazy { AppContainer(this) }
}
