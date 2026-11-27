package com.lukasz.nonogram.extensions

import android.graphics.Bitmap
import androidx.core.graphics.createBitmap
import org.opencv.android.Utils
import org.opencv.core.Core
import org.opencv.core.Mat
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc

fun Mat.ensureMinimumSize(minSize: Double): Mat {
    val scale = maxOf(
        1.0,
        minSize / this.cols(),
        minSize / this.rows()
    )

    val resized = Mat()
    Imgproc.resize(
        this,
        resized,
        Size(
            this.cols() * scale,
            this.rows() * scale
        ),
        0.0,
        0.0,
        Imgproc.INTER_CUBIC
    )

    return resized
}

fun Mat.getBitmap(): Bitmap {
    require(!empty()) {
        "Cannot convert an empty Mat to Bitmap"
    }

    val bitmap = createBitmap(cols(), rows())

    val rgba = Mat()

    try {
        when (channels()) {
            1 -> Imgproc.cvtColor(this, rgba, Imgproc.COLOR_GRAY2RGBA)
            3 -> Imgproc.cvtColor(this, rgba, Imgproc.COLOR_BGR2RGBA)
            4 -> Imgproc.cvtColor(this, rgba, Imgproc.COLOR_BGRA2RGBA)
            else -> error("Unsupported Mat channels: ${channels()}")
        }

        Utils.matToBitmap(rgba, bitmap)
    } finally {
        rgba.release()
    }

    return bitmap
}

fun Mat.normalizeOrientation(degrees: Int): Mat {
    val rotated = Mat()

    when (degrees) {
        90 -> Core.rotate(this, rotated, Core.ROTATE_90_CLOCKWISE)
        180 -> Core.rotate(this, rotated, Core.ROTATE_180)
        270 -> Core.rotate(this, rotated, Core.ROTATE_90_COUNTERCLOCKWISE)
        else -> this.copyTo(rotated)
    }

    return rotated
}