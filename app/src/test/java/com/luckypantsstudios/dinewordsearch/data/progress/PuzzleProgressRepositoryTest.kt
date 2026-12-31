package com.luckypantsstudios.dinewordsearch.data.progress

import com.luckypantsstudios.dinewordsearch.data.puzzle.Puzzle
import com.luckypantsstudios.dinewordsearch.data.puzzle.PuzzleCatalog
import com.luckypantsstudios.dinewordsearch.data.puzzle.PuzzleDifficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleProgressRepositoryTest {
    private val firstPuzzle = puzzle("nature_animals", "nature", 1)
    private val secondPuzzle = puzzle("nature_plants", "nature", 2)
    private val otherCategoryPuzzle = puzzle("land_mesas", "land_place", 1)
    private val catalog = PuzzleCatalog(
        listOf(firstPuzzle, secondPuzzle, otherCategoryPuzzle),
    )
    private val dataSource = InMemoryPuzzleProgressDataSource()
    private val repository = PuzzleProgressRepository(catalog, dataSource)

    @Test
    fun completionIsPersistedAndIdempotent() {
        repository.markPuzzleCompleted(firstPuzzle.id)
        repository.markPuzzleCompleted(firstPuzzle.id)

        assertTrue(repository.isPuzzleCompleted(firstPuzzle.id))
        assertEquals(setOf(firstPuzzle.id), repository.completedPuzzleIds())
    }

    @Test
    fun nextUnplayedPuzzleUsesPersistedCompletionsAndCatalogOrder() {
        assertEquals(firstPuzzle, repository.nextUnplayedPuzzle("nature"))

        repository.markPuzzleCompleted(firstPuzzle.id)

        assertEquals(secondPuzzle, repository.nextUnplayedPuzzle("nature"))
        repository.markPuzzleCompleted(secondPuzzle.id)
        assertNull(repository.nextUnplayedPuzzle("nature"))
    }

    @Test
    fun nextUnplayedPuzzleReturnsNullForUnknownOrEmptyCategory() {
        assertNull(repository.nextUnplayedPuzzle("unknown"))
    }

    @Test
    fun completionStateSurvivesRepositoryRecreation() {
        repository.markPuzzleCompleted(firstPuzzle.id)
        val recreatedRepository = PuzzleProgressRepository(catalog, dataSource)

        assertTrue(recreatedRepository.isPuzzleCompleted(firstPuzzle.id))
        assertEquals(secondPuzzle, recreatedRepository.nextUnplayedPuzzle("nature"))
    }

    @Test
    fun unknownPuzzleCannotBeMarkedCompleted() {
        assertThrows(IllegalArgumentException::class.java) {
            repository.markPuzzleCompleted("unknown")
        }

        assertFalse(repository.isPuzzleCompleted("unknown"))
        assertTrue(repository.completedPuzzleIds().isEmpty())
    }

    private fun puzzle(id: String, categoryId: String, order: Int) = Puzzle(
        id = id,
        categoryId = categoryId,
        title = id,
        difficulty = PuzzleDifficulty.EASY,
        gridWidth = 10,
        gridHeight = 10,
        order = order,
    )

    private class InMemoryPuzzleProgressDataSource : PuzzleProgressDataSource {
        private val completedIds = mutableSetOf<String>()

        override fun completedPuzzleIds(): Set<String> = completedIds.toSet()

        override fun markPuzzleCompleted(puzzleId: String) {
            completedIds += puzzleId
        }
    }
}
