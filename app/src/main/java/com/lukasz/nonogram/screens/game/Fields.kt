package com.lukasz.nonogram.screens.game

import kotlinx.serialization.Serializable

@Serializable
enum class Fields {
    EMPTY,
    FULL,
    CROSSED,
    DOTTED,
    NOT_SELECTED


}