package com.luckypantsstudios.dinewordsearch.ui.components.mainmenu

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luckypantsstudios.dinewordsearch.R
import com.luckypantsstudios.dinewordsearch.data.puzzle.PuzzleDifficulty
import com.luckypantsstudios.dinewordsearch.data.puzzle.Puzzle
import com.luckypantsstudios.dinewordsearch.data.puzzle.PuzzleRepository
import com.luckypantsstudios.dinewordsearch.ui.theme.DineWordSearchTheme
import com.luckypantsstudios.dinewordsearch.ui.theme.UISpacing

@Composable
fun MainMenuView(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    dailyPuzzle: Puzzle? = null,
    onPlayDailyPuzzle: (Puzzle) -> Unit = {},
    dailyPuzzleLoadFailed: Boolean = false,
    onRetryDailyPuzzle: () -> Unit = {},
) {
    BoxWithConstraints(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .testTag("main_menu_scroll_container")
                .padding(UISpacing.Large),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.main_menu_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            if (dailyPuzzleLoadFailed) {
                Text(
                    text = stringResource(R.string.daily_discovery_load_error),
                    modifier = Modifier.padding(top = UISpacing.Large),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
                TextButton(onClick = onRetryDailyPuzzle) {
                    Text(text = stringResource(R.string.daily_discovery_retry))
                }
            } else if (dailyPuzzle != null) {
                DailyDiscoveryCard(
                    puzzle = dailyPuzzle,
                    onPlayClick = { onPlayDailyPuzzle(dailyPuzzle) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = UISpacing.Large),
                )
            }
            Text(
                text = stringResource(R.string.main_menu_placeholder),
                modifier = Modifier.padding(top = UISpacing.Medium),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            TextButton(
                onClick = onBackClick,
                modifier = Modifier.padding(top = UISpacing.Large),
            ) {
                Text(text = stringResource(R.string.main_menu_back_to_splash))
            }
        }
    }
}

@Composable
fun DailyDiscoveryCard(
    puzzle: Puzzle,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.testTag("daily_discovery_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(UISpacing.Large),
        ) {
            Text(
                text = stringResource(R.string.daily_discovery_label).uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                ),
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = puzzle.title,
                modifier = Modifier.padding(top = UISpacing.Medium),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 30.sp,
                    lineHeight = 34.sp,
                ),
                color = MaterialTheme.colorScheme.onTertiary,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = UISpacing.Medium),
                horizontalArrangement = Arrangement.spacedBy(UISpacing.Medium),
            ) {
                Text(
                    text = "${puzzle.words.size} words",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.75f),
                )
                Text(
                    text = "\u2022",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.75f),
                )
                Text(
                    text = puzzle.difficulty.name.lowercase()
                        .replaceFirstChar { it.titlecase() },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.75f),
                )
            }
            Button(
                onClick = onPlayClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(top = UISpacing.Medium)
                    .testTag("daily_discovery_play_action"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Text(
                    text = stringResource(R.string.daily_discovery_play_action),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Start,
                    style = MaterialTheme.typography.labelLarge,
                )
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_right_alt),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Preview(name = "Light", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MainMenuViewPreview() {
    DineWordSearchTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            MainMenuView(onBackClick = {})
        }
    }
}

@Preview(
    name = "Daily Discovery - Light",
    showBackground = true,
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Daily Discovery - Dark",
    showBackground = true,
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun DailyDiscoveryCardPreview() {
    val words = PuzzleRepository().list()
        .first { it.id == "nature_animals" }
        .words
    
    DineWordSearchTheme {
        Surface(
            modifier = Modifier.padding(UISpacing.Large),
            color = MaterialTheme.colorScheme.background,
        ) {
            DailyDiscoveryCard(
                puzzle = Puzzle(
                    id = "nature_animals",
                    categoryId = "nature",
                    title = "Animals",
                    difficulty = PuzzleDifficulty.EASY,
                    gridWidth = 15,
                    gridHeight = 15,
                    order = 3,
                    words = words,
                ),
                onPlayClick = {},
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
