package com.luckypantsstudios.dinewordsearch.data.category

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleCategoryRepositoryTest {
    private val repository = PuzzleCategoryRepository()

    @Test
    fun categoriesContainAllApprovedCategoriesInOrder() {
        assertEquals(
            listOf(
                "Land & Place",
                "Everyday Life",
                "Nature",
                "Colors & Shapes",
                "Food & Agriculture",
                "Community",
                "Time & Seasons",
                "Numbers & Counting",
                "Movement & Travel",
                "Arts & Crafts",
            ),
            repository.list().map { it.displayName },
        )
        assertEquals((1..10).toList(), repository.list().map { it.order })
    }

    @Test
    fun categoriesHaveUniqueStableIdsAndNonBlankDescriptions() {
        assertEquals(10, repository.list().map { it.id }.toSet().size)
        assertTrue(repository.list().all { it.id.matches(Regex("[a-z_]+")) })
        assertEquals(
            listOf(
                "Mesas, mountains, and landscapes",
                "Home, family, and daily activities",
                "Plants, animals, and weather",
                "Colors, patterns, and shapes",
                "Foods, crops, and preparation",
                "Places, community life, and activities",
                "Days, months, seasons, and time",
                "Numbers, quantities, and counting",
                "Walking, traveling, and transportation",
                "Materials, creative activities, and craftsmanship",
            ),
            repository.list().map { it.description },
        )
    }

    @Test
    fun getReturnsCategoryById() {
        assertEquals("Nature", repository.get("nature")?.displayName)
        assertEquals(null, repository.get("unknown"))
    }
}
