package com.lukasz.nonogram.screens.game.view.board

import android.annotation.SuppressLint
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import com.lukasz.nonogram.NonogramStyle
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
                .pointerInput(
                    controller.interactionMode,
                    board.size,
                    board.firstOrNull()?.size
                ) {
                    when (controller.interactionMode) {
                        InteractionMode.MOVE -> {
                            detectTransformGestures { _, pan, zoom, _ ->
                                scale = (scale * zoom).coerceIn(0.5f, 4f)
                                offsetX += pan.x
                                offsetY += pan.y
                            }
                        }

                        InteractionMode.DRAW -> {
                            val cellSizePx = NonogramStyle.cellSize.toPx()
                            val rowHeaderWidthPx = controller.rowHeaderWidth.toPx()
                            val columnHeaderHeightPx = controller.columnHeaderHeight.toPx()

                            val boardWidthPx =
                                rowHeaderWidthPx + board[0].size * cellSizePx

                            val boardHeightPx =
                                columnHeaderHeightPx + board.size * cellSizePx

                            val visited = mutableSetOf<Pair<Int, Int>>()
                            var lastDraggedCell: Pair<Int, Int>? = null
                            var eraseDuringDrag = false

                            fun cellAt(touch: Offset): Pair<Int, Int>? {
                                val boardX = (touch.x - size.width / 2f - offsetX) / scale +
                                        boardWidthPx / 2f
                                val boardY = (touch.y - size.height / 2f - offsetY) / scale +
                                        boardHeightPx / 2f

                                if (boardX < rowHeaderWidthPx || boardY < columnHeaderHeightPx) {
                                    return null
                                }

                                val column = ((boardX - rowHeaderWidthPx) / cellSizePx).toInt()
                                val row = ((boardY - columnHeaderHeightPx) / cellSizePx).toInt()

                                return if (row in board.indices && column in board[row].indices) {
                                    row to column
                                } else {
                                    null
                                }
                            }

                            fun drawDraggedCell(cell: Pair<Int, Int>?) {
                                if (cell == null) return

                                val previous = lastDraggedCell ?: cell
                                val rowDistance = cell.first - previous.first
                                val columnDistance = cell.second - previous.second
                                val steps = maxOf(
                                    kotlin.math.abs(rowDistance),
                                    kotlin.math.abs(columnDistance)
                                )

                                for (step in 0..steps) {
                                    val row = previous.first + rowDistance * step / maxOf(steps, 1)
                                    val column = previous.second + columnDistance * step / maxOf(steps, 1)
                                    val segmentCell = row to column

                                    if (visited.add(segmentCell)) {
                                        controller.doDragAction(row, column, eraseDuringDrag)
                                    }
                                }

                                lastDraggedCell = cell
                            }

                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val startPosition = down.position
                                val startCell = cellAt(startPosition)
                                lastDraggedCell = null
                                eraseDuringDrag = false
                                var isDragging = false
                                var lockedToRow: Int? = null
                                var lockedToColumn: Int? = null

                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Main)
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                        ?: break

                                    if (!change.pressed) {
                                        if (!isDragging) {
                                            // Tap on board
                                            startCell?.let { (row, column) ->
                                                controller.doAction(row, column)
                                            }
                                        }
                                        break
                                    }


                                    val delta = change.position - startPosition
                                    if (!isDragging && delta.getDistance() > viewConfiguration.touchSlop) {
                                        isDragging = true
                                        val horizontal = kotlin.math.abs(delta.x) >= kotlin.math.abs(delta.y)
                                        lockedToRow = if (horizontal) startCell?.first else null
                                        lockedToColumn = if (horizontal) null else startCell?.second

                                        eraseDuringDrag = startCell?.let { (row, column) ->
                                            controller.isSelectedForAction(row, column)
                                        } ?: false
                                        drawDraggedCell(startCell)
                                    }

                                    if (isDragging) {
                                        change.consume()
                                        val currentCell = cellAt(change.position)
                                        val constrainedCell = when {
                                            currentCell == null -> null
                                            lockedToRow != null -> lockedToRow to currentCell.second
                                            lockedToColumn != null -> currentCell.first to lockedToColumn!!
                                            else -> null
                                        }
                                        drawDraggedCell(constrainedCell)
                                    }
                                }

                                visited.clear()
                                lastDraggedCell = null
                            }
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
