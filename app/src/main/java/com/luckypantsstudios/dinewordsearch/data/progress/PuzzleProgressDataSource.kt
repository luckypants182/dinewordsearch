package com.luckypantsstudios.dinewordsearch.data.progress

interface PuzzleProgressDataSource {
    fun completedPuzzleIds(): Set<String>

    fun markPuzzleCompleted(puzzleId: String)
}
