package com.luckypantsstudios.dinewordsearch.data.puzzle

data class PuzzleWord(
    val puzzleId: String,
    val wordEntryId: String,
) {
    init {
        require(puzzleId.isNotBlank()) { "Puzzle ID must not be blank" }
        require(wordEntryId.isNotBlank()) { "Word entry ID must not be blank" }
    }
}
