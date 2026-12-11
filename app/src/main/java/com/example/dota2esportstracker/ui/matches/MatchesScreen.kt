package com.example.dota2esportstracker.ui.matches

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dota2esportstracker.R
import com.example.dota2esportstracker.data.repository.MatchSeries
import com.example.dota2esportstracker.data.repository.SeriesTeam
import com.example.dota2esportstracker.ui.components.CenteredBox
import com.example.dota2esportstracker.ui.components.FavoriteToggle
import com.example.dota2esportstracker.data.repository.SeriesFormat
import com.example.dota2esportstracker.data.repository.groupIntoSeries
import com.example.dota2esportstracker.ui.preview.previewGames
import com.example.dota2esportstracker.ui.theme.Dota2EsportsTrackerTheme
import com.example.dota2esportstracker.util.durationParts
import com.example.dota2esportstracker.util.formatStartTime

/**
 * List of recent pro series. Each card is one Bo1, Bo3 or Bo5 series, showing
 * how many games each team has won; tapping it opens the individual games.
 */
@Composable
fun MatchesScreen(
    viewModel: MatchesViewModel,
    onSeriesClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val favoriteTeamIds by viewModel.favoriteTeamIds.collectAsStateWithLifecycle()
    MatchesScreen(
        uiState = uiState,
        favoriteTeamIds = favoriteTeamIds,
        onRefresh = viewModel::refresh,
        onSeriesClick = onSeriesClick,
        onToggleFavorite = viewModel::toggleFavorite,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchesScreen(
    uiState: MatchesUiState,
    favoriteTeamIds: Set<Long>,
    onRefresh: () -> Unit,
    onSeriesClick: (String) -> Unit,
    onToggleFavorite: (Long, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = stringResource(R.string.matches_title))
                        Text(
                            text = stringResource(R.string.matches_data_credit),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                },
                actions = {
                    TextButton(onClick = onRefresh) {
                        Text(text = stringResource(R.string.matches_refresh))
                    }
                },
            )
        },
    ) { innerPadding ->
        when (uiState) {
            MatchesUiState.Loading -> CenteredBox(innerPadding) {
                CircularProgressIndicator()
            }

            MatchesUiState.Empty -> CenteredBox(innerPadding) {
                Text(
                    text = stringResource(R.string.matches_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
            }

            is MatchesUiState.Error -> CenteredBox(innerPadding) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(uiState.messageRes),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onRefresh) {
                        Text(text = stringResource(R.string.matches_retry))
                    }
                }
            }

            is MatchesUiState.Success -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding() + 12.dp,
                    bottom = innerPadding.calculateBottomPadding() + 12.dp,
                    start = 16.dp,
                    end = 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(
                    items = uiState.series,
                    key = { series -> series.id },
                ) { series ->
                    SeriesCard(
                        series = series,
                        favoriteTeamIds = favoriteTeamIds,
                        onClick = { onSeriesClick(series.id) },
                        onToggleFavorite = onToggleFavorite,
                    )
                }
            }
        }
    }
}

@Composable
private fun SeriesCard(
    series: MatchSeries,
    favoriteTeamIds: Set<Long>,
    onClick: () -> Unit,
    onToggleFavorite: (Long, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = series.leagueName ?: stringResource(R.string.match_unknown_league),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = series.format.label(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(12.dp))

            // The score here is games won in the series, not kills in a game.
            Row(verticalAlignment = Alignment.CenterVertically) {
                SeriesTeamStar(
                    team = series.teamA,
                    favoriteTeamIds = favoriteTeamIds,
                    onToggleFavorite = onToggleFavorite,
                )
                TeamName(
                    name = series.teamA.name,
                    isWinner = series.winner == series.teamA,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${series.teamA.wins} – ${series.teamB.wins}",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
                TeamName(
                    name = series.teamB.name,
                    isWinner = series.winner == series.teamB,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f),
                )
                SeriesTeamStar(
                    team = series.teamB,
                    favoriteTeamIds = favoriteTeamIds,
                    onToggleFavorite = onToggleFavorite,
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = formatStartTime(series.latestStartTimeEpochSeconds),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                // Total playing time, which the games-won score does not
                // already tell the reader.
                Text(
                    text = seriesDurationText(series.totalDurationSeconds),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * The favourite star for one side of a series. A team that OpenDota has no id
 * for cannot be saved, so nothing is drawn for it.
 */
@Composable
private fun SeriesTeamStar(
    team: SeriesTeam,
    favoriteTeamIds: Set<Long>,
    onToggleFavorite: (Long, String) -> Unit,
) {
    val teamId = team.teamId
    val name = team.name
    if (teamId == null || name == null) return

    FavoriteToggle(
        isFavorite = favoriteTeamIds.contains(teamId),
        onClick = { onToggleFavorite(teamId, name) },
        compact = true,
    )
}

@Composable
private fun seriesDurationText(totalSeconds: Int): String {
    val (hours, minutes) = durationParts(totalSeconds)
    return if (hours > 0) {
        stringResource(R.string.series_duration_hours_minutes, hours, minutes)
    } else {
        stringResource(R.string.series_duration_minutes, minutes)
    }
}

@Composable
internal fun SeriesFormat.label(): String = stringResource(
    when (this) {
        SeriesFormat.BEST_OF_ONE -> R.string.series_bo1
        SeriesFormat.BEST_OF_THREE -> R.string.series_bo3
        SeriesFormat.BEST_OF_FIVE -> R.string.series_bo5
        SeriesFormat.UNKNOWN -> R.string.series_unknown_format
    }
)

@Preview(showBackground = true)
@Composable
private fun MatchesScreenSuccessPreview() {
    Dota2EsportsTrackerTheme {
        MatchesScreen(
            uiState = MatchesUiState.Success(previewGames.groupIntoSeries()),
            favoriteTeamIds = setOf(7119388L),
            onRefresh = {},
            onSeriesClick = {},
            onToggleFavorite = { _, _ -> },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MatchesScreenErrorPreview() {
    Dota2EsportsTrackerTheme {
        MatchesScreen(
            uiState = MatchesUiState.Error(R.string.error_no_network),
            favoriteTeamIds = emptySet(),
            onRefresh = {},
            onSeriesClick = {},
            onToggleFavorite = { _, _ -> },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MatchesScreenEmptyPreview() {
    Dota2EsportsTrackerTheme {
        MatchesScreen(
            uiState = MatchesUiState.Empty,
            favoriteTeamIds = emptySet(),
            onRefresh = {},
            onSeriesClick = {},
            onToggleFavorite = { _, _ -> },
        )
    }
}
