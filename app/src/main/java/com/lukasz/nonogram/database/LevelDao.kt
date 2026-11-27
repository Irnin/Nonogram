package com.lukasz.nonogram.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.lukasz.nonogram.screens.game.levels.LevelCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface LevelDao {

    @Upsert
    suspend fun insertLevel(level: LevelEntity)

    @Delete
    suspend fun deleteLevel(level: LevelEntity): Int

    @Query("SELECT * FROM levels")
    fun getLevels(): Flow<List<LevelEntity>>

    @Query("SELECT * FROM levels WHERE title = :title AND legacy = 1 LIMIT 1")
    suspend fun getLevelWithTitle(title: String): LevelEntity?

    @Query(
        """
    SELECT
        `rows` AS rowSize,
        `columns` AS columnsSize,
        SUM(CASE WHEN finished = 1 THEN 1 ELSE 0 END) AS finishedCount,
        COUNT(*) AS totalCount
    FROM levels
    GROUP BY `rows`, `columns`
    ORDER BY rowSize, columnsSize
    """
    )
    fun getCategories(): Flow<List<LevelCategory>>

    @Query(
        """
    SELECT
        `rows` AS rowSize,
        `columns` AS columnsSize,
        SUM(CASE WHEN finished = 1 THEN 1 ELSE 0 END) AS finishedCount,
        COUNT(*) AS totalCount
    FROM levels
    WHERE `rows` = :rows AND `columns` = :columns
"""
    )
    fun getStats(rows: Int, columns: Int): Flow<LevelCategory>

    @Query("SELECT * FROM levels WHERE `rows` = :rows AND `columns` = :columns")
    fun getLevelsByCategories(rows: Int, columns: Int): Flow<List<LevelEntity>>


    suspend fun insertStarterLevelIfEmpty(entity: LevelEntity) {

        if (getLevelWithTitle(entity.title) != null) {
            return
        }

        insertLevel(entity)
    }
}