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

@Composable
fun Categories(
    navController: NavController,
    database: LevelDatabase
) {

    val categories by database.dao.getCategories().collectAsState(initial = emptyList())

    Column(
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 50.dp)
    ) {
        Spacer(Modifier.height(24.dp))

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(categories, key = { "${it.rowSize}x${it.columnsSize}" }) { category ->
                CategoryButton(category) {
                    navController.navigate(
                        Screen.Levels.createRoute(category.rowSize, category.columnsSize)
                    )
                }
            }
        }
    }
}
