package com.luckypantsstudios.dinewordsearch.data.progress

import com.luckypantsstudios.dinewordsearch.data.puzzle.Puzzle
import com.luckypantsstudios.dinewordsearch.data.puzzle.PuzzleCatalog

class PuzzleProgressRepository(
    private val catalog: PuzzleCatalog,
    private val dataSource: PuzzleProgressDataSource,
) {
    fun completedPuzzleIds(): Set<String> = dataSource.completedPuzzleIds()

    fun isPuzzleCompleted(puzzleId: String): Boolean =
        puzzleId in dataSource.completedPuzzleIds()

    fun markPuzzleCompleted(puzzleId: String) {
        require(catalog.get(puzzleId) != null) {
            "Cannot mark unknown puzzle '$puzzleId' as completed"
        }
        dataSource.markPuzzleCompleted(puzzleId)
    }

    fun nextUnplayedPuzzle(categoryId: String): Puzzle? {
        val completedPuzzleIds = dataSource.completedPuzzleIds()
        return catalog.listByCategory(categoryId)
            .firstOrNull { it.id !in completedPuzzleIds }
    }
}
