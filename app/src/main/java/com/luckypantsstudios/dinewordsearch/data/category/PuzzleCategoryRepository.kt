package com.luckypantsstudios.dinewordsearch.data.category

class PuzzleCategoryRepository {
    private val categories = mutableListOf(
        PuzzleCategory(
            id = "land_place",
            displayName = "Land & Place",
            description = "Mesas, mountains, and landscapes",
            order = 1,
        ),
        PuzzleCategory(
            id = "everyday_life",
            displayName = "Everyday Life",
            description = "Home, family, and daily activities",
            order = 2,
        ),
        PuzzleCategory(
            id = "nature",
            displayName = "Nature",
            description = "Plants, animals, and weather",
            order = 3,
        ),
        PuzzleCategory(
            id = "colors_shapes",
            displayName = "Colors & Shapes",
            description = "Colors, patterns, and shapes",
            order = 4,
        ),
        PuzzleCategory(
            id = "food_agriculture",
            displayName = "Food & Agriculture",
            description = "Foods, crops, and preparation",
            order = 5,
        ),
        PuzzleCategory(
            id = "community",
            displayName = "Community",
            description = "Places, community life, and activities",
            order = 6,
        ),
        PuzzleCategory(
            id = "time_seasons",
            displayName = "Time & Seasons",
            description = "Days, months, seasons, and time",
            order = 7,
        ),
        PuzzleCategory(
            id = "numbers_counting",
            displayName = "Numbers & Counting",
            description = "Numbers, quantities, and counting",
            order = 8,
        ),
        PuzzleCategory(
            id = "movement_travel",
            displayName = "Movement & Travel",
            description = "Walking, traveling, and transportation",
            order = 9,
        ),
        PuzzleCategory(
            id = "arts_crafts",
            displayName = "Arts & Crafts",
            description = "Materials, creative activities, and craftsmanship",
            order = 10,
        ),
    )

    fun list(): List<PuzzleCategory> = categories.sortedBy { it.order }

    fun get(id: String): PuzzleCategory? = categories.find { it.id == id }
}
