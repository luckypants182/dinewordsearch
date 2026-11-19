package com.luckypantsstudios.dinewordsearch.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.luckypantsstudios.dinewordsearch.ui.components.mainmenu.MainMenuView
import com.luckypantsstudios.dinewordsearch.ui.components.splash.SplashView
import com.luckypantsstudios.dinewordsearch.ui.theme.DineWordSearchTheme

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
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
                    MainMenuView(
                        modifier = Modifier.fillMaxSize(),
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
