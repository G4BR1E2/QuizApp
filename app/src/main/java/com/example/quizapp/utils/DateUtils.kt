package com.example.quizapp.utils

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

val dateTimeFormatter: DateTimeFormatter get() = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).withZone(ZoneId.systemDefault())

fun Long.toFormattedDateTime(): String {
    return dateTimeFormatter.format(Instant.ofEpochMilli(this))
}