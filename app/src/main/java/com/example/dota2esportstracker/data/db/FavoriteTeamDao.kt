package com.example.dota2esportstracker.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object: the methods the app uses to read and write the favourite
 * teams table. Room writes the implementation at build time.
 *
 * The read methods return a [Flow], so the UI is updated automatically whenever
 * the table changes; there is no need to reload anything by hand.
 */
@Dao
interface FavoriteTeamDao {

    @Query("SELECT * FROM favorite_teams ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<FavoriteTeamEntity>>

    @Query("SELECT teamId FROM favorite_teams")
    fun observeIds(): Flow<List<Long>>

    /** Adding a team that is already a favourite simply overwrites the row. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(team: FavoriteTeamEntity)

    @Query("DELETE FROM favorite_teams WHERE teamId = :teamId")
    suspend fun delete(teamId: Long)
}
