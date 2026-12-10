package com.example.dota2esportstracker.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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

private const val TRANSITION_MILLIS = 250

/**
 * Navigation graph of the app. Routes are plain @Serializable classes, so the
 * compiler checks the arguments instead of relying on string URLs.
 *
 * Both screens share one [MatchesViewModel]: the list loads the series once,
 * and the games screen reads from that same state rather than fetching again.
 *
 * All four transitions are set explicitly so that every way of going back
 * looks the same. Without them, the system back gesture and button run the
 * predictive back animation, which scales the leaving screen down towards the
 * middle of the display, while the toolbar Back button simply pops the stack.
 * `popEnterTransition` and `popExitTransition` apply to every pop, including
 * `popBackStack()`, so defining them covers both routes at once.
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
        enterTransition = { fadeIn(tween(TRANSITION_MILLIS)) },
        exitTransition = { fadeOut(tween(TRANSITION_MILLIS)) },
        popEnterTransition = { fadeIn(tween(TRANSITION_MILLIS)) },
        popExitTransition = { fadeOut(tween(TRANSITION_MILLIS)) },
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
