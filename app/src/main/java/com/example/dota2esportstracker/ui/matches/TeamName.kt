package com.example.dota2esportstracker.ui.matches

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import com.example.dota2esportstracker.R

/**
 * A team name that marks the winner with weight, colour and an underline at
 * the same time, so the result does not rely on colour perception alone.
 */
@Composable
fun TeamName(
    name: String?,
    isWinner: Boolean,
    textAlign: TextAlign,
    modifier: Modifier = Modifier,
) {
    Text(
        // About one pro game in five has no registered team name.
        text = name ?: stringResource(R.string.match_unknown_team),
        style = MaterialTheme.typography.bodyLarge,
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
