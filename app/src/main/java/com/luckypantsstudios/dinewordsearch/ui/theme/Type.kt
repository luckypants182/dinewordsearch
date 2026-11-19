package com.luckypantsstudios.dinewordsearch.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.luckypantsstudios.dinewordsearch.R

val NavajoTimesNewRoman = FontFamily(
    Font(R.font.navajo_times_new_roman, FontWeight.Normal)
)

val NavajoVerdana = FontFamily(
    Font(R.font.navajo_verdana, FontWeight.Normal)
)

val Verdana = FontFamily(
    Font(R.font.verdana, FontWeight.Normal)
)

val SplashWordmark = TextStyle(
    fontFamily = NavajoVerdana,
    fontWeight = FontWeight.Normal,
    fontSize = 72.sp,
    lineHeight = 80.sp
)

val SplashHeadline = TextStyle(
    fontFamily = Verdana,
    fontWeight = FontWeight.Normal,
    fontSize = 28.sp,
    lineHeight = 36.sp
)

val SplashSectionLabel = TextStyle(
    fontFamily = Verdana,
    fontWeight = FontWeight.Bold,
    fontSize = 12.sp,
    lineHeight = 18.sp,
    letterSpacing = 3.sp
)

val SplashTagline = TextStyle(
    fontFamily = Verdana,
    fontWeight = FontWeight.Normal,
    fontSize = 12.sp,
    lineHeight = 18.sp
)

val SplashBody = TextStyle(
    fontFamily = Verdana,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 20.sp
)

val SplashDescription = SplashBody.copy(fontFamily = NavajoVerdana)

val SplashButtonLabel = TextStyle(
    fontFamily = Verdana,
    fontWeight = FontWeight.Bold,
    fontSize = 16.sp,
    lineHeight = 24.sp
)

private val DefaultTypography = Typography()

val Typography = Typography(
    displayLarge = SplashWordmark,
    displayMedium = DefaultTypography.displayMedium.copy(fontFamily = Verdana),
    displaySmall = DefaultTypography.displaySmall.copy(fontFamily = Verdana),
    headlineLarge = SplashHeadline,
    headlineMedium = DefaultTypography.headlineMedium.copy(fontFamily = Verdana),
    headlineSmall = DefaultTypography.headlineSmall.copy(fontFamily = Verdana),
    titleLarge = DefaultTypography.titleLarge.copy(fontFamily = Verdana),
    titleMedium = DefaultTypography.titleMedium.copy(fontFamily = Verdana),
    titleSmall = DefaultTypography.titleSmall.copy(fontFamily = Verdana),
    bodyLarge = SplashBody,
    bodyMedium = SplashBody,
    bodySmall = DefaultTypography.bodySmall.copy(fontFamily = Verdana),
    labelSmall = SplashTagline,
    labelMedium = SplashSectionLabel,
    labelLarge = SplashButtonLabel
)