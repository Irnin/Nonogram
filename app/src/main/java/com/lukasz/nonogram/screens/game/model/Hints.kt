package com.lukasz.nonogram.screens.game.model

import kotlinx.serialization.Serializable

@Serializable
data class Hints(
    val rows: List<List<Int>>,
    val columns: List<List<Int>>
)