package com.cafeteria.gestion.data

import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Builds calendar-period boundaries using the cafeteria's time zone.
 *
 * The end is exclusive: [start, end). Every timestamp includes seconds and an
 * explicit UTC offset because the backend's ISO-8601 validator requires both.
 */
object ReportPeriodRange {
    private val formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ssXXX", Locale.ROOT)

    fun forPeriod(
        period: String,
        zone: ZoneId = ZoneId.of("America/Havana"),
        today: LocalDate = LocalDate.now(zone)
    ): Pair<String, String> {
        val start = when (period) {
            "WEEK" -> today.with(java.time.DayOfWeek.MONDAY)
            "MONTH" -> today.withDayOfMonth(1)
            else -> today
        }
        val end = when (period) {
            "WEEK" -> start.plusWeeks(1)
            "MONTH" -> start.plusMonths(1)
            else -> start.plusDays(1)
        }

        val from = start.atStartOfDay(zone).format(formatter)
        val to = end.atStartOfDay(zone).format(formatter)
        return from to to
    }
}
