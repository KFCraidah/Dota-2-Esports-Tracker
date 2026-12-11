package com.example.dota2esportstracker.ui.matches

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dota2esportstracker.R
import com.example.dota2esportstracker.data.repository.MatchSeries
import com.example.dota2esportstracker.data.repository.groupIntoSeries
import com.example.dota2esportstracker.ui.components.CenteredBox
import com.example.dota2esportstracker.ui.preview.previewGames
import com.example.dota2esportstracker.ui.theme.Dota2EsportsTrackerTheme
import androidx.compose.ui.tooling.preview.Preview

/**
 * The individual games of one series, oldest first, so the reader follows the
 * series in the order it was played.
 */
@Composable
fun SeriesGamesScreen(
    viewModel: MatchesViewModel,
    seriesId: String,
    onBack: () -> Unit,
    onGameClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // The list screen already loaded the series, so look it up instead of
    // fetching again. It can be missing after a refresh, which is handled below.
    val series = (uiState as? MatchesUiState.Success)
        ?.series
        ?.firstOrNull { it.id == seriesId }

    SeriesGamesScreen(
        series = series,
        onBack = onBack,
        onGameClick = onGameClick,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeriesGamesScreen(
    series: MatchSeries?,
    onBack: () -> Unit,
    onGameClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val unknownTeam = stringResource(R.string.match_unknown_team)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text(text = stringResource(R.string.series_back))
                    }
                },
                title = {
                    Column {
                        Text(
                            text = if (series == null) {
                                stringResource(R.string.matches_title)
                            } else {
                                stringResource(
                                    R.string.series_versus,
                                    series.teamA.name ?: unknownTeam,
                                    series.teamB.name ?: unknownTeam,
                                )
                            },
                            style = MaterialTheme.typography.titleMedium,
                        )
                        if (series != null) {
                            Text(
                                text = "${series.leagueName.orEmpty()} · ${series.format.label()}",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        if (series == null) {
            CenteredBox(innerPadding) {
                Text(
                    text = stringResource(R.string.series_not_found),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding() + 12.dp,
                    bottom = innerPadding.calculateBottomPadding() + 12.dp,
                    start = 16.dp,
                    end = 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                itemsIndexed(
                    items = series.games,
                    key = { _, game -> game.matchId },
                ) { index, game ->
                    GameCard(
                        game = game,
                        label = stringResource(R.string.series_game_number, index + 1),
                        onClick = { onGameClick(game.matchId) },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SeriesGamesScreenPreview() {
    Dota2EsportsTrackerTheme {
        SeriesGamesScreen(
            series = previewGames.groupIntoSeries().first { it.games.size > 1 },
            onBack = {},
            onGameClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SeriesGamesScreenNotFoundPreview() {
    Dota2EsportsTrackerTheme {
        SeriesGamesScreen(series = null, onBack = {}, onGameClick = {})
    }
}
