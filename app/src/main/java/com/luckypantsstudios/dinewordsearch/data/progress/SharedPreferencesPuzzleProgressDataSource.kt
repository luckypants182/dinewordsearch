package com.luckypantsstudios.dinewordsearch.data.progress

import android.content.Context
import android.content.SharedPreferences

class SharedPreferencesPuzzleProgressDataSource(
    private val sharedPreferences: SharedPreferences,
) : PuzzleProgressDataSource {
    override fun completedPuzzleIds(): Set<String> =
        sharedPreferences.all
            .asSequence()
            .filter { (key, value) -> key.startsWith(COMPLETED_PUZZLE_PREFIX) && value == true }
            .map { (key, _) -> key.removePrefix(COMPLETED_PUZZLE_PREFIX) }
            .toSet()

    override fun markPuzzleCompleted(puzzleId: String) {
        require(puzzleId.isNotBlank()) { "Puzzle ID must not be blank" }

        val persisted = sharedPreferences.edit()
            .putBoolean("$COMPLETED_PUZZLE_PREFIX$puzzleId", true)
            .commit()
        check(persisted) { "Failed to persist completion for puzzle '$puzzleId'" }
    }

    companion object {
        private const val PREFERENCES_NAME = "puzzle_progress"
        private const val COMPLETED_PUZZLE_PREFIX = "completed_puzzle:"

        fun from(context: Context): SharedPreferencesPuzzleProgressDataSource =
            SharedPreferencesPuzzleProgressDataSource(
                context.applicationContext.getSharedPreferences(
                    PREFERENCES_NAME,
                    Context.MODE_PRIVATE,
                ),
            )
    }
}
