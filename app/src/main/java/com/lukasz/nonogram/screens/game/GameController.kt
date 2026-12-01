package com.lukasz.nonogram.screens.game

import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukasz.nonogram.NonogramStyle
import com.lukasz.nonogram.database.LevelDatabase
import com.lukasz.nonogram.database.LevelEntity
import com.lukasz.nonogram.screens.game.model.GameModel
import com.lukasz.nonogram.screens.game.model.Hints
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class GameController() : ViewModel() {

    private val loggerTag = "GameController"
    var rowHeaderWidth = 80.dp
    var columnHeaderHeight = 80.dp

    var selectedFieldType by mutableStateOf(Fields.FULL)
    var interactionMode by mutableStateOf(InteractionMode.DRAW)


    lateinit var database: LevelDatabase

    lateinit var level: LevelEntity
        private set

    var isSolved by mutableStateOf(false)
        private set

    private val model = GameModel()
    private val solver = Solver(model)

    fun setLevel(level: LevelEntity) {

        this.level = level
        val hints = Json.decodeFromString<Hints>(level.hints)

        model.hints = hints
        model.rows = hints.rows.size
        model.columns = hints.columns.size
        model.board = loadBoard(level)

        isSolved = level.finished



        interactionMode = if (isSolved) InteractionMode.MOVE else InteractionMode.DRAW

        restartSelectedFieldType()

        funCalculateBoardSize()
    }

    fun solve() {
        Log.i(loggerTag, "User clicked on solve the puzzle")
        if (solver.solve()) {
            updateAfterAction()
        } else {
            Log.w(loggerTag, "Solver could not find a solution for level ${level.title}")
        }
    }

    private fun funCalculateBoardSize() {
        val hints = model.hints

        val maxColumnHints = hints.columns.maxOfOrNull { it.size } ?: 1
        columnHeaderHeight = NonogramStyle.cellSize.times(maxColumnHints)

        val maxRowHints = hints.rows.maxOfOrNull { it.size } ?: 1
        rowHeaderWidth = NonogramStyle.cellSize.times(maxRowHints)
    }

    fun restartLevel() {
        model.board.forEach { row ->
            row.forEach { fieldState ->
                fieldState.value = Fields.EMPTY
            }
        }

        isSolved = false
        restartSelectedFieldType()
        interactionMode = InteractionMode.DRAW
        saveChanges()
    }

    private fun restartSelectedFieldType() {
        selectedFieldType = if (isSolved) Fields.NOT_SELECTED else Fields.FULL
    }

    fun getBoard(): List<List<Fields>> {
        return model.board.map { row ->
            row.map { fieldState ->
                fieldState.value
            }
        }
    }

    fun getBoardTitle(): String {
        return if (isSolved) level.title else ""
    }

    /**
     * calculate a hints for a provided row id
     */
    fun getRowAnswers(row: Int): List<Int> {
        return model.calculateRowHeader(row)
    }

    /**
     * calculate a hints for a provided column id
     */
    fun getColumnAnswers(column: Int): List<Int> {
        return model.calculateColumnHeader(column)
    }

    /**
     * returns a true hints for a provided row id
     */
    fun getRowHints(row: Int): List<Int> {
        return model.hints.rows[row]
    }

    /**
     * returns a true hints for a provided column id
     */
    fun getColumnHints(column: Int): List<Int> {
        return model.hints.columns[column]
    }

    fun doAction(row: Int, column: Int) {
        applyAction(row, column, toggleSameField = true)
    }

    fun isSelectedForAction(row: Int, column: Int): Boolean {
        return selectedFieldType != Fields.NOT_SELECTED && getField(
            row,
            column
        ) == selectedFieldType
    }

    fun doDragAction(row: Int, column: Int, erase: Boolean) {
        if (selectedFieldType == Fields.NOT_SELECTED) return

        val newField = if (erase) Fields.EMPTY else selectedFieldType
        setField(row, column, newField)
        updateAfterAction()
    }

    private fun applyAction(row: Int, column: Int, toggleSameField: Boolean) {
        if (selectedFieldType == Fields.NOT_SELECTED) return

        val currentField = getField(row, column)

        val newField = if (toggleSameField && currentField == selectedFieldType) {
            Fields.EMPTY
        } else {
            selectedFieldType
        }

        setField(row, column, newField)
        updateAfterAction()
    }

    private fun updateAfterAction() {
        isSolved = model.isSolved()

        if (isSolved) {
            leaveOnlyFullBlockOnBoard()
            selectedFieldType = Fields.NOT_SELECTED
            interactionMode = InteractionMode.MOVE
        }

        saveChanges()
    }

    /**
     * Iterate over board and leave only full blocks
     */
    private fun leaveOnlyFullBlockOnBoard() {
        model.board.forEach { row ->
            row.forEach { fieldState ->
                if (fieldState.value == Fields.DOTTED) fieldState.value = Fields.EMPTY
                if (fieldState.value == Fields.CROSSED) fieldState.value = Fields.EMPTY
            }
        }
    }

    private fun saveChanges() {
        viewModelScope.launch {
            level = level.copy(board = serializeBoard(), finished = isSolved)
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
