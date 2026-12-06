package com.example.quizapp.utils

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

val dateTimeFormatter: DateTimeFormatter get() = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).withZone(ZoneId.systemDefault())
val dateFormatter: DateTimeFormatter get() = DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT).withZone(ZoneOffset.UTC)

fun Long.toFormattedDateTime(): String {
    return dateTimeFormatter.format(Instant.ofEpochMilli(this))
}

fun Long.toFormattedDate(): String {
    return dateFormatter.format(Instant.ofEpochMilli(this))
}

fun getDateDaysAgoMillis(days: Long): Long {
    return LocalDate.now(ZoneId.systemDefault()).minusDays(days).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
}