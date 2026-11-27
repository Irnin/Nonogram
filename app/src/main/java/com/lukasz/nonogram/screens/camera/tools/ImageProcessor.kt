package com.lukasz.nonogram.screens.camera.tools

import android.util.Log
import com.lukasz.nonogram.extensions.Util.intersection
import com.lukasz.nonogram.extensions.ensureMinimumSize
import com.lukasz.nonogram.extensions.getBitmap
import com.lukasz.nonogram.screens.camera.model.BoardRegion
import com.lukasz.nonogram.screens.camera.model.ExtractedHint
import com.lukasz.nonogram.screens.camera.model.ExtractedHints
import com.lukasz.nonogram.screens.camera.model.Line
import com.lukasz.nonogram.screens.camera.model.Line.Orientation
import com.lukasz.nonogram.screens.camera.model.Lines
import com.lukasz.nonogram.screens.camera.model.ProcessedImage
import com.lukasz.nonogram.screens.camera.view.ImageCreator
import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.MatOfPoint2f
import org.opencv.core.Point
import org.opencv.core.Rect
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max

class ImageProcessor() {
    val imageCreator = ImageCreator()

    fun process(image: Mat): ProcessedImage {
        if (image.empty()) return ProcessedImage(
            Lines(emptyList(), emptyList()),
            Mat(),
            Mat(),
            Mat(),
            Mat()
        )

        val sourceImage = image.clone()
        val adaptedImage = imageCreator.adaptiveThreshold(sourceImage)
        val edgesImage = imageCreator.createEdgesImage(adaptedImage)

        val globalLines = detectLineSegments(edgesImage)
        val lines = processLines(
            globalLines,
            Size(sourceImage.cols().toDouble(), sourceImage.rows().toDouble())
        )
        globalLines.release()
        val linesImage = imageCreator.createLinesImage(sourceImage, lines)

        return ProcessedImage(lines, image, adaptedImage, edgesImage, linesImage)
    }

    fun extractGameBoard(sourceImage: Mat, lines: Lines): Mat {

        if (sourceImage.empty()) {
            return Mat()
        }

        val boardRegion = localizeGameBoard(lines)

        val topLeft = boardRegion.topLeft
        val topRight = boardRegion.topRight
        val bottomLeft = boardRegion.bottomLeft
        val bottomRight = boardRegion.bottomRight

        val widthTop = hypot(
            topRight.x - topLeft.x,
            topRight.y - topLeft.y
        )

        val widthBottom = hypot(
            bottomRight.x - bottomLeft.x,
            bottomRight.y - bottomLeft.y
        )

        val outputWidth = max(widthTop, widthBottom).toInt()

        val heightLeft = hypot(
            bottomLeft.x - topLeft.x,
            bottomLeft.y - topLeft.y
        )

        val heightRight = hypot(
            bottomRight.x - topRight.x,
            bottomRight.y - topRight.y
        )

        val outputHeight = max(heightLeft, heightRight).toInt()

        if (outputWidth < 0 && outputHeight < 0) {
            return Mat()
        }

        val sourcePoints = MatOfPoint2f(
            topLeft,
            topRight,
            bottomRight,
            bottomLeft
        )

        val destinationPoints = MatOfPoint2f(
            Point(0.0, 0.0),
            Point(outputWidth - 1.0, 0.0),
            Point(outputWidth - 1.0, outputHeight - 1.0),
            Point(0.0, outputHeight - 1.0)
        )

        val transform = Imgproc.getPerspectiveTransform(sourcePoints, destinationPoints)

        val result = Mat()

        Imgproc.warpPerspective(
            sourceImage,
            result,
            transform,
            Size(outputWidth.toDouble(), outputHeight.toDouble())
        )

        sourcePoints.release()
        destinationPoints.release()
        transform.release()

        return result
    }

    fun extractHints(data: ProcessedImage): ExtractedHints {
        val columns = extractHint(data, Orientation.VERTICAL)
        val rows = extractHint(data, Orientation.HORIZONTAL)

        Log.i("ImageProcessor", "Extracted hints rows: ${rows.size} columns: ${columns.size}")

        return ExtractedHints(columns, rows)
    }

    fun extractHint(
        data: ProcessedImage,
        orientation: Orientation
    ): List<ExtractedHint> {
        // Use full-length ink projections on the rectified board. Hough segments
        // often fragment or disappear between camera frames, while grid rules
        // still contribute a strong peak across most of the perpendicular axis.
        val positions = detectGridPositions(data.adaptedImage, orientation)
        if (positions.size < 2) return emptyList()

        val selectedLines = positions.map { position ->
            when (orientation) {
                Orientation.HORIZONTAL -> Line(
                    Point(0.0, position),
                    Point(data.adaptedImage.cols().toDouble(), position),
                    orientation
                )

                Orientation.VERTICAL -> Line(
                    Point(position, 0.0),
                    Point(position, data.adaptedImage.rows().toDouble()),
                    orientation
                )
            }
        }
        val extractedHints = mutableListOf<ExtractedHint>()

        for (index in 0 until selectedLines.lastIndex) {
            val image = extractRegion(
                data = data,
                firstLine = selectedLines[index],
                secondLine = selectedLines[index + 1],
                orientation = orientation,
                bounds = hintBounds(data, orientation)
            )

            if (image.empty()) {
                image.release()
                continue
            }

            val trimmed = trimBlankBorder(image)
            image.release()
            if (trimmed.empty()) continue

            val resized = trimmed.ensureMinimumSize(64.0)
            extractedHints.add(
                ExtractedHint(
                    image = resized.getBitmap(),
                    number = index,
                    orientation = orientation
                )
            )

            resized.release()
            trimmed.release()
        }

        return extractedHints
    }

    /** Detect strong grid rules by summing dark pixels across each image row or column. */
    private fun detectGridPositions(image: Mat, orientation: Orientation): List<Double> {
        if (image.empty() || image.channels() != 1) return emptyList()

        val ink = Mat()
        Core.bitwise_not(image, ink)
        val projection = Mat()
        val reduceDimension = if (orientation == Orientation.HORIZONTAL) 1 else 0
        Core.reduce(ink, projection, reduceDimension, Core.REDUCE_SUM, CvType.CV_32F)

        val span = if (orientation == Orientation.HORIZONTAL) image.cols() else image.rows()
        val count = if (orientation == Orientation.HORIZONTAL) image.rows() else image.cols()
        val threshold = span * 255.0 * 0.32
        val rawPeaks = (0 until count).mapNotNull { coordinate ->
            val value = if (orientation == Orientation.HORIZONTAL) {
                projection.get(coordinate, 0)?.firstOrNull()
            } else {
                projection.get(0, coordinate)?.firstOrNull()
            }
            if (value != null && value >= threshold) coordinate else null
        }
        ink.release()
        projection.release()
        if (rawPeaks.isEmpty()) return emptyList()

        // Collapse the several-pixel thickness of each printed rule into one center.
        val peaks = mutableListOf<Double>()
        var runStart = rawPeaks.first()
        var previous = runStart
        for (coordinate in rawPeaks.drop(1)) {
            if (coordinate > previous + 2) {
                peaks += (runStart + previous) / 2.0
                runStart = coordinate
            }
            previous = coordinate
        }
        peaks += (runStart + previous) / 2.0

        return selectRegularGrid(peaks)
    }

    /** Pick the densest regular sequence, allowing up to two missed rules. */
    private fun selectRegularGrid(positions: List<Double>): List<Double> {
        if (positions.size < 3) return emptyList()
        val sorted = positions.distinct().sorted()
        val candidatePitches = sorted.zipWithNext { a, b -> b - a }
            .filter { it > 0.0 }
        if (candidatePitches.isEmpty()) return emptyList()

        var best = emptyList<Double>()
        var bestScore = Double.NEGATIVE_INFINITY
        for (pitch in candidatePitches) {
            val sequence = mutableListOf<Double>()
            var last = sorted.first()
            sequence += last
            for (position in sorted.drop(1)) {
                val intervals = ((position - last) / pitch).toInt()
                if (intervals !in 1..3) continue
                val expected = last + intervals * pitch
                if (kotlin.math.abs(position - expected) <= pitch * 0.22) {
                    sequence += position
                    last = position
                }
            }
            if (sequence.size < 3) continue
            val gaps = sequence.zipWithNext { a, b -> b - a }
            val skippedPenalty = gaps.sumOf { (it / pitch).toInt() - 1 }
            val score = sequence.size * 10.0 - skippedPenalty * 2.0 - pitch * 0.0001
            if (score > bestScore) {
                bestScore = score
                best = sequence
            }
        }
        return best
    }

    fun extractRegion(
        data: ProcessedImage,
        firstLine: Line,
        secondLine: Line,
        orientation: Orientation,
        bounds: Rect? = null
    ): Mat {

        val image = data.adaptedImage

        if (image.empty()) {
            return Mat()
        }

        val (start, end) = when (orientation) {
            Orientation.VERTICAL -> {
                firstLine.getMaxX().toInt() to secondLine.getMinX().toInt()
            }

            Orientation.HORIZONTAL -> {
                firstLine.getMaxY().toInt() to secondLine.getMinY().toInt()
            }
        }

        val limit = when (orientation) {
            Orientation.VERTICAL -> image.cols()
            Orientation.HORIZONTAL -> image.rows()
        }

        if (start < 0 || end > limit || start >= end) {
            return Mat()
        }

        val left = when (orientation) {
            Orientation.VERTICAL -> start
            Orientation.HORIZONTAL -> 0
        }
        val right = when (orientation) {
            Orientation.VERTICAL -> end
            Orientation.HORIZONTAL -> image.cols()
        }
        val top = when (orientation) {
            Orientation.VERTICAL -> 0
            Orientation.HORIZONTAL -> start
        }
        val bottom = when (orientation) {
            Orientation.VERTICAL -> image.rows()
            Orientation.HORIZONTAL -> end
        }

        val boundedLeft = maxOf(left, bounds?.x ?: left).coerceIn(0, image.cols() - 1)
        val boundedTop = maxOf(top, bounds?.y ?: top).coerceIn(0, image.rows() - 1)
        val boundedRight = minOf(right, bounds?.let { it.x + it.width } ?: right).coerceIn(
            boundedLeft + 1,
            image.cols()
        )
        val boundedBottom = minOf(bottom, bounds?.let { it.y + it.height } ?: bottom).coerceIn(
            boundedTop + 1,
            image.rows()
        )
        if (boundedRight <= boundedLeft || boundedBottom <= boundedTop) return Mat()

        val roi = image.submat(boundedTop, boundedBottom, boundedLeft, boundedRight)

        return try {
            roi.clone()
        } finally {
            roi.release()
        }
    }

    /** Restrict row clues to the left of the long vertical grid lines and column clues above the grid. */
    private fun hintBounds(data: ProcessedImage, orientation: Orientation): Rect? {
        val image = data.adaptedImage
        if (image.empty()) return null

        return when (orientation) {
            Orientation.HORIZONTAL -> {
                val gridLeft = detectGridPositions(image, Orientation.VERTICAL)
                    .minOrNull()?.toInt() ?: return null
                if (gridLeft <= 0) return null
                Rect(0, 0, gridLeft.coerceAtMost(image.cols()), image.rows())
            }

            Orientation.VERTICAL -> {
                val gridTop = detectGridPositions(image, Orientation.HORIZONTAL)
                    .minOrNull()?.toInt() ?: return null
                if (gridTop <= 0) return null
                Rect(0, 0, image.cols(), gridTop.coerceAtMost(image.rows()))
            }
        }
    }

    /** Crop white padding and isolated threshold noise around a clue. */
    private fun trimBlankBorder(source: Mat): Mat {
        if (source.empty()) return Mat()
        val ink = Mat()
        Core.bitwise_not(source, ink)
        val points = Mat()
        Core.findNonZero(ink, points)
        ink.release()
        if (points.empty()) {
            points.release()
            return Mat()
        }
        val bounds = Imgproc.boundingRect(points)
        points.release()
        // Keep a small safety margin so anti-aliased digit strokes are not clipped.
        val pad = (minOf(bounds.width, bounds.height) * 0.12).toInt().coerceAtLeast(2)
        val x1 = (bounds.x - pad).coerceAtLeast(0)
        val y1 = (bounds.y - pad).coerceAtLeast(0)
        val x2 = (bounds.x + bounds.width + pad).coerceAtMost(source.cols())
        val y2 = (bounds.y + bounds.height + pad).coerceAtMost(source.rows())
        val roi = source.submat(y1, y2, x1, x2)
        return try {
            roi.clone()
        } finally {
            roi.release()
        }
    }

    // LINES
    // ==============================================================================================================
    private fun detectLineSegments(edgesImage: Mat): Mat {
        if (edgesImage.empty()) return Mat()

        val grayEdges = Mat()

        if (edgesImage.channels() == 1) {
            edgesImage.copyTo(grayEdges)
        } else {
            Imgproc.cvtColor(edgesImage, grayEdges, Imgproc.COLOR_BGR2GRAY)
        }

        val lines = Mat()

        val shortSide = minOf(edgesImage.cols(), edgesImage.rows()).toDouble()
        Imgproc.HoughLinesP(
            grayEdges,
            lines,
            1.0,
            Math.PI / 180.0,
            (shortSide * 0.16).toInt().coerceAtLeast(25),
            (shortSide * 0.10).coerceAtLeast(20.0),
            (shortSide * 0.02).coerceAtLeast(5.0)
        )

        grayEdges.release()
        return lines
    }

    private fun processLines(lines: Mat, imageSize: Size): Lines {
        val categorizedLines = categorizeLinesByOrientation(lines)
        val mergeThreshold = (minOf(imageSize.width, imageSize.height) * 0.015)
            .toInt().coerceAtLeast(6)

        val horizontalLines = processLines(
            Orientation.HORIZONTAL,
            categorizedLines.horizontalLines,
            mergeThreshold
        )
        val verticalLines = processLines(
            Orientation.VERTICAL,
            categorizedLines.verticalLines,
            mergeThreshold
        )

        return Lines(horizontalLines, verticalLines)
    }

    private fun categorizeLinesByOrientation(lines: Mat): Lines {
        val angleTolerance = 20.0

        val horizontalLines = mutableListOf<Line>()
        val verticalLines = mutableListOf<Line>()

        for (i in 0 until lines.rows()) {

            val line = lines.get(i, 0) ?: continue

            if (line.size < 4) continue

            val x1 = line[0]
            val y1 = line[1]
            val x2 = line[2]
            val y2 = line[3]

            val dx = x2 - x1
            val dy = y2 - y1

            val angle = Math.toDegrees(atan2(dy, dx))

            when {
                abs(angle) <= angleTolerance || abs(angle) >= 180.0 - angleTolerance -> {
                    val detectedLine = Line(Point(x1, y1), Point(x2, y2), Orientation.HORIZONTAL)
                    horizontalLines.add(detectedLine)
                }

                abs(abs(angle) - 90.0) <= angleTolerance -> {
                    val detectedLine = Line(Point(x1, y1), Point(x2, y2), Orientation.VERTICAL)
                    verticalLines.add(detectedLine)
                }
            }
        }

        return Lines(horizontalLines, verticalLines)
    }

    private fun processLines(
        orientation: Orientation,
        lines: List<Line>,
        threshold: Int = 10
    ): List<Line> {

        val sortedLines = when (orientation) {
            Orientation.HORIZONTAL -> lines.sortedBy { it.start.y }
            Orientation.VERTICAL -> lines.sortedBy { it.start.x }
        }

        if (sortedLines.isEmpty()) return emptyList()

        val linesGroup = mutableListOf<Line>()
        val normalizedLines = mutableListOf<Line>()

        var coordinate = when (orientation) {
            Orientation.HORIZONTAL -> sortedLines[0].start.y
            Orientation.VERTICAL -> sortedLines[0].start.x
        }

        for (line in sortedLines) {
            val currentCoordinate = when (orientation) {
                Orientation.HORIZONTAL -> line.start.y
                Orientation.VERTICAL -> line.start.x
            }

            if (abs(currentCoordinate - coordinate) < threshold) {
                linesGroup.add(line)
            } else {
                normalizedLines.add(mergeLines(linesGroup, orientation))

                linesGroup.clear()
                linesGroup.add(line)
                coordinate = currentCoordinate
            }
        }

        if (linesGroup.isNotEmpty()) {
            normalizedLines.add(mergeLines(linesGroup, orientation))
        }

        return normalizedLines
    }

    private fun mergeLines(lines: List<Line>, orientation: Orientation): Line {
        var start = lines[0].start
        var end = lines[0].end

        for (current in lines) {
            when (orientation) {
                Orientation.HORIZONTAL -> {
                    if (current.start.x < start.x) {
                        start = current.start
                    }

                    if (current.end.x > end.x) {
                        end = current.end
                    }
                }

                Orientation.VERTICAL -> {
                    if (current.start.y < start.y) {
                        start = current.start
                    }

                    if (current.end.y > end.y) {
                        end = current.end
                    }
                }
            }
        }

        return Line(start, end, orientation)
    }

    private fun localizeGameBoard(lines: Lines): BoardRegion {

        val horizontal = lines.horizontalLines
        val vertical = lines.verticalLines

        if (horizontal.isEmpty() || vertical.isEmpty()) {
            val point = Point(0.0, 0.0)
            return BoardRegion(point, point, point, point)
        }

        val firstHorizontal = horizontal.first()
        val lastHorizontal = horizontal.last()
        val firstVertical = vertical.first()
        val lastVertical = vertical.last()

        val topLeft = intersection(firstHorizontal, firstVertical) ?: return emptyBoardRegion()
        val topRight = intersection(firstHorizontal, lastVertical) ?: return emptyBoardRegion()
        val bottomLeft = intersection(lastHorizontal, firstVertical) ?: return emptyBoardRegion()
        val bottomRight = intersection(lastHorizontal, lastVertical) ?: return emptyBoardRegion()

        val offset = 10.0

        return BoardRegion(
            Point(topLeft.x - offset, topLeft.y - offset),
            Point(topRight.x + offset, topRight.y - offset),
            Point(bottomLeft.x - offset, bottomLeft.y + offset),
            Point(bottomRight.x + offset, bottomRight.y + offset)
        )

    }

    private fun emptyBoardRegion(): BoardRegion {
        val point = Point(0.0, 0.0)
        return BoardRegion(point, point, point, point)
    }
}


