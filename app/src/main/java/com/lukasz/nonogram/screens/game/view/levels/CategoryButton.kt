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
import com.lukasz.nonogram.screens.game.levels.LevelCategory

@Composable
fun CategoryButton(category: LevelCategory, action: () -> Unit) {
    val categoryLabel = "${category.rowSize} × ${category.columnsSize} "
    val statistics = "(${category.finishedCount}/${category.totalCount})"

    val color =
        if (category.finishedCount == category.totalCount) NonogramStyle.winColor else NonogramStyle.toolbarBackground

    Button(
        onClick = action,
        colors = ButtonDefaults.buttonColors(
            containerColor = color
        ),
        modifier = Modifier
            .padding(horizontal = 40.dp, vertical = 5.dp)
            .fillMaxWidth()
    ) {
        Text(categoryLabel + statistics)
    }
}
