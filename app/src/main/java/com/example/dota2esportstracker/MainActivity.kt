package com.example.dota2esportstracker

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.example.dota2esportstracker.notifications.canPostNotifications
import com.example.dota2esportstracker.ui.navigation.Dota2NavHost
import com.example.dota2esportstracker.ui.theme.Dota2EsportsTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as Dota2EsportsTrackerApplication).container

        setContent {
            Dota2EsportsTrackerTheme {
                RequestNotificationPermission()
                // The navigation graph builds the ViewModels it needs from the
                // container, so the Activity only has to hand the container on.
                Dota2NavHost(container = container)
            }
        }
    }
}

/**
 * Asks once for permission to post notifications.
 *
 * Only Android 13 and newer need this. If the user says no, nothing else
 * happens: the app keeps working and the background worker simply skips
 * notifying, so a denial never causes a crash or a nag.
 */
@Composable
private fun RequestNotificationPermission() {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { /* Either answer is fine; nothing to undo. */ },
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !canPostNotifications(context)
        ) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
