package com.luckypantsstudios.dinewordsearch.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.NavType
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.luckypantsstudios.dinewordsearch.data.puzzle.DailyDiscoveryRepository
import com.luckypantsstudios.dinewordsearch.data.puzzle.SharedPreferencesDailyDiscoveryDataSource
import com.luckypantsstudios.dinewordsearch.data.puzzle.StarterPuzzleContent
import com.luckypantsstudios.dinewordsearch.ui.components.mainmenu.MainMenuView
import com.luckypantsstudios.dinewordsearch.ui.components.splash.SplashView
import com.luckypantsstudios.dinewordsearch.ui.theme.DineWordSearchTheme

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
                    var dailyPuzzle by remember(dailyDiscoveryRepository) {
                        mutableStateOf(dailyDiscoveryRepository.dailyPuzzle())
                    }
                    // The date may have changed while the menu was hidden or in the background.
                    LifecycleResumeEffect(dailyDiscoveryRepository) {
                        dailyPuzzle = dailyDiscoveryRepository.dailyPuzzle()
                        onPauseOrDispose {}
                    }
                    MainMenuView(
                        modifier = Modifier.fillMaxSize(),
                        onBackClick = { navController.popBackStack() },
                        dailyPuzzle = dailyPuzzle,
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
