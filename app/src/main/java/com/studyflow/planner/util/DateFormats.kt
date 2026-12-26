package com.studyflow.planner.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

object DateFormats {
    private val storage: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val display: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")
    private val longDisplay: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")

    fun today(): String = LocalDate.now().format(storage)

    fun format(iso: String): String = runCatching {
        LocalDate.parse(iso).format(display)
    }.getOrDefault(iso)

    fun formatLong(iso: String): String = runCatching {
        LocalDate.parse(iso).format(longDisplay)
    }.getOrDefault(iso)

    fun fromPickerMillis(millis: Long): String =
        Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().format(storage)

    fun toPickerMillis(iso: String): Long = runCatching {
        LocalDate.parse(iso).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }.getOrElse {
        LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }

    fun isToday(iso: String): Boolean = iso == today()

    fun isOverdue(iso: String, completed: Boolean): Boolean = !completed && iso < today()

    fun dueLabel(iso: String, completed: Boolean): String = when {
        completed -> "Completed · ${format(iso)}"
        isToday(iso) -> "Due today"
        iso < today() -> "Overdue · ${format(iso)}"
        else -> "Due ${format(iso)}"
    }

    fun greeting(): String {
        val hour = LocalTime.now().hour
        return when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }
}
