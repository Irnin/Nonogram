package com.lukasz.nonogram.screens.game.view.board

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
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
fun RowHints(controller: GameController, number: Int) {

    val hints = controller.getRowHints(number)
    val answers = controller.getRowAnswers(number)

    Row(
        modifier = Modifier
            .width(controller.rowHeaderWidth)
            .height(NonogramStyle.cellSize)
            .border(1.dp, Color.Black),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End
    ) {
        Hints(hints, answers)
    }
}