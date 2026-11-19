package com.luckypantsstudios.dinewordsearch.ui.splash

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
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

class SplashMessageTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun messageIsReadableAcrossSizesAndThemes() {
        var width by mutableStateOf(320)
        var height by mutableStateOf(640)
        var fontScale by mutableStateOf(1f)
        var dark by mutableStateOf(false)
        val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources
        val headline = resources.getString(R.string.splash_headline)
        val visualCopy = resources.getString(R.string.splash_description)

        assertEquals("Find words.\nConnect with culture.", headline)
        assertEquals("Explore the land and everyday life\nof the Din4, one word at a time.", visualCopy)

        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                DineWordSearchTheme(darkTheme = dark) {
                    Surface(color = MaterialTheme.colorScheme.background) {
                        Box(Modifier.size(width.dp, height.dp).testTag("viewport")) {
                            SplashView(Modifier.size(width.dp, height.dp))
                        }
                    }
                }
            }
        }

        for ((w, h) in listOf(320 to 360, 320 to 640, 360 to 320, 360 to 592, 411 to 800)) {
            for (scale in listOf(1f, 1.5f, 2f)) {
                for (darkTheme in listOf(false, true)) {
                    composeRule.runOnIdle {
                        width = w
                        height = h
                        fontScale = scale
                        dark = darkTheme
                    }
                    val headlineNode = composeRule.onNodeWithText(headline)
                    headlineNode.assertIsDisplayed()
                    val headlineLayouts = mutableListOf<TextLayoutResult>()
                    headlineNode.performSemanticsAction(SemanticsActions.GetTextLayoutResult) {
                        it(headlineLayouts)
                    }
                    assertTrue(headlineLayouts.isNotEmpty())
                    assertFalse("Headline overflow at ${w}x$h, scale $scale", headlineLayouts.any { it.hasVisualOverflow })

                    val copyNode = composeRule.onNodeWithText(visualCopy)
                    copyNode.assertIsDisplayed()
                    val copyLayouts = mutableListOf<TextLayoutResult>()
                    copyNode.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(copyLayouts) }
                    assertTrue(copyLayouts.isNotEmpty())
                    assertFalse("Supporting copy overflow at ${w}x$h, scale $scale", copyLayouts.any { it.hasVisualOverflow })

                    val viewport = composeRule.onNodeWithTag("viewport").fetchSemanticsNode().boundsInRoot
                    composeRule.onAllNodes(hasScrollAction()).assertCountEquals(0)
                    val bounds = listOf(
                        R.string.splash_brand_tagline,
                        R.string.splash_brand_wordmark,
                        R.string.splash_brand_section_label,
                        R.string.splash_headline,
                        R.string.splash_description,
                        R.string.splash_get_started
                    ).map { id ->
                        val node = composeRule.onNodeWithText(resources.getString(id))
                        node.assertIsDisplayed()
                        val rect = node.fetchSemanticsNode().boundsInRoot
                        assertTrue(
                            "Content outside viewport at ${w}x$h, scale $scale: ${resources.getString(id)}",
                            rect.left >= viewport.left && rect.top >= viewport.top &&
                                rect.right <= viewport.right && rect.bottom <= viewport.bottom
                        )
                        if (id != R.string.splash_get_started) {
                            val layouts = mutableListOf<TextLayoutResult>()
                            node.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
                            assertTrue("Text layout not available", layouts.isNotEmpty())
                            assertFalse(
                                "Text overflow at ${w}x$h, scale $scale: ${resources.getString(id)}",
                                layouts.any { it.hasVisualOverflow }
                            )
                        }
                        rect
                    }
                    assertTrue(
                        "Content overlaps at ${w}x$h, scale $scale",
                        bounds.zipWithNext().all { (first, second) -> first.bottom <= second.top }
                    )
                }
            }
        }
    }
}
