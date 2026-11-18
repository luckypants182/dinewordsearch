package com.luckypantsstudios.dinewordsearch.ui.splash

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Constraints
import com.luckypantsstudios.dinewordsearch.R
import kotlin.math.min
import kotlin.math.roundToInt

internal fun splashHeaderTop(
    width: Int,
    height: Int,
    horizontalPadding: Int,
    maxMotifWidth: Int,
    motifAspectRatio: Float,
    headerHeight: Int
): Int {
    val motifWidth = min((width - 2 * horizontalPadding).coerceAtLeast(0), maxMotifWidth)
    val motifHeight = min(height.toFloat(), motifWidth / motifAspectRatio)
    val spaceAboveMotif = (height - motifHeight) / 2f
    return ((spaceAboveMotif - headerHeight) / 2f).roundToInt().coerceAtLeast(0)
}

@Composable
fun SplashContent(modifier: Modifier = Modifier) {
    val motifSize = painterResource(R.drawable.splash_motif).intrinsicSize
    Layout(
        modifier = modifier,
        content = {
            SplashMotif()
            SplashBrandHeader(centered = true)
        }
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val motif = measurables[0].measure(Constraints.fixed(width, height))
        val header = measurables[1].measure(Constraints(maxWidth = width, maxHeight = height))
        val headerTop = splashHeaderTop(
            width,
            height,
            SplashMotifHorizontalPadding.roundToPx(),
            SplashMotifMaxWidth.roundToPx(),
            motifSize.width / motifSize.height,
            header.height
        )
        layout(width, height) {
            motif.placeRelative(0, 0)
            header.placeRelative(0, headerTop)
        }
    }
}
