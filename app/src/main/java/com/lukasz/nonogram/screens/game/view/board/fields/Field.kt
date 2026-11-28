package com.lukasz.nonogram.screens.game.view.board.fields

import androidx.compose.runtime.Composable
import com.lukasz.nonogram.screens.game.Fields
import com.lukasz.nonogram.screens.game.GameController

@Composable
fun Field(controller: GameController, row: Int, column: Int, field: Fields) {

    when (field) {
        Fields.FULL -> {
            FullField(controller.cellSize) {
                controller.doAction(row, column)
            }
        }

        Fields.EMPTY -> {
            EmptyField(controller.cellSize) {
                controller.doAction(row, column)
            }
        }

        Fields.DOTTED -> {
            DottedField(controller.cellSize) {
                controller.doAction(row, column)
            }
        }

        Fields.CROSSED -> {
            CrossedField(controller.cellSize) {
                controller.doAction(row, column)
            }
        }
    }
}