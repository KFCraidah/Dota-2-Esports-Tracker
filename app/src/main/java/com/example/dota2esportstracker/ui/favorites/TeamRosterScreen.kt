package com.example.dota2esportstracker.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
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
import com.example.dota2esportstracker.data.repository.ProPlayer
import com.example.dota2esportstracker.ui.components.CenteredBox
import com.example.dota2esportstracker.ui.components.FavoriteListRow
import com.example.dota2esportstracker.ui.theme.Dota2EsportsTrackerTheme
import com.example.dota2esportstracker.util.formatDate

/** The current players of one team, each savable as a favourite player. */
@Composable
fun TeamRosterScreen(
    viewModel: TeamRosterViewModel,
    teamName: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val favoritePlayerIds by viewModel.favoritePlayerIds.collectAsStateWithLifecycle()

    TeamRosterScreen(
        uiState = uiState,
        teamName = teamName,
        favoritePlayerIds = favoritePlayerIds,
        onBack = onBack,
        onTogglePlayer = viewModel::toggleFavoritePlayer,
        onRetry = viewModel::refresh,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamRosterScreen(
    uiState: TeamRosterUiState,
    teamName: String,
    favoritePlayerIds: Set<Long>,
    onBack: () -> Unit,
    onTogglePlayer: (ProPlayer) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
                        Text(text = teamName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = stringResource(R.string.roster_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        when (uiState) {
            TeamRosterUiState.Loading -> CenteredBox(innerPadding) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.favorites_loading_players),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            TeamRosterUiState.Empty -> CenteredBox(innerPadding) {
                Text(
                    text = stringResource(R.string.roster_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
            }

            is TeamRosterUiState.Error -> CenteredBox(innerPadding) {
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

            is TeamRosterUiState.Success -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding() + 12.dp,
                    bottom = innerPadding.calculateBottomPadding() + 12.dp,
                    start = 16.dp,
                    end = 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items = uiState.players, key = { it.accountId }) { player ->
                    FavoriteListRow(
                        title = player.name,
                        // Every row says when that player last played, which
                        // is the only way to tell the current five from the
                        // leftovers OpenDota never removed.
                        subtitle = lastPlayedText(player),
                        isFavorite = favoritePlayerIds.contains(player.accountId),
                        onToggle = { onTogglePlayer(player) },
                    )
                }
            }
        }
    }
}

/**
 * When this player last played a professional match.
 *
 * OpenDota lists whoever it once associated with the team, so this list is
 * regularly three names or eight rather than the five a Dota team fields, and
 * a coach can appear among the players. The app cannot correct that, but the
 * date makes it readable: the current line-up played days ago, the leftovers
 * years ago.
 */
@Composable
private fun lastPlayedText(player: ProPlayer): String {
    val lastMatch = player.lastProMatchEpochSeconds
        ?: return stringResource(R.string.roster_never_played)
    return stringResource(R.string.roster_last_played, formatDate(lastMatch))
}

/** Four players from the same recent game, and one who left years ago. */
private val previewRecentMatch = System.currentTimeMillis() / 1000 - 2 * 24 * 60 * 60

private val previewRoster = listOf(
    ProPlayer(1, "Collapse", 7119388, "Team Spirit", previewRecentMatch),
    ProPlayer(2, "Larl", 7119388, "Team Spirit", previewRecentMatch),
    ProPlayer(3, "Miposhka", 7119388, "Team Spirit", previewRecentMatch),
    ProPlayer(4, "Yatoro", 7119388, "Team Spirit", previewRecentMatch),
    ProPlayer(5, "Mira", 7119388, "Team Spirit", 1_690_000_000),
)

@Preview(showBackground = true)
@Composable
private fun TeamRosterScreenPreview() {
    Dota2EsportsTrackerTheme {
        TeamRosterScreen(
            uiState = TeamRosterUiState.Success(previewRoster),
            teamName = "Team Spirit",
            favoritePlayerIds = setOf(5L),
            onBack = {},
            onTogglePlayer = {},
            onRetry = {},
        )
    }
}
