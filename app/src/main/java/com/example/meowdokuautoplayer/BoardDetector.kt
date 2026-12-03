
package com.example.meowdokuautoplayer

import android.graphics.Bitmap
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

    fun detect(bitmap: Bitmap): Detection? {

        val width = bitmap.width
        val height = bitmap.height

        if (width < 100 || height < 100) return null

        fun isColored(x: Int, y: Int): Boolean {
            val pixel = bitmap.getPixel(x, y)

            val r = android.graphics.Color.red(pixel)
            val g = android.graphics.Color.green(pixel)
            val b = android.graphics.Color.blue(pixel)

            val darkest = minOf(r, g, b)
            val brightest = maxOf(r, g, b)

            return darkest < 225 || brightest - darkest > 15
        }

        val rowScores = IntArray(height)

        for (y in 0 until height step 2) {
            var count = 0

            for (x in 0 until width step 2) {
                if (isColored(x, y)) count++
            }

            rowScores[y] = count
        }

        val columnScores = IntArray(width)

        for (x in 0 until width step 2) {
            var count = 0

            for (y in 0 until height step 2) {
                if (isColored(x, y)) count++
            }

            columnScores[x] = count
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

                    if (start == -1) {
                        start = i
                    }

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

            return if (bestStart >= 0 && bestEnd > bestStart) {
                Pair(bestStart, bestEnd)
            } else {
                null
            }
        }

        val horizontalBand = findBand(
            rowScores,
            width / 4,
            max(3, height / 100)
        ) ?: return null

        val verticalBand = findBand(
            columnScores,
            height / 4,
            max(3, width / 100)
        ) ?: return null

        val left = verticalBand.first
        val right = verticalBand.second
        val top = horizontalBand.first
        val bottom = horizontalBand.second

        val boardWidth = right - left
        val boardHeight = bottom - top

        if (boardWidth < 100 || boardHeight < 100) {
            return null
        }

        fun countRuns(
            start: Int,
            end: Int,
            active: (Int) -> Boolean
        ): Int {

            var runs = 0
            var inside = false
            val minimumRun = max(3, (end - start) / 40)

            var runLength = 0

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

        val bestRow = (top..bottom).maxByOrNull {
            rowScores[it]
        } ?: return null

        val bestColumn = (left..right).maxByOrNull {
            columnScores[it]
        } ?: return null

        val horizontalCells = countRuns(left, right) { x ->
            isColored(x, bestRow)
        }

        val verticalCells = countRuns(top, bottom) { y ->
            isColored(bestColumn, y)
        }

        if (horizontalCells !in 2..15) return null
        if (verticalCells !in 2..15) return null

        if (horizontalCells != verticalCells) return null

        return Detection(
            left,
            top,
            right,
            bottom,
            verticalCells,
            horizontalCells
        )
    }
}

