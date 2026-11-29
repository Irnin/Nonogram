package com.lukasz.nonogram.screens.game.view.board.fields

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.lukasz.nonogram.NonogramStyle
import com.lukasz.nonogram.screens.game.Fields
import com.lukasz.nonogram.screens.game.GameController

@Composable
fun Field(
    controller: GameController,
    row: Int,
    column: Int,
    field: Fields,
    lastRow: Boolean = false,
    lastColumn: Boolean = false
) {

    Box(
        modifier = Modifier
            .size(NonogramStyle.cellSize)
            .drawWithContent {
                drawContent()

                if (field != Fields.FULL) {
                    val stroke = 1.dp.toPx()
                    val color = NonogramStyle.winColor

                    val bottomColor = if (lastRow || (row + 1) % 5 == 0) color else Color.Black
                    drawLine(
                        color = bottomColor,
                        start = Offset(0f, size.height - stroke / 2),
                        end = Offset(size.width, size.height - stroke / 2),
                        strokeWidth = if (bottomColor == NonogramStyle.winColor) 2 * stroke else stroke
                    )

                    // TOP Line
                    val topColor = if ((row + 1) % 5 == 1) color else Color.Black
                    drawLine(
                        color = topColor,
                        start = Offset(0f, stroke / 2),
                        end = Offset(size.width, stroke / 2),
                        strokeWidth = if (topColor == NonogramStyle.winColor) 2 * stroke else stroke
                    )

                    // Right Line
                    val rightColor = if (lastColumn || (column + 1) % 5 == 0) color else Color.Black
                    drawLine(
                        color = rightColor,
                        start = Offset(size.width - stroke / 2, 0f),
                        end = Offset(size.width - stroke / 2, size.height),
                        strokeWidth = if (rightColor == NonogramStyle.winColor) 3 * stroke else stroke
                    )

                    // Left Line
                    val leftColor = if ((column + 1) % 5 == 1) color else Color.Black
                    drawLine(
                        color = leftColor,
                        start = Offset(stroke / 2, 0f),
                        end = Offset(stroke / 2, size.height),
                        strokeWidth = if (leftColor == NonogramStyle.winColor) 2 * stroke else stroke
                    )
                }


            }
    ) {
        when (field) {
            Fields.FULL -> FullField(controller) {
                controller.doAction(row, column)
            }

            Fields.EMPTY -> EmptyField(controller) {
                controller.doAction(row, column)
            }

            Fields.DOTTED -> DottedField(controller) {
                controller.doAction(row, column)
            }

            Fields.CROSSED -> CrossedField(controller) {
                controller.doAction(row, column)
            }

            Fields.NOT_SELECTED -> EmptyField(controller) {
                controller.doAction(row, column)
            }
        }
    }
}