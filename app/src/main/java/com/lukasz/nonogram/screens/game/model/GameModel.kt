package com.lukasz.nonogram.screens.game.model

import androidx.compose.runtime.mutableStateOf
import com.lukasz.nonogram.screens.game.Fields

class GameModel {
    var rows = 5
    var columns = 5

    val rowHeaders = listOf(
        listOf(1, 1),
        listOf(1, 1),
        listOf(10),
        listOf(1, 2, 2),
        listOf(3, 1),
        listOf(1, 1, 1),
        listOf(3, 1),
        listOf(4, 2),
        listOf(10),
        listOf(1, 1)
    )
    val columnHeaders = listOf(
        listOf(7),
        listOf(1, 1, 4),
        listOf(1, 7),
        listOf(3, 2),
        listOf(1, 1),
        listOf(1, 1),
        listOf(2, 1),
        listOf(1, 1, 1),
        listOf(2, 3),
        listOf(7)
    )

    var hints: Hints = Hints(rowHeaders, columnHeaders)

    var board = MutableList(rows) {
        MutableList(columns) {
            mutableStateOf(Fields.EMPTY)
        }
    }

    fun updateBoard(row: Int, column: Int, field: Fields) {
        board[row][column].value = field
    }

    fun calculateRowHeader(row: Int): List<Int> {
        return calculateHeader(columns) { column ->
            board[row][column].value == Fields.FULL
        }
    }

    fun calculateColumnHeader(column: Int): List<Int> {
        return calculateHeader(rows) { row ->
            board[row][column].value == Fields.FULL
        }
    }

    private fun calculateHeader(
        size: Int,
        isFull: (Int) -> Boolean
    ): List<Int> {
        val header = mutableListOf<Int>()
        var counter = 0

        for (index in 0 until size) {
            if (isFull(index)) {
                counter++
            } else if (counter > 0) {
                header.add(counter)
                counter = 0
            }
        }

        if (counter > 0) {
            header.add(counter)
        }

        return header
    }

    fun isSolved(): Boolean {

        val rowsMatch = (0 until rows).all { row ->
            calculateRowHeader(row) == hints.rows[row]
        }

        val columnsMatch = (0 until columns).all { column ->
            calculateColumnHeader(column) == hints.columns[column]
        }

        return rowsMatch && columnsMatch
    }
}