package com.luckypantsstudios.dinewordsearch.data.puzzle

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class DailyDiscoveryRepositoryTest {
    private val date = LocalDate.of(1970, 1, 1)
    private val puzzleA = puzzle("a", 1)
    private val puzzleB = puzzle("b", 2)
    private val puzzleC = puzzle("c", 0)
    private val selections = InMemoryDailyDiscoveryDataSource()

    @Test
    fun selectionSurvivesRecreationAndCatalogChanges() {
        val firstCatalog = PuzzleCatalog(listOf(puzzleA, puzzleB))
        val first = DailyDiscoveryRepository(firstCatalog, selections).dailyPuzzle(date)
        val updatedCatalog = PuzzleCatalog(listOf(puzzleA.copy(order = 3), puzzleB, puzzleC))
        val recreated = DailyDiscoveryRepository(updatedCatalog, selections)

        assertEquals(puzzleA, first)
        assertEquals(puzzleA.id, recreated.dailyPuzzle(date)?.id)
        assertEquals(puzzleA.id, recreated.dailyPuzzle(date)?.id)
    }

    @Test
    fun removedPuzzleGetsStableFallback() {
        DailyDiscoveryRepository(PuzzleCatalog(listOf(puzzleA, puzzleB)), selections)
            .dailyPuzzle(date)
        val fallback = DailyDiscoveryRepository(
            PuzzleCatalog(listOf(puzzleB, puzzleC)),
            selections,
        ).dailyPuzzle(date)
        val afterAnotherUpdate = DailyDiscoveryRepository(
            PuzzleCatalog(listOf(puzzleA, puzzleB, puzzleC)),
            selections,
        )

        assertEquals(puzzleC, fallback)
        assertEquals(puzzleC, afterAnotherUpdate.dailyPuzzle(date))
    }

    @Test
    fun nextDayDoesNotRepeatSavedPuzzleAfterCatalogChanges() {
        val first = DailyDiscoveryRepository(PuzzleCatalog(listOf(puzzleA, puzzleB)), selections)
            .dailyPuzzle(date)
        val updatedCatalog = PuzzleCatalog(listOf(puzzleA, puzzleB, puzzleC))
        val secondDay = date.plusDays(1)
        assertEquals(first, updatedCatalog.puzzleForDate(secondDay))

        val repository = DailyDiscoveryRepository(updatedCatalog, selections)
        val next = repository.dailyPuzzle(secondDay)

        assertNotEquals(first, next)
        assertEquals(next, repository.dailyPuzzle(secondDay))
    }

    @Test
    fun emptyCatalogDoesNotSaveASelectionAndOnePuzzleCanRepeat() {
        assertNull(DailyDiscoveryRepository(PuzzleCatalog(), selections).dailyPuzzle(date))
        assertNull(selections.selectedPuzzleId(date))

        val repository = DailyDiscoveryRepository(PuzzleCatalog(listOf(puzzleA)), selections)
        assertEquals(puzzleA, repository.dailyPuzzle(date))
        assertEquals(puzzleA, repository.dailyPuzzle(date.plusDays(1)))
    }

    @Test
    fun temporaryEmptyCatalogDoesNotEraseSavedSelection() {
        val firstCatalog = PuzzleCatalog(listOf(puzzleA, puzzleB))
        val original = DailyDiscoveryRepository(firstCatalog, selections).dailyPuzzle(date)

        assertNull(DailyDiscoveryRepository(PuzzleCatalog(), selections).dailyPuzzle(date))
        assertEquals(original?.id, selections.selectedPuzzleId(date))
        assertEquals(original, DailyDiscoveryRepository(firstCatalog, selections).dailyPuzzle(date))
    }

    @Test
    fun clockUsesItsLocalDateAtUtcDateBoundary() {
        val catalog = PuzzleCatalog(listOf(puzzleA, puzzleB))
        val clock = Clock.fixed(
            Instant.parse("2026-01-02T02:00:00Z"),
            ZoneId.of("America/Los_Angeles"),
        )
        val repository = DailyDiscoveryRepository(catalog, selections, clock)

        assertEquals(catalog.puzzleForDate(LocalDate.of(2026, 1, 1)), repository.dailyPuzzle())
        assertEquals(
            repository.dailyPuzzle()?.id,
            selections.selectedPuzzleId(LocalDate.of(2026, 1, 1)),
        )
        assertNull(selections.selectedPuzzleId(LocalDate.of(2026, 1, 2)))
    }

    @Test
    fun storageFailureIsReported() {
        val failingSource = object : DailyDiscoveryDataSource {
            override fun selectedPuzzleId(date: LocalDate): String? = null
            override fun saveSelection(date: LocalDate, puzzleId: String) {
                error("Storage failed")
            }
        }
        val repository = DailyDiscoveryRepository(PuzzleCatalog(listOf(puzzleA)), failingSource)

        assertThrows(IllegalStateException::class.java) { repository.dailyPuzzle(date) }
    }

    private fun puzzle(id: String, order: Int) = Puzzle(
        id = id,
        categoryId = "nature",
        title = id,
        difficulty = PuzzleDifficulty.EASY,
        gridWidth = 10,
        gridHeight = 10,
        order = order,
    )

    private class InMemoryDailyDiscoveryDataSource : DailyDiscoveryDataSource {
        private val selections = mutableMapOf<LocalDate, String>()

        override fun selectedPuzzleId(date: LocalDate): String? = selections[date]

        override fun saveSelection(date: LocalDate, puzzleId: String) {
            selections[date] = puzzleId
        }
    }
}
