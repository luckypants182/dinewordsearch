package com.luckypantsstudios.dinewordsearch.ui.theme

import android.content.res.Configuration
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ThemeTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun defaultThemeFollowsSystemMode() {
        var systemDark by mutableStateOf(false)
        var background = Color.Unspecified

        composeRule.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                    if (systemDark) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                DineWordSearchTheme {
                    val currentBackground = MaterialTheme.colorScheme.background
                    SideEffect { background = currentBackground }
                }
            }

            @Test
            fun explicitThemeAndDynamicColorSelectExpectedSchemes() {
                var dark by mutableStateOf(false)
                var dynamic by mutableStateOf(false)
                lateinit var actual: ColorScheme
                lateinit var expected: ColorScheme

                composeRule.setContent {
                    val context = LocalContext.current
                    val expectedScheme = if (dynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
                    } else {
                        if (dark) DarkColorScheme else LightColorScheme
                    }
                    DineWordSearchTheme(darkTheme = dark, dynamicColor = dynamic) {
                        val currentScheme = MaterialTheme.colorScheme
                        SideEffect {
                            actual = currentScheme
                            expected = expectedScheme
                        }
                    }
                }

                fun assertScheme() {
                    assertEquals(expected.primary, actual.primary)
                    assertEquals(expected.background, actual.background)
                    assertEquals(expected.surfaceVariant, actual.surfaceVariant)
                    assertEquals(expected.onSurfaceVariant, actual.onSurfaceVariant)
                }

                composeRule.runOnIdle {
                    assertScheme()
                    dark = true
                }
                composeRule.runOnIdle {
                    assertScheme()
                    dynamic = true
                }
                composeRule.runOnIdle {
                    assertScheme()
                    dark = false
                }
                composeRule.runOnIdle { assertScheme() }
            }
        }

        composeRule.runOnIdle {
            assertEquals(LightColors.background, background)
            systemDark = true
        }
        composeRule.runOnIdle {
            assertEquals(DarkColors.background, background)
        }
    }
}
