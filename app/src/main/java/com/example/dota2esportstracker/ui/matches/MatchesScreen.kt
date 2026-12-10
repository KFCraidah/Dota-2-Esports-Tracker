package com.example.dota2esportstracker.ui.matches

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dota2esportstracker.R
import com.example.dota2esportstracker.data.api.ProMatchDto
import com.example.dota2esportstracker.ui.theme.Dota2EsportsTrackerTheme
import com.example.dota2esportstracker.util.formatDuration
import com.example.dota2esportstracker.util.formatStartTime

/**
 * Match list screen, connected to its [MatchesViewModel].
 *
 * This overload only reads state and forwards events. The actual drawing lives
 * in the stateless overload below, which can be rendered in a @Preview without
 * a ViewModel or a network connection.
 */
@Composable
fun MatchesScreen(
    viewModel: MatchesViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    MatchesScreen(
        uiState = uiState,
        onRefresh = viewModel::refresh,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchesScreen(
    uiState: MatchesUiState,
    onRefresh: () -> Unit,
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
        // The compiler requires every state to be handled here.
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
                    items = uiState.matches,
                    // A stable key keeps scroll position correct across refreshes.
                    key = { match -> match.matchId },
                ) { match ->
                    MatchCard(match = match)
                }
            }
        }
    }
}

@Composable
private fun CenteredBox(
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
private fun MatchCard(
    match: ProMatchDto,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = match.leagueName ?: stringResource(R.string.match_unknown_league),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                TeamName(
                    name = match.radiantName,
                    isWinner = match.radiantWin == true,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${match.radiantScore} – ${match.direScore}",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
                TeamName(
                    name = match.direName,
                    isWinner = match.radiantWin == false,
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
                    text = formatStartTime(match.startTimeEpochSeconds),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = formatDuration(match.durationSeconds),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun TeamName(
    name: String?,
    isWinner: Boolean,
    textAlign: TextAlign,
    modifier: Modifier = Modifier,
) {
    Text(
        // About one pro match in five has no registered team name.
        text = name ?: stringResource(R.string.match_unknown_team),
        style = MaterialTheme.typography.bodyLarge,
        // Bold, coloured and underlined together, so the winner is obvious
        // even for users who cannot distinguish the colour.
        fontWeight = if (isWinner) FontWeight.Bold else FontWeight.Normal,
        textDecoration = if (isWinner) TextDecoration.Underline else null,
        color = if (isWinner) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        textAlign = textAlign,
        modifier = modifier,
    )
}

private val previewMatches = listOf(
    ProMatchDto(
        matchId = 9133527652,
        durationSeconds = 1625,
        startTimeEpochSeconds = 1796934611,
        radiantName = "Kalmychata",
        direName = "Red John",
        leagueName = "EPL Championship 2025-2026",
        radiantScore = 47,
        direScore = 13,
        radiantWin = true,
    ),
    ProMatchDto(
        matchId = 9133527653,
        durationSeconds = 2480,
        startTimeEpochSeconds = 1796924611,
        radiantName = null,
        direName = "Team Spirit",
        leagueName = "Riyadh Masters",
        radiantScore = 21,
        direScore = 38,
        radiantWin = false,
    ),
)

@Preview(showBackground = true)
@Composable
private fun MatchesScreenSuccessPreview() {
    Dota2EsportsTrackerTheme {
        MatchesScreen(uiState = MatchesUiState.Success(previewMatches), onRefresh = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun MatchesScreenErrorPreview() {
    Dota2EsportsTrackerTheme {
        MatchesScreen(
            uiState = MatchesUiState.Error(R.string.error_no_network),
            onRefresh = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MatchesScreenEmptyPreview() {
    Dota2EsportsTrackerTheme {
        MatchesScreen(uiState = MatchesUiState.Empty, onRefresh = {})
    }
}
