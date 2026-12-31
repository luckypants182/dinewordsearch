package com.luckypantsstudios.dinewordsearch.data.progress

import com.luckypantsstudios.dinewordsearch.data.puzzle.Puzzle
import com.luckypantsstudios.dinewordsearch.data.puzzle.PuzzleCatalog
import java.time.Clock
import java.time.LocalDate

class PuzzleProgressRepository(
    private val catalog: PuzzleCatalog,
    private val dataSource: PuzzleProgressDataSource,
    private val clock: Clock = Clock.systemDefaultZone(),
) {
    fun completedPuzzleIds(): Set<String> = dataSource.completedPuzzleIds()

    fun isPuzzleCompleted(puzzleId: String): Boolean =
        puzzleId in dataSource.completedPuzzleIds()

    fun markPuzzleCompleted(puzzleId: String) {
        require(catalog.get(puzzleId) != null) {
            "Cannot mark unknown puzzle '$puzzleId' as completed"
        }
        dataSource.markPuzzleCompleted(puzzleId, LocalDate.now(clock))
    }

    fun currentPuzzleStreak(): Int =
        currentPuzzleStreak(LocalDate.now(clock))

    fun currentPuzzleStreak(today: LocalDate): Int {
        val completedDates = dataSource.completedDates()
            .filter { it <= today }

        if (today !in completedDates) return 0

        var streak = 0
        var date = today
        while (date in completedDates) {
            streak++
            date = date.minusDays(1)
        }
        return streak
    }

    fun lastPuzzleCompletionDate(): LocalDate? =
        lastPuzzleCompletionDate(LocalDate.now(clock))

    fun lastPuzzleCompletionDate(today: LocalDate): LocalDate? =
        dataSource.completedDates()
            .filter { it <= today }
            .maxOrNull()

    fun nextUnplayedPuzzle(categoryId: String): Puzzle? {
        val completedPuzzleIds = dataSource.completedPuzzleIds()
        return catalog.listByCategory(categoryId)
            .firstOrNull { it.id !in completedPuzzleIds }
    }
}
