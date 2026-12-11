package com.example.dota2esportstracker.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Read and write access to the favourite players table. */
@Dao
interface FavoritePlayerDao {

    @Query("SELECT * FROM favorite_players ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<FavoritePlayerEntity>>

    @Query("SELECT accountId FROM favorite_players")
    fun observeIds(): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(player: FavoritePlayerEntity)

    @Query("DELETE FROM favorite_players WHERE accountId = :accountId")
    suspend fun delete(accountId: Long)
}
