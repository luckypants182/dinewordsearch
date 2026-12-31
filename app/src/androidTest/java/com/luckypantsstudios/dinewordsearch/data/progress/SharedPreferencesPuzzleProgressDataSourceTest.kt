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

@RunWith(AndroidJUnit4::class)
class SharedPreferencesPuzzleProgressDataSourceTest {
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
            val repository = PuzzleProgressRepository(
                catalog,
                SharedPreferencesPuzzleProgressDataSource(preferences),
            )
            repository.markPuzzleCompleted(puzzle.id)

            val recreatedRepository = PuzzleProgressRepository(
                catalog,
                SharedPreferencesPuzzleProgressDataSource(preferences),
            )

            assertEquals(setOf(puzzle.id), recreatedRepository.completedPuzzleIds())
        } finally {
            check(preferences.edit().clear().commit()) { "Failed to clear test preferences" }
        }
    }

    private companion object {
        const val PREFERENCES_NAME = "puzzle_progress_test"
    }
}
