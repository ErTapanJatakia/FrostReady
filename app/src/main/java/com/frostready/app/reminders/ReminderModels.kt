package com.frostready.app.reminders

enum class ReminderTargetType(val storageKey: String, val navTabKey: String) {
    TASK("task", "checklist"),
    MAINTENANCE("maintenance", "maintenance"),
    SUPPLY("supply", "inventory");

    companion object {
        fun fromStorageKey(raw: String?): ReminderTargetType? =
            entries.firstOrNull { it.storageKey.equals(raw?.trim(), ignoreCase = true) }
    }
}

enum class ReminderKind(val storageKey: String, val isUrgent: Boolean) {
    UPCOMING("upcoming", isUrgent = false),
    DUE_TODAY("due_today", isUrgent = false),
    OVERDUE("overdue", isUrgent = true),
    EXPIRING_SOON("expiring_soon", isUrgent = false),
    EXPIRED("expired", isUrgent = true)
}

data class ReminderItem(
    val reminderKey: String,
    val targetType: ReminderTargetType,
    val entityId: Long,
    val title: String,
    val dateIso: String,
    val kind: ReminderKind
)

data class ReminderStateEntry(
    val reminderKey: String,
    val entityType: String,
    val entityId: Long,
    val scheduledTriggerMs: Long,
    val lastNotifiedDate: String?,
    val lastNotifiedAt: Long?,
    val cancelled: Boolean
)

data class ReminderSettings(
    val enabled: Boolean = true,
    val upcomingDaysBefore: Int = 3,
    val expiryDaysBefore: Int = 14,
    val dailyCheckHour: Int = 9,
    val dailyCheckMinute: Int = 0
)

data class ReminderPlan(
    val activeItems: List<ReminderItem>,
    val itemsToNotifyNow: List<ReminderItem>,
    val staleKeysToCancel: List<String>,
    val nextTriggerEpochMs: Long?
)

data class ReconciliationSummary(
    val activeItemCount: Int,
    val notifiedCount: Int,
    val cancelledCount: Int,
    val nextTriggerEpochMs: Long?,
    val notificationsPermitted: Boolean,
    val errorOccurred: Boolean = false
)
