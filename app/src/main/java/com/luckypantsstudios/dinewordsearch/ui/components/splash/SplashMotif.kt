package com.luckypantsstudios.dinewordsearch.ui.components.splash

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.luckypantsstudios.dinewordsearch.R
import com.luckypantsstudios.dinewordsearch.ui.theme.DineWordSearchTheme
import com.luckypantsstudios.dinewordsearch.ui.theme.LocalSplashMotifAlpha
import com.luckypantsstudios.dinewordsearch.ui.theme.LocalSplashMotifColor
import com.luckypantsstudios.dinewordsearch.ui.theme.SplashViewDimensions
import com.luckypantsstudios.dinewordsearch.ui.theme.UISpacing

@Composable
fun SplashMotif(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().padding(horizontal = UISpacing.Large)) {
        Image(
            painter = painterResource(R.drawable.splash_motif),
            contentDescription = null,
            modifier = Modifier.align(Alignment.Center)
                .widthIn(max = SplashViewDimensions.MotifMaxWidth)
                .fillMaxWidth()
                .fillMaxHeight(),
            contentScale = ContentScale.Fit,
            alpha = LocalSplashMotifAlpha.current,
            colorFilter = ColorFilter.tint(LocalSplashMotifColor.current)
        )
    }
}

@Preview(name = "Light", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SplashMotifPreview() {
    DineWordSearchTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            SplashMotif(Modifier.size(360.dp))
        }
    }
}
