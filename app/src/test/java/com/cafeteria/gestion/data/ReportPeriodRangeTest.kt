package com.cafeteria.gestion.data

import java.time.Duration
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportPeriodRangeTest {
    private val havana = ZoneId.of("America/Havana")
    private val today = LocalDate.of(2026, 12, 12)

    private fun assertLocalMidnight(value: String, date: LocalDate, zone: ZoneId) {
        assertTrue(
            "The timestamp must include seconds and a UTC offset: $value",
            Regex("""\d{4}-\d{2}-\d{2}T00:00:00(?:Z|[+-]\d{2}:\d{2})""").matches(value)
        )
        val parsed = OffsetDateTime.parse(value)
        assertEquals(date, parsed.toLocalDate())
        assertEquals(java.time.LocalTime.MIDNIGHT, parsed.toLocalTime())
        assertEquals(date.atStartOfDay(zone).offset, parsed.offset)
    }

    private fun assertSameElapsedWindow(
        from: String,
        to: String,
        start: LocalDate,
        end: LocalDate,
        zone: ZoneId
    ) {
        val actual = Duration.between(
            OffsetDateTime.parse(from).toInstant(),
            OffsetDateTime.parse(to).toInstant()
        )
        val expected = Duration.between(
            start.atStartOfDay(zone).toInstant(),
            end.atStartOfDay(zone).toInstant()
        )
        assertEquals(expected, actual)
    }

    @Test
    fun dayUsesLocalMidnightAndExplicitIsoSeconds() {
        val (from, to) = ReportPeriodRange.forPeriod("DAY", havana, today)

        assertLocalMidnight(from, today, havana)
        assertLocalMidnight(to, today.plusDays(1), havana)
        assertSameElapsedWindow(from, to, today, today.plusDays(1), havana)
    }

    @Test
    fun weekBeginsMondayAndEndsAtNextMondayExclusively() {
        val start = LocalDate.of(2026, 12, 7)
        val end = start.plusWeeks(1)
        val (from, to) = ReportPeriodRange.forPeriod("WEEK", havana, today)

        assertLocalMidnight(from, start, havana)
        assertLocalMidnight(to, end, havana)
        assertSameElapsedWindow(from, to, start, end, havana)
    }

    @Test
    fun monthCoversTheWholeCalendarMonthExclusively() {
        val start = LocalDate.of(2026, 12, 1)
        val end = LocalDate.of(2027, 1, 1)
        val (from, to) = ReportPeriodRange.forPeriod("MONTH", havana, today)

        assertLocalMidnight(from, start, havana)
        assertLocalMidnight(to, end, havana)
        assertSameElapsedWindow(from, to, start, end, havana)
    }

    @Test
    fun periodUsesTheSuppliedZoneAndHandlesDaylightSavingBoundary() {
        val newYork = ZoneId.of("America/New_York")
        val dayBeforeTransition = LocalDate.of(2026, 10, 31)
        val (from, to) = ReportPeriodRange.forPeriod("DAY", newYork, dayBeforeTransition)

        assertLocalMidnight(from, dayBeforeTransition, newYork)
        assertLocalMidnight(to, dayBeforeTransition.plusDays(1), newYork)
        assertSameElapsedWindow(from, to, dayBeforeTransition, dayBeforeTransition.plusDays(1), newYork)
    }
}
