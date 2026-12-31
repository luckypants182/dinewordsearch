package com.luckypantsstudios.dinewordsearch.data.puzzle

import java.time.LocalDate

interface DailyDiscoveryDataSource {
    fun selectedPuzzleId(date: LocalDate): String?

    fun saveSelection(date: LocalDate, puzzleId: String)
}
