package com.example.dota2esportstracker.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.dota2esportstracker.R
import com.example.dota2esportstracker.ui.favorites.FavoritesScreen
import com.example.dota2esportstracker.ui.favorites.FavoritesViewModel
import com.example.dota2esportstracker.ui.favorites.TeamRosterScreen
import com.example.dota2esportstracker.ui.favorites.TeamRosterViewModel
import com.example.dota2esportstracker.ui.live.LiveScreen
import com.example.dota2esportstracker.ui.live.LiveViewModel
import kotlin.reflect.KClass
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
import com.example.dota2esportstracker.ui.settings.SettingsScreen
import com.example.dota2esportstracker.ui.settings.SettingsViewModel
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

/** Tournament games being played right now. */
@Serializable
data object LiveRoute

/** The saved favourite teams and the team search. */
@Serializable
data object FavoritesRoute

/** The current players of one team, so they can be saved as favourites. */
@Serializable
data class TeamRosterRoute(val teamId: Long, val teamName: String)

/** Notification settings. */
@Serializable
data object SettingsRoute

/**
 * A destination reachable from the bottom bar. Drill-down screens such as the
 * scoreboard are deliberately not here: the bar is hidden while they are open.
 */
private data class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    val icon: ImageVector,
    val labelRes: Int,
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = MatchesRoute,
        routeClass = MatchesRoute::class,
        icon = Icons.AutoMirrored.Filled.List,
        labelRes = R.string.nav_matches,
    ),
    TopLevelDestination(
        route = LiveRoute,
        routeClass = LiveRoute::class,
        icon = Icons.Filled.PlayArrow,
        labelRes = R.string.nav_live,
    ),
    TopLevelDestination(
        route = FavoritesRoute,
        routeClass = FavoritesRoute::class,
        icon = Icons.Filled.Favorite,
        labelRes = R.string.nav_favorites,
    ),
    TopLevelDestination(
        route = SettingsRoute,
        routeClass = SettingsRoute::class,
        icon = Icons.Filled.Settings,
        labelRes = R.string.nav_settings,
    ),
)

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
        factory = MatchesViewModel.factory(
            repository = container.matchesRepository,
            favoritesRepository = container.favoritesRepository,
        ),
    )
    val favoritesViewModel: FavoritesViewModel = viewModel(
        factory = FavoritesViewModel.factory(container.favoritesRepository),
    )
    val liveViewModel: LiveViewModel = viewModel(
        factory = LiveViewModel.factory(
            repository = container.liveRepository,
            favoritesRepository = container.favoritesRepository,
        ),
    )

    val currentEntry by navController.currentBackStackEntryAsState()
    val currentDestination = currentEntry?.destination
    val showBottomBar = topLevelDestinations.any { destination ->
        currentDestination?.hasRoute(destination.routeClass) == true
    }

    Scaffold(
        modifier = modifier,
        // The screens below draw their own system bar padding, so the Scaffold
        // should only reserve room for the navigation bar itself.
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    topLevelDestinations.forEach { destination ->
                        val selected =
                            currentDestination?.hasRoute(destination.routeClass) == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination.route) {
                                    // Keep one entry per tab instead of piling
                                    // them up, and restore the tab's own state.
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(destination.icon, contentDescription = null)
                            },
                            label = { Text(stringResource(destination.labelRes)) },
                            // The default pill is painted in the secondary
                            // colour, which this theme reserves for a won
                            // match. A neutral pill with the accent on the
                            // icon keeps that meaning unambiguous.
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            ),
                        )
                    }
                }
            }
        },
    ) { barPadding ->
        NavHost(
            navController = navController,
            startDestination = MatchesRoute,
            modifier = Modifier
                .padding(barPadding)
                .consumeWindowInsets(barPadding),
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

            composable<LiveRoute> {
                LiveScreen(
                    viewModel = liveViewModel,
                    // Reuses the match list's toggle so a heart tapped here
                    // behaves exactly like one tapped on a finished match.
                    onToggleFavorite = matchesViewModel::toggleFavorite,
                )
            }

            composable<FavoritesRoute> {
                FavoritesScreen(
                    viewModel = favoritesViewModel,
                    onTeamClick = { team ->
                        navController.navigate(TeamRosterRoute(team.teamId, team.name))
                    },
                )
            }

            composable<SettingsRoute> {
                val settingsViewModel: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.factory(container.settingsRepository),
                )
                SettingsScreen(viewModel = settingsViewModel)
            }

            composable<TeamRosterRoute> { backStackEntry ->
                val route: TeamRosterRoute = backStackEntry.toRoute()
                val rosterViewModel: TeamRosterViewModel = viewModel(
                    factory = TeamRosterViewModel.factory(
                        repository = container.favoritesRepository,
                        teamId = route.teamId,
                    ),
                )
                TeamRosterScreen(
                    viewModel = rosterViewModel,
                    teamName = route.teamName,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
