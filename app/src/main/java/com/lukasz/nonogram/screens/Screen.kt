package com.lukasz.nonogram.screens

sealed class Screen(val route: String, val title: String) {
    object MainScreen : Screen("mainScreen", "Main Screen")

    object LevelsCategories : Screen("levelsCategories", "Play")
    object Levels : Screen("levels/{rows}/{columns}", "Levels") {
        fun createRoute(rows: Int, columns: Int) = "levels/$rows/$columns"
    }

    object CameraScreen : Screen("cameraScreen", "Camera")
    object GameScreen : Screen("gameScreen", "Start Game")
    object SettingsScreen : Screen("settingsScreen", "Settings")

    object OpenCvDebugScreen : Screen("openCvDebugScreen", "Open CV Debug")
    object HintsDebugScreen : Screen("hintsDebugScreen", "Hints Debug")
}
