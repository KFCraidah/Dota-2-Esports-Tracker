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
import androidx.compose.material3.Scaffold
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
import com.example.dota2esportstracker.data.repository.Team
import com.example.dota2esportstracker.ui.components.CenteredBox
import com.example.dota2esportstracker.ui.components.FavoriteToggle
import com.example.dota2esportstracker.ui.theme.Dota2EsportsTrackerTheme

/** Favourite teams: the saved ones, and a search box for adding more. */
@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    FavoritesScreen(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onToggleFavorite = viewModel::toggleFavorite,
        onRetry = viewModel::retry,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    uiState: FavoritesUiState,
    onQueryChange: (String) -> Unit,
    onToggleFavorite: (Team) -> Unit,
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
            OutlinedTextField(
                value = uiState.query,
                onValueChange = onQueryChange,
                singleLine = true,
                placeholder = { Text(stringResource(R.string.favorites_search_hint)) },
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
                    CircularProgressIndicator()
                }

                uiState.isSearchActive && uiState.searchResults.isEmpty() ->
                    CenteredBox(PaddingValues(0.dp)) {
                        Text(
                            text = stringResource(R.string.favorites_no_results, uiState.query),
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                        )
                    }

                uiState.isSearchActive -> TeamList(
                    header = stringResource(R.string.favorites_results_header),
                    teams = uiState.searchResults,
                    favoriteIds = uiState.favoriteIds,
                    onToggleFavorite = onToggleFavorite,
                    bottomPadding = innerPadding.calculateBottomPadding(),
                )

                uiState.favorites.isEmpty() -> CenteredBox(PaddingValues(0.dp)) {
                    Text(
                        text = stringResource(R.string.favorites_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                    )
                }

                else -> TeamList(
                    header = stringResource(R.string.favorites_saved_header),
                    teams = uiState.favorites,
                    favoriteIds = uiState.favoriteIds,
                    onToggleFavorite = onToggleFavorite,
                    bottomPadding = innerPadding.calculateBottomPadding(),
                )
            }
        }
    }
}

@Composable
private fun TeamList(
    header: String,
    teams: List<Team>,
    favoriteIds: Set<Long>,
    onToggleFavorite: (Team) -> Unit,
    bottomPadding: Dp,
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
        items(items = teams, key = { it.teamId }) { team ->
            TeamRow(
                team = team,
                isFavorite = favoriteIds.contains(team.teamId),
                onToggleFavorite = { onToggleFavorite(team) },
            )
        }
    }
}

@Composable
private fun TeamRow(
    team: Team,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = team.name, style = MaterialTheme.typography.bodyLarge)
                if (team.tag != null) {
                    Text(
                        text = team.tag,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            FavoriteToggle(isFavorite = isFavorite, onClick = onToggleFavorite)
        }
    }
}

private val previewTeams = listOf(
    Team(teamId = 7119388, name = "Team Spirit", tag = "TS"),
    Team(teamId = 9247354, name = "Team Falcons", tag = "FLCN"),
    Team(teamId = 2163, name = "Team Liquid", tag = null),
)

@Preview(showBackground = true)
@Composable
private fun FavoritesScreenPreview() {
    Dota2EsportsTrackerTheme {
        FavoritesScreen(
            uiState = FavoritesUiState(
                favorites = previewTeams,
                favoriteIds = previewTeams.map { it.teamId }.toSet(),
            ),
            onQueryChange = {},
            onToggleFavorite = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FavoritesScreenSearchPreview() {
    Dota2EsportsTrackerTheme {
        FavoritesScreen(
            uiState = FavoritesUiState(
                query = "team",
                searchResults = previewTeams,
                favoriteIds = setOf(7119388L),
            ),
            onQueryChange = {},
            onToggleFavorite = {},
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
            onQueryChange = {},
            onToggleFavorite = {},
            onRetry = {},
        )
    }
}
