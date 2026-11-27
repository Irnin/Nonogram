package com.lukasz.nonogram

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.lukasz.nonogram.database.LevelDatabase
import com.lukasz.nonogram.screens.camera.CameraController
import com.lukasz.nonogram.screens.game.GameController
import com.lukasz.nonogram.screens.game.levels.DatabaseInitializer
import com.lukasz.nonogram.uiElements.Navigation
import kotlinx.coroutines.launch
import org.opencv.android.OpenCVLoader

class MainActivity : ComponentActivity() {

    private val gameController by viewModels<GameController>()
    private val cameraController by viewModels<CameraController>()
    private val loggerTag = "MainActivity"

    private lateinit var database: LevelDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        initializeDatabase()
        initializeOpenCV()
        initializePermissions()

        setContent {
            Navigation(gameController, cameraController, database)
        }
    }

    private fun initializeOpenCV() {
        Log.d(loggerTag, "Initializing OpenCV")
        val initialized = OpenCVLoader.initLocal()

        if (!initialized) {
            Log.e(loggerTag, "Can not initialize OpenCV")
        }
    }

    private fun initializeDatabase() {
        Log.d(loggerTag, "Initializing Database")
        val databaseInitializer = DatabaseInitializer(applicationContext)

        database = databaseInitializer.database
        gameController.database = database

        lifecycleScope.launch {
            databaseInitializer.insertLevels()
        }


    }

    private fun initializePermissions() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.CAMERA), 100)
        }
    }
}