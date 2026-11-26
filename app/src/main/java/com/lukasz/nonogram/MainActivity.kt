package com.lukasz.nonogram

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.lukasz.nonogram.screens.camera.CameraController
import com.lukasz.nonogram.screens.game.GameController
import com.lukasz.nonogram.screens.game.model.LevelDatabase
import com.lukasz.nonogram.uiElements.Navigation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.opencv.android.OpenCVLoader

class MainActivity : ComponentActivity() {

    private val gameController by viewModels<GameController>()
    private val cameraController by viewModels<CameraController>()

    private lateinit var levelDatabase: LevelDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        levelDatabase = Room.databaseBuilder(
            applicationContext,
            LevelDatabase::class.java,
            "levels.db"
        ).build()

        lifecycleScope.launch {
            val levels = levelDatabase.dao.getLevels().first()
            Log.d("Levels", "Liczba poziomów: ${levels.size}; dane: $levels")
        }

        val initialized = OpenCVLoader.initLocal()

        if (!initialized) {
            Log.e("OpenCV", "Can not initialize OpenCV")
        }

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.CAMERA), 100)
        }

        setContent {
            Navigation(gameController, cameraController)
        }
    }
}