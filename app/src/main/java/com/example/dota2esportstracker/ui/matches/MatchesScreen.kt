package com.example.dota2esportstracker.ui.matches

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
    MatchesScreen(
        uiState = uiState,
        onRefresh = viewModel::refresh,
        onSeriesClick = onSeriesClick,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchesScreen(
    uiState: MatchesUiState,
    onRefresh: () -> Unit,
    onSeriesClick: (String) -> Unit,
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
                        onClick = { onSeriesClick(series.id) },
                    )
                }
            }
        }
    }
}

@Composable
internal fun CenteredBox(
    innerPadding: PaddingValues,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun SeriesCard(
    series: MatchSeries,
    onClick: () -> Unit,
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
                TeamName(
                    name = series.teamA.name,
                    isWinner = series.winner == series.teamA,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${series.teamA.wins} – ${series.teamB.wins}",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
                TeamName(
                    name = series.teamB.name,
                    isWinner = series.winner == series.teamB,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f),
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
            onRefresh = {},
            onSeriesClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MatchesScreenErrorPreview() {
    Dota2EsportsTrackerTheme {
        MatchesScreen(
            uiState = MatchesUiState.Error(R.string.error_no_network),
            onRefresh = {},
            onSeriesClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MatchesScreenEmptyPreview() {
    Dota2EsportsTrackerTheme {
        MatchesScreen(uiState = MatchesUiState.Empty, onRefresh = {}, onSeriesClick = {})
    }
}
