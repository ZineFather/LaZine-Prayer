package com.zine.prayer

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class PrayerCalculatorTest {
    @Test
    fun instantMillisPreservesCalculatedSecondsAndMilliseconds() {
        val date = LocalDate.of(2026, 12, 17)
        val zone = ZoneId.of("Africa/Cairo")
        val hours = 5.0 + 10.250 / 3600.0

        val expected = date.atTime(LocalTime.of(5, 0, 10, 250_000_000))
            .atZone(zone).toInstant().toEpochMilli()

        assertEquals(expected, PrayerCalculator.instantMillis(date, hours, zone))
    }

    @Test
    fun instantMillisHandlesTimesPastMidnight() {
        val date = LocalDate.of(2026, 12, 17)
        val zone = ZoneId.of("Africa/Cairo")
        val hours = 24.0 + 12.5 / 3600.0

        val expected = date.plusDays(1).atTime(LocalTime.of(0, 0, 12, 500_000_000))
            .atZone(zone).toInstant().toEpochMilli()

        assertEquals(expected, PrayerCalculator.instantMillis(date, hours, zone))
    }

    @Test
    fun instantMillisHandlesNegativeTimeBeforeMidnight() {
        val date = LocalDate.of(2026, 12, 17)
        val zone = ZoneId.of("Africa/Cairo")
        val hours = -5.0 / 3600.0

        val expected = date.minusDays(1).atTime(LocalTime.of(23, 59, 55))
            .atZone(zone).toInstant().toEpochMilli()

        assertEquals(expected, PrayerCalculator.instantMillis(date, hours, zone))
    }
}
