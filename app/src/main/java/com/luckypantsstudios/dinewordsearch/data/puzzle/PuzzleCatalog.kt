package com.luckypantsstudios.dinewordsearch.data.puzzle

class PuzzleCatalog(puzzles: List<Puzzle> = emptyList()) {
    private val puzzles = puzzles.sortedWith(
        compareBy<Puzzle> { it.order }.thenBy { it.id },
    )

    init {
        require(this.puzzles.map { it.id }.distinct().size == this.puzzles.size) {
            "Puzzle IDs must be unique"
        }
    }

    fun list(): List<Puzzle> = puzzles

    fun listByCategory(categoryId: String): List<Puzzle> =
        puzzles.filter { it.categoryId == categoryId }

    fun get(id: String): Puzzle? = puzzles.find { it.id == id }
}
