package com.example.dota2esportstracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.dota2esportstracker.ui.navigation.Dota2NavHost
import com.example.dota2esportstracker.ui.theme.Dota2EsportsTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as Dota2EsportsTrackerApplication).container

        setContent {
            Dota2EsportsTrackerTheme {
                // The navigation graph builds the ViewModels it needs from the
                // container, so the Activity only has to hand the container on.
                Dota2NavHost(container = container)
            }
        }
    }
}
