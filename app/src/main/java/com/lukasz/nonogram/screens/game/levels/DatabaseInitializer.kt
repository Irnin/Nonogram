package com.lukasz.nonogram.screens.game.levels

import android.content.Context
import androidx.room.Room
import com.lukasz.nonogram.database.LevelDatabase
import com.lukasz.nonogram.database.LevelEntity
import com.lukasz.nonogram.screens.game.Fields
import com.lukasz.nonogram.screens.game.model.Hints
import kotlinx.serialization.json.Json

class DatabaseInitializer {
    var database: LevelDatabase

    constructor(applicationContext: Context) {
        this.database = Room.databaseBuilder(
            applicationContext,
            LevelDatabase::class.java,
            "levels.db"
        ).build()
    }

    suspend fun insertLevels() {
        insertLevel(levelTrident())
        insertLevel(levelTv())
        insertLevel(levelDuck())
    }

    suspend fun insertLevel(level: LevelEntity) {
        database.dao.insertStarterLevelIfEmpty(level)
    }

    fun generateLevel(
        title: String,
        rowHeaders: List<List<Int>>,
        columnHeaders: List<List<Int>>
    ): LevelEntity {
        val hints = Hints(rowHeaders, columnHeaders)

        val board = createEmptyBoard(rowHeaders.size, columnHeaders.size)

        return LevelEntity(
            title = title,
            hints = Json.encodeToString(hints),
            rows = rowHeaders.size,
            columns = columnHeaders.size,
            board = board
        )
    }

    fun levelTrident(): LevelEntity {
        val rowHeaders = listOf(
            listOf(1, 1, 1),
            listOf(1, 1, 1),
            listOf(1, 1, 1),
            listOf(3),
            listOf(1)
        )
        val columnHeaders = listOf(
            listOf(3),
            listOf(1),
            listOf(5),
            listOf(1),
            listOf(3)
        )

        return generateLevel("Trident", rowHeaders, columnHeaders)
    }

    fun levelDuck(): LevelEntity {
        val rowHeaders = listOf(
            listOf(3),
            listOf(2, 1),
            listOf(3, 2),
            listOf(2, 2),
            listOf(6),
            listOf(1, 5),
            listOf(6),
            listOf(1),
            listOf(2)
        )
        val columnHeaders = listOf(
            listOf(1, 2),
            listOf(3, 1),
            listOf(1, 5),
            listOf(7, 1),
            listOf(5),
            listOf(3),
            listOf(4),
            listOf(3)
        )

        return generateLevel("Duck", rowHeaders, columnHeaders)
    }

    fun levelTv(): LevelEntity {
        val rowHeaders = listOf(
            listOf(1, 1),
            listOf(1, 1),
            listOf(10),
            listOf(1, 2, 2),
            listOf(3, 1),
            listOf(1, 1, 1),
            listOf(3, 1),
            listOf(4, 2),
            listOf(10),
            listOf(1, 1)
        )
        val columnHeaders = listOf(
            listOf(7),
            listOf(1, 1, 4),
            listOf(1, 7),
            listOf(3, 2),
            listOf(1, 1),
            listOf(1, 1),
            listOf(2, 1),
            listOf(1, 1, 1),
            listOf(2, 3),
            listOf(7)
        )

        return generateLevel("TV", rowHeaders, columnHeaders)
    }

    fun createEmptyBoard(rows: Int, columns: Int): String {
        val board = List(rows) {
            List(columns) { Fields.EMPTY }
        }

        return Json.encodeToString(board)
    }
}