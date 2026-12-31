package com.luckypantsstudios.dinewordsearch.data.progress

import java.time.LocalDate

interface PuzzleProgressDataSource {
    fun completedPuzzleIds(): Set<String>

    fun completedDates(): Set<LocalDate>

    fun markPuzzleCompleted(puzzleId: String, completionDate: LocalDate)
}
