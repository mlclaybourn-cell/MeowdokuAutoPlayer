
package com.example.meowdokuautoplayer

import android.graphics.Bitmap
import android.graphics.Color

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

        return "Screenshot: ${bitmap.width} x ${bitmap.height}\n" +
            "Colored pixels sampled: $coloredPixels\n" +
            "Strongest row: ${rowCounts.maxOrNull() ?: 0}\n" +
            "Strongest column: ${columnCounts.maxOrNull() ?: 0}"
    }

    fun detect(bitmap: Bitmap): Detection? {
    val width = bitmap.width
    val height = bitmap.height

    if (width < 100 || height < 100) return null

    val left = (width * 0.2408f).toInt()
    val top = (height * 0.335f).toInt()
    val right = (width * 0.7592f).toInt()
    val bottom = (height * 0.778f).toInt()

    val rowCounts = IntArray(height)
    val columnCounts = IntArray(width)
    val hsv = FloatArray(3)

    for (y in top..bottom step 2) {
        for (x in left..right step 2) {
            Color.colorToHSV(bitmap.getPixel(x, y), hsv)

            if (hsv[1] > 0.12f && hsv[2] > 0.35f) {
                rowCounts[y]++
                columnCounts[x]++
            }
        }
    }

    fun countBands(values: IntArray, start: Int, end: Int): Int {
        val threshold = ((values.maxOrNull() ?: 0) * 0.30f).toInt()
        if (threshold == 0) return 0

        var bands = 0
        var insideBand = false

        for (i in start..end step 2) {
            val active = values[i] >= threshold

            if (active && !insideBand) {
                bands++
            }

            insideBand = active
        }

        return bands
    }

    val rows = countBands(rowCounts, top, bottom)
    val columns = countBands(columnCounts, left, right)

    return Detection(
        left = left,
        top = top,
        right = right,
        bottom = bottom,
        rows = rows,
        columns = columns
    )
    }
}
