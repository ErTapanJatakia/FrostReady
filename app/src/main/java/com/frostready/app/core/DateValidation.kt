package com.frostready.app

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit

/**
 * Validates strict ISO-8601 calendar dates (`YYYY-MM-DD`).
 * Kept in package `com.frostready.app` to preserve compatibility with existing V1 tests.
 */
internal fun isValidIsoDate(value: String): Boolean = try {
    LocalDate.parse(value, DateTimeFormatter.ISO_LOCAL_DATE)
    true
} catch (_: DateTimeParseException) {
    false
}

object DateUtils {
    private val isoFormatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun parseIsoDateOrNull(raw: String?): LocalDate? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        return try {
            LocalDate.parse(trimmed, isoFormatter)
        } catch (_: DateTimeParseException) {
            null
        }
    }

    fun normalizeIsoDateOrNull(raw: String?): String? =
        parseIsoDateOrNull(raw)?.format(isoFormatter)

    fun today(clock: Clock = Clock.systemDefaultZone()): LocalDate =
        LocalDate.now(clock)

    fun nowEpochMillis(clock: Clock = Clock.systemUTC()): Long =
        clock.millis()

    fun daysUntil(dueIso: String?, today: LocalDate): Long? {
        val due = parseIsoDateOrNull(dueIso) ?: return null
        return ChronoUnit.DAYS.between(today, due)
    }

    fun isOverdue(dueIso: String?, done: Boolean, today: LocalDate): Boolean {
        if (done) return false
        val due = parseIsoDateOrNull(dueIso) ?: return false
        return due.isBefore(today)
    }

    fun isDueSoon(
        dueIso: String?,
        done: Boolean,
        today: LocalDate,
        windowDays: Int = 7
    ): Boolean {
        if (done) return false
        val days = daysUntil(dueIso, today) ?: return false
        return days in 0..windowDays.toLong()
    }

    fun addDays(isoDate: String?, days: Int): String? {
        if (days <= 0) return null
        val base = parseIsoDateOrNull(isoDate) ?: return null
        return base.plusDays(days.toLong()).format(isoFormatter)
    }

    fun formatEpochDate(
        epochMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String {
        if (epochMillis <= 0L) return ""
        return Instant.ofEpochMilli(epochMillis).atZone(zoneId).toLocalDate().format(isoFormatter)
    }

    fun normalizeText(raw: String?): String =
        raw?.trim()?.replace(Regex("\\s+"), " ").orEmpty()

    fun normalizeComparisonKey(raw: String?): String =
        normalizeText(raw).lowercase()
}
