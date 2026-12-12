package com.cafeteria.gestion.data

import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportPeriodRangeTest {
    private val havana = ZoneId.of("America/Havana")
    private val today = LocalDate.of(2026, 12, 12)

    @Test
    fun dayUsesLocalMidnightAndExplicitIsoSeconds() {
        val (from, to) = ReportPeriodRange.forPeriod("DAY", havana, today)

        assertEquals("2026-12-12T00:00:00-05:00", from)
        assertEquals("2026-12-13T00:00:00-05:00", to)
        assertTrue(from.contains("T00:00:00"))
        assertTrue(OffsetDateTime.parse(from).isBefore(OffsetDateTime.parse(to)))
    }

    @Test
    fun weekBeginsMondayAndEndsAtNextMondayExclusively() {
        val (from, to) = ReportPeriodRange.forPeriod("WEEK", havana, today)

        assertEquals("2026-12-07T00:00:00-05:00", from)
        assertEquals("2026-12-14T00:00:00-05:00", to)
        assertTrue(OffsetDateTime.parse(from).isBefore(OffsetDateTime.parse(to)))
    }

    @Test
    fun monthCoversTheWholeCalendarMonthExclusively() {
        val (from, to) = ReportPeriodRange.forPeriod("MONTH", havana, today)

        assertEquals("2026-12-01T00:00:00-05:00", from)
        assertEquals("2027-01-01T00:00:00-05:00", to)
        assertTrue(OffsetDateTime.parse(from).isBefore(OffsetDateTime.parse(to)))
    }

    @Test
    fun boundariesUseTheSuppliedCafeteriaZone() {
        val newYear = LocalDate.of(2027, 1, 1)
        val (from, to) = ReportPeriodRange.forPeriod("DAY", ZoneId.of("America/Havana"), newYear)

        assertEquals("2027-01-01T00:00:00-05:00", from)
        assertEquals("2027-01-02T00:00:00-05:00", to)
    }
}
