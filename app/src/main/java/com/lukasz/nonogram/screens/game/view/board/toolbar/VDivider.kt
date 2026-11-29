package com.lukasz.nonogram.screens.game.view.board.toolbar

import androidx.compose.foundation.layout.height
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lukasz.nonogram.NonogramStyle

@Composable
fun VDivider(color: Color = NonogramStyle.winColor, thickness: Dp = 2.dp, height: Dp = 48.dp) {
    VerticalDivider(
        thickness = thickness,
        color = color,
        modifier = Modifier
            .height(height)
    )
}