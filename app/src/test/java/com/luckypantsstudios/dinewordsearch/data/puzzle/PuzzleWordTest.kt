package com.luckypantsstudios.dinewordsearch.data.puzzle

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PuzzleWordTest {
    @Test
    fun referencesVocabularyByIdAndCanBeReusedAcrossPuzzles() {
        val firstPuzzleWord = PuzzleWord(puzzleId = "puzzle_1", wordEntryId = "word_1")
        val secondPuzzleWord = PuzzleWord(puzzleId = "puzzle_2", wordEntryId = "word_1")

        assertEquals("word_1", firstPuzzleWord.wordEntryId)
        assertEquals("word_1", secondPuzzleWord.wordEntryId)
        assertEquals("puzzle_1", firstPuzzleWord.puzzleId)
        assertEquals("puzzle_2", secondPuzzleWord.puzzleId)
    }

    @Test
    fun puzzleAndWordEntryIdsMustNotBeBlank() {
        assertThrows(IllegalArgumentException::class.java) {
            PuzzleWord(puzzleId = "", wordEntryId = "word_1")
        }
        assertThrows(IllegalArgumentException::class.java) {
            PuzzleWord(puzzleId = "puzzle_1", wordEntryId = " ")
        }
    }
}
