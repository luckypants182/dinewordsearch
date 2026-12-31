package com.luckypantsstudios.dinewordsearch.data.puzzle

import com.luckypantsstudios.dinewordsearch.data.category.PuzzleCategory
import com.luckypantsstudios.dinewordsearch.data.vocabulary.WordEntry

enum class PuzzleContentIssueCode {
    BLANK_CATEGORY_ID,
    DUPLICATE_CATEGORY_ID,
    DUPLICATE_PUZZLE_ID,
    DUPLICATE_WORD_ENTRY_ID,
    EMPTY_PUZZLE_WORD_LIST,
    UNKNOWN_PUZZLE_CATEGORY,
    WORD_TOO_LONG,
}

data class PuzzleContentIssue(
    val code: PuzzleContentIssueCode,
    val message: String,
)

class PuzzleContentValidator(
    private val wordCellCount: (WordEntry) -> Int = { word ->
        word.writtenForm.codePointCount(0, word.writtenForm.length)
    },
) {
    fun validate(
        categories: List<PuzzleCategory>,
        puzzles: List<Puzzle>,
    ): List<PuzzleContentIssue> {
        val issues = mutableListOf<PuzzleContentIssue>()
        val categoryIds = categories.map { it.id }.toSet()

        categories.filter { it.id.isBlank() }.forEach {
            issues += PuzzleContentIssue(
                code = PuzzleContentIssueCode.BLANK_CATEGORY_ID,
                message = "Category display name '${it.displayName}' has a blank ID.",
            )
        }
        addDuplicateIdIssues(
            ids = categories.map { it.id },
            code = PuzzleContentIssueCode.DUPLICATE_CATEGORY_ID,
            entityName = "Category",
            issues = issues,
        )
        addDuplicateIdIssues(
            ids = puzzles.map { it.id },
            code = PuzzleContentIssueCode.DUPLICATE_PUZZLE_ID,
            entityName = "Puzzle",
            issues = issues,
        )

        puzzles.forEach { puzzle ->
            if (puzzle.categoryId !in categoryIds) {
                issues += PuzzleContentIssue(
                    code = PuzzleContentIssueCode.UNKNOWN_PUZZLE_CATEGORY,
                    message = "Puzzle '${puzzle.id}' references unknown category '${puzzle.categoryId}'.",
                )
            }
            if (puzzle.words.isEmpty()) {
                issues += PuzzleContentIssue(
                    code = PuzzleContentIssueCode.EMPTY_PUZZLE_WORD_LIST,
                    message = "Puzzle '${puzzle.id}' must contain at least one word entry.",
                )
            }
            addDuplicateIdIssues(
                ids = puzzle.words.map { it.id },
                code = PuzzleContentIssueCode.DUPLICATE_WORD_ENTRY_ID,
                entityName = "Word entry in puzzle '${puzzle.id}'",
                issues = issues,
            )
            puzzle.words.forEach { word ->
                val requiredCells = wordCellCount(word)
                val availableCells = maxOf(puzzle.gridWidth, puzzle.gridHeight)
                if (requiredCells > availableCells) {
                    issues += PuzzleContentIssue(
                        code = PuzzleContentIssueCode.WORD_TOO_LONG,
                        message = "Word entry '${word.id}' requires $requiredCells cells, but puzzle '${puzzle.id}' can fit at most $availableCells in a straight line.",
                    )
                }
            }
        }

        return issues
    }

    private fun addDuplicateIdIssues(
        ids: List<String>,
        code: PuzzleContentIssueCode,
        entityName: String,
        issues: MutableList<PuzzleContentIssue>,
    ) {
        ids.groupingBy { it }
            .eachCount()
            .filterValues { it > 1 }
            .keys
            .forEach { id ->
                issues += PuzzleContentIssue(
                    code = code,
                    message = "$entityName ID '$id' is duplicated.",
                )
            }
    }
}
