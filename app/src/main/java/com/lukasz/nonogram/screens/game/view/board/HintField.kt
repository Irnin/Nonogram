package com.lukasz.nonogram.screens.game.view.board

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.lukasz.nonogram.NonogramStyle

@Composable
fun HintField(number: Int, isCorrect: Boolean = false, isMistake: Boolean = false) {

    val label = number.toString()
    var color: Color = Color.Black

    if (isCorrect) color = NonogramStyle.winColor

    if (isMistake) color = NonogramStyle.mistakeColor

    Box(
        modifier = Modifier.size(NonogramStyle.cellSize),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = color,
            fontSize = (NonogramStyle.cellSize.value * 0.6f / LocalDensity.current.fontScale).sp,
            fontWeight = FontWeight.Bold
        )
    }
}