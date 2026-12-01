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
import com.lukasz.nonogram.screens.game.InteractionMode
import com.lukasz.nonogram.screens.game.view.board.fields.CrossedField
import com.lukasz.nonogram.screens.game.view.board.fields.DottedField
import com.lukasz.nonogram.screens.game.view.board.fields.EmptyField
import com.lukasz.nonogram.screens.game.view.board.fields.FullField
import com.lukasz.nonogram.screens.game.view.board.toolbar.tools.DrawTool
import com.lukasz.nonogram.screens.game.view.board.toolbar.tools.MoveTool
import com.lukasz.nonogram.screens.game.view.board.toolbar.tools.SolveTool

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
        val interactionMode = controller.interactionMode
        val fieldType = controller.selectedFieldType

        if (controller.isSolved) {
            ToolOption(selected = true) {
                RestartTool() {
                    controller.restartLevel()
                }
            }

        } else {
            ToolOption(fieldType == Fields.EMPTY) {
                EmptyField(controller, false) {
                    controller.selectedFieldType = Fields.EMPTY
                    controller.interactionMode = InteractionMode.DRAW
                }
            }

            ToolOption(fieldType == Fields.FULL) {
                FullField(controller, false) {
                    controller.selectedFieldType = Fields.FULL
                    controller.interactionMode = InteractionMode.DRAW
                }
            }

            ToolOption(fieldType == Fields.CROSSED) {
                CrossedField(controller, false) {
                    controller.selectedFieldType = Fields.CROSSED
                    controller.interactionMode = InteractionMode.DRAW
                }
            }

            ToolOption(fieldType == Fields.DOTTED) {
                DottedField(controller, false) {
                    controller.selectedFieldType = Fields.DOTTED
                    controller.interactionMode = InteractionMode.DRAW
                }
            }

            VDivider()

            ToolOption(interactionMode == InteractionMode.DRAW) {
                DrawTool { controller.interactionMode = InteractionMode.DRAW }
            }

            ToolOption(interactionMode == InteractionMode.MOVE) {
                MoveTool { controller.interactionMode = InteractionMode.MOVE }
            }

            VDivider()

            ToolOption(false) {
                SolveTool() {
                    controller.solve()
                }
            }
        }

    }
}