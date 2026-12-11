package com.example.dota2esportstracker.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dota2esportstracker.R
import com.example.dota2esportstracker.data.repository.ProPlayer
import com.example.dota2esportstracker.data.repository.Team
import com.example.dota2esportstracker.ui.components.CenteredBox
import com.example.dota2esportstracker.ui.components.FavoriteToggle
import com.example.dota2esportstracker.ui.theme.Dota2EsportsTrackerTheme

/** Favourite teams and players, with a search box for adding more. */
@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    FavoritesScreen(
        uiState = uiState,
        onTabSelected = viewModel::onTabSelected,
        onQueryChange = viewModel::onQueryChange,
        onToggleTeam = viewModel::toggleFavoriteTeam,
        onTogglePlayer = viewModel::toggleFavoritePlayer,
        onRetry = viewModel::retry,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    uiState: FavoritesUiState,
    onTabSelected: (FavoritesTab) -> Unit,
    onQueryChange: (String) -> Unit,
    onToggleTeam: (Team) -> Unit,
    onTogglePlayer: (ProPlayer) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text(text = stringResource(R.string.favorites_title)) })
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
        ) {
            PrimaryTabRow(selectedTabIndex = uiState.tab.ordinal) {
                Tab(
                    selected = uiState.tab == FavoritesTab.TEAMS,
                    onClick = { onTabSelected(FavoritesTab.TEAMS) },
                    text = { Text(stringResource(R.string.favorites_tab_teams)) },
                )
                Tab(
                    selected = uiState.tab == FavoritesTab.PLAYERS,
                    onClick = { onTabSelected(FavoritesTab.PLAYERS) },
                    text = { Text(stringResource(R.string.favorites_tab_players)) },
                )
            }

            OutlinedTextField(
                value = uiState.query,
                onValueChange = onQueryChange,
                singleLine = true,
                placeholder = {
                    Text(
                        stringResource(
                            when (uiState.tab) {
                                FavoritesTab.TEAMS -> R.string.favorites_search_team_hint
                                FavoritesTab.PLAYERS -> R.string.favorites_search_player_hint
                            }
                        )
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = null)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            val bottomPadding = innerPadding.calculateBottomPadding()

            when {
                uiState.errorRes != null -> CenteredBox(PaddingValues(0.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(uiState.errorRes),
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = onRetry) {
                            Text(text = stringResource(R.string.matches_retry))
                        }
                    }
                }

                uiState.isSearching -> CenteredBox(PaddingValues(0.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        if (uiState.tab == FavoritesTab.PLAYERS) {
                            Spacer(Modifier.height(16.dp))
                            // The player list is large; the first search can
                            // take a while, so say so instead of looking stuck.
                            Text(
                                text = stringResource(R.string.favorites_loading_players),
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                uiState.tab == FavoritesTab.TEAMS -> TeamsContent(
                    uiState = uiState,
                    onToggleTeam = onToggleTeam,
                    bottomPadding = bottomPadding,
                )

                else -> PlayersContent(
                    uiState = uiState,
                    onTogglePlayer = onTogglePlayer,
                    bottomPadding = bottomPadding,
                )
            }
        }
    }
}

@Composable
private fun TeamsContent(
    uiState: FavoritesUiState,
    onToggleTeam: (Team) -> Unit,
    bottomPadding: Dp,
) {
    val teams = if (uiState.isSearchActive) uiState.teamResults else uiState.favoriteTeams

    if (teams.isEmpty()) {
        EmptyMessage(uiState, emptyFavoritesRes = R.string.favorites_empty_teams)
        return
    }

    FavoritesList(
        header = stringResource(
            if (uiState.isSearchActive) {
                R.string.favorites_results_header
            } else {
                R.string.favorites_saved_teams_header
            }
        ),
        items = teams,
        key = { it.teamId },
        bottomPadding = bottomPadding,
    ) { team ->
        FavoriteRow(
            title = team.name,
            subtitle = team.tag,
            isFavorite = uiState.favoriteTeamIds.contains(team.teamId),
            onToggle = { onToggleTeam(team) },
        )
    }
}

@Composable
private fun PlayersContent(
    uiState: FavoritesUiState,
    onTogglePlayer: (ProPlayer) -> Unit,
    bottomPadding: Dp,
) {
    val players = if (uiState.isSearchActive) uiState.playerResults else uiState.favoritePlayers

    if (players.isEmpty()) {
        EmptyMessage(uiState, emptyFavoritesRes = R.string.favorites_empty_players)
        return
    }

    FavoritesList(
        header = stringResource(
            if (uiState.isSearchActive) {
                R.string.favorites_results_header
            } else {
                R.string.favorites_saved_players_header
            }
        ),
        items = players,
        key = { it.accountId },
        bottomPadding = bottomPadding,
    ) { player ->
        FavoriteRow(
            title = player.name,
            subtitle = player.teamName ?: stringResource(R.string.favorites_player_no_team),
            isFavorite = uiState.favoritePlayerIds.contains(player.accountId),
            onToggle = { onTogglePlayer(player) },
        )
    }
}

/** Shown when the current tab has nothing to list. */
@Composable
private fun EmptyMessage(uiState: FavoritesUiState, emptyFavoritesRes: Int) {
    CenteredBox(PaddingValues(0.dp)) {
        Text(
            text = if (uiState.isSearchActive) {
                stringResource(R.string.favorites_no_results, uiState.query)
            } else {
                stringResource(emptyFavoritesRes)
            },
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun <T> FavoritesList(
    header: String,
    items: List<T>,
    key: (T) -> Any,
    bottomPadding: Dp,
    row: @Composable (T) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 4.dp,
            bottom = bottomPadding + 12.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text(
                text = header,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        items(items = items, key = key) { item -> row(item) }
    }
}

@Composable
private fun FavoriteRow(
    title: String,
    subtitle: String?,
    isFavorite: Boolean,
    onToggle: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.bodyLarge)
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            FavoriteToggle(isFavorite = isFavorite, onClick = onToggle)
        }
    }
}

private val previewTeams = listOf(
    Team(teamId = 7119388, name = "Team Spirit", tag = "TS"),
    Team(teamId = 9247354, name = "Team Falcons", tag = "FLCN"),
    Team(teamId = 2163, name = "Team Liquid", tag = null),
)

private val previewPlayers = listOf(
    ProPlayer(accountId = 321580662, name = "Yatoro", teamId = 7119388, teamName = "Team Spirit"),
    ProPlayer(accountId = 1131792474, name = "Malr1ne", teamId = 9247354, teamName = "Team Falcons"),
    ProPlayer(accountId = 86745912, name = "Cr1t-", teamId = null, teamName = null),
)

@Preview(showBackground = true)
@Composable
private fun FavoritesScreenTeamsPreview() {
    Dota2EsportsTrackerTheme {
        FavoritesScreen(
            uiState = FavoritesUiState(favoriteTeams = previewTeams),
            onTabSelected = {},
            onQueryChange = {},
            onToggleTeam = {},
            onTogglePlayer = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FavoritesScreenPlayerSearchPreview() {
    Dota2EsportsTrackerTheme {
        FavoritesScreen(
            uiState = FavoritesUiState(
                tab = FavoritesTab.PLAYERS,
                query = "ya",
                playerResults = previewPlayers,
                favoritePlayers = listOf(previewPlayers.first()),
            ),
            onTabSelected = {},
            onQueryChange = {},
            onToggleTeam = {},
            onTogglePlayer = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FavoritesScreenEmptyPreview() {
    Dota2EsportsTrackerTheme {
        FavoritesScreen(
            uiState = FavoritesUiState(),
            onTabSelected = {},
            onQueryChange = {},
            onToggleTeam = {},
            onTogglePlayer = {},
            onRetry = {},
        )
    }
}
