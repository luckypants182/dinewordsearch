package com.luckypantsstudios.dinewordsearch.ui.splash

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.luckypantsstudios.dinewordsearch.R
import com.luckypantsstudios.dinewordsearch.ui.theme.DineWordSearchTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SplashContentTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun headerFitsOverMotifInCompactAndLandscapeLayouts() {
        var width by mutableStateOf(320)
        var height by mutableStateOf(360)
        var dark by mutableStateOf(false)
        val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources

        composeRule.setContent {
            DineWordSearchTheme(darkTheme = dark) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.size(width.dp, height.dp).testTag("viewport")) {
                        SplashContent(Modifier.size(width.dp, height.dp))
                    }
                }
            }
        }

        for ((w, h) in listOf(320 to 360, 320 to 640, 360 to 320, 640 to 360)) {
            for (darkTheme in listOf(false, true)) {
                composeRule.runOnIdle {
                    width = w
                    height = h
                    dark = darkTheme
                }
                val viewport = composeRule.onNodeWithTag("viewport").fetchSemanticsNode().boundsInRoot
                val bounds = listOf(
                    R.string.splash_brand_tagline,
                    R.string.splash_brand_wordmark,
                    R.string.splash_brand_section_label
                ).map { id ->
                    val label = composeRule.onNodeWithText(resources.getString(id))
                    label.assertIsDisplayed()
                    val rect = label.fetchSemanticsNode().boundsInRoot
                    assertTrue(
                        "Header outside viewport at ${w}x$h, dark $darkTheme",
                        rect.left >= viewport.left && rect.top >= viewport.top &&
                            rect.right <= viewport.right && rect.bottom <= viewport.bottom
                    )
                    val layouts = mutableListOf<TextLayoutResult>()
                    label.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
                    assertTrue("Text layout not available", layouts.isNotEmpty())
                    assertFalse("Text overflow at ${w}x$h, dark $darkTheme", layouts.any { it.hasVisualOverflow })
                    rect
                }
                assertTrue(
                    "Header text overlaps at ${w}x$h, dark $darkTheme",
                    bounds.zipWithNext().all { (first, second) -> first.bottom <= second.top }
                )
            }
        }
    }
}
