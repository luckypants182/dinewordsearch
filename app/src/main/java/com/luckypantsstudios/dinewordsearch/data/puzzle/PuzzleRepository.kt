package com.luckypantsstudios.dinewordsearch.data.puzzle

import com.luckypantsstudios.dinewordsearch.data.category.PuzzleCategoryRepository
import com.luckypantsstudios.dinewordsearch.data.vocabulary.WordEntry

class PuzzleRepository {
    private fun puzzle(
        id: String,
        categoryId: String,
        title: String,
        order: Int = 1,
        vararg words: Pair<String, String>,
    ) = Puzzle(
        id = id,
        categoryId = categoryId,
        title = title,
        difficulty = PuzzleDifficulty.EASY,
        gridWidth = 15,
        gridHeight = 15,
        order = order,
        words = words.map { (wordId, writtenForm) -> WordEntry(wordId, writtenForm) },
    )

    private val puzzles = listOf(
        puzzle(
            id = "land_place",
            categoryId = "land_place",
            title = "Land & Place",
            words = arrayOf(
                "cave" to "a’11n",
                "canyon_de_chelly" to "ts4yi’",
                "blanca_peak" to "sisnaajini",
                "mount_taylor" to "tsoodzi[",
                "rock" to "ts4",
                "mountain" to "dzi[",
                "canyon" to "bikooh",
            ),
        ),
        puzzle(
            id = "everyday_life",
            categoryId = "everyday_life",
            title = "Everyday Life",
            words = arrayOf(
                "home" to "hooghan",
                "soap" to "t1l1wosh",
                "my_mother" to "shim1",
                "my_father" to "shizh4’4",
                "my_grandfather" to "shicheii",
                "my_grandparent" to "shin1l7",
                "older_brother" to "shinaa7",
                "older_sister" to "shiad7",
            ),
        ),
        puzzle(
            id = "nature_animals",
            categoryId = "nature",
            title = "Animals",
            words = arrayOf(
                "antelope" to "j1d7",
                "buffalo" to "ay1n7",
                "deer" to "b88hk2’",
                "beaver" to "chaa’",
                "butterfly" to "kaal0gii",
                "cow" to "beegashii",
                "cat" to "m0s7",
                "dog" to "[44ch22’9",
            ),
        ),
        puzzle(
            id = "nature_plants_weather",
            categoryId = "nature",
            title = "Plants & Weather",
            order = 2,
            words = arrayOf(
                "flowers" to "b7l1tah7",
                "cold" to "hak’az",
                "cloudy" to "k’os",
                "corn_pollen" to "t1d7d77n",
            ),
        ),
        puzzle(
            id = "colors_shapes",
            categoryId = "colors_shapes",
            title = "Colors & Shapes",
            words = arrayOf(
                "red" to "[ich77",
                "black" to "[izhin",
                "yellow" to "[itso",
                "orange" to "[itsxo",
                "white" to "[igai",
                "silver" to "[ib1",
                "brown" to "deb4[ch7’7",
                "pink" to "dinilch77’",
                "circle" to "n1zbas",
                "sphere" to "n7maz",
                "square" to "dik’3",
                "cylinder" to "n7yiz",
            ),
        ),
        puzzle(
            id = "food_agriculture",
            categoryId = "food_agriculture",
            title = "Food & Agriculture",
            words = arrayOf(
                "apple" to "bilas1ana",
                "bread" to "b11h",
                "cabbage" to "ch’il [igaa7",
                "coffee" to "gohw44h",
                "cheese" to "g4eso",
                "corn" to "naad33’",
            ),
        ),
        puzzle(
            id = "community",
            categoryId = "community",
            title = "Community",
            words = arrayOf(
                "land" to "k4yah",
                "sweat_lodge" to "t1ch44h",
                "fireside" to "honib33h",
                "the_people" to "din7",
                "harmony" to "h0zh=",
                "shoe_game" to "k4shj44’",
            ),
        ),
        puzzle(
            id = "time_seasons",
            categoryId = "time_seasons",
            title = "Time & Seasons",
            words = arrayOf(
                "december" to "n7[ch’itsoh",
                "march" to "w00zhch’99d",
                "april" to "t’33ch’il",
                "may" to "t’33tsoh",
                "july" to "ya’iishj11stsoh",
                "october" to "gh22j8’",
                "sunday" to "dam0o",
                "friday" to "nida’iin77sh",
            ),
        ),
        puzzle(
            id = "numbers_counting",
            categoryId = "numbers_counting",
            title = "Numbers & Counting",
            words = arrayOf(
                "one" to "t’11[1’7",
                "two" to "naaki",
                "three" to "t11’",
                "four" to "d99’",
                "five" to "ashdla’",
                "six" to "hast33",
                "seven" to "tsosts’id",
                "eight" to "tseeb77",
                "nine" to "n1h1st’47",
                "ten" to "neezn11",
            ),
        ),
        puzzle(
            id = "movement_travel",
            categoryId = "movement_travel",
            title = "Movement & Travel",
            words = arrayOf(
                "bicycle" to "dzi’iz7",
                "car" to "chid7",
                "wagon" to "tsinaab22s",
                "i_am_walking" to "yish11[",
                "i_walk_around" to "nassh1",
                "i_am_running" to "yishwo[",
                "i_am_going" to "d4y1",
            ),
        ),
        puzzle(
            id = "arts_crafts",
            categoryId = "arts_crafts",
            title = "Arts & Crafts",
            words = arrayOf(
                "bracelet" to "l1ts7n7",
                "belt" to "sis",
                "wool" to "aghaa’",
                "turquoise" to "doot[’izhii",
                "rug" to "diyogi",
                "weaving_basket" to "ts’aa’",
                "sand_painting" to "lik11h",
                "weaver" to "at[’0hi",
            ),
        ),
    )

    val categories = PuzzleCategoryRepository().list()
    val catalog = PuzzleCatalog(puzzles)

    fun list(): List<Puzzle> = catalog.list()

    fun listByCategory(categoryId: String): List<Puzzle> = catalog.listByCategory(categoryId)

    fun get(id: String): Puzzle? = catalog.get(id)

    init {
        val issues = PuzzleContentValidator { word ->
            val gridForm = gridForm(word)
            gridForm.codePointCount(0, gridForm.length)
        }.validate(categories, puzzles)
        require(issues.isEmpty()) {
            "Invalid starter puzzle content: ${issues.joinToString { it.message }}"
        }
    }

    fun gridForm(word: WordEntry): String = word.writtenForm.replace(" ", "")
}
