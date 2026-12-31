package com.luckypantsstudios.dinewordsearch.data.puzzle

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

class PuzzleCatalogTest {
    private val puzzleA = Puzzle(
        id = "land_mesas",
        categoryId = "land_place",
        title = "Mesas",
        difficulty = PuzzleDifficulty.EASY,
        gridWidth = 10,
        gridHeight = 10,
        order = 2,
    )
    private val puzzleB = Puzzle(
        id = "land_canyon",
        categoryId = "land_place",
        title = "Canyon",
        difficulty = PuzzleDifficulty.MEDIUM,
        gridWidth = 12,
        gridHeight = 12,
        order = 1,
    )
    private val puzzleC = Puzzle(
        id = "nature_plants",
        categoryId = "nature",
        title = "Plants",
        difficulty = PuzzleDifficulty.HARD,
        gridWidth = 14,
        gridHeight = 14,
        order = 1,
    )

    @Test
    fun puzzlesAreListedInDeterministicOrder() {
        val catalog = PuzzleCatalog(listOf(puzzleA, puzzleC, puzzleB))

        assertEquals(
            listOf("land_canyon", "nature_plants", "land_mesas"),
            catalog.list().map { it.id },
        )
    }

    @Test
    fun puzzlesCanBeFilteredByCategoryAndRetrievedById() {
        val catalog = PuzzleCatalog(listOf(puzzleA, puzzleB, puzzleC))

        assertEquals(
            listOf("land_canyon", "land_mesas"),
            catalog.listByCategory("land_place").map { it.id },
        )
        assertEquals(puzzleC, catalog.get("nature_plants"))
        assertNull(catalog.get("unknown"))
    }

    @Test
    fun puzzleIdsMustBeUnique() {
        assertThrows(IllegalArgumentException::class.java) {
            PuzzleCatalog(listOf(puzzleA, puzzleA))
        }
    }

    @Test
    fun puzzleMetadataMustBeValid() {
        assertThrows(IllegalArgumentException::class.java) {
            puzzleA.copy(gridWidth = 0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            Puzzle(
                id = "",
                categoryId = "land_place",
                title = "Mesas",
                difficulty = PuzzleDifficulty.EASY,
                gridWidth = 10,
                gridHeight = 10,
                order = 1,
            )
        }
    }

    @Test
    fun repeatedRequestsOnOneLocalDateReturnTheSamePuzzle() {
        val catalog = PuzzleCatalog(listOf(puzzleA, puzzleB, puzzleC))
        val date = LocalDate.parse("2026-12-31")

        val first = catalog.puzzleForDate(date)
        val repeated = catalog.puzzleForDate(date)

        assertEquals(first, repeated)
    }

    @Test
    fun advancingTheDateChangesTheSelectionWhenMultiplePuzzlesExist() {
        val catalog = PuzzleCatalog(listOf(puzzleA, puzzleB, puzzleC))
        val firstDate = LocalDate.parse("2026-12-31")
        val nextDate = firstDate.plusDays(1)

        assertNotEquals(
            catalog.puzzleForDate(firstDate)?.id,
            catalog.puzzleForDate(nextDate)?.id,
        )
    }

    @Test
    fun emptyCatalogHasNoDailyPuzzle() {
        assertNull(PuzzleCatalog().puzzleForDate(LocalDate.parse("2026-12-31")))
    }

    @Test
    fun onePuzzleCatalogReturnsThatPuzzleEveryDate() {
        val catalog = PuzzleCatalog(listOf(puzzleA))

        assertEquals(puzzleA, catalog.puzzleForDate(LocalDate.parse("2026-12-31")))
        assertEquals(puzzleA, catalog.puzzleForDate(LocalDate.parse("2027-01-01")))
    }
}
