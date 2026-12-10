package com.example.dota2esportstracker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.dota2esportstracker.ui.matches.MatchesScreen
import com.example.dota2esportstracker.ui.matches.MatchesViewModel
import com.example.dota2esportstracker.ui.matches.SeriesGamesScreen
import kotlinx.serialization.Serializable

/** The series list, shown when the app opens. */
@Serializable
data object MatchesRoute

/** The games of one series. The id comes from [MatchSeries.id]. */
@Serializable
data class SeriesGamesRoute(val seriesId: String)

/**
 * Navigation graph of the app. Routes are plain @Serializable classes, so the
 * compiler checks the arguments instead of relying on string URLs.
 *
 * Both screens share one [MatchesViewModel]: the list loads the series once,
 * and the games screen reads from that same state rather than fetching again.
 */
@Composable
fun Dota2NavHost(
    matchesViewModel: MatchesViewModel,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = MatchesRoute,
        modifier = modifier,
    ) {
        composable<MatchesRoute> {
            MatchesScreen(
                viewModel = matchesViewModel,
                onSeriesClick = { seriesId ->
                    navController.navigate(SeriesGamesRoute(seriesId))
                },
            )
        }

        composable<SeriesGamesRoute> { backStackEntry ->
            val route: SeriesGamesRoute = backStackEntry.toRoute()
            SeriesGamesScreen(
                viewModel = matchesViewModel,
                seriesId = route.seriesId,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
