package com.luckypantsstudios.dinewordsearch.data.puzzle

import android.content.Context
import android.content.SharedPreferences
import java.time.LocalDate

class SharedPreferencesDailyDiscoveryDataSource(
    private val sharedPreferences: SharedPreferences,
) : DailyDiscoveryDataSource {
    override fun selectedPuzzleId(date: LocalDate): String? =
        sharedPreferences.getString("$SELECTION_PREFIX$date", null)

    override fun saveSelection(date: LocalDate, puzzleId: String) {
        require(puzzleId.isNotBlank()) { "Puzzle ID must not be blank" }
        val persisted = sharedPreferences.edit()
            .putString("$SELECTION_PREFIX$date", puzzleId)
            .commit()
        check(persisted) { "Failed to persist Daily Discovery selection for $date" }
    }

    companion object {
        private const val PREFERENCES_NAME = "daily_discovery"
        private const val SELECTION_PREFIX = "selection:"

        fun from(context: Context): SharedPreferencesDailyDiscoveryDataSource =
            SharedPreferencesDailyDiscoveryDataSource(
                context.applicationContext.getSharedPreferences(
                    PREFERENCES_NAME,
                    Context.MODE_PRIVATE,
                ),
            )
    }
}
