package com.lukasz.nonogram.screens.game.view.board

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.lukasz.nonogram.NonogramStyle
import com.lukasz.nonogram.screens.game.GameController

@Composable
fun CornerBlock(controller: GameController) {

    val rowHeaderWidth = controller.rowHeaderWidth
    val columnHeaderHeight = controller.columnHeaderHeight

    val color = NonogramStyle.winColor

    Box(
        modifier = Modifier
            .width(rowHeaderWidth)
            .height(columnHeaderHeight)
            .drawBehind {
                val stroke = 2.dp.toPx()

                drawLine(
                    color = color,
                    start = Offset(0f, size.height - stroke / 2),
                    end = Offset(size.width, size.height - stroke / 2),
                    strokeWidth = stroke
                )

                drawLine(
                    color = color,
                    start = Offset(size.width - stroke / 2, 0f),
                    end = Offset(size.width - stroke / 2, size.height),
                    strokeWidth = stroke
                )
            }
    )
}