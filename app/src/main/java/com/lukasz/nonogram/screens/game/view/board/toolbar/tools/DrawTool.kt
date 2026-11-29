package com.lukasz.nonogram.screens.game.view.board.toolbar.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.lukasz.nonogram.NonogramStyle
import com.lukasz.nonogram.uiElements.icons.stylus_note

@Composable
fun DrawTool(action: () -> Unit) {

    Box(
        modifier = Modifier
            .size(NonogramStyle.cellSize)
            .background(Color.White)
            .border(1.dp, Color.Black)
            .clickable { action() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = stylus_note,
            contentDescription = "Move Board",
            tint = Color.Black
        )
    }


}