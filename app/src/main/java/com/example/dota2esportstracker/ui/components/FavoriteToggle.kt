package com.example.dota2esportstracker.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.dota2esportstracker.R

private val COMPACT_BUTTON_SIZE = 32.dp
private val COMPACT_ICON_SIZE = 20.dp

/**
 * Toggle for saving a team. Filled when the team is saved, outlined when it is
 * not.
 *
 * A heart is used rather than a star because the icon set bundled with the app
 * only has a filled star; its outlined variant looks identical, which would
 * leave the two states indistinguishable.
 *
 * [compact] shrinks it for use inside a match card, where the full 48 dp touch
 * target would push the team names around.
 */
@Composable
fun FavoriteToggle(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    IconButton(
        onClick = onClick,
        modifier = if (compact) modifier.size(COMPACT_BUTTON_SIZE) else modifier,
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = stringResource(
                if (isFavorite) R.string.favorites_remove else R.string.favorites_add
            ),
            tint = if (isFavorite) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = if (compact) Modifier.size(COMPACT_ICON_SIZE) else Modifier,
        )
    }
}
