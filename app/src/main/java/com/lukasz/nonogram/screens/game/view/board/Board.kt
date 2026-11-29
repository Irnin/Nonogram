package com.lukasz.nonogram.screens.game.view.board

import android.annotation.SuppressLint
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import com.lukasz.nonogram.screens.game.GameController
import com.lukasz.nonogram.screens.game.InteractionMode
import com.lukasz.nonogram.screens.game.view.board.fields.Field
import com.lukasz.nonogram.screens.game.view.board.toolbar.ToolBar

@Composable
fun Board(controller: GameController, onBack: () -> Unit = {}) {
    val board = controller.getBoard()

    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Column(modifier = Modifier.fillMaxSize()) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(controller.interactionMode) {

                    if(controller.interactionMode == InteractionMode.MOVE) {
                        detectTransformGestures { centroid, pan, zoom, rotation ->
                            scale = (scale * zoom).coerceIn(0.5f, 4f)
                            offsetX += pan.x
                            offsetY += pan.y
                        }
                    }

                },
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offsetX
                    translationY = offsetY
                }
            ) {

                if (board.isNotEmpty()) {
                    Row {
                        CornerBlock(controller)
                        board[0].indices.forEach { column ->
                            val lastColumn = column + 1 == board[0].size

                            ColumnHints(controller, column, lastColumn)
                        }
                    }

                    board.forEachIndexed { rowIndex, row ->
                        Row {
                            val lastRow = (rowIndex + 1) == board.size


                            RowHints(controller, rowIndex, lastRow)

                            row.forEachIndexed { columnIndex, field ->
                                val lastColumn = (columnIndex + 1) == board[0].size

                                Field(controller, rowIndex, columnIndex, field, lastRow, lastColumn)
                            }
                        }
                    }
                }
            }
        }

        ToolBar(controller)
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun BoardPreview() {
    Board(controller = GameController())
}
