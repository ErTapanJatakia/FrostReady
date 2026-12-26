package com.frostready.app.data.backup

import com.frostready.app.DateUtils
import com.frostready.app.core.LocaleMode
import com.frostready.app.core.ThemeMode
import com.frostready.app.domain.model.ActivityEntityType
import com.frostready.app.domain.model.ActivityEntry
import com.frostready.app.domain.model.MaintenanceCategory
import com.frostready.app.domain.model.MaintenanceRecord
import com.frostready.app.domain.model.ReadinessCategory
import com.frostready.app.domain.model.SupplyItem
import com.frostready.app.domain.model.SupplyUnit
import com.frostready.app.domain.model.TaskPriority
import com.frostready.app.domain.model.WinterTask
import com.frostready.app.domain.validation.FormValidators
import com.frostready.app.reminders.ReminderSettings
import com.frostready.app.ui.theme.WinterThemeId
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant

/**
 * Plain-text JSON backup payload for user-initiated local SAF export and restore.
 * Contains NO cloud transmission logic and NO encryption (disclosed transparently to users).
 */
data class BackupPreferences(
    val themeMode: ThemeMode,
    val winterThemeId: WinterThemeId,
    val localeMode: LocaleMode,
    val onboardingCompleted: Boolean
)

data class FrostReadyBackup(
    val format: String = FORMAT_ID,
    val schemaVersion: Int = SCHEMA_VERSION,
    val appVersion: String = "1.0.0",
    val dbVersion: Int = 3,
    val exportedAtEpochMs: Long,
    val tasks: List<WinterTask>,
    val supplies: List<SupplyItem>,
    val maintenance: List<MaintenanceRecord>,
    val activityLog: List<ActivityEntry>,
    val preferences: BackupPreferences?,
    val reminderSettings: ReminderSettings?
) {
    val totalRecords: Int
        get() = tasks.size + supplies.size + maintenance.size

    companion object {
        const val FORMAT_ID = "frostready_backup"
        const val SCHEMA_VERSION = 1
        const val MAX_IMPORT_BYTES = 5 * 1024 * 1024 // 5 MB safety guard
    }
}

enum class RestoreMode {
    MERGE,
    REPLACE
}

data class RestoreSummary(
    val mode: RestoreMode,
    val tasksImported: Int,
    val suppliesImported: Int,
    val maintenanceImported: Int,
    val skippedDuplicates: Int,
    val preferencesRestored: Boolean
)

sealed class BackupParseResult {
    data class Success(val backup: FrostReadyBackup) : BackupParseResult()
    data class Error(val reason: String) : BackupParseResult()
}

object LocalBackupManager {

    fun toJson(backup: FrostReadyBackup): String {
        val root = JSONObject().apply {
            put("format", backup.format)
            put("schemaVersion", backup.schemaVersion)
            put("appVersion", backup.appVersion)
            put("dbVersion", backup.dbVersion)
            put("exportedAtEpochMs", backup.exportedAtEpochMs)
            put("exportedAtIso", Instant.ofEpochMilli(backup.exportedAtEpochMs).toString())

            put("tasks", JSONArray().apply {
                backup.tasks.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("title", t.title)
                        put("description", t.description)
                        put("category", t.category.storageKey)
                        put("subcategory", t.subcategory)
                        put("priority", t.priority.storageKey)
                        put("dueDate", t.dueDate ?: JSONObject.NULL)
                        put("done", t.done)
                        put("notes", t.notes)
                        put("seedKey", t.seedKey ?: JSONObject.NULL)
                        put("linkedSupplyId", t.linkedSupplyId ?: JSONObject.NULL)
                        put("linkedMaintenanceId", t.linkedMaintenanceId ?: JSONObject.NULL)
                        put("createdAt", t.createdAt)
                        put("updatedAt", t.updatedAt)
                    })
                }
            })

            put("supplies", JSONArray().apply {
                backup.supplies.forEach { s ->
                    put(JSONObject().apply {
                        put("id", s.id)
                        put("title", s.title)
                        put("quantityLabel", s.quantityLabel)
                        put("quantityValue", s.quantityValue)
                        put("unit", s.unit.storageKey)
                        put("minQuantity", s.minQuantity)
                        put("category", s.category.storageKey)
                        put("expiryDate", s.expiryDate ?: JSONObject.NULL)
                        put("notes", s.notes)
                        put("createdAt", s.createdAt)
                        put("updatedAt", s.updatedAt)
                    })
                }
            })

            put("maintenance", JSONArray().apply {
                backup.maintenance.forEach { m ->
                    put(JSONObject().apply {
                        put("id", m.id)
                        put("title", m.title)
                        put("notes", m.notes)
                        put("category", m.category.storageKey)
                        put("dueDate", m.dueDate ?: JSONObject.NULL)
                        put("completedDate", m.completedDate ?: JSONObject.NULL)
                        put("done", m.done)
                        put("recurrenceDays", m.recurrenceDays ?: JSONObject.NULL)
                        put("seedKey", m.seedKey ?: JSONObject.NULL)
                        put("createdAt", m.createdAt)
                        put("updatedAt", m.updatedAt)
                    })
                }
            })

            put("activityLog", JSONArray().apply {
                backup.activityLog.forEach { a ->
                    put(JSONObject().apply {
                        put("entityType", a.entityType.storageKey)
                        put("entityId", a.entityId ?: JSONObject.NULL)
                        put("action", a.action)
                        put("summary", a.summary)
                        put("timestamp", a.timestamp)
                    })
                }
            })

            backup.preferences?.let { pref ->
                put("preferences", JSONObject().apply {
                    put("themeMode", pref.themeMode.storageKey)
                    put("winterThemeId", pref.winterThemeId.storageKey)
                    put("localeMode", pref.localeMode.storageKey)
                    put("onboardingCompleted", pref.onboardingCompleted)
                })
            }

            backup.reminderSettings?.let { rem ->
                put("reminderSettings", JSONObject().apply {
                    put("enabled", rem.enabled)
                    put("upcomingDaysBefore", rem.upcomingDaysBefore)
                    put("expiryDaysBefore", rem.expiryDaysBefore)
                    put("dailyCheckHour", rem.dailyCheckHour)
                    put("dailyCheckMinute", rem.dailyCheckMinute)
                })
            }
        }
        return root.toString(2)
    }

    fun parseJson(raw: String): BackupParseResult {
        if (raw.isBlank()) return BackupParseResult.Error("EMPTY_FILE")
        if (raw.toByteArray(Charsets.UTF_8).size > FrostReadyBackup.MAX_IMPORT_BYTES) {
            return BackupParseResult.Error("FILE_TOO_LARGE")
        }
        return try {
            val root = JSONObject(raw)
            val format = root.optString("format", "")
            if (format != FrostReadyBackup.FORMAT_ID) {
                return BackupParseResult.Error("INVALID_FORMAT")
            }
            val schemaVersion = root.optInt("schemaVersion", -1)
            if (schemaVersion != FrostReadyBackup.SCHEMA_VERSION) {
                return BackupParseResult.Error("UNSUPPORTED_VERSION")
            }

            val tasks = mutableListOf<WinterTask>()
            val tasksArr = root.optJSONArray("tasks") ?: JSONArray()
            for (i in 0 until tasksArr.length()) {
                val obj = tasksArr.optJSONObject(i) ?: continue
                val title = DateUtils.normalizeText(obj.optString("title", "")).take(FormValidators.MAX_TITLE_LENGTH)
                if (title.isBlank()) continue
                tasks.add(
                    WinterTask(
                        id = obj.optLong("id", 0L).coerceAtLeast(0L),
                        title = title,
                        description = obj.optString("description", "").trim().take(FormValidators.MAX_DESCRIPTION_LENGTH),
                        category = ReadinessCategory.fromStorageKey(obj.optString("category", "")),
                        subcategory = DateUtils.normalizeText(obj.optString("subcategory", "")).take(80),
                        priority = TaskPriority.fromStorageKey(obj.optString("priority", "")),
                        dueDate = obj.optNullableString("dueDate")?.let { DateUtils.normalizeIsoDateOrNull(it) },
                        done = obj.optBoolean("done", false),
                        notes = obj.optString("notes", "").trim().take(FormValidators.MAX_NOTES_LENGTH),
                        seedKey = obj.optNullableString("seedKey")?.trim()?.takeIf { it.isNotEmpty() },
                        linkedSupplyId = obj.optNullablePositiveLong("linkedSupplyId"),
                        linkedMaintenanceId = obj.optNullablePositiveLong("linkedMaintenanceId"),
                        createdAt = obj.optLong("createdAt", 0L).coerceAtLeast(0L),
                        updatedAt = obj.optLong("updatedAt", 0L).coerceAtLeast(0L)
                    )
                )
            }

            val supplies = mutableListOf<SupplyItem>()
            val suppliesArr = root.optJSONArray("supplies") ?: JSONArray()
            for (i in 0 until suppliesArr.length()) {
                val obj = suppliesArr.optJSONObject(i) ?: continue
                val title = DateUtils.normalizeText(obj.optString("title", "")).take(FormValidators.MAX_TITLE_LENGTH)
                if (title.isBlank()) continue
                val qtyVal = obj.optDouble("quantityValue", 0.0).let { if (it.isFinite() && it >= 0.0) it else 0.0 }
                val minQty = obj.optDouble("minQuantity", 0.0).let { if (it.isFinite() && it >= 0.0) it else 0.0 }
                supplies.add(
                    SupplyItem(
                        id = obj.optLong("id", 0L).coerceAtLeast(0L),
                        title = title,
                        quantityLabel = obj.optString("quantityLabel", "").trim().take(40),
                        quantityValue = qtyVal,
                        unit = SupplyUnit.fromStorageKey(obj.optString("unit", "")),
                        minQuantity = minQty,
                        category = ReadinessCategory.fromStorageKey(obj.optString("category", "")),
                        expiryDate = obj.optNullableString("expiryDate")?.let { DateUtils.normalizeIsoDateOrNull(it) },
                        notes = obj.optString("notes", "").trim().take(FormValidators.MAX_NOTES_LENGTH),
                        createdAt = obj.optLong("createdAt", 0L).coerceAtLeast(0L),
                        updatedAt = obj.optLong("updatedAt", 0L).coerceAtLeast(0L)
                    )
                )
            }

            val maintenance = mutableListOf<MaintenanceRecord>()
            val maintArr = root.optJSONArray("maintenance") ?: JSONArray()
            for (i in 0 until maintArr.length()) {
                val obj = maintArr.optJSONObject(i) ?: continue
                val title = DateUtils.normalizeText(obj.optString("title", "")).take(FormValidators.MAX_TITLE_LENGTH)
                if (title.isBlank()) continue
                val recurrence = obj.optNullablePositiveLong("recurrenceDays")?.toInt()
                    ?.takeIf { it in 1..FormValidators.MAX_RECURRENCE_DAYS }
                maintenance.add(
                    MaintenanceRecord(
                        id = obj.optLong("id", 0L).coerceAtLeast(0L),
                        title = title,
                        notes = obj.optString("notes", "").trim().take(FormValidators.MAX_NOTES_LENGTH),
                        category = MaintenanceCategory.fromStorageKey(obj.optString("category", "")),
                        dueDate = obj.optNullableString("dueDate")?.let { DateUtils.normalizeIsoDateOrNull(it) },
                        completedDate = obj.optNullableString("completedDate")?.let { DateUtils.normalizeIsoDateOrNull(it) },
                        done = obj.optBoolean("done", false),
                        recurrenceDays = recurrence,
                        seedKey = obj.optNullableString("seedKey")?.trim()?.takeIf { it.isNotEmpty() },
                        createdAt = obj.optLong("createdAt", 0L).coerceAtLeast(0L),
                        updatedAt = obj.optLong("updatedAt", 0L).coerceAtLeast(0L)
                    )
                )
            }

            val activityLog = mutableListOf<ActivityEntry>()
            val actArr = root.optJSONArray("activityLog") ?: JSONArray()
            for (i in 0 until minOf(actArr.length(), 200)) {
                val obj = actArr.optJSONObject(i) ?: continue
                val summary = obj.optString("summary", "").trim().take(120)
                if (summary.isBlank()) continue
                activityLog.add(
                    ActivityEntry(
                        id = 0L,
                        entityType = ActivityEntityType.fromStorageKey(obj.optString("entityType", "")),
                        entityId = obj.optNullablePositiveLong("entityId"),
                        action = obj.optString("action", "imported").trim().take(40),
                        summary = summary,
                        timestamp = obj.optLong("timestamp", 0L).coerceAtLeast(0L)
                    )
                )
            }

            val preferences = root.optJSONObject("preferences")?.let { obj ->
                BackupPreferences(
                    themeMode = ThemeMode.fromStorageKey(obj.optString("themeMode", "")),
                    winterThemeId = WinterThemeId.fromStorageKey(obj.optString("winterThemeId", "")),
                    localeMode = LocaleMode.fromStorageKey(obj.optString("localeMode", "")),
                    onboardingCompleted = obj.optBoolean("onboardingCompleted", true)
                )
            }

            val reminderSettings = root.optJSONObject("reminderSettings")?.let { obj ->
                ReminderSettings(
                    enabled = obj.optBoolean("enabled", true),
                    upcomingDaysBefore = obj.optInt("upcomingDaysBefore", 3).coerceIn(0, 30),
                    expiryDaysBefore = obj.optInt("expiryDaysBefore", 14).coerceIn(1, 90),
                    dailyCheckHour = obj.optInt("dailyCheckHour", 9).coerceIn(0, 23),
                    dailyCheckMinute = obj.optInt("dailyCheckMinute", 0).coerceIn(0, 59)
                )
            }

            BackupParseResult.Success(
                FrostReadyBackup(
                    format = format,
                    schemaVersion = schemaVersion,
                    appVersion = root.optString("appVersion", "1.0.0").take(32),
                    dbVersion = root.optInt("dbVersion", 3),
                    exportedAtEpochMs = root.optLong("exportedAtEpochMs", 0L).coerceAtLeast(0L),
                    tasks = tasks,
                    supplies = supplies,
                    maintenance = maintenance,
                    activityLog = activityLog,
                    preferences = preferences,
                    reminderSettings = reminderSettings
                )
            )
        } catch (_: Throwable) {
            BackupParseResult.Error("MALFORMED_JSON")
        }
    }

    private fun JSONObject.optNullableString(key: String): String? {
        if (!has(key) || isNull(key)) return null
        return optString(key).takeIf { it.isNotBlank() }
    }

    private fun JSONObject.optNullablePositiveLong(key: String): Long? {
        if (!has(key) || isNull(key)) return null
        val v = optLong(key, -1L)
        return v.takeIf { it > 0L }
    }
}
