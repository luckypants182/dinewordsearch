package com.luckypantsstudios.dinewordsearch.ui.components.splash

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.luckypantsstudios.dinewordsearch.R
import com.luckypantsstudios.dinewordsearch.ui.theme.DineWordSearchTheme
import com.luckypantsstudios.dinewordsearch.ui.theme.SplashSectionLabel
import com.luckypantsstudios.dinewordsearch.ui.theme.SplashTagline
import com.luckypantsstudios.dinewordsearch.ui.theme.SplashWordmark
import com.luckypantsstudios.dinewordsearch.ui.theme.SplashViewDimensions
import com.luckypantsstudios.dinewordsearch.ui.theme.UISpacing

@Composable
fun SplashBrandHeader(modifier: Modifier = Modifier, centered: Boolean = false) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val horizontalPadding = if (maxWidth < SplashViewDimensions.CompactWidth) UISpacing.Medium else UISpacing.Large
        val itemSpacing = if (maxHeight < SplashViewDimensions.CompactHeight) {
            SplashViewDimensions.CompactHeaderItemSpacing
        } else {
            SplashViewDimensions.HeaderItemSpacing
        }
        val topPadding = if (centered || maxHeight < SplashViewDimensions.CompactHeight) UISpacing.Medium else UISpacing.ExtraLarge

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topPadding, bottom = UISpacing.Medium)
                .padding(horizontal = horizontalPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(itemSpacing)
        ) {
            Text(
                text = stringResource(R.string.splash_brand_tagline),
                modifier = Modifier.fillMaxWidth(),
                style = SplashTagline,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.splash_brand_wordmark),
                modifier = Modifier.fillMaxWidth(),
                style = SplashWordmark,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.splash_brand_section_label),
                modifier = Modifier.fillMaxWidth(),
                style = SplashSectionLabel,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(name = "Dark", showBackground = true, backgroundColor = 0xFF272B29, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Light", showBackground = true, backgroundColor = 0xFFF6EFE2, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun SplashBrandHeaderPreview() {
    DineWordSearchTheme {
        SplashBrandHeader()
    }
}
