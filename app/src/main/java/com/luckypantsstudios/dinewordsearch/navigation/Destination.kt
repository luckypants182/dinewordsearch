package com.luckypantsstudios.dinewordsearch.navigation

enum class Destination(val route: String) {
    Splash("splash"),
    MainMenu("main_menu"),
    Puzzle("puzzle/{puzzleId}");

    companion object {
        fun puzzleRoute(puzzleId: String): String = "puzzle/$puzzleId"
    }
}
