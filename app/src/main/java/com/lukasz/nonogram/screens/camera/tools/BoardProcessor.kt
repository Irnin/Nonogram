package com.lukasz.nonogram.screens.camera.tools

import android.util.Log
import androidx.core.graphics.createBitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.lukasz.nonogram.screens.camera.model.ExtractedHint
import com.lukasz.nonogram.screens.camera.model.ExtractedHints
import org.opencv.android.Utils
import org.opencv.core.Mat
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import java.util.concurrent.atomic.AtomicInteger


class BoardProcessor() {

    private class BoardStatistics(
        private val ignoredRows: Set<Int> = setOf(0)
    ) {
        private val votes = mutableMapOf<Int, MutableMap<List<Int>, Int>>()

        @Synchronized
        fun add(row: Int, numbers: List<Int>) {
            if (row in ignoredRows || numbers.isEmpty()) return

            val rowVotes = votes.getOrPut(row) { mutableMapOf() }
            rowVotes[numbers] = (rowVotes[numbers] ?: 0) + 1
        }

        @Synchronized
        fun print(expectedRows: Int) {
            Log.i("Alicja", "=== Zebrane wskazówki ===")

            for (row in 0 until expectedRows) {
                if (row in ignoredRows) {
                    continue
                }

                val best = votes[row]
                    ?.maxByOrNull { it.value }
                    ?.key
                    .orEmpty()

                Log.i("Alicja", "Row $row: $best")
            }
        }
    }

    private val statistics = BoardStatistics()

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    fun recognize(hints: ExtractedHints) {
        val rows = hints.rows
        if (rows.isEmpty()) {
            Log.i("Alicja", "Brak wierszy do rozpoznania")
            return
        }

        val remaining = AtomicInteger(rows.size)

        for (row in rows) {
            recognize(row) { elements ->
                val decoded = decodeRow(elements)

                Log.d(
                    "AlicjaOCR",
                    "STAT_ADD row=${row.number}, decoded=$decoded, ignored=${row.number == 0}"
                )

                statistics.add(row.number, decoded)

                if (remaining.decrementAndGet() == 0) {
                    Log.d("AlicjaOCR", "ALL_ROWS_DONE count=${rows.size}")
                    statistics.print(expectedRows = rows.size)
                }
            }
        }
    }

    private fun recognize(
        hint: ExtractedHint,
        onSuccess: (List<Text.Element>) -> Unit
    ) {
        val sourceImage = hint.image

        if (sourceImage.empty()) {
            Log.w("AlicjaOCR", "EMPTY_IMAGE row=${hint.number}")
            onSuccess(emptyList())
            return
        }

        val minSize = 64.0
        val scale = maxOf(
            1.0,
            minSize / sourceImage.cols(),
            minSize / sourceImage.rows()
        )

        val resized = Mat()
        Imgproc.resize(
            sourceImage,
            resized,
            Size(
                sourceImage.cols() * scale,
                sourceImage.rows() * scale
            ),
            0.0,
            0.0,
            Imgproc.INTER_CUBIC
        )

        Log.d(
            "AlicjaOCR",
            "RESIZED row=${hint.number}, " +
                    "${sourceImage.cols()}x${sourceImage.rows()} -> " +
                    "${resized.cols()}x${resized.rows()}, scale=$scale"
        )

        val bitmap = createBitmap(resized.cols(), resized.rows())
        Utils.matToBitmap(resized, bitmap)
        resized.release()

        recognizer.process(InputImage.fromBitmap(bitmap, 0))
            .addOnSuccessListener { result ->
                val elements = result.textBlocks
                    .flatMap { it.lines }
                    .flatMap { it.elements }

                Log.d("AlicjaOCR", "RAW row=${hint.number} text='${result.text}'")
                elements.forEachIndexed { index, element ->
                    Log.d(
                        "AlicjaOCR",
                        "ELEMENT row=${hint.number} index=$index " +
                                "text='${element.text}' box=${element.boundingBox}"
                    )
                }

                onSuccess(elements)
            }
            .addOnFailureListener { error ->
                Log.e("AlicjaOCR", "FAILURE row=${hint.number}", error)
                onSuccess(emptyList())
            }
            .addOnCompleteListener {
                bitmap.recycle()
            }
    }

    private fun decodeRow(elements: List<Text.Element>): List<Int> =
        elements
            .mapNotNull { element ->
                val box = element.boundingBox ?: return@mapNotNull null
                val value = element.text
                    .filter(Char::isDigit)
                    .toIntOrNull()
                    ?: return@mapNotNull null

                (box.left + box.right) / 2f to value
            }
            .sortedBy { it.first }
            .map { it.second }
}