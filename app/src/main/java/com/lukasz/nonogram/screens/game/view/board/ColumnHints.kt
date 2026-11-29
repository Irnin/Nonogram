package com.lukasz.nonogram.screens.game.view.board

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.lukasz.nonogram.NonogramStyle
import com.lukasz.nonogram.screens.game.GameController

@Composable
fun ColumnHints(controller: GameController, number: Int, isLast: Boolean = false) {
    val hints = controller.getColumnHints(number)
    val answers = controller.getColumnAnswers(number)
    val color = NonogramStyle.winColor

    Column(
        modifier = Modifier
            .width(NonogramStyle.cellSize)
            .height(controller.columnHeaderHeight)
            .drawBehind {
                val stroke = 1.dp.toPx()

                // Right Line
                val rightColor = if (isLast || (number + 1) % 5 == 0) color else Color.Black
                drawLine(
                    color = rightColor,
                    start = Offset(size.width - stroke / 2, 0f),
                    end = Offset(size.width - stroke / 2, size.height),
                    strokeWidth = if (rightColor == NonogramStyle.winColor) 3 * stroke else stroke
                )

                // Left Line
                val leftColor = if ((number + 1) % 5 == 1) color else Color.Black
                drawLine(
                    color = leftColor,
                    start = Offset(stroke / 2, 0f),
                    end = Offset(stroke / 2, size.height),
                    strokeWidth = if (leftColor == NonogramStyle.winColor) 2 * stroke else stroke
                )

                // Bottom Line
                drawLine(
                    color = color,
                    start = Offset(0f, size.height - stroke / 2),
                    end = Offset(size.width, size.height - stroke / 2),
                    strokeWidth = stroke
                )

                // TOP Line
                drawLine(
                    color = color,
                    start = Offset(0f, stroke / 2),
                    end = Offset(size.width, stroke / 2),
                    strokeWidth = 2 * stroke
                )
            },
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Hints(hints, answers)
    }
}