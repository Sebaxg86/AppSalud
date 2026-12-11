package com.sebaxg86.appsalud

import com.sebaxg86.appsalud.data.calendarDate
import com.sebaxg86.appsalud.data.calendarMillis
import com.sebaxg86.appsalud.data.localTime
import com.sebaxg86.appsalud.data.startOfDayMillis
import com.sebaxg86.appsalud.data.withLocalDate
import com.sebaxg86.appsalud.state.RecordFormState
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class HealthRulesTest {
    private val valid = RecordFormState(systolic = "118", diastolic = "76", oxygen = "98", glucose = "91")

    @Test
    fun eachMeasurementIsRequired() {
        assertNull(valid.validationError())
        assertNotNull(valid.copy(systolic = "").validationError())
        assertNotNull(valid.copy(diastolic = "").validationError())
        assertNotNull(valid.copy(oxygen = "").validationError())
        assertNotNull(valid.copy(glucose = "").validationError())
        assertEquals(98, valid.toRecord(accountId = 7).oxygen)
    }

    @Test
    fun validationChecksOrderAndBounds() {
        assertNotNull(valid.copy(systolic = "72").validationError())
        assertNotNull(valid.copy(diastolic = "0").validationError())
        assertNotNull(valid.copy(oxygen = "101").validationError())
        assertNotNull(valid.copy(glucose = "0").validationError())
    }

    @Test
    fun editPreservesLocalHourAndCalendarDay() {
        val zone = ZoneId.of("America/Monterrey")
        val date = LocalDate.of(2026, 12, 4)
        val original = date.atTime(23, 10).atZone(zone).toInstant().toEpochMilli()
        val moved = original.withLocalDate(date.minusDays(1), zone).localTime(zone)

        assertEquals(date, date.calendarMillis().calendarDate())
        assertEquals(date.minusDays(1), moved.toLocalDate())
        assertEquals(LocalTime.of(23, 10), moved.toLocalTime())
    }

    @Test
    fun dayBoundaryUsesNextLocalMidnightAcrossDaylightSaving() {
        val zone = ZoneId.of("America/Los_Angeles")
        val day = LocalDate.of(2026, 3, 8)

        assertEquals(23 * 3_600_000L, day.plusDays(1).startOfDayMillis(zone) - day.startOfDayMillis(zone))
    }
}
