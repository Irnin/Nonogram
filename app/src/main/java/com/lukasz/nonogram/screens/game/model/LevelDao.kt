package com.lukasz.nonogram.screens.game.model

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LevelDao {

    @Upsert
    suspend fun insertLevel(level: LevelEntity)

    @Delete
    suspend fun deleteLevel(level: LevelEntity): Int

    @Query("SELECT * FROM levels")
    fun getLevels(): Flow<List<LevelEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM levels LIMIT 1)")
    suspend fun hasAnyLevel(): Boolean
}