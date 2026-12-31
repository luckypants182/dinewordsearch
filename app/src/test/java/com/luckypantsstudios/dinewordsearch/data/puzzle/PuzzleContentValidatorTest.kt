package com.luckypantsstudios.dinewordsearch.data.puzzle

import com.luckypantsstudios.dinewordsearch.data.category.PuzzleCategory
import com.luckypantsstudios.dinewordsearch.data.vocabulary.WordEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleContentValidatorTest {
    private val category = PuzzleCategory(
        id = "nature",
        displayName = "Nature",
        description = "Plants and animals",
        order = 1,
    )
    private val word = WordEntry(id = "word_1", writtenForm = "Diné")
    private val puzzle = Puzzle(
        id = "nature_1",
        categoryId = category.id,
        title = "Nature",
        difficulty = PuzzleDifficulty.EASY,
        gridWidth = 5,
        gridHeight = 4,
        order = 1,
        words = listOf(word),
    )

    @Test
    fun validPuzzleContentPassesValidation() {
        val issues = PuzzleContentValidator().validate(
            categories = listOf(category),
            puzzles = listOf(puzzle),
        )

        assertTrue(issues.isEmpty())
    }

    @Test
    fun reportsDuplicateIdsAndInvalidReferences() {
        val issues = PuzzleContentValidator().validate(
            categories = listOf(category, category),
            puzzles = listOf(
                puzzle.copy(words = listOf(word, word)),
                puzzle.copy(id = puzzle.id, categoryId = "missing"),
            ),
        )

        assertEquals(
            setOf(
                PuzzleContentIssueCode.DUPLICATE_CATEGORY_ID,
                PuzzleContentIssueCode.DUPLICATE_PUZZLE_ID,
                PuzzleContentIssueCode.DUPLICATE_WORD_ENTRY_ID,
                PuzzleContentIssueCode.UNKNOWN_PUZZLE_CATEGORY,
            ),
            issues.map { it.code }.toSet(),
        )
        assertTrue(issues.all { it.message.isNotBlank() })
    }

    @Test
    fun reportsBlankCategoryIds() {
        val issues = PuzzleContentValidator().validate(
            categories = listOf(category.copy(id = "")),
            puzzles = emptyList(),
        )

        assertEquals(PuzzleContentIssueCode.BLANK_CATEGORY_ID, issues.single().code)
        assertTrue(issues.single().message.contains(category.displayName))
    }

    @Test
    fun allowsTheSameWordEntryIdInDifferentPuzzles() {
        val issues = PuzzleContentValidator().validate(
            categories = listOf(category),
            puzzles = listOf(
                puzzle,
                puzzle.copy(id = "nature_2", title = "Nature 2"),
            ),
        )

        assertTrue(issues.isEmpty())
    }

    @Test
    fun reportsPuzzlesWithoutWords() {
        val issues = PuzzleContentValidator().validate(
            categories = listOf(category),
            puzzles = listOf(puzzle.copy(words = emptyList())),
        )

        assertEquals(PuzzleContentIssueCode.EMPTY_PUZZLE_WORD_LIST, issues.single().code)
        assertTrue(issues.single().message.contains(puzzle.id))
    }

    @Test
    fun rejectsWordsThatExceedTheLongestGridDimension() {
        val oversizedWord = WordEntry(id = "long_word", writtenForm = "abcdef")
        val issues = PuzzleContentValidator().validate(
            categories = listOf(category),
            puzzles = listOf(puzzle.copy(words = listOf(oversizedWord))),
        )

        assertEquals(PuzzleContentIssueCode.WORD_TOO_LONG, issues.single().code)
        assertTrue(issues.single().message.contains("requires 6 cells"))
        assertTrue(issues.single().message.contains("at most 5"))
    }

    @Test
    fun usesUnicodeCodePointsAndAllowsTheGameToSupplyItsSegmentationRule() {
        val supplementaryCharacterWord = WordEntry(id = "glyph", writtenForm = "😀😀😀😀😀")
        val defaultIssues = PuzzleContentValidator().validate(
            categories = listOf(category),
            puzzles = listOf(puzzle.copy(words = listOf(supplementaryCharacterWord))),
        )

        assertTrue(defaultIssues.isEmpty())

        val segmentedIssues = PuzzleContentValidator(wordCellCount = { 6 }).validate(
            categories = listOf(category),
            puzzles = listOf(puzzle),
        )

        assertEquals(PuzzleContentIssueCode.WORD_TOO_LONG, segmentedIssues.single().code)
    }
}
