package com.luckypantsstudios.dinewordsearch.ui.splash

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.luckypantsstudios.dinewordsearch.ui.components.splash.SplashGetStartedButton
import com.luckypantsstudios.dinewordsearch.ui.theme.DineWordSearchTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.math.abs

class SplashGetStartedButtonTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun buttonHasSingleClearLabelAndInvokesCallback() {
        var clickCount = 0
        composeRule.setContent {
            DineWordSearchTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    SplashGetStartedButton(onClick = { clickCount++ })
                }
            }
        }

        val button = composeRule.onNodeWithText("Get started")
        button.assertIsEnabled().assertTextEquals("Get started")
        assertEquals(Role.Button, button.fetchSemanticsNode().config[SemanticsProperties.Role])
        val minimumTouchTarget = with(composeRule.density) { 48.dp.toPx() }
        assertTrue(button.fetchSemanticsNode().boundsInRoot.height >= minimumTouchTarget)
        assertTrue(button.fetchSemanticsNode().boundsInRoot.width >= minimumTouchTarget)
        assertTrue(
            !button.fetchSemanticsNode().config.contains(SemanticsProperties.ContentDescription)
        )
        button.performClick()
        composeRule.runOnIdle { assertEquals(1, clickCount) }
    }

    @Test
    fun disabledButtonDoesNotInvokeCallback() {
        var clickCount = 0
        composeRule.setContent {
            DineWordSearchTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    SplashGetStartedButton(onClick = { clickCount++ }, enabled = false)
                }
            }
        }

        composeRule.onNodeWithText("Get started")
            .assertIsNotEnabled()
            .performTouchInput { click() }
        composeRule.runOnIdle { assertEquals(0, clickCount) }
    }

    @Test
    fun arrowUsesButtonContentColorInBothThemesAndStates() {
        var dark by mutableStateOf(false)
        var enabled by mutableStateOf(true)
        var expectedColor = Color.Unspecified
        composeRule.setContent {
            DineWordSearchTheme(darkTheme = dark) {
                val colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
                val background = MaterialTheme.colorScheme.background
                expectedColor = if (enabled) {
                    colors.contentColor.compositeOver(colors.containerColor.compositeOver(background))
                } else {
                    colors.disabledContentColor.compositeOver(
                        colors.disabledContainerColor.compositeOver(background)
                    )
                }
                Surface(color = background) {
                    SplashGetStartedButton(
                        onClick = {},
                        modifier = Modifier.fillMaxWidth(),
                        enabled = enabled
                    )
                }
            }
        }

        for (darkTheme in listOf(false, true)) {
            for (buttonEnabled in listOf(false, true)) {
                composeRule.runOnIdle {
                    dark = darkTheme
                    enabled = buttonEnabled
                }
                val pixels = composeRule.onNodeWithText("Get started").captureToImage().toPixelMap()
                val inset = with(composeRule.density) { 16.dp.roundToPx() }
                val iconSize = with(composeRule.density) { 24.dp.roundToPx() }
                val centerY = pixels.height / 2
                val matchingPixels = (pixels.width - inset - iconSize until pixels.width - inset)
                    .sumOf { x ->
                        (centerY - iconSize / 2 until centerY + iconSize / 2).count { y ->
                            val actual = pixels[x, y]
                            abs(actual.red - expectedColor.red) < 0.04f &&
                                abs(actual.green - expectedColor.green) < 0.04f &&
                                abs(actual.blue - expectedColor.blue) < 0.04f
                        }
                    }
                assertTrue(
                    "Arrow color not visible for dark=$darkTheme enabled=$buttonEnabled",
                    matchingPixels > 0
                )
            }
        }
    }
}
