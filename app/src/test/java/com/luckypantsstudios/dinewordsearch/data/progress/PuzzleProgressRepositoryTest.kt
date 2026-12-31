package com.luckypantsstudios.dinewordsearch.data.progress

import com.luckypantsstudios.dinewordsearch.data.puzzle.Puzzle
import com.luckypantsstudios.dinewordsearch.data.puzzle.PuzzleCatalog
import com.luckypantsstudios.dinewordsearch.data.puzzle.PuzzleDifficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.TimeZone

class PuzzleProgressRepositoryTest {
    private val firstPuzzle = puzzle("nature_animals", "nature", 1)
    private val secondPuzzle = puzzle("nature_plants", "nature", 2)
    private val otherCategoryPuzzle = puzzle("land_mesas", "land_place", 1)
    private val catalog = PuzzleCatalog(
        listOf(firstPuzzle, secondPuzzle, otherCategoryPuzzle),
    )
    private val dataSource = InMemoryPuzzleProgressDataSource()
    private val repository = PuzzleProgressRepository(catalog, dataSource)

    @Test
    fun completionIsPersistedAndIdempotent() {
        repository.markPuzzleCompleted(firstPuzzle.id)
        repository.markPuzzleCompleted(firstPuzzle.id)

        assertTrue(repository.isPuzzleCompleted(firstPuzzle.id))
        assertEquals(setOf(firstPuzzle.id), repository.completedPuzzleIds())
    }

    @Test
    fun nextUnplayedPuzzleUsesPersistedCompletionsAndCatalogOrder() {
        assertEquals(firstPuzzle, repository.nextUnplayedPuzzle("nature"))

        repository.markPuzzleCompleted(firstPuzzle.id)

        assertEquals(secondPuzzle, repository.nextUnplayedPuzzle("nature"))
        repository.markPuzzleCompleted(secondPuzzle.id)
        assertNull(repository.nextUnplayedPuzzle("nature"))
    }

    @Test
    fun nextUnplayedPuzzleReturnsNullForUnknownOrEmptyCategory() {
        assertNull(repository.nextUnplayedPuzzle("unknown"))
    }

    @Test
    fun completionStateSurvivesRepositoryRecreation() {
        repository.markPuzzleCompleted(firstPuzzle.id)
        val recreatedRepository = PuzzleProgressRepository(catalog, dataSource)

        assertTrue(recreatedRepository.isPuzzleCompleted(firstPuzzle.id))
        assertEquals(secondPuzzle, recreatedRepository.nextUnplayedPuzzle("nature"))
    }

    @Test
    fun unknownPuzzleCannotBeMarkedCompleted() {
        assertThrows(IllegalArgumentException::class.java) {
            repository.markPuzzleCompleted("unknown")
        }

        assertFalse(repository.isPuzzleCompleted("unknown"))
        assertTrue(repository.completedPuzzleIds().isEmpty())
    }

    @Test
    fun consecutiveCalendarDatesProduceStreak() {
        dataSource.markPuzzleCompleted(firstPuzzle.id, LocalDate.parse("2026-01-01"))
        dataSource.markPuzzleCompleted(secondPuzzle.id, LocalDate.parse("2026-01-02"))

        assertEquals(2, repository.currentPuzzleStreak(LocalDate.parse("2026-01-02")))
        assertEquals(LocalDate.parse("2026-01-02"), repository.lastPuzzleCompletionDate(LocalDate.parse("2026-01-02")))
    }

    @Test
    fun longStreakUsesSetMembershipWithoutScanningHistory() {
        val today = LocalDate.of(2026, 1, 1)
        val days = 3650
        val dates = (0 until days).map { today.minusDays(it.toLong()) }.toSet() + today.plusDays(1)
        var containsCalls = 0
        var iteratorCalls = 0
        val countingDates = object : Set<LocalDate> by dates {
            override fun contains(element: LocalDate): Boolean {
                containsCalls++
                return dates.contains(element)
            }

            override fun iterator(): Iterator<LocalDate> {
                iteratorCalls++
                return dates.iterator()
            }
        }
        val countingDataSource = object : PuzzleProgressDataSource by dataSource {
            override fun completedDates(): Set<LocalDate> = countingDates
        }

        assertEquals(days, PuzzleProgressRepository(catalog, countingDataSource).currentPuzzleStreak(today))
        assertEquals(days + 2, containsCalls)
        assertEquals(0, iteratorCalls)
    }

    @Test
    fun missedCalendarDateDropsCurrentStreakToZero() {
        dataSource.markPuzzleCompleted(firstPuzzle.id, LocalDate.parse("2026-01-01"))

        assertEquals(0, repository.currentPuzzleStreak(LocalDate.parse("2026-01-03")))
    }

    @Test
    fun multipleCompletionsOnOneDateCountAsOneStreakDay() {
        dataSource.markPuzzleCompleted(firstPuzzle.id, LocalDate.parse("2026-01-02"))
        dataSource.markPuzzleCompleted(secondPuzzle.id, LocalDate.parse("2026-01-02"))
        dataSource.markPuzzleCompleted(otherCategoryPuzzle.id, LocalDate.parse("2026-01-03"))

        assertEquals(2, repository.currentPuzzleStreak(LocalDate.parse("2026-01-03")))
    }

    @Test
    fun futureCompletionDatesAreIgnored() {
        dataSource.markPuzzleCompleted(firstPuzzle.id, LocalDate.parse("2026-01-05"))
        dataSource.markPuzzleCompleted(secondPuzzle.id, LocalDate.parse("2026-01-03"))

        assertEquals(0, repository.currentPuzzleStreak(LocalDate.parse("2026-01-04")))
        assertEquals(LocalDate.parse("2026-01-03"), repository.lastPuzzleCompletionDate(LocalDate.parse("2026-01-04")))
    }

    @Test
    fun dstTransitionDoesNotChangeCalendarDateStreak() {
        val clock = Clock.fixed(
            Instant.parse("2026-03-09T12:00:00Z"),
            ZoneId.of("America/New_York"),
        )
        val recreatedRepository = PuzzleProgressRepository(catalog, dataSource, clock)
        dataSource.markPuzzleCompleted(firstPuzzle.id, LocalDate.parse("2026-03-07"))
        dataSource.markPuzzleCompleted(secondPuzzle.id, LocalDate.parse("2026-03-08"))

        assertEquals(2, recreatedRepository.currentPuzzleStreak(LocalDate.parse("2026-03-08")))
    }

    @Test
    fun repositoryUsesDeviceLocalDateAtCompletion() {
        val clock = Clock.fixed(
            Instant.parse("2026-01-02T02:00:00Z"),
            ZoneId.of("America/Los_Angeles"),
        )
        val recreatedRepository = PuzzleProgressRepository(catalog, dataSource, clock)

        recreatedRepository.markPuzzleCompleted(firstPuzzle.id)

        assertEquals(setOf(LocalDate.parse("2026-01-01")), dataSource.completedDates())
    }

    @Test
    fun completionDateRemainsStableAcrossTimeZoneChange() {
        dataSource.markPuzzleCompleted(firstPuzzle.id, LocalDate.parse("2026-01-01"))

        val timezoneChangedClock = Clock.fixed(
            Instant.parse("2026-01-02T05:00:00Z"),
            ZoneId.of("Europe/London"),
        )
        val recreatedRepository = PuzzleProgressRepository(catalog, dataSource, timezoneChangedClock)

        assertEquals(1, recreatedRepository.currentPuzzleStreak(LocalDate.parse("2026-01-01")))
    }

    @Test
    fun defaultClockUsesCurrentTimeZoneAfterRepositoryCreation() {
        val originalTimeZone = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("GMT-12:00"))
            val queryDataSource = InMemoryPuzzleProgressDataSource()
            val queryRepository = PuzzleProgressRepository(catalog, queryDataSource)
            val recordingDataSource = InMemoryPuzzleProgressDataSource()
            val recordingRepository = PuzzleProgressRepository(catalog, recordingDataSource)
            val laterDate = LocalDate.now(ZoneOffset.ofHours(14))
            queryDataSource.markPuzzleCompleted(firstPuzzle.id, laterDate)

            assertNull(queryRepository.lastPuzzleCompletionDate())
            assertEquals(0, queryRepository.currentPuzzleStreak())

            TimeZone.setDefault(TimeZone.getTimeZone("GMT+14:00"))

            assertEquals(laterDate, queryRepository.lastPuzzleCompletionDate())
            assertEquals(1, queryRepository.currentPuzzleStreak())
            recordingRepository.markPuzzleCompleted(firstPuzzle.id)
            assertEquals(setOf(laterDate), recordingDataSource.completedDates())
        } finally {
            TimeZone.setDefault(originalTimeZone)
        }
    }

    @Test
    fun injectedClockRetainsItsTimeZoneAfterDeviceTimeZoneChange() {
        val originalTimeZone = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("GMT-12:00"))
            val clock = Clock.fixed(
                Instant.parse("2026-01-02T02:00:00Z"),
                ZoneId.of("America/Los_Angeles"),
            )
            val fixedRepository = PuzzleProgressRepository(catalog, dataSource, clock)

            TimeZone.setDefault(TimeZone.getTimeZone("GMT+14:00"))
            fixedRepository.markPuzzleCompleted(firstPuzzle.id)

            assertEquals(setOf(LocalDate.parse("2026-01-01")), dataSource.completedDates())
            assertEquals(LocalDate.parse("2026-01-01"), fixedRepository.lastPuzzleCompletionDate())
            assertEquals(1, fixedRepository.currentPuzzleStreak())
        } finally {
            TimeZone.setDefault(originalTimeZone)
        }
    }

    @Test
    fun clockMovedBackwardDoesNotCountFutureCompletion() {
        dataSource.markPuzzleCompleted(firstPuzzle.id, LocalDate.parse("2026-01-03"))

        assertEquals(0, repository.currentPuzzleStreak(LocalDate.parse("2026-01-02")))
        assertNull(repository.lastPuzzleCompletionDate(LocalDate.parse("2026-01-02")))
    }

    private fun puzzle(id: String, categoryId: String, order: Int) = Puzzle(
        id = id,
        categoryId = categoryId,
        title = id,
        difficulty = PuzzleDifficulty.EASY,
        gridWidth = 10,
        gridHeight = 10,
        order = order,
    )

    private class InMemoryPuzzleProgressDataSource : PuzzleProgressDataSource {
        private val completedIds = mutableSetOf<String>()
        private val completionDates = mutableSetOf<LocalDate>()

        override fun completedPuzzleIds(): Set<String> = completedIds.toSet()

        override fun completedDates(): Set<LocalDate> = completionDates.toSet()

        override fun markPuzzleCompleted(puzzleId: String, completionDate: LocalDate) {
            completedIds += puzzleId
            completionDates += completionDate
        }
    }
}
