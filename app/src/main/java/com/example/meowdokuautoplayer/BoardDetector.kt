
package com.example.meowdokuautoplayer

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.max

object BoardDetector {

    data class Detection(
        val left: Int,
        val top: Int,
        val right: Int,
        val bottom: Int,
        val rows: Int,
        val columns: Int
    )
    fun diagnose(bitmap: Bitmap): String {
    val hsv = FloatArray(3)
    var coloredPixels = 0
    var brightestRow = 0
    var brightestColumn = 0
    val rowCounts = IntArray(bitmap.height)
    val columnCounts = IntArray(bitmap.width)

    for (y in 0 until bitmap.height step 2) {
        for (x in 0 until bitmap.width step 2) {
            Color.colorToHSV(bitmap.getPixel(x, y), hsv)

            if (hsv[1] > 0.10f && hsv[2] > 0.30f) {
                coloredPixels++
                rowCounts[y]++
                columnCounts[x]++
            }
        }
    }

    brightestRow = rowCounts.maxOrNull() ?: 0
    brightestColumn = columnCounts.maxOrNull() ?: 0

    return "Screenshot: ${bitmap.width} x ${bitmap.height}\n" +
        "Colored pixels sampled: $coloredPixels\n" +
        "Strongest row: $brightestRow\n" +
        "Strongest column: $brightestColumn"
    }

    fun detect(bitmap: Bitmap): Detection? {

        val width = bitmap.width
        val height = bitmap.height

        val searchTop = (height * 0.32f).toInt()
        val searchBottom = (height * 0.74f).toInt()

        if (width < 100 || height < 100) return null

        val hsv = FloatArray(3)

        fun isColored(x: Int, y: Int): Boolean {
            Color.colorToHSV(bitmap.getPixel(x, y), hsv)

            return hsv[1] > 0.10f && hsv[2] > 0.30f
        }

        val rowScores = IntArray(height)
        val columnScores = IntArray(width)

        for (y in searchTop until searchBottom) {
            for (x in 0 until width) {
                if (isColored(x, y)) {
                    rowScores[y]++
                    columnScores[x]++
                }
            }
        }

        fun findBand(
            scores: IntArray,
            threshold: Int,
            maxGap: Int
        ): Pair<Int, Int>? {

            var bestStart = -1
            var bestEnd = -1
            var bestLength = 0

            var start = -1
            var lastActive = -1

            for (i in scores.indices) {
                if (scores[i] >= threshold) {
                    if (start == -1) start = i
                    lastActive = i
                } else if (
                    start != -1 &&
                    i - lastActive > maxGap
                ) {
                    val length = lastActive - start

                    if (length > bestLength) {
                        bestLength = length
                        bestStart = start
                        bestEnd = lastActive
                    }

                    start = -1
                    lastActive = -1
                }
            }

            if (start != -1) {
                val length = lastActive - start

                if (length > bestLength) {
                    bestStart = start
                    bestEnd = lastActive
                }
            }

            return if (
                bestStart >= 0 &&
                bestEnd > bestStart
            ) {
                Pair(bestStart, bestEnd)
            } else {
                null
            }
        }

        val horizontal = findBand(
            rowScores,
            max(10, width / 12),
            max(8, height / 80)
        ) ?: return null

        val vertical = findBand(
            columnScores,
            max(10, height / 12),
            max(8, width / 80)
        ) ?: return null

        val left = vertical.first
        val right = vertical.second
        val top = horizontal.first
        val bottom = horizontal.second

        if (right - left < 100 || bottom - top < 100) {
            return null
        }

        val bestRow = (top..bottom).maxByOrNull {
            rowScores[it]
        } ?: return null

        val bestColumn = (left..right).maxByOrNull {
            columnScores[it]
        } ?: return null

        fun countRuns(
            start: Int,
            end: Int,
            active: (Int) -> Boolean
        ): Int {

            var runs = 0
            var inside = false
            var runLength = 0
            val minimumRun = max(8, (end - start) / 50)

            for (i in start..end) {
                if (active(i)) {
                    if (!inside) {
                        inside = true
                        runLength = 0
                    }
                    runLength++
                } else if (inside) {
                    if (runLength >= minimumRun) runs++
                    inside = false
                }
            }

            if (inside && runLength >= minimumRun) {
                runs++
            }

            return runs
        }

        val columns = countRuns(left, right) { x ->
            isColored(x, bestRow)
        }

        val rows = countRuns(top, bottom) { y ->
            isColored(bestColumn, y)
        }

        if (rows !in 2..15 || columns !in 2..15) {
            return null
        }

        if (rows != columns) return null

        return Detection(
            left,
            top,
            right,
            bottom,
            rows,
            columns
        )
    }
}
