package com.luckypantsstudios.dinewordsearch.data.vocabulary

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class WordEntryTest {
    @Test
    fun storesOnlyTheWrittenFormAndStableId() {
        val writtenForm = "Diné 123"

        val entry = WordEntry(id = "word_1", writtenForm = writtenForm)

        assertEquals("word_1", entry.id)
        assertEquals(writtenForm, entry.writtenForm)
    }

    @Test
    fun idAndWrittenFormMustNotBeBlank() {
        assertThrows(IllegalArgumentException::class.java) {
            WordEntry(id = " ", writtenForm = "Diné")
        }
        assertThrows(IllegalArgumentException::class.java) {
            WordEntry(id = "word_1", writtenForm = " ")
        }
    }
}
