package com.lukasz.nonogram.screens.camera.tools

import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.lukasz.nonogram.extensions.getBitmap
import com.lukasz.nonogram.screens.camera.model.ExtractedHint
import com.lukasz.nonogram.screens.camera.model.ExtractedHints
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
            Log.i("BoardProcessor hints", "=== Reconstructed hints ===")

            for (row in 0 until expectedRows) {
                if (row in ignoredRows) {
                    continue
                }

                val best = votes[row]
                    ?.maxByOrNull { it.value }
                    ?.key
                    .orEmpty()

                Log.i("BoardProcessor hints", "Row $row: $best")
            }
        }
    }

    private val statistics = BoardStatistics()

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    fun recognize(hints: ExtractedHints) {
        val rows = hints.rows
        if (rows.isEmpty()) {
            return
        }

        val remaining = AtomicInteger(rows.size)

        for (row in rows) {
            recognize(row) { elements ->
                val decoded = decodeRow(elements)

                Log.d(
                    "BoardProcessor",
                    "Added to row statistics row=${row.number}, decoded=$decoded"
                )

                statistics.add(row.number, decoded)

                if (remaining.decrementAndGet() == 0) {
                    Log.d("BoardProcessor", "All rows were processed")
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
            Log.w("BoardProcessor", "Empty image for row=${hint.number}")
            onSuccess(emptyList())
            return
        }

        val bitmap = sourceImage.getBitmap()
        sourceImage.release()

        recognizer.process(InputImage.fromBitmap(bitmap, 0))
            .addOnSuccessListener { result ->
                val elements = result.textBlocks
                    .flatMap { it.lines }
                    .flatMap { it.elements }

                Log.d(
                    "BoardProcessor",
                    "Detected raw text for row=${hint.number} text='${result.text}'"
                )

                elements.forEachIndexed { index, element ->
                    Log.d(
                        "BoardProcessor",
                        "Detected element row=${hint.number} index=$index " +
                                "text='${element.text}' box=${element.boundingBox}"
                    )
                }

                onSuccess(elements)
            }
            .addOnFailureListener { error ->
                Log.e("BoardProcessor", "FAILURE row=${hint.number}", error)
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