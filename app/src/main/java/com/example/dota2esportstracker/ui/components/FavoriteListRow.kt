package com.example.dota2esportstracker.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * One saveable row: a title, an optional second line, and the heart.
 *
 * Shared by the favourites lists and the team roster so they stay identical.
 * When [onClick] is given the row itself is tappable as well; the heart stays
 * a separate button either way.
 */
@Composable
fun FavoriteListRow(
    title: String,
    subtitle: String?,
    isFavorite: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val content: @Composable () -> Unit = {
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

    if (onClick == null) {
        Card(modifier = modifier.fillMaxWidth()) { content() }
    } else {
        Card(onClick = onClick, modifier = modifier.fillMaxWidth()) { content() }
    }
}
