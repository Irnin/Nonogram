package com.lukasz.nonogram.screens.game.view.levels

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lukasz.nonogram.NonogramStyle
import com.lukasz.nonogram.database.LevelEntity

@Composable
fun LevelButton(level: LevelEntity, action: () -> Unit) {
    val finished = level.finished

    val title = if (finished) level.title else "???"

    Button(
        onClick = action,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (finished) NonogramStyle.winColor else NonogramStyle.toolbarBackground
        ),
        modifier = Modifier
            .padding(horizontal = 40.dp, vertical = 5.dp)
            .fillMaxWidth()
    ) {
        Text(title)
    }
}