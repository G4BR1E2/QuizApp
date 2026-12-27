package com.example.quizapp.utils

import androidx.compose.material3.SelectableDates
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

fun Long.toLocalDate(): LocalDate {
    return Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()
}

fun Iterable<Long>.getLongestStreakDays(): Int {
    var streak = 0
    val dateToday = LocalDate.now()
    this.map { it.toLocalDate() }.distinct().sortedDescending().forEachIndexed { index, dateTimeMillis ->
        if (dateTimeMillis.plusDays(index.toLong()) in setOf(dateToday, dateToday.minusDays(1))) {
            ++streak
        }
    }

    return streak
}

class AttemptSelectableDates(val start: Long, val end: Long) : SelectableDates {
    private val startUtc = Instant.ofEpochMilli(start)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()
    private val endUtc = Instant.ofEpochMilli(end)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()

    private val startYear = Instant.ofEpochMilli(startUtc).atZone(ZoneOffset.UTC).year
    private val endYear = Instant.ofEpochMilli(endUtc).atZone(ZoneOffset.UTC).year

    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
        return (utcTimeMillis in startUtc..endUtc)
    }

    override fun isSelectableYear(year: Int): Boolean {
        return (year in startYear..endYear)
    }
}