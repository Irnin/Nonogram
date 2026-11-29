package com.lukasz.nonogram.screens.game.view.board

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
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
fun RowHints(controller: GameController, number: Int, isLast: Boolean = false) {

    val hints = controller.getRowHints(number)
    val answers = controller.getRowAnswers(number)

    val color = NonogramStyle.winColor

    Row(
        modifier = Modifier
            .width(controller.rowHeaderWidth)
            .height(NonogramStyle.cellSize)
            .drawBehind {
                val stroke = 1.dp.toPx()

                // Bottom Line
                val bottomColor = if (isLast || (number + 1) % 5 == 0) color else Color.Black
                drawLine(
                    color = bottomColor,
                    start = Offset(0f, size.height - stroke / 2),
                    end = Offset(size.width, size.height - stroke / 2),
                    strokeWidth = if (bottomColor == NonogramStyle.winColor) 2 * stroke else stroke
                )

                // TOP Line
                val topColor = if ((number + 1) % 5 == 1) color else Color.Black
                drawLine(
                    color = topColor,
                    start = Offset(0f, stroke / 2),
                    end = Offset(size.width, stroke / 2),
                    strokeWidth = if (topColor == NonogramStyle.winColor) 2 * stroke else stroke
                )

                // Right Line
                drawLine(
                    color = color,
                    start = Offset(size.width - stroke / 2, 0f),
                    end = Offset(size.width - stroke / 2, size.height),
                    strokeWidth = stroke
                )

                // Left Line
                drawLine(
                    color = color,
                    start = Offset(stroke / 2, 0f),
                    end = Offset(stroke / 2, size.height),
                    strokeWidth = 2 * stroke
                )
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End
    ) {
        Hints(hints, answers)
    }
}