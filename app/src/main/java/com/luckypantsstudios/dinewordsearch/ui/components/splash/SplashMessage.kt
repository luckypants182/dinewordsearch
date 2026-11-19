package com.luckypantsstudios.dinewordsearch.ui.components.splash

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.luckypantsstudios.dinewordsearch.R
import com.luckypantsstudios.dinewordsearch.ui.theme.DineWordSearchTheme
import com.luckypantsstudios.dinewordsearch.ui.theme.SplashHeadline
import com.luckypantsstudios.dinewordsearch.ui.theme.SplashDescription
import com.luckypantsstudios.dinewordsearch.ui.theme.UISpacing

@Composable
internal fun SplashMessage(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = UISpacing.Large),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(UISpacing.Medium)
    ) {
        Text(
            text = stringResource(R.string.splash_headline),
            modifier = Modifier.fillMaxWidth(),
            style = SplashHeadline,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.splash_description),
            modifier = Modifier.fillMaxWidth().padding(UISpacing.Small),
            style = SplashDescription,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(name = "Light", widthDp = 360, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark", widthDp = 360, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SplashMessagePreview() {
    DineWordSearchTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            SplashMessage()
        }
    }
}
