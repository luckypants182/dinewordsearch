package com.luckypantsstudios.dinewordsearch.ui

import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.luckypantsstudios.dinewordsearch.R
import com.luckypantsstudios.dinewordsearch.data.puzzle.DailyDiscoveryDataSource
import com.luckypantsstudios.dinewordsearch.data.puzzle.DailyDiscoveryRepository
import com.luckypantsstudios.dinewordsearch.data.puzzle.StarterPuzzleContent
import com.luckypantsstudios.dinewordsearch.navigation.AppNavigation
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DailyDiscoveryRefreshTest {
    @get:Rule
    val composeRule = createComposeRule()

    private class MutableClock(var now: Instant) : Clock() {
        override fun getZone(): ZoneId = ZoneOffset.UTC
        override fun withZone(zone: ZoneId): Clock = this
        override fun instant(): Instant = now
    }

    private class InMemoryDataSource : DailyDiscoveryDataSource {
        private val selections = mutableMapOf<LocalDate, String>()

        @Volatile
        var savedOnMainThread = false

        @Volatile
        var failSaves = false

        override fun selectedPuzzleId(date: LocalDate) = selections[date]

        override fun saveSelection(date: LocalDate, puzzleId: String) {
            if (Looper.myLooper() == Looper.getMainLooper()) savedOnMainThread = true
            check(!failSaves) { "Storage failed" }
            selections[date] = puzzleId
        }
    }

    private fun waitForText(text: String) {
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun returningToMainMenuOnANewDayShowsThatDaysPuzzle() {
        val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources
        val clock = MutableClock(Instant.parse("2026-01-01T12:00:00Z"))
        val dataSource = InMemoryDataSource()
        val repository = DailyDiscoveryRepository(StarterPuzzleContent.catalog, dataSource, clock)
        // A separate store, so that only the app saves selections to the one under test.
        val expected = DailyDiscoveryRepository(StarterPuzzleContent.catalog, InMemoryDataSource())
        val firstTitle = requireNotNull(expected.dailyPuzzle(LocalDate.of(2026, 1, 1))).title
        val secondTitle = requireNotNull(expected.dailyPuzzle(LocalDate.of(2026, 1, 2))).title
        composeRule.setContent { AppNavigation(dailyDiscoveryRepository = repository) }
        composeRule.onNodeWithText(resources.getString(R.string.splash_get_started)).performClick()
        waitForText(firstTitle)
        composeRule.onNodeWithText(firstTitle).assertIsDisplayed()
        composeRule.onNodeWithText(resources.getString(R.string.daily_discovery_play_action)).performClick()

        clock.now = Instant.parse("2026-01-02T12:00:00Z")
        composeRule.onNodeWithText(resources.getString(R.string.puzzle_launch_back)).performClick()

        waitForText(secondTitle)
        composeRule.onNodeWithText(secondTitle).assertIsDisplayed()
        assertFalse(dataSource.savedOnMainThread)
    }

    @Test
    fun storageFailureShowsRetryThatRecovers() {
        val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources
        val dataSource = InMemoryDataSource().apply { failSaves = true }
        val repository = DailyDiscoveryRepository(StarterPuzzleContent.catalog, dataSource)
        val error = resources.getString(R.string.daily_discovery_load_error)
        composeRule.setContent { AppNavigation(dailyDiscoveryRepository = repository) }
        composeRule.onNodeWithText(resources.getString(R.string.splash_get_started)).performClick()
        waitForText(error)

        dataSource.failSaves = false
        composeRule.onNodeWithText(resources.getString(R.string.daily_discovery_retry)).performClick()

        waitForText(resources.getString(R.string.daily_discovery_play_action))
        composeRule.onNodeWithText(error).assertDoesNotExist()
    }
}
