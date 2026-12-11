package com.sebaxg86.appsalud.data

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

fun Long.localTime(zone: ZoneId = ZoneId.systemDefault()) = Instant.ofEpochMilli(this).atZone(zone)

fun Long.withLocalDate(date: LocalDate, zone: ZoneId = ZoneId.systemDefault()): Long =
    localTime(zone).toLocalDateTime().with(date).atZone(zone).toInstant().toEpochMilli()

fun LocalDate.startOfDayMillis(zone: ZoneId) = atStartOfDay(zone).toInstant().toEpochMilli()

// Material usa UTC para representar el día seleccionado.
fun LocalDate.calendarMillis() = startOfDayMillis(ZoneOffset.UTC)

fun Long.calendarDate() = localTime(ZoneOffset.UTC).toLocalDate()

val shortDateFormat = DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("es-MX"))
val fullDateFormat = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("es-MX"))
val timeFormat = DateTimeFormatter.ofPattern("HH:mm")
