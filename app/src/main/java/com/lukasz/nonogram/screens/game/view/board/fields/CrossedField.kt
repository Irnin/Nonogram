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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.lukasz.nonogram.NonogramStyle

@Composable
fun CrossedField(action: () -> Unit) {
    Box(
        modifier = Modifier
            .size(NonogramStyle.cellSize)
            .background(Color.White)
            .border(1.dp, Color.Black)
            .clickable { action() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val halfLength = size.minDimension * 0.25f
            val centerX = size.width / 2
            val centerY = size.height / 2

            drawLine(
                color = Color.Black,
                start = Offset(centerX - halfLength, centerY - halfLength),
                end = Offset(centerX + halfLength, centerY + halfLength),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.Black,
                start = Offset(centerX + halfLength, centerY - halfLength),
                end = Offset(centerX - halfLength, centerY + halfLength),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}