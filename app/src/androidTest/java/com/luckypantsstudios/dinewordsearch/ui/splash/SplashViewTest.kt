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
import com.luckypantsstudios.dinewordsearch.ui.components.splash.SplashView
import com.luckypantsstudios.dinewordsearch.ui.theme.DineWordSearchTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SplashViewTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun headerSpacingUsesViewportHeightAcrossBreakpoint() {
        var height by mutableStateOf(550)
        val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources
        composeRule.setContent {
            DineWordSearchTheme {
                Box(Modifier.size(360.dp, height.dp).testTag("viewport")) {
                    SplashView(Modifier.size(360.dp, height.dp))
                }
            }
        }

        fun headerGap(): Float {
            val wordmark = composeRule.onNodeWithText(resources.getString(R.string.splash_brand_wordmark))
                .fetchSemanticsNode().boundsInRoot
            val label = composeRule.onNodeWithText(resources.getString(R.string.splash_brand_section_label))
                .fetchSemanticsNode().boundsInRoot
            return label.top - wordmark.bottom
        }

        val compactGap = headerGap()
        composeRule.runOnIdle { height = 570 }
        val regularGap = headerGap()
        val expectedDifference = with(composeRule.density) { 4.dp.toPx() }
        assertEquals(expectedDifference, regularGap - compactGap, 1f)
    }

    @Test
    fun messageIsCenteredAndHeaderHasTopSpacing() {
        var width by mutableStateOf(360)
        var height by mutableStateOf(592)
        val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources
        composeRule.setContent {
            DineWordSearchTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.size(width.dp, height.dp).testTag("viewport")) {
                        SplashView(Modifier.size(width.dp, height.dp))
                    }
                }
            }
        }

        for ((w, h) in listOf(360 to 592, 480 to 992, 800 to 1100)) {
            composeRule.runOnIdle {
                width = w
                height = h
            }
            val viewport = composeRule.onNodeWithTag("viewport").fetchSemanticsNode().boundsInRoot
            val header = composeRule.onNodeWithText(resources.getString(R.string.splash_brand_tagline))
                .fetchSemanticsNode().boundsInRoot
            val motif = composeRule.onNodeWithTag("splash_motif").fetchSemanticsNode().boundsInRoot
            val message = composeRule.onNodeWithTag("splash_message").fetchSemanticsNode().boundsInRoot
            val button = composeRule.onNodeWithText(resources.getString(R.string.splash_get_started))
                .fetchSemanticsNode().boundsInRoot
            val minimumHeaderSpacing = with(composeRule.density) { 24.dp.toPx() }
            assertTrue("Header top spacing at ${w}x$h", header.top - viewport.top >= minimumHeaderSpacing - 1f)
            assertEquals(
                "Message center at ${w}x$h",
                (motif.bottom + button.top) / 2f,
                message.center.y,
                1f
            )
        }
    }

    @Test
    fun motifIsCenteredBetweenHeaderAndMessage() {
        var width by mutableStateOf(320)
        var height by mutableStateOf(360)
        val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources
        composeRule.setContent {
            DineWordSearchTheme {
                Box(Modifier.size(width.dp, height.dp)) {
                    SplashView(Modifier.size(width.dp, height.dp))
                }
            }
        }

        for ((w, h) in listOf(320 to 360, 320 to 640, 360 to 592, 480 to 992, 800 to 1100)) {
            composeRule.runOnIdle {
                width = w
                height = h
            }
            val header = composeRule.onNodeWithTag("splash_header").fetchSemanticsNode().boundsInRoot
            val motif = composeRule.onNodeWithTag("splash_motif").fetchSemanticsNode().boundsInRoot
            val message = composeRule.onNodeWithTag("splash_message").fetchSemanticsNode().boundsInRoot
            val button = composeRule.onNodeWithText(resources.getString(R.string.splash_get_started))
                .fetchSemanticsNode().boundsInRoot

            if (w == 320 && h == 640) {
                assertTrue("Motif should be visible at ${w}x$h", motif.height > 0f)
            }
            if (motif.height > 0f) {
                assertEquals("Motif center at ${w}x$h", (header.bottom + message.top) / 2f, motif.center.y, 1f)
                assertEquals("Message center at ${w}x$h", (motif.bottom + button.top) / 2f, message.center.y, 1f)
                assertTrue("Components overlap at ${w}x$h", header.bottom <= motif.top && motif.bottom <= message.top)
            }
        }
    }

    @Test
    fun getStartedButtonIsCenteredAndLimitedTo360Dp() {
        var width by mutableStateOf(320)
        val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources
        composeRule.setContent {
            DineWordSearchTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.size(width.dp, 600.dp).testTag("viewport")) {
                        SplashView(Modifier.size(width.dp, 600.dp))
                    }
                }
            }
        }

        for (viewportWidth in listOf(320, 800)) {
            composeRule.runOnIdle { width = viewportWidth }
            val viewport = composeRule.onNodeWithTag("viewport").fetchSemanticsNode().boundsInRoot
            val button = composeRule.onNodeWithText(resources.getString(R.string.splash_get_started))
            button.assertIsDisplayed()
            val bounds = button.fetchSemanticsNode().boundsInRoot
            val expectedWidth = with(composeRule.density) {
                minOf(viewport.width - 48.dp.toPx(), 360.dp.toPx())
            }
            assertEquals("Button width at $viewportWidth dp", expectedWidth, bounds.width, 1f)
            assertEquals("Button center at $viewportWidth dp", viewport.center.x, bounds.center.x, 1f)
        }
    }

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
                        SplashView(Modifier.size(width.dp, height.dp))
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
