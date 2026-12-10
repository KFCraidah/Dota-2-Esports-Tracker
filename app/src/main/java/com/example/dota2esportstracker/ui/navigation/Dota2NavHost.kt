package com.example.dota2esportstracker.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
 * The transitions move horizontally, which matches the hierarchy: the games of
 * a series arrive from the right and leave back to the right.
 *
 * `popEnterTransition` and `popExitTransition` are what the predictive back
 * gesture drives, so during a swipe the series list is already peeking in from
 * the left. They also run for `popBackStack()`, so the toolbar Back button
 * animates the same way.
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
        enterTransition = {
            slideInHorizontally(tween(TRANSITION_MILLIS)) { width -> width } +
                fadeIn(tween(TRANSITION_MILLIS))
        },
        exitTransition = {
            slideOutHorizontally(tween(TRANSITION_MILLIS)) { width -> -width / 3 } +
                fadeOut(tween(TRANSITION_MILLIS))
        },
        popEnterTransition = {
            slideInHorizontally(tween(TRANSITION_MILLIS)) { width -> -width / 3 } +
                fadeIn(tween(TRANSITION_MILLIS))
        },
        popExitTransition = {
            slideOutHorizontally(tween(TRANSITION_MILLIS)) { width -> width } +
                fadeOut(tween(TRANSITION_MILLIS))
        },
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
