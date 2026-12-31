package com.luckypantsstudios.dinewordsearch.data.puzzle

import java.time.Clock
import java.time.LocalDate

class DailyDiscoveryRepository(
    private val catalog: PuzzleCatalog,
    private val dataSource: DailyDiscoveryDataSource,
    private val clock: Clock? = null,
) {
    fun dailyPuzzle(): Puzzle? =
        dailyPuzzle(currentDate())

    fun dailyPuzzle(localDate: LocalDate): Puzzle? = synchronized(selectionLock) {
        val savedId = dataSource.selectedPuzzleId(localDate)
        val savedPuzzle = savedId?.let { catalog.get(it) }
        if (savedPuzzle != null) return@synchronized savedPuzzle

        val candidate = catalog.puzzleForDate(localDate) ?: return@synchronized null
        val previousId = if (localDate == LocalDate.MIN) {
            null
        } else {
            dataSource.selectedPuzzleId(localDate.minusDays(1))
        }
        val puzzles = catalog.list()
        val selected = if (puzzles.size > 1 && candidate.id == previousId) {
            puzzles[(puzzles.indexOf(candidate) + 1) % puzzles.size]
        } else {
            candidate
        }
        dataSource.saveSelection(localDate, selected.id)
        selected
    }

    private fun currentDate(): LocalDate =
        if (clock == null) LocalDate.now() else LocalDate.now(clock)

    private companion object {
        // Coordinate read-and-save across repository instances in this process.
        val selectionLock = Any()
    }
}
