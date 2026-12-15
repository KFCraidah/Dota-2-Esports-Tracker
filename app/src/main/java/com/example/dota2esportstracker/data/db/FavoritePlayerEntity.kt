package com.example.dota2esportstracker.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One favourite player, stored on the device.
 *
 * [lastKnownTeamId] and [lastKnownTeamName] record which team the player was in
 * when the row was last written. Week 2's "team change" notification works by
 * comparing those to the team OpenDota reports now.
 *
 * [lastProMatchEpochSeconds] is stored for the same reason the team is: the
 * saved list is shown without fetching the 5800 player list first, so anything
 * the row cannot answer for itself would be missing from the screen. Null
 * means not known rather than never played.
 */
@Entity(tableName = "favorite_players")
data class FavoritePlayerEntity(
    @PrimaryKey val accountId: Long,
    val name: String,
    val lastKnownTeamId: Long? = null,
    val lastKnownTeamName: String? = null,
    val lastProMatchEpochSeconds: Long? = null,
)
