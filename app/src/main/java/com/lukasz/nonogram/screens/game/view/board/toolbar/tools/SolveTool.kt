package com.lukasz.nonogram.screens.game.view.board.toolbar.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.lukasz.nonogram.NonogramStyle

@Composable
fun SolveTool(action: () -> Unit) {
    var showDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(NonogramStyle.cellSize)
            .background(Color.White)
            .border(1.dp, Color.Black)
            .clickable { showDialog = true },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Visibility,
            contentDescription = "Solve",
            tint = Color.Black
        )
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Do you want to see the solution?") },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(
                        "No",
                        color = NonogramStyle.winColor
                    )

                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDialog = false
                        action()
                    }
                ) {
                    Text(
                        "Yes",
                        color = Color.Black
                    )
                }
            }
        )
    }
}