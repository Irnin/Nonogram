package com.lukasz.nonogram.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "levels")
data class LevelEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int? = null,
    val title: String,
    val hints: String,
    val rows: Int,
    val columns: Int,
    val finished: Boolean = false,
    val legacy: Boolean = true,
    var board: String = ""
)