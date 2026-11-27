package com.lukasz.nonogram.screens.game.levels

data class LevelCategory(
    val rowSize: Int,
    val columnsSize: Int,
    val finishedCount: Int,
    val totalCount: Int
)