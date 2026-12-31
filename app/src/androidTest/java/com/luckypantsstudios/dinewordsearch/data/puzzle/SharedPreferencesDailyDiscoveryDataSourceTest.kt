package com.luckypantsstudios.dinewordsearch.data.puzzle

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesDailyDiscoveryDataSourceTest {
    @Test
    fun selectionAndFallbackSurviveRepositoryRecreation() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val preferences = context.getSharedPreferences("daily_discovery_test", Context.MODE_PRIVATE)
        check(preferences.edit().clear().commit()) { "Failed to clear test preferences" }
        try {
            val date = LocalDate.of(1970, 1, 1)
            val a = puzzle("a", 1)
            val b = puzzle("b", 2)
            val c = puzzle("c", 0)
            val first = DailyDiscoveryRepository(
                PuzzleCatalog(listOf(a, b)),
                SharedPreferencesDailyDiscoveryDataSource(preferences),
            )
            assertEquals(a, first.dailyPuzzle(date))

            val updated = DailyDiscoveryRepository(
                PuzzleCatalog(listOf(a, b, c)),
                SharedPreferencesDailyDiscoveryDataSource(preferences),
            )
            assertEquals(a, updated.dailyPuzzle(date))
            assertEquals(b, updated.dailyPuzzle(date.plusDays(1)))

            val removed = DailyDiscoveryRepository(
                PuzzleCatalog(listOf(b, c)),
                SharedPreferencesDailyDiscoveryDataSource(preferences),
            )
            assertEquals(c, removed.dailyPuzzle(date))

            val restored = DailyDiscoveryRepository(
                PuzzleCatalog(listOf(a, b, c)),
                SharedPreferencesDailyDiscoveryDataSource(preferences),
            )
            assertEquals(c, restored.dailyPuzzle(date))
        } finally {
            check(preferences.edit().clear().commit()) { "Failed to clear test preferences" }
        }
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
}
