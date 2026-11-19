package com.luckypantsstudios.dinewordsearch.ui.splash

import android.content.res.Configuration
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.luckypantsstudios.dinewordsearch.R
import com.luckypantsstudios.dinewordsearch.ui.theme.DineWordSearchTheme
import kotlin.math.max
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
fun SplashContent(
    modifier: Modifier = Modifier,
    onGetStartedClick: () -> Unit = {}
) {
    val motifSize = painterResource(R.drawable.splash_motif).intrinsicSize
    BoxWithConstraints(modifier = modifier) {
        val viewportHeight = with(LocalDensity.current) { maxHeight.roundToPx() }
        Layout(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight),
            content = {
                SplashMotif()
                SplashBrandHeader(centered = true)
                SplashMessage()
                SplashGetStartedButton(
                    onClick = onGetStartedClick,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
                )
            }
        ) { measurables, constraints ->
            val width = constraints.maxWidth
            val header = measurables[1].measure(Constraints(maxWidth = width))
            val message = measurables[2].measure(Constraints(maxWidth = width))
            val button = measurables[3].measure(Constraints(maxWidth = width))
            val motifWidth = min(
                (width - 2 * SplashMotifHorizontalPadding.roundToPx()).coerceAtLeast(0),
                SplashMotifMaxWidth.roundToPx()
            )
            val motifHeight = (motifWidth / (motifSize.width / motifSize.height)).roundToInt()
            val gap = 24.dp.roundToPx()
            val buttonGap = 24.dp.roundToPx()
            val buttonBottomPadding = 24.dp.roundToPx()
            val height = max(
                viewportHeight,
                motifHeight + 2 * max(
                    header.height,
                    gap + message.height + buttonGap + button.height + buttonBottomPadding
                )
            )
            val motif = measurables[0].measure(Constraints.fixed(width, height))
            val headerTop = splashHeaderTop(
                width,
                height,
                SplashMotifHorizontalPadding.roundToPx(),
                SplashMotifMaxWidth.roundToPx(),
                motifSize.width / motifSize.height,
                header.height
            )
            val messageTop = (height + motifHeight) / 2 + gap
            val buttonTop = height - buttonBottomPadding - button.height
            layout(width, height) {
                motif.placeRelative(0, 0)
                header.placeRelative(0, headerTop)
                message.placeRelative(0, messageTop)
                button.placeRelative(0, buttonTop)
            }
        }
    }
}

@Preview(name = "Light", widthDp = 360, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark", widthDp = 360, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SplashContentPreview() {
    DineWordSearchTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            SplashContent(Modifier.fillMaxSize())
        }
    }
}
