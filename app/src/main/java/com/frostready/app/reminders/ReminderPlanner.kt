package com.frostready.app.reminders

import com.frostready.app.DateUtils
import com.frostready.app.domain.model.MaintenanceRecord
import com.frostready.app.domain.model.SupplyItem
import com.frostready.app.domain.model.WinterTask
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/**
 * Pure, deterministic planner that reconciles live persisted records into offline reminders.
 * Guarantees:
 * - Completed or deleted tasks/maintenance never produce notifications.
 * - Duplicate notifications for the same item/kind on the same local date are suppressed.
 * - Next trigger timestamp is strictly in the future in the current local timezone.
 */
object ReminderPlanner {
    private val isoDate: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun plan(
        tasks: List<WinterTask>,
        maintenance: List<MaintenanceRecord>,
        supplies: List<SupplyItem>,
        ledger: Map<String, ReminderStateEntry>,
        settings: ReminderSettings,
        nowEpochMs: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
        allowNotifyNow: Boolean = true
    ): ReminderPlan {
        if (!settings.enabled) {
            return ReminderPlan(
                activeItems = emptyList(),
                itemsToNotifyNow = emptyList(),
                staleKeysToCancel = ledger.keys.toList(),
                nextTriggerEpochMs = null
            )
        }

        val today = ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(nowEpochMs), zoneId).toLocalDate()
        val todayIso = today.format(isoDate)
        val active = mutableListOf<ReminderItem>()

        // 1. Checklist tasks (incomplete + valid due date)
        for (task in tasks) {
            if (task.done) continue
            val dueIso = DateUtils.normalizeIsoDateOrNull(task.dueDate) ?: continue
            val days = DateUtils.daysUntil(dueIso, today) ?: continue
            // Only future-dated work may generate reminders; same-day and overdue items are excluded.
            if (days <= 0L) continue
            val kind = if (days <= settings.upcomingDaysBefore.toLong()) {
                ReminderKind.UPCOMING
            } else {
                null
            } ?: continue
            val key = buildKey(ReminderTargetType.TASK, task.id, kind, dueIso)
            active.add(ReminderItem(key, ReminderTargetType.TASK, task.id, task.title, dueIso, kind))
        }

        // 2. Maintenance records (incomplete + valid due date)
        for (rec in maintenance) {
            if (rec.done) continue
            val dueIso = DateUtils.normalizeIsoDateOrNull(rec.dueDate) ?: continue
            val days = DateUtils.daysUntil(dueIso, today) ?: continue
            // Only future-dated maintenance may generate reminders; same-day and overdue items are excluded.
            if (days <= 0L) continue
            val kind = if (days <= settings.upcomingDaysBefore.toLong()) {
                ReminderKind.UPCOMING
            } else {
                null
            } ?: continue
            val key = buildKey(ReminderTargetType.MAINTENANCE, rec.id, kind, dueIso)
            active.add(ReminderItem(key, ReminderTargetType.MAINTENANCE, rec.id, rec.title, dueIso, kind))
        }

        // 3. Supplies expiry/replacement checks
        for (item in supplies) {
            val expiryIso = DateUtils.normalizeIsoDateOrNull(item.expiryDate) ?: continue
            val days = DateUtils.daysUntil(expiryIso, today) ?: continue
            // Already-expired supplies are not reminder candidates.
            if (days <= 0L) continue
            val kind = if (days <= settings.expiryDaysBefore.toLong()) {
                ReminderKind.EXPIRING_SOON
            } else {
                null
            } ?: continue
            val key = buildKey(ReminderTargetType.SUPPLY, item.id, kind, expiryIso)
            active.add(ReminderItem(key, ReminderTargetType.SUPPLY, item.id, item.title, expiryIso, kind))
        }

        val sortedActive = active.sortedWith(
            compareBy<ReminderItem>({ !it.kind.isUrgent }, { it.dateIso }, { it.targetType.ordinal }, { it.title.lowercase() })
        )
        val activeKeys = sortedActive.map { it.reminderKey }.toSet()

        // Any ledger key no longer active (completed, deleted, date shifted, out of window) must be cancelled
        val staleKeys = ledger.keys.filter { it !in activeKeys }

        // Only notify items not already notified today
        val toNotifyNow = if (allowNotifyNow) {
            sortedActive.filter { item ->
                val prior = ledger[item.reminderKey]
                prior == null || prior.cancelled || prior.lastNotifiedDate != todayIso
            }
        } else {
            emptyList()
        }

        val nextTrigger = computeNextTriggerMillis(nowEpochMs, settings, zoneId)
        return ReminderPlan(
            activeItems = sortedActive,
            itemsToNotifyNow = toNotifyNow,
            staleKeysToCancel = staleKeys,
            nextTriggerEpochMs = nextTrigger
        )
    }

    fun buildKey(
        type: ReminderTargetType,
        entityId: Long,
        kind: ReminderKind,
        dateIso: String
    ): String = "${type.storageKey}:$entityId:${kind.storageKey}:$dateIso"

    fun computeNextTriggerMillis(
        nowEpochMs: Long,
        settings: ReminderSettings,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        val nowZoned = ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(nowEpochMs), zoneId)
        var candidate = nowZoned
            .withHour(settings.dailyCheckHour.coerceIn(0, 23))
            .withMinute(settings.dailyCheckMinute.coerceIn(0, 59))
            .withSecond(0)
            .withNano(0)
        // Strictly in the future (at least 60s buffer to avoid tight reschedule loops across DST/clock shifts)
        if (!candidate.toInstant().toEpochMilli().let { it > nowEpochMs + 60_000L }) {
            candidate = candidate.plusDays(1)
        }
        return candidate.toInstant().toEpochMilli()
    }
}
