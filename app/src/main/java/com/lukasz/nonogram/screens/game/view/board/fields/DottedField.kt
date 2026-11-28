package com.lukasz.nonogram.screens.game.view.board.fields

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lukasz.nonogram.screens.game.GameController

@Composable
fun DottedField(fieldSize: Dp, action: () -> Unit) {
    Box(
        modifier = Modifier
            .size(fieldSize)
            .background(Color.White)
            .border(1.dp, Color.Black)
            .clickable { action() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.Black,
                radius = size.minDimension * 0.1f,
                center = Offset(size.width / 2, size.height / 2)
            )
        }
    }
}