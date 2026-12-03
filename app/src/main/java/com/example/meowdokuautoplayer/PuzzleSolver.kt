
package com.example.meowdokuautoplayer

object PuzzleSolver {

    fun solve(
        size: Int,
        regions: Array<IntArray>,
        fixedColumns: List<Int>
    ): List<Int>? {

        if (size < 2 ||
            regions.size != size ||
            regions.any { it.size != size } ||
            fixedColumns.size != size ||
            fixedColumns.any { it !in 0..size }
        ) {
            return null
        }

        val regionIds = regions.flatMap { it.toList() }.distinct()

        if (regionIds.size != size) return null

        val usedColumns = BooleanArray(size)
        val usedRegions = mutableSetOf<Int>()
        val solution = IntArray(size)

        fun search(row: Int): Boolean {

            if (row == size) return true

            for (column in 0 until size) {

                if (fixedColumns[row] != 0 &&
                    fixedColumns[row] != column + 1
                ) continue

                val region = regions[row][column]

                if (usedColumns[column]) continue
                if (region in usedRegions) continue

                if (row > 0 &&
                    kotlin.math.abs(column - solution[row - 1]) <= 1
                ) continue

                usedColumns[column] = true
                usedRegions.add(region)
                solution[row] = column

                if (search(row + 1)) return true

                usedColumns[column] = false
                usedRegions.remove(region)
            }

            return false
        }

        return if (search(0)) {
            solution.map { it + 1 }
        } else {
            null
        }
    }
}
