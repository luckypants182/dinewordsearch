package com.luckypantsstudios.dinewordsearch.data.puzzle

import com.luckypantsstudios.dinewordsearch.data.vocabulary.WordEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleRepositoryTest {
    private val content = PuzzleRepository()

    @Test
    fun starterPuzzleWordsKeepTheirOrderAndEncodings() {
        val expected = mapOf(
            "land_place" to listOf(
                "a’11n", "ts4yi’", "sisnaajini", "tsoodzi[", "ts4", "dzi[", "bikooh",
            ),
            "everyday_life" to listOf(
                "hooghan", "t1l1wosh", "shim1", "shizh4’4", "shicheii", "shin1l7",
                "shinaa7", "shiad7",
            ),
            "nature_animals" to listOf(
                "j1d7", "ay1n7", "b88hk2’", "chaa’", "kaal0gii", "beegashii", "m0s7",
                "[44ch22’9",
            ),
            "nature_plants_weather" to listOf(
                "b7l1tah7", "hak’az", "k’os", "t1d7d77n",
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
        val actual = content.list().associate { puzzle ->
            puzzle.id to puzzle.words.map { it.writtenForm }
        }

        assertEquals(84, content.list().sumOf { it.words.size })
        assertEquals(expected, actual)
    }

    @Test
    fun datasetPassesValidationAndProvidesNonemptyPuzzlesForEveryCategory() {
        val puzzles = content.list()
        val issues = PuzzleContentValidator { word ->
            val gridForm = content.gridForm(word)
            gridForm.codePointCount(0, gridForm.length)
        }.validate(content.categories, puzzles)

        assertTrue(issues.toString(), issues.isEmpty())
        assertEquals(10, content.categories.size)
        assertTrue(content.categories.all { it.displayName.isNotBlank() && it.description.isNotBlank() })
        assertEquals(content.categories.map { it.id }.toSet(), puzzles.map { it.categoryId }.toSet())
        assertTrue(puzzles.all { it.words.isNotEmpty() })
        assertTrue(puzzles.all { it.title.isNotBlank() })
    }

    @Test
    fun natureHasTwoPuzzlesInStableCatalogOrder() {
        val puzzles = content.listByCategory("nature")

        assertEquals(listOf("nature_animals", "nature_plants_weather"), puzzles.map { it.id })
    }

    @Test
    fun gridFormOmitsSpacesButPreservesFontCodesAndOriginalWrittenForm() {
        val phrase = WordEntry("cabbage", "ch’il [igaa7")

        assertEquals("ch’il[igaa7", content.gridForm(phrase))
        assertEquals("ch’il [igaa7", phrase.writtenForm)
        assertEquals("h0zh=", content.gridForm(WordEntry("harmony", "h0zh=")))
    }
}
