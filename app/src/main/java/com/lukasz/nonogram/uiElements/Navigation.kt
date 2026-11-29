package com.lukasz.nonogram.uiElements

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lukasz.nonogram.NonogramStyle.toolbarBackground
import com.lukasz.nonogram.NonogramStyle.winColor
import com.lukasz.nonogram.database.LevelDatabase
import com.lukasz.nonogram.screens.MainScreen
import com.lukasz.nonogram.screens.Screen
import com.lukasz.nonogram.screens.camera.CameraController
import com.lukasz.nonogram.screens.camera.view.CameraScreen
import com.lukasz.nonogram.screens.camera.view.debug.CameraDebug
import com.lukasz.nonogram.screens.camera.view.debug.HintDebug
import com.lukasz.nonogram.screens.game.GameController
import com.lukasz.nonogram.screens.game.levels.LevelCategory
import com.lukasz.nonogram.screens.game.view.board.Board
import com.lukasz.nonogram.screens.game.view.levels.Categories
import com.lukasz.nonogram.screens.game.view.levels.Levels

@Composable
fun Navigation(
    gameController: GameController,
    cameraController: CameraController,
    database: LevelDatabase
) {
    val navController = rememberNavController()

    val startupScreen = Screen.MainScreen

    NavHost(navController = navController, startDestination = startupScreen.route) {
        composable(route = Screen.MainScreen.route) {
            MainScreen(navController)
        }

        composable(route = Screen.LevelsCategories.route) {
            Screen(navController, "Select category") {
                Categories(navController, database)
            }
        }

        composable(
            route = Screen.Levels.route,
            arguments = listOf(
                navArgument("rows") { type = NavType.IntType },
                navArgument("columns") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val rows = backStackEntry.arguments?.getInt("rows") ?: 0
            val columns = backStackEntry.arguments?.getInt("columns") ?: 0

            val stats by database.dao.getStats(rows, columns)
                .collectAsState(
                    initial = LevelCategory(
                        rowSize = rows,
                        columnsSize = columns,
                        finishedCount = 0,
                        totalCount = 0
                    )
                )

            val color =
                if (stats.totalCount > 0 && stats.finishedCount == stats.totalCount) {
                    winColor
                } else {
                    toolbarBackground
                }

            Screen(navController, "Select level", color = color) {
                Levels(gameController, navController, database, rows, columns)
            }
        }

        composable(route = Screen.GameScreen.route) {
            val color = if (gameController.isSolved) winColor else toolbarBackground
            val title = gameController.getBoardTitle()

            Screen(navController, title, color = color) {
                Board(gameController) { navController.popBackStack() }
            }
        }

        composable(route = Screen.CameraScreen.route) {
            CameraScreen(cameraController)
        }

        composable(route = Screen.OpenCvDebugScreen.route) {
            CameraDebug(cameraController)
        }

        composable(route = Screen.HintsDebugScreen.route) {
            HintDebug(cameraController)
        }
    }
}

