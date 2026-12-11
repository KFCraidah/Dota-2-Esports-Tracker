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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dota2esportstracker.AppContainer
import com.example.dota2esportstracker.ui.matchdetail.MatchDetailScreen
import com.example.dota2esportstracker.ui.matchdetail.MatchDetailViewModel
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

/** The scoreboard of one game. */
@Serializable
data class MatchDetailRoute(val matchId: Long)

private const val TRANSITION_MILLIS = 250

/**
 * Navigation graph of the app. Routes are plain @Serializable classes, so the
 * compiler checks the arguments instead of relying on string URLs.
 *
 * The list and the games screen share one [MatchesViewModel]: the list loads
 * the series once, and the games screen reads from that same state rather than
 * fetching again. The detail screen gets its own ViewModel per match, because
 * each game's scoreboard is a separate request.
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
    container: AppContainer,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    // Created here, outside the destinations, so it is shared by both screens.
    val matchesViewModel: MatchesViewModel = viewModel(
        factory = MatchesViewModel.factory(container.matchesRepository),
    )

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
                onGameClick = { matchId ->
                    navController.navigate(MatchDetailRoute(matchId))
                },
            )
        }

        composable<MatchDetailRoute> { backStackEntry ->
            val route: MatchDetailRoute = backStackEntry.toRoute()
            val detailViewModel: MatchDetailViewModel = viewModel(
                factory = MatchDetailViewModel.factory(
                    repository = container.matchDetailRepository,
                    matchId = route.matchId,
                ),
            )
            MatchDetailScreen(
                viewModel = detailViewModel,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
