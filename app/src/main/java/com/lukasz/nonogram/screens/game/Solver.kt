package com.lukasz.nonogram.screens.game

import android.util.Log
import com.lukasz.nonogram.screens.game.model.GameModel

class Solver(private val model: GameModel) {
    private val loggerTag = "GameSolver"

    private fun generateCombinations(hints: List<Int>, size: Int): List<List<Boolean>> {
        require(size >= 0) { "Line size cannot be negative: $size" }
        require(hints.all { it >= 0 }) { "Hints must be non-negative: $hints" }
        require(hints.count { it == 0 } == 0 || hints.all { it == 0 }) {
            "Zero is valid only as the sole empty-line hint: $hints"
        }

        val runs = if (hints.isEmpty() || hints.all { it == 0 }) emptyList() else hints
        if (runs.isEmpty()) return listOf(List(size) { false })

        val minimumLength = runs.sum() + runs.size - 1
        if (minimumLength > size) return emptyList()

        val result = mutableListOf<List<Boolean>>()

        fun place(runIndex: Int, earliestStart: Int, line: BooleanArray) {
            if (runIndex == runs.size) {
                result += line.toList()
                return
            }

            val remainingRuns = runs.size - runIndex
            val remainingFilled = runs.drop(runIndex).sum()
            val remainingSeparators = remainingRuns - 1
            val latestStart = size - remainingFilled - remainingSeparators

            for (start in earliestStart..latestStart) {
                val nextLine = line.copyOf()
                for (cell in start until start + runs[runIndex]) nextLine[cell] = true
                place(runIndex + 1, start + runs[runIndex] + 1, nextLine)
            }
        }

        place(0, 0, BooleanArray(size))
        return result
    }

    fun solve(): Boolean {
        val hints = model.hints
        val rows = hints.rows
        val columns = hints.columns

        Log.i(loggerTag, "Solving ${model.rows}x${model.columns} board")

        val rowCandidates: List<List<List<Boolean>>>
        val columnCandidates: List<List<List<Boolean>>>

        try {
            rowCandidates = rows.mapIndexed { index, clue ->
                generateCombinations(clue, model.columns).also {
                    Log.d(loggerTag, "Row ${index + 1}: clues=$clue, candidates=${it.size}")
                }
            }
            columnCandidates = columns.mapIndexed { index, clue ->
                generateCombinations(clue, model.rows).also {
                    Log.d(loggerTag, "Column ${index + 1}: clues=$clue, candidates=${it.size}")
                }
            }
        } catch (exception: IllegalArgumentException) {
            Log.e(loggerTag, "Invalid puzzle clues: ${exception.message}", exception)
            return false
        }

        if (rowCandidates.any { it.isEmpty() } || columnCandidates.any { it.isEmpty() }) {
            Log.w(loggerTag, "Puzzle has a line with no valid arrangements")
            return false
        }

        val selectedRows = ArrayList<List<Boolean>>(model.rows)
        var visitedNodes = 0L

        fun search(row: Int): Boolean {
            if (row == model.rows) return true

            for (candidate in rowCandidates[row]) {
                visitedNodes++
                selectedRows.add(candidate)

                val columnsRemainPossible = (0 until model.columns).all { column ->
                    columnCandidates[column].any { option ->
                        (0..row).all { previousRow ->
                            option[previousRow] == selectedRows[previousRow][column]
                        }
                    }
                }

                if (columnsRemainPossible && search(row + 1)) return true
                selectedRows.removeAt(selectedRows.lastIndex)
            }
            return false
        }

        if (!search(0)) {
            Log.w(loggerTag, "No solution found after $visitedNodes search nodes")
            return false
        }

        for (row in 0 until model.rows) {
            for (column in 0 until model.columns) {
                model.board[row][column].value =
                    if (selectedRows[row][column]) Fields.FULL else Fields.EMPTY
            }
        }

        Log.i(loggerTag, "Solution found after $visitedNodes search nodes")
        return true
    }
}
