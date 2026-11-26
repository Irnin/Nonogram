package com.lukasz.nonogram.screens.game.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "levels")
data class LevelEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int? = null,
    val title: String,
    val finished: Boolean,
    val hints: String,
    val rows: Int,
    val columns: Int,
    val board: String
)