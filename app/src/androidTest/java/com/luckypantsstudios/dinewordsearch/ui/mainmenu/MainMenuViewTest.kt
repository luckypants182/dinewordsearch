package com.luckypantsstudios.dinewordsearch.ui.mainmenu

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.luckypantsstudios.dinewordsearch.R
import com.luckypantsstudios.dinewordsearch.data.puzzle.Puzzle
import com.luckypantsstudios.dinewordsearch.data.puzzle.PuzzleDifficulty
import com.luckypantsstudios.dinewordsearch.data.vocabulary.WordEntry
import com.luckypantsstudios.dinewordsearch.ui.components.mainmenu.MainMenuView
import com.luckypantsstudios.dinewordsearch.ui.theme.DineWordSearchTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MainMenuViewTest {
    @get:Rule
    val composeRule = createComposeRule()
    private val dailyPuzzle = Puzzle(
        id = "daily_test",
        categoryId = "nature",
        title = "Animals",
        difficulty = PuzzleDifficulty.EASY,
        gridWidth = 15,
        gridHeight = 15,
        order = 1,
        words = (1..8).map { index ->
            WordEntry(id = "word_$index", writtenForm = "Word $index")
        },
    )

    @Test
    fun contentRemainsReachableAtLargeFontScaleOnCompactViewport() {
        val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 2f)) {
                DineWordSearchTheme {
                    Box(Modifier.size(360.dp, 320.dp)) {
                        MainMenuView(onBackClick = {}, dailyPuzzle = dailyPuzzle)
                    }
                }
            }
        }

        composeRule.onNodeWithText(resources.getString(R.string.main_menu_title)).assertIsDisplayed()
        composeRule.onNodeWithTag("daily_discovery_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(resources.getString(R.string.daily_discovery_play_action))
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun contentWidthIsCappedAndCenteredOnTabletViewport() {
        composeRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(0.5f, 1f)) {
                DineWordSearchTheme {
                    Box(Modifier.size(800.dp, 1100.dp)) {
                        MainMenuView(onBackClick = {}, dailyPuzzle = dailyPuzzle)
                    }
                }
            }
        }

        val viewport = composeRule.onNodeWithTag("main_menu_scroll_container")
            .fetchSemanticsNode().boundsInRoot
        assertEquals(300f, viewport.width, 1f)
        assertEquals(200f, viewport.center.x, 1f)
    }

    @Test
    fun playActionInvokesCallbackForDailyPuzzle() {
        var playedPuzzle: Puzzle? = null
        composeRule.setContent {
            DineWordSearchTheme {
                MainMenuView(
                    onBackClick = {},
                    dailyPuzzle = dailyPuzzle,
                    onPlayDailyPuzzle = { playedPuzzle = it },
                )
            }
        }

        composeRule.onNodeWithText("8 words").assertExists()
        composeRule.onNodeWithTag("daily_discovery_play_action").performScrollTo().performClick()
        assertEquals(dailyPuzzle, playedPuzzle)
    }
}
