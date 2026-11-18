package com.luckypantsstudios.dinewordsearch.ui.splash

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
import androidx.compose.ui.unit.dp
import com.luckypantsstudios.dinewordsearch.R
import com.luckypantsstudios.dinewordsearch.ui.theme.DineWordSearchTheme
import com.luckypantsstudios.dinewordsearch.ui.theme.SplashSectionLabel
import com.luckypantsstudios.dinewordsearch.ui.theme.SplashTagline
import com.luckypantsstudios.dinewordsearch.ui.theme.SplashWordmark

@Composable
fun SplashBrandHeader(modifier: Modifier = Modifier, centered: Boolean = false) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val horizontalPadding = if (maxWidth < 360.dp) 16.dp else 24.dp
        val itemSpacing = if (maxHeight < 560.dp) 2.dp else 6.dp
        val topPadding = if (centered || maxHeight < 560.dp) 16.dp else 32.dp

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topPadding, bottom = 16.dp)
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
