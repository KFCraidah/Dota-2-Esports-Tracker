package com.example.dota2esportstracker.ui.live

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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import com.example.dota2esportstracker.R
import com.example.dota2esportstracker.data.repository.LiveMatch
import com.example.dota2esportstracker.notifications.StreamLinks
import com.example.dota2esportstracker.ui.components.CenteredBox
import com.example.dota2esportstracker.ui.components.FavoriteToggle
import com.example.dota2esportstracker.ui.theme.Dota2EsportsTrackerTheme
import com.example.dota2esportstracker.util.formatDuration
import com.example.dota2esportstracker.util.formatThousands
import kotlin.math.abs

/**
 * How often the screen fetches again on its own.
 *
 * The games themselves reach OpenDota on the tournament's own broadcast delay
 * (the "15 min delay" on each card), so there is nothing to gain from asking
 * more often than this. OpenDota allows 60 requests a minute and about 3000 a
 * day, and this only runs while the screen is actually in front of the user.
 */
private const val AUTO_REFRESH_MILLIS = 30_000L

/** Tournament games being played right now, favourites first. */
@Composable
fun LiveScreen(
    viewModel: LiveViewModel,
    onToggleFavorite: (Long, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val favoriteTeamIds by viewModel.favoriteTeamIds.collectAsStateWithLifecycle()

    AutoRefresh(onRefresh = viewModel::autoRefresh)

    LiveScreen(
        uiState = uiState,
        favoriteTeamIds = favoriteTeamIds,
        onRefresh = viewModel::refresh,
        onToggleFavorite = onToggleFavorite,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveScreen(
    uiState: LiveUiState,
    favoriteTeamIds: Set<Long>,
    onRefresh: () -> Unit,
    onToggleFavorite: (Long, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = stringResource(R.string.live_title))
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
            LiveUiState.Loading -> CenteredBox(innerPadding) {
                CircularProgressIndicator()
            }

            LiveUiState.Empty -> CenteredBox(innerPadding) {
                Text(
                    text = stringResource(R.string.live_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
            }

            is LiveUiState.Error -> CenteredBox(innerPadding) {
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

            is LiveUiState.Success -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding() + 12.dp,
                    bottom = innerPadding.calculateBottomPadding() + 12.dp,
                    start = 16.dp,
                    end = 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(items = uiState.matches, key = { it.matchId }) { match ->
                    LiveMatchCard(
                        match = match,
                        favoriteTeamIds = favoriteTeamIds,
                        onToggleFavorite = onToggleFavorite,
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveMatchCard(
    match: LiveMatch,
    favoriteTeamIds: Set<Long>,
    onToggleFavorite: (Long, String) -> Unit,
) {
    val unknownTeam = stringResource(R.string.match_unknown_team)

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(
                        R.string.live_clock,
                        formatDuration(match.gameTimeSeconds),
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(
                        R.string.live_spectators,
                        formatThousands(match.spectators),
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                LiveTeamStar(
                    teamId = match.radiantTeamId,
                    name = match.radiantName,
                    favoriteTeamIds = favoriteTeamIds,
                    onToggleFavorite = onToggleFavorite,
                )
                Text(
                    text = match.radiantName ?: unknownTeam,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${match.radiantScore} – ${match.direScore}",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
                Text(
                    text = match.direName ?: unknownTeam,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f),
                )
                LiveTeamStar(
                    teamId = match.direTeamId,
                    name = match.direName,
                    favoriteTeamIds = favoriteTeamIds,
                    onToggleFavorite = onToggleFavorite,
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val leader = match.leadingTeamName
                Text(
                    text = if (leader == null) {
                        stringResource(R.string.live_lead_even)
                    } else {
                        stringResource(
                            R.string.live_lead,
                            leader,
                            formatThousands(abs(match.radiantLead)),
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (match.delaySeconds > 0) {
                    Text(
                        text = stringResource(
                            R.string.live_delay,
                            match.delaySeconds / 60,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            WatchButton(match = match)
        }
    }
}

/**
 * Opens the tournament's stream.
 *
 * With a single channel the button opens it straight away. Organisers that
 * run several channels in parallel get a menu instead, because nothing in the
 * data says which of them is showing this particular game.
 */
@Composable
private fun WatchButton(match: LiveMatch) {
    val uriHandler = LocalUriHandler.current
    val channels = StreamLinks.channelsFor(match.leagueId, match.leagueName)
    var menuOpen by remember { mutableStateOf(false) }

    Box {
        TextButton(
            onClick = {
                if (channels.size == 1) {
                    uriHandler.openUri(channels.single().url)
                } else {
                    menuOpen = true
                }
            },
        ) {
            Text(text = stringResource(R.string.live_watch))
        }

        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            channels.forEach { channel ->
                DropdownMenuItem(
                    text = { Text(channel.label) },
                    onClick = {
                        menuOpen = false
                        uriHandler.openUri(channel.url)
                    },
                )
            }
        }
    }
}

/**
 * Keeps the screen up to date without the user tapping anything.
 *
 * `repeatOnLifecycle` is what makes this safe: the loop is cancelled when the
 * app goes to the background and started again when it returns, so a phone in
 * a pocket never polls OpenDota. Leaving the Live tab removes this composable
 * from the screen, which cancels the effect as well.
 */
@Composable
private fun AutoRefresh(onRefresh: () -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                // The first load already happened in the ViewModel, so wait
                // before asking again.
                delay(AUTO_REFRESH_MILLIS)
                onRefresh()
            }
        }
    }
}

/** A team with no registered id cannot be saved, so no heart is drawn. */
@Composable
private fun LiveTeamStar(
    teamId: Long?,
    name: String?,
    favoriteTeamIds: Set<Long>,
    onToggleFavorite: (Long, String) -> Unit,
) {
    if (teamId == null || name == null) return

    FavoriteToggle(
        isFavorite = favoriteTeamIds.contains(teamId),
        onClick = { onToggleFavorite(teamId, name) },
        compact = true,
    )
}

private val previewMatches = listOf(
    LiveMatch(
        matchId = 9135075814,
        leagueId = 20635,
        radiantName = "Team Spirit",
        direName = "LGD Gaming",
        radiantTeamId = 7119388,
        direTeamId = 15,
        radiantScore = 39,
        direScore = 39,
        radiantLead = 2450,
        gameTimeSeconds = 3692,
        spectators = 822,
        delaySeconds = 900,
        // One channel: tapping Watch opens it straight away.
        leagueName = "DreamLeague Season 30",
    ),
    LiveMatch(
        matchId = 9134937879,
        leagueId = 19944,
        radiantName = "Kalmychata",
        direName = "Inner Circle x Insanity",
        radiantTeamId = 10370704,
        direTeamId = 10251974,
        radiantScore = 40,
        direScore = 12,
        radiantLead = 23150,
        gameTimeSeconds = 1924,
        spectators = 353,
        delaySeconds = 900,
        // Two parallel channels: tapping Watch opens a menu.
        leagueName = "EPL Masters 2026",
    ),
)

@Preview(showBackground = true)
@Composable
private fun LiveScreenPreview() {
    Dota2EsportsTrackerTheme {
        LiveScreen(
            uiState = LiveUiState.Success(previewMatches),
            favoriteTeamIds = setOf(7119388L),
            onRefresh = {},
            onToggleFavorite = { _, _ -> },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LiveScreenEmptyPreview() {
    Dota2EsportsTrackerTheme {
        LiveScreen(
            uiState = LiveUiState.Empty,
            favoriteTeamIds = emptySet(),
            onRefresh = {},
            onToggleFavorite = { _, _ -> },
        )
    }
}
