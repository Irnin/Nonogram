package com.lukasz.nonogram.screens.camera.model

import android.graphics.Bitmap

class ExtractedHint(
    val image: Bitmap,
    val number: Int,
    val orientation: Line.Orientation
) {
}