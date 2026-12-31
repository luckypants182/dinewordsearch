package com.luckypantsstudios.dinewordsearch.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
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

        override fun selectedPuzzleId(date: LocalDate) = selections[date]

        override fun saveSelection(date: LocalDate, puzzleId: String) {
            selections[date] = puzzleId
        }
    }

    @Test
    fun returningToMainMenuOnANewDayShowsThatDaysPuzzle() {
        val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources
        val clock = MutableClock(Instant.parse("2026-01-01T12:00:00Z"))
        val repository = DailyDiscoveryRepository(
            StarterPuzzleContent.catalog,
            InMemoryDataSource(),
            clock,
        )
        val firstTitle = requireNotNull(repository.dailyPuzzle()).title
        composeRule.setContent { AppNavigation(dailyDiscoveryRepository = repository) }
        composeRule.onNodeWithText(resources.getString(R.string.splash_get_started)).performClick()
        composeRule.onNodeWithText(firstTitle).assertIsDisplayed()
        composeRule.onNodeWithText(resources.getString(R.string.daily_discovery_play_action)).performClick()

        clock.now = Instant.parse("2026-01-02T12:00:00Z")
        composeRule.onNodeWithText(resources.getString(R.string.puzzle_launch_back)).performClick()

        val secondTitle = requireNotNull(repository.dailyPuzzle()).title
        composeRule.onNodeWithText(secondTitle).assertIsDisplayed()
    }
}
