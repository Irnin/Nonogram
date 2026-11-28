package com.lukasz.nonogram.screens.game.view.board

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.lukasz.nonogram.NonogramStyle
import com.lukasz.nonogram.screens.game.GameController

@Composable
fun ColumnHints(controller: GameController, number: Int) {
    val hints = controller.getColumnHints(number)
    val answers = controller.getColumnAnswers(number)

    Column(
        modifier = Modifier
            .width(NonogramStyle.cellSize)
            .height(controller.columnHeaderHeight)
            .border(1.dp, Color.Black),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Hints(hints, answers)
    }
}