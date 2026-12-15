package com.luckypantsstudios.dinewordsearch.data.puzzle

import com.luckypantsstudios.dinewordsearch.data.vocabulary.WordEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StarterPuzzleContentTest {
    private val content = StarterPuzzleContent

    @Test
    fun starterContentMatchesSuppliedVocabularyByCategory() {
        val expected = mapOf(
            "land_place" to listOf(
                "a’11n", "ts4yi’", "sisnaajini", "tsoodzi[", "ts4", "dzi[", "bikooh",
            ),
            "everyday_life" to listOf(
                "hooghan", "t1l1wosh", "shim1", "shizh4’4", "shicheii", "shin1l7",
                "shinaa7", "shiad7",
            ),
            "nature" to listOf(
                "j1d7", "ay1n7", "b88hk2’", "b7l1tah7", "chaa’", "kaal0gii",
                "beegashii", "hak’az", "k’os", "m0s7", "t1d7d77n", "[44ch22’9",
            ),
            "colors_shapes" to listOf(
                "[ich77", "[izhin", "[itso", "[itsxo", "[igai", "[ib1", "deb4[ch7’7",
                "dinilch77’", "n1zbas", "n7maz", "dik’3", "n7yiz",
            ),
            "food_agriculture" to listOf(
                "bilas1ana", "b11h", "ch’il [igaa7", "gohw44h", "g4eso", "naad33’",
            ),
            "community" to listOf(
                "k4yah", "t1ch44h", "honib33h", "din7", "h0zh=", "k4shj44’",
            ),
            "time_seasons" to listOf(
                "n7[ch’itsoh", "w00zhch’99d", "t’33ch’il", "t’33tsoh",
                "ya’iishj11stsoh", "gh22j8’", "dam0o", "nida’iin77sh",
            ),
            "numbers_counting" to listOf(
                "t’11[1’7", "naaki", "t11’", "d99’", "ashdla’", "hast33",
                "tsosts’id", "tseeb77", "n1h1st’47", "neezn11",
            ),
            "movement_travel" to listOf(
                "dzi’iz7", "chid7", "tsinaab22s", "yish11[", "nassh1", "yishwo[", "d4y1",
            ),
            "arts_crafts" to listOf(
                "l1ts7n7", "sis", "aghaa’", "doot[’izhii", "diyogi", "ts’aa’",
                "lik11h", "at[’0hi",
            ),
        )
        val wordsById = content.wordEntries.associateBy { it.id }
        val actual = content.catalog.list().groupBy { it.categoryId }.mapValues { (_, puzzles) ->
            val puzzleIds = puzzles.map { it.id }.toSet()
            content.puzzleWords.filter { it.puzzleId in puzzleIds }
                .map { wordsById.getValue(it.wordEntryId).writtenForm }
                .sorted()
        }

        assertEquals(84, content.wordEntries.size)
        assertEquals(expected.mapValues { it.value.sorted() }, actual)
    }

    @Test
    fun datasetPassesValidationAndProvidesNonemptyPuzzlesForEveryCategory() {
        val puzzles = content.catalog.list()
        val issues = PuzzleContentValidator { word ->
            val gridForm = content.gridForm(word)
            gridForm.codePointCount(0, gridForm.length)
        }.validate(content.categories, puzzles, content.wordEntries, content.puzzleWords)

        assertTrue(issues.toString(), issues.isEmpty())
        assertEquals(10, content.categories.size)
        assertTrue(content.categories.all { it.displayName.isNotBlank() && it.description.isNotBlank() })
        assertEquals(content.categories.map { it.id }.toSet(), puzzles.map { it.categoryId }.toSet())
        assertTrue(puzzles.all { puzzle -> content.puzzleWords.any { it.puzzleId == puzzle.id } })
        assertTrue(puzzles.all { it.title.isNotBlank() })
    }

    @Test
    fun natureHasTwoOrderedPuzzlesForNextIncompleteSelection() {
        val puzzles = content.catalog.listByCategory("nature")

        assertEquals(listOf("nature_animals", "nature_plants_weather"), puzzles.map { it.id })
        assertEquals(puzzles[0], content.catalog.nextIncomplete("nature", emptySet()))
        assertEquals(puzzles[1], content.catalog.nextIncomplete("nature", setOf(puzzles[0].id)))
    }

    @Test
    fun gridFormOmitsSpacesButPreservesFontCodesAndOriginalWrittenForm() {
        val phrase = WordEntry("cabbage", "ch’il [igaa7")

        assertEquals("ch’il[igaa7", content.gridForm(phrase))
        assertEquals("ch’il [igaa7", phrase.writtenForm)
        assertEquals("h0zh=", content.gridForm(WordEntry("harmony", "h0zh=")))
    }
}
