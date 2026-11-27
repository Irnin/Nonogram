package com.lukasz.nonogram.screens.game.view.levels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.lukasz.nonogram.database.LevelDatabase
import com.lukasz.nonogram.screens.Screen
import com.lukasz.nonogram.screens.game.GameController

@Composable
fun Levels(
    controller: GameController,
    navController: NavController,
    database: LevelDatabase,
    rows: Int,
    columns: Int
) {

    val levels by database.dao.getLevelsByCategories(rows, columns)
        .collectAsState(initial = emptyList())



    Column(
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 50.dp)
    ) {
        Spacer(Modifier.height(24.dp))

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(levels, key = { it.id ?: it.title }) { level ->

                LevelButton(level) {
                    controller.setLevel(level)
                    navController.navigate(Screen.GameScreen.route)
                }
            }
        }
    }
}
