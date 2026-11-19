package com.luckypantsstudios.dinewordsearch.ui.components.splash

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.SubcomposeMeasureScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import com.luckypantsstudios.dinewordsearch.R
import com.luckypantsstudios.dinewordsearch.ui.theme.DineWordSearchTheme
import com.luckypantsstudios.dinewordsearch.ui.theme.SplashViewDimensions
import com.luckypantsstudios.dinewordsearch.ui.theme.UISpacing
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private const val MinimumFontScale = 0.1f
private const val FontScaleReductionFactor = 0.9f
private const val CompactLayoutGapCount = 4
private const val MinimumHeaderClearanceGapCount = 2
private const val HorizontalPaddingSides = 2
private const val GapsBetweenContent = 3

private data class SplashPositions(
    val headerTop: Int,
    val motifTop: Int,
    val motifHeight: Int,
    val messageTop: Int,
    val buttonTop: Int
)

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
fun SplashView(
    modifier: Modifier = Modifier,
    onGetStartedClick: () -> Unit = {}
) {
    val motifSize = painterResource(R.drawable.splash_motif).intrinsicSize
    val motifAspectRatio = motifSize.width / motifSize.height
    val density = LocalDensity.current
    SubcomposeLayout(modifier = modifier) { constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val contentConstraints = Constraints(maxWidth = width)
        val fontScale = findFittingFontScale(density, contentConstraints, height, onGetStartedClick)

        val content = subcompose("content") {
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                SplashElements(onGetStartedClick, height)
            }
        }.map { it.measure(contentConstraints) }
        val (header, message, button) = content
        val positions = calculateSplashPositions(width, height, motifAspectRatio, header, message, button)

        val motif = subcompose("motif") {
            SplashMotif(Modifier.testTag("splash_motif"))
        }.single().measure(Constraints.fixed(width, positions.motifHeight))
        layout(width, height) {
            motif.placeRelative(0, positions.motifTop)
            header.placeRelative(0, positions.headerTop)
            message.placeRelative(0, positions.messageTop)
            button.placeRelative(0, positions.buttonTop)
        }
    }
}

private fun SubcomposeMeasureScope.findFittingFontScale(
    density: Density,
    contentConstraints: Constraints,
    viewportHeight: Int,
    onGetStartedClick: () -> Unit
): Float {
    val minimumGap = UISpacing.Small.roundToPx()
    var fontScale = density.fontScale
    do {
        val currentScale = fontScale
        // Measure a semantics-free copy to find a fitting scale before composing visible content.
        val measuredContent = subcompose(currentScale) {
            CompositionLocalProvider(LocalDensity provides Density(density.density, currentScale)) {
                Column(Modifier.clearAndSetSemantics {}) {
                    SplashElements(onGetStartedClick, viewportHeight)
                }
            }
        }.single().measure(contentConstraints)
        val contentHeight = measuredContent.height + CompactLayoutGapCount * minimumGap
        if (contentHeight <= viewportHeight || fontScale <= MinimumFontScale) break
        fontScale = (fontScale * FontScaleReductionFactor).coerceAtLeast(MinimumFontScale)
    } while (true)
    return fontScale
}

private fun SubcomposeMeasureScope.calculateSplashPositions(
    width: Int,
    height: Int,
    motifAspectRatio: Float,
    header: Placeable,
    message: Placeable,
    button: Placeable
): SplashPositions {
    val minimumGap = UISpacing.Small.roundToPx()
    val preferredGap = UISpacing.Large.roundToPx()
    val maxMotifWidth = SplashViewDimensions.MotifMaxWidth.roundToPx()
    val availableMotifWidth = (width - HorizontalPaddingSides * preferredGap).coerceAtLeast(0)
    val preferredMotifHeight = (min(availableMotifWidth, maxMotifWidth) / motifAspectRatio).roundToInt()
    val spaceAboveMotif = header.height + MinimumHeaderClearanceGapCount * minimumGap
    val spaceBelowMotif = preferredGap + message.height + preferredGap + button.height + preferredGap
    val preferredHeight = preferredMotifHeight + 2 * max(spaceAboveMotif, spaceBelowMotif)

    val headerTop: Int
    val motifHeight: Int
    val buttonTop: Int
    if (preferredHeight <= height) {
        motifHeight = preferredMotifHeight
        headerTop = splashHeaderTop(
            width, height, preferredGap, maxMotifWidth, motifAspectRatio, header.height
        )
        buttonTop = height - preferredGap - button.height
    } else {
        val availableSpace = (height - header.height - message.height - button.height).coerceAtLeast(0)
        val gap = min(preferredGap, availableSpace / CompactLayoutGapCount)
        motifHeight = min(preferredMotifHeight, (availableSpace - CompactLayoutGapCount * gap).coerceAtLeast(0))
        headerTop = gap
        buttonTop = height - gap - button.height
    }
    val headerBottom = headerTop + header.height
    val availableGapSpace = buttonTop - headerBottom - motifHeight - message.height
    val motifTop = headerBottom + availableGapSpace / GapsBetweenContent
    val messageTop = motifTop + motifHeight +
        (buttonTop - motifTop - motifHeight - message.height) / 2
    return SplashPositions(headerTop, motifTop, motifHeight, messageTop, buttonTop)
}

@Composable
private fun SplashElements(onGetStartedClick: () -> Unit, viewportHeight: Int) {
    val viewportHeightDp = with(LocalDensity.current) { viewportHeight.toDp() }
    SplashBrandHeader(
        modifier = Modifier.heightIn(max = viewportHeightDp).testTag("splash_header"),
        centered = true
    )
    SplashMessage(Modifier.testTag("splash_message"))
    Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = UISpacing.Large),
        contentAlignment = Alignment.Center
    ) {
        SplashGetStartedButton(
            onClick = onGetStartedClick,
            modifier = Modifier.widthIn(max = SplashViewDimensions.ButtonMaxWidth).fillMaxWidth()
        )
    }
}

@Preview(name = "Light", widthDp = 360, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark", widthDp = 360, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SplashViewPreview() {
    DineWordSearchTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            SplashView(Modifier.fillMaxSize())
        }
    }
}
