package com.lukasz.nonogram.screens.game.view.board

import androidx.compose.runtime.Composable

@Composable
fun Hints(hints: List<Int>, answers: List<Int>) {

    hints.forEachIndexed { index, hint ->
        val answer = answers.getOrNull(index)
        val isCorrect = answer == hint
        val isMistake = answers.size > hints.size || (answer != null && answer > hint)

        HeaderField(
            number = hint,
            isCorrect = isCorrect,
            isMistake = isMistake
        )
    }
}