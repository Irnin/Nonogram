package com.lukasz.nonogram.screens.game

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukasz.nonogram.database.LevelDatabase
import com.lukasz.nonogram.database.LevelEntity
import com.lukasz.nonogram.screens.game.model.GameModel
import com.lukasz.nonogram.screens.game.model.Hints
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class GameController() : ViewModel() {

    val cellSize = 40.dp
    val rowHeaderWidth = 80.dp
    val columnHeaderHeight = 80.dp

    var currentTool by mutableStateOf(Fields.DOTTED)

    lateinit var database: LevelDatabase

    lateinit var level: LevelEntity
        private set

    var isSolved by mutableStateOf(false)
        private set

    private val model = GameModel()

    fun setLevel(level: LevelEntity) {

        this.level = level
        val hints = Json.decodeFromString<Hints>(level.hints)

        model.hints = hints
        model.rows = hints.rows.size
        model.columns = hints.columns.size
        model.board = loadBoard(level)

        isSolved = level.finished
    }

    fun getBoard(): List<List<Fields>> {
        return model.board.map { row ->
            row.map { fieldState ->
                fieldState.value
            }
        }
    }

    fun getTitle(): String {
        return if (isSolved) level.title else ""

    }

    fun getRowHeader(row: Int): List<Int> {
        return model.hints.rows[row]
    }

    fun getColumnHeader(column: Int): List<Int> {
        return model.hints.columns[column]
    }

    fun doAction(row: Int, column: Int) {
        val currentField = getField(row, column)

        var newField = currentTool

        if (currentField == currentTool) {
            newField = Fields.EMPTY
        }

        setField(row, column, newField)
        isSolved = model.isSolved()

        level = level.copy(board = serializeBoard(), finished = isSolved)

        viewModelScope.launch {
            database.dao.insertLevel(level)
        }
    }

    private fun getField(row: Int, column: Int): Fields {
        return model.board[row][column].value
    }

    private fun setField(row: Int, column: Int, field: Fields) {
        model.updateBoard(row, column, field)
    }

    private fun loadBoard(level: LevelEntity): MutableList<MutableList<MutableState<Fields>>> {
        val savedBoard = Json.decodeFromString<List<List<Fields>>>(level.board)

        return savedBoard.map { row ->
            row.map { field -> mutableStateOf(field) }.toMutableList()
        }.toMutableList()
    }

    private fun serializeBoard(): String {
        val currentBoard = getBoard()
        return Json.encodeToString(currentBoard)
    }
}
