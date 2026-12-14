package com.example.dota2esportstracker.ui.matchdetail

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dota2esportstracker.R
import com.example.dota2esportstracker.data.repository.MatchDetail
import com.example.dota2esportstracker.data.repository.MatchPlayer
import com.example.dota2esportstracker.ui.components.CenteredBox
import com.example.dota2esportstracker.ui.preview.previewMatchDetail
import com.example.dota2esportstracker.ui.theme.Dota2EsportsTrackerTheme
import com.example.dota2esportstracker.util.formatDuration
import com.example.dota2esportstracker.util.formatThousands

/** The scoreboard of one game: both teams with their players' stats. */
@Composable
fun MatchDetailScreen(
    viewModel: MatchDetailViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MatchDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::refresh,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailScreen(
    uiState: MatchDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val match = (uiState as? MatchDetailUiState.Success)?.match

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
                            text = stringResource(
                                R.string.series_versus,
                                match?.radiantName ?: stringResource(R.string.match_detail_radiant),
                                match?.direName ?: stringResource(R.string.match_detail_dire),
                            ),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        if (match != null) {
                            Text(
                                text = stringResource(
                                    R.string.match_detail_score,
                                    match.radiantScore,
                                    match.direScore,
                                    formatDuration(match.durationSeconds),
                                ),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        when (uiState) {
            MatchDetailUiState.Loading -> CenteredBox(innerPadding) {
                CircularProgressIndicator()
            }

            MatchDetailUiState.Empty -> CenteredBox(innerPadding) {
                Text(
                    text = stringResource(R.string.match_detail_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
            }

            is MatchDetailUiState.Error -> CenteredBox(innerPadding) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(uiState.messageRes),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onRetry) {
                        Text(text = stringResource(R.string.matches_retry))
                    }
                }
            }

            is MatchDetailUiState.Success -> MatchDetailContent(
                match = uiState.match,
                innerPadding = innerPadding,
            )
        }
    }
}

@Composable
private fun MatchDetailContent(
    match: MatchDetail,
    innerPadding: PaddingValues,
) {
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
        item {
            TeamCard(
                teamName = match.radiantName ?: stringResource(R.string.match_detail_radiant),
                // radiantWin is null for a match whose result is not in yet.
                won = match.radiantWin,
                players = match.radiantPlayers,
            )
        }
        item {
            TeamCard(
                teamName = match.direName ?: stringResource(R.string.match_detail_dire),
                won = match.radiantWin?.not(),
                players = match.direPlayers,
            )
        }
        item {
            Text(
                text = stringResource(R.string.matches_data_credit),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** One team: a header row with the result, then its five players. */
@Composable
private fun TeamCard(
    teamName: String,
    won: Boolean?,
    players: List<MatchPlayer>,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = teamName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                if (won != null) {
                    Text(
                        text = if (won) {
                            stringResource(R.string.match_detail_victory)
                        } else {
                            stringResource(R.string.match_detail_defeat)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        // Green for the winner, the way a Radiant victory
                        // reads in game; the loser stays muted.
                        color = if (won) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }

            players.forEach { player ->
                HorizontalDivider()
                PlayerRow(player)
            }
        }
    }
}

/** One player: hero, nickname, K/D/A and the economy numbers. */
@Composable
private fun PlayerRow(player: MatchPlayer) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = player.heroName ?: stringResource(R.string.match_detail_unknown_hero),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(
                    R.string.match_detail_kda,
                    player.kills,
                    player.deaths,
                    player.assists,
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        Spacer(Modifier.height(2.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = player.displayName ?: stringResource(R.string.match_detail_unknown_player),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.match_detail_level, player.level),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(2.dp))

        Text(
            text = stringResource(
                R.string.match_detail_economy,
                player.goldPerMin,
                player.xpPerMin,
                formatThousands(player.netWorth),
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MatchDetailScreenPreview() {
    Dota2EsportsTrackerTheme {
        MatchDetailScreen(
            uiState = MatchDetailUiState.Success(previewMatchDetail),
            onBack = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MatchDetailScreenLoadingPreview() {
    Dota2EsportsTrackerTheme {
        MatchDetailScreen(uiState = MatchDetailUiState.Loading, onBack = {}, onRetry = {})
    }
}
