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
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.luckypantsstudios.dinewordsearch.R
import com.luckypantsstudios.dinewordsearch.ui.components.mainmenu.MainMenuView
import com.luckypantsstudios.dinewordsearch.ui.theme.DineWordSearchTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MainMenuViewTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun contentRemainsReachableAtLargeFontScaleOnCompactViewport() {
        val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 2f)) {
                DineWordSearchTheme {
                    Box(Modifier.size(360.dp, 320.dp)) {
                        MainMenuView(onBackClick = {})
                    }
                }
            }
        }

        composeRule.onNodeWithText(resources.getString(R.string.main_menu_title)).assertIsDisplayed()
        composeRule.onNodeWithText(resources.getString(R.string.main_menu_back_to_splash))
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun contentWidthIsCappedAndCenteredOnTabletViewport() {
        composeRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(0.5f, 1f)) {
                DineWordSearchTheme {
                    Box(Modifier.size(800.dp, 1100.dp)) {
                        MainMenuView(onBackClick = {})
                    }
                }
            }
        }

        val viewport = composeRule.onNodeWithTag("main_menu_scroll_container")
            .fetchSemanticsNode().boundsInRoot
        assertEquals(300f, viewport.width, 1f)
        assertEquals(200f, viewport.center.x, 1f)
    }
}
