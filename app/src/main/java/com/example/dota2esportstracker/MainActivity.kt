package com.example.dota2esportstracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dota2esportstracker.ui.matches.MatchesScreen
import com.example.dota2esportstracker.ui.matches.MatchesViewModel
import com.example.dota2esportstracker.ui.theme.Dota2EsportsTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as Dota2EsportsTrackerApplication).container

        setContent {
            Dota2EsportsTrackerTheme {
                val matchesViewModel: MatchesViewModel = viewModel(
                    factory = MatchesViewModel.factory(container.matchesRepository),
                )
                MatchesScreen(viewModel = matchesViewModel)
            }
        }
    }
}
