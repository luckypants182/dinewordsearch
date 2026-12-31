package com.luckypantsstudios.dinewordsearch.data.puzzle

import com.luckypantsstudios.dinewordsearch.data.vocabulary.WordEntry

enum class PuzzleDifficulty {
    EASY,
    MEDIUM,
    HARD,
}

data class Puzzle(
    val id: String,
    val categoryId: String,
    val title: String,
    val difficulty: PuzzleDifficulty,
    val gridWidth: Int,
    val gridHeight: Int,
    val order: Int,
    val words: List<WordEntry> = emptyList(),
) {
    init {
        require(id.isNotBlank()) { "Puzzle ID must not be blank" }
        require(categoryId.isNotBlank()) { "Puzzle category ID must not be blank" }
        require(title.isNotBlank()) { "Puzzle title must not be blank" }
        require(gridWidth > 0) { "Grid width must be positive" }
        require(gridHeight > 0) { "Grid height must be positive" }
    }
}
