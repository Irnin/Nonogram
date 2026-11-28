package com.lukasz.nonogram.screens.game.view.board.toolbar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lukasz.nonogram.NonogramStyle
import com.lukasz.nonogram.screens.game.Fields
import com.lukasz.nonogram.screens.game.GameController
import com.lukasz.nonogram.screens.game.view.board.fields.CrossedField
import com.lukasz.nonogram.screens.game.view.board.fields.DottedField
import com.lukasz.nonogram.screens.game.view.board.fields.EmptyField
import com.lukasz.nonogram.screens.game.view.board.fields.FullField

@Composable
fun ToolBar(controller: GameController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(NonogramStyle.toolbarBackground)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {

        if (controller.isSolved) {
            ToolOption(selected = true) {
                RestartTool() {
                    controller.restartLevel()
                }
            }

        } else {
            ToolOption(controller.currentTool == Fields.EMPTY) {
                EmptyField() {
                    controller.currentTool = Fields.EMPTY
                }
            }

            ToolOption(controller.currentTool == Fields.FULL) {
                FullField() {
                    controller.currentTool = Fields.FULL
                }
            }

            ToolOption(controller.currentTool == Fields.CROSSED) {
                CrossedField() {
                    controller.currentTool = Fields.CROSSED
                }
            }

            ToolOption(controller.currentTool == Fields.DOTTED) {
                DottedField() {
                    controller.currentTool = Fields.DOTTED
                }
            }
        }

    }
}