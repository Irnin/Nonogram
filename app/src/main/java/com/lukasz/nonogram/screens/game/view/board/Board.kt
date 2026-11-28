package com.lukasz.nonogram.screens.game.view.board

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.dp
import com.lukasz.nonogram.NonogramStyle
import com.lukasz.nonogram.screens.game.Fields
import com.lukasz.nonogram.screens.game.GameController
import com.lukasz.nonogram.screens.game.view.board.fields.CrossedField
import com.lukasz.nonogram.screens.game.view.board.fields.DottedField
import com.lukasz.nonogram.screens.game.view.board.fields.EmptyField
import com.lukasz.nonogram.screens.game.view.board.fields.Field
import com.lukasz.nonogram.screens.game.view.board.fields.FullField
import com.lukasz.nonogram.screens.game.view.board.toolbar.Toolbar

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
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(0.5f, 4f)
                        offsetX += pan.x
                        offsetY += pan.y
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
                        board[0].indices.forEach { column -> ColumnHeader(controller, column) }
                    }

                    board.forEachIndexed { rowIndex, row ->
                        Row {
                            RowHeader(controller, rowIndex)
                            row.forEachIndexed { columnIndex, field ->
                                Field(controller, rowIndex, columnIndex, field)
                            }
                        }
                    }
                }
            }
        }

        Toolbar(controller)
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun BoardPreview() {
    Board(controller = GameController())
}
