package com.luckypantsstudios.dinewordsearch.ui.splash

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.luckypantsstudios.dinewordsearch.R
import com.luckypantsstudios.dinewordsearch.ui.components.splash.SplashBrandHeader
import com.luckypantsstudios.dinewordsearch.ui.theme.DineWordSearchTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SplashHeaderTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun headerRemainsVisibleWhenSystemThemeChanges() {
        var systemDark by mutableStateOf(false)
        val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources

        composeRule.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                    if (systemDark) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                DineWordSearchTheme {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = MaterialTheme.colorScheme.background
                    ) { innerPadding ->
                        SplashBrandHeader(modifier = Modifier.padding(innerPadding))
                    }
                }
            }
        }

        fun assertHeaderDisplayed() {
            composeRule.onNodeWithText(resources.getString(R.string.splash_brand_tagline)).assertIsDisplayed()
            composeRule.onNodeWithText(resources.getString(R.string.splash_brand_wordmark)).assertIsDisplayed()
            composeRule.onNodeWithText(resources.getString(R.string.splash_brand_section_label)).assertIsDisplayed()
        }

        assertHeaderDisplayed()
        composeRule.runOnIdle { systemDark = true }
        assertHeaderDisplayed()
    }

    @Test
    fun headerTextFitsCompactAndLargeFontLayoutsInBothThemes() {
        var width by mutableStateOf(320)
        var height by mutableStateOf(360)
        var fontScale by mutableStateOf(1f)
        var dark by mutableStateOf(false)
        val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources

        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                DineWordSearchTheme(darkTheme = dark) {
                    Box(Modifier.size(width.dp, height.dp).testTag("viewport")) {
                        SplashBrandHeader()
                    }
                }
            }
        }

        for ((w, h) in listOf(320 to 360, 320 to 640, 360 to 320, 360 to 640, 411 to 800)) {
            for (scale in listOf(1f, 1.5f, 2f)) {
                for (darkTheme in listOf(false, true)) {
                    composeRule.runOnIdle {
                        width = w
                        height = h
                        fontScale = scale
                        dark = darkTheme
                    }
                    val viewport = composeRule.onNodeWithTag("viewport").fetchSemanticsNode().boundsInRoot
                    val labels = listOf(
                        R.string.splash_brand_tagline,
                        R.string.splash_brand_wordmark,
                        R.string.splash_brand_section_label
                    ).map { composeRule.onNodeWithText(resources.getString(it)) }
                    val bounds = labels.mapIndexed { index, label ->
                        label.assertIsDisplayed()
                        val node = label.fetchSemanticsNode()
                        assertTrue(
                            "Text outside viewport at ${w}x$h, scale $scale, dark $darkTheme",
                            node.boundsInRoot.left >= viewport.left &&
                                node.boundsInRoot.top >= viewport.top &&
                                node.boundsInRoot.right <= viewport.right &&
                                node.boundsInRoot.bottom <= viewport.bottom
                        )
                        label.assertTextDoesNotOverflow("label $index at ${w}x$h, scale $scale, dark $darkTheme")
                        node.boundsInRoot
                    }
                    val density = composeRule.density.density
                    val expectedTopPadding = if (h < 560) 16 else 32
                    assertEquals(
                        "Unexpected header top padding at ${w}x$h",
                        expectedTopPadding * density,
                        bounds.first().top - viewport.top,
                        1f
                    )
                    assertTrue(
                        "Header text overlaps at ${w}x$h, scale $scale, dark $darkTheme",
                        bounds.zipWithNext().all { (first, second) -> first.bottom <= second.top }
                    )
                }
            }
        }
    }

    private fun SemanticsNodeInteraction.assertTextDoesNotOverflow(context: String) {
        val layouts = mutableListOf<TextLayoutResult>()
        performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        assertTrue("Text layout not available", layouts.isNotEmpty())
        assertFalse("Text layout overflows: $context", layouts.any { it.hasVisualOverflow })
    }
}
