package com.luckypantsstudios.dinewordsearch.data.progress

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.luckypantsstudios.dinewordsearch.data.puzzle.Puzzle
import com.luckypantsstudios.dinewordsearch.data.puzzle.PuzzleCatalog
import com.luckypantsstudios.dinewordsearch.data.puzzle.PuzzleDifficulty
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@RunWith(AndroidJUnit4::class)
class SharedPreferencesPuzzleProgressDataSourceTest {
    @Test
    fun repeatedPuzzleCompletionsPreserveStreakAcrossRecreation() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
        check(preferences.edit().clear().commit()) { "Failed to clear test preferences" }

        try {
            val firstDay = LocalDate.of(2026, 1, 1)
            val secondDay = firstDay.plusDays(1)
            val puzzle = Puzzle(
                id = "nature_animals",
                categoryId = "nature",
                title = "Animals",
                difficulty = PuzzleDifficulty.EASY,
                gridWidth = 15,
                gridHeight = 15,
                order = 1,
            )
            val dataSource = SharedPreferencesPuzzleProgressDataSource(preferences)
            dataSource.markPuzzleCompleted(puzzle.id, firstDay)
            dataSource.markPuzzleCompleted(puzzle.id, secondDay)
            dataSource.markPuzzleCompleted(puzzle.id, secondDay)

            val recreatedDataSource = SharedPreferencesPuzzleProgressDataSource(preferences)
            val repository = PuzzleProgressRepository(PuzzleCatalog(listOf(puzzle)), recreatedDataSource)

            assertEquals(setOf(puzzle.id), repository.completedPuzzleIds())
            assertEquals(setOf(firstDay, secondDay), recreatedDataSource.completedDates())
            assertEquals(2, repository.currentPuzzleStreak(secondDay))
        } finally {
            check(preferences.edit().clear().commit()) { "Failed to clear test preferences" }
        }
    }

    @Test
    fun completionSurvivesDataSourceAndRepositoryRecreation() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
        check(preferences.edit().clear().commit()) { "Failed to clear test preferences" }

        try {
            val puzzle = Puzzle(
                id = "nature_animals",
                categoryId = "nature",
                title = "Animals",
                difficulty = PuzzleDifficulty.EASY,
                gridWidth = 15,
                gridHeight = 15,
                order = 1,
            )
            val catalog = PuzzleCatalog(listOf(puzzle))
            val dataSource = SharedPreferencesPuzzleProgressDataSource(preferences)
            val clock = Clock.fixed(
                Instant.parse("2026-01-02T02:00:00Z"),
                ZoneId.of("America/Los_Angeles"),
            )
            val repository = PuzzleProgressRepository(
                catalog,
                dataSource,
                clock,
            )
            repository.markPuzzleCompleted(puzzle.id)

            val recreatedDataSource = SharedPreferencesPuzzleProgressDataSource(preferences)
            val recreatedRepository = PuzzleProgressRepository(catalog, recreatedDataSource)

            assertEquals(setOf(puzzle.id), recreatedRepository.completedPuzzleIds())
            assertEquals(setOf(LocalDate.of(2026, 1, 1)), recreatedDataSource.completedDates())
        } finally {
            check(preferences.edit().clear().commit()) { "Failed to clear test preferences" }
        }
    }

    private companion object {
        const val PREFERENCES_NAME = "puzzle_progress_test"
    }
}
