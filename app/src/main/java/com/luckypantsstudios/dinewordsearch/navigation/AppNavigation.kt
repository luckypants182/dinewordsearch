package com.luckypantsstudios.dinewordsearch.navigation

import android.util.Log
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavType
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.luckypantsstudios.dinewordsearch.data.puzzle.DailyDiscoveryRepository
import com.luckypantsstudios.dinewordsearch.data.puzzle.Puzzle
import com.luckypantsstudios.dinewordsearch.data.puzzle.SharedPreferencesDailyDiscoveryDataSource
import com.luckypantsstudios.dinewordsearch.data.puzzle.StarterPuzzleContent
import com.luckypantsstudios.dinewordsearch.ui.components.mainmenu.MainMenuView
import com.luckypantsstudios.dinewordsearch.ui.components.splash.SplashView
import com.luckypantsstudios.dinewordsearch.ui.theme.DineWordSearchTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
private fun rememberDailyDiscoveryRepository(): DailyDiscoveryRepository {
    val context = LocalContext.current
    return remember(context) {
        DailyDiscoveryRepository(
            StarterPuzzleContent.catalog,
            SharedPreferencesDailyDiscoveryDataSource.from(context),
        )
    }
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    dailyDiscoveryRepository: DailyDiscoveryRepository = rememberDailyDiscoveryRepository(),
) {
    DineWordSearchTheme {
        // Held above the NavHost so the card doesn't disappear while reloading on return.
        var dailyPuzzle by remember(dailyDiscoveryRepository) {
            mutableStateOf<Puzzle?>(null)
        }
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Destination.Splash.route,
                modifier = Modifier.fillMaxSize().padding(innerPadding)
            ) {
                composable(Destination.Splash.route) {
                    SplashView(
                        modifier = Modifier.fillMaxSize(),
                        onGetStartedClick = { navController.navigate(Destination.MainMenu.route) }
                    )
                }
                composable(Destination.MainMenu.route) {
                    val lifecycleOwner = LocalLifecycleOwner.current
                    var loadFailed by remember { mutableStateOf(false) }
                    var loadAttempt by remember { mutableIntStateOf(0) }
                    // Reload on every resume because the date may have changed. Selecting a
                    // puzzle can write to disk, so keep it off the main thread.
                    LaunchedEffect(dailyDiscoveryRepository, lifecycleOwner, loadAttempt) {
                        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                            try {
                                dailyPuzzle = withContext(Dispatchers.IO) {
                                    dailyDiscoveryRepository.dailyPuzzle()
                                }
                                loadFailed = false
                            } catch (e: CancellationException) {
                                // A subclass of IllegalStateException, so it must be caught first.
                                throw e
                            } catch (e: IllegalStateException) {
                                Log.w("AppNavigation", "Could not save the daily puzzle", e)
                                dailyPuzzle = null
                                loadFailed = true
                            }
                        }
                    }
                    MainMenuView(
                        modifier = Modifier.fillMaxSize(),
                        onBackClick = { navController.popBackStack() },
                        dailyPuzzle = dailyPuzzle,
                        dailyPuzzleLoadFailed = loadFailed,
                        onRetryDailyPuzzle = { loadAttempt++ },
                        dailyPuzzleWordCount = dailyPuzzle?.let {
                            StarterPuzzleContent.wordCount(it.id)
                        } ?: 0,
                        onPlayDailyPuzzle = { puzzle ->
                            navController.navigate(Destination.puzzleRoute(puzzle.id))
                        },
                    )
                }
                composable(
                    route = Destination.Puzzle.route,
                    arguments = listOf(
                        navArgument("puzzleId") { type = NavType.StringType }
                    ),
                ) { backStackEntry ->
                    val puzzleId = backStackEntry.arguments?.getString("puzzleId")
                    val puzzle = puzzleId?.let(StarterPuzzleContent.catalog::get)
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = androidx.compose.ui.Alignment.Center,
                    ) {
                        androidx.compose.foundation.layout.Column(
                            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = puzzle?.title ?: "Puzzle",
                                style = MaterialTheme.typography.headlineMedium,
                            )
                            androidx.compose.material3.TextButton(
                                onClick = { navController.popBackStack() },
                            ) {
                                Text(
                                    text = androidx.compose.ui.res.stringResource(
                                        com.luckypantsstudios.dinewordsearch.R.string.puzzle_launch_back
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
