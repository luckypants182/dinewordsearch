package com.luckypantsstudios.dinewordsearch.ui.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.luckypantsstudios.dinewordsearch.ui.components.splash.SplashMotif
import com.luckypantsstudios.dinewordsearch.ui.theme.DineWordSearchTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SplashMotifTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun motifRendersWithThemeOpacityAndTransparentBackground() {
        var dark by mutableStateOf(false)
        composeRule.setContent {
            DineWordSearchTheme(darkTheme = dark) {
                Box(Modifier.size(277.dp, 241.dp).background(Color.White).testTag("motif")) {
                    SplashMotif()
                }
            }
        }

        for ((darkTheme, expected) in listOf(false to 0.85f, true to (0.90f + 0.10f * 217f / 255f))) {
            composeRule.runOnIdle { dark = darkTheme }
            val pixels = composeRule.onNodeWithTag("motif").captureToImage().toPixelMap()
            val motifPixel = pixels[pixels.width / 2, pixels.height / 3]
            val backgroundPixel = pixels[0, 0]
            val sidePixel = pixels[(10 * composeRule.density.density).toInt(), pixels.height / 2]
            assertEquals(expected, motifPixel.red, 0.008f)
            assertEquals(expected, motifPixel.green, 0.008f)
            assertEquals(expected, motifPixel.blue, 0.008f)
            assertEquals(1f, backgroundPixel.red, 0.01f)
            assertEquals(1f, backgroundPixel.green, 0.01f)
            assertEquals(1f, backgroundPixel.blue, 0.01f)
            assertEquals(1f, sidePixel.red, 0.01f)
            assertEquals(1f, sidePixel.green, 0.01f)
            assertEquals(1f, sidePixel.blue, 0.01f)
        }
    }
}
