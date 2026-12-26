package com.frostready.app.data.repository

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.frostready.app.DateUtils
import com.frostready.app.data.backup.FrostReadyBackup
import com.frostready.app.data.backup.RestoreMode
import com.frostready.app.data.backup.RestoreSummary
import com.frostready.app.data.db.FrostDatabase
import com.frostready.app.domain.model.ActivityEntityType
import com.frostready.app.domain.model.ActivityEntry
import com.frostready.app.domain.model.AppResult
import com.frostready.app.domain.model.DashboardSnapshot
import com.frostready.app.domain.model.MaintenanceCategory
import com.frostready.app.domain.model.MaintenanceFilter
import com.frostready.app.domain.model.MaintenanceRecord
import com.frostready.app.domain.model.ReadinessCategory
import com.frostready.app.domain.model.SupplyFilter
import com.frostready.app.domain.model.SupplyItem
import com.frostready.app.domain.model.SupplyStatus
import com.frostready.app.domain.model.SupplyUnit
import com.frostready.app.domain.model.TaskPriority
import com.frostready.app.domain.model.TaskStatusFilter
import com.frostready.app.domain.model.WinterTask
import com.frostready.app.domain.service.ReadinessCalculator
import com.frostready.app.domain.validation.FormValidators
import java.time.Clock
import java.time.format.DateTimeFormatter
import java.util.Locale

data class TaskDraft(
    val title: String,
    val description: String = "",
    val category: ReadinessCategory = ReadinessCategory.HOME_PREP,
    val subcategory: String = "",
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dueDate: String? = null,
    val notes: String = "",
    val done: Boolean = false,
    val linkedSupplyId: Long? = null,
    val linkedMaintenanceId: Long? = null
)

data class SupplyDraft(
    val title: String,
    val quantityRaw: String,
    val unit: SupplyUnit = SupplyUnit.PCS,
    val minQuantityRaw: String = "",
    val category: ReadinessCategory = ReadinessCategory.SUPPLIES,
    val expiryDate: String? = null,
    val notes: String = ""
)

data class MaintenanceDraft(
    val title: String,
    val category: MaintenanceCategory = MaintenanceCategory.CUSTOM,
    val dueDate: String? = null,
    val completedDate: String? = null,
    val done: Boolean = false,
    val recurrenceRaw: String = "",
    val notes: String = ""
)

data class MaintenanceCompletionResult(
    val updated: MaintenanceRecord,
    val nextScheduled: MaintenanceRecord?
)

interface FrostRepository {
    fun getTasks(): List<WinterTask>
    fun filterTasks(
        query: String = "",
        category: ReadinessCategory? = null,
        status: TaskStatusFilter = TaskStatusFilter.ALL
    ): List<WinterTask>
    fun saveTask(draft: TaskDraft, editingId: Long? = null): AppResult<WinterTask>
    fun setTaskDone(id: Long, done: Boolean): AppResult<WinterTask>
    fun deleteTask(id: Long): AppResult<Unit>

    fun getSupplies(): List<SupplyItem>
    fun filterSupplies(
        query: String = "",
        category: ReadinessCategory? = null,
        filter: SupplyFilter = SupplyFilter.ALL
    ): List<SupplyItem>
    fun saveSupply(draft: SupplyDraft, editingId: Long? = null): AppResult<SupplyItem>
    fun deleteSupply(id: Long): AppResult<Unit>

    fun getMaintenance(): List<MaintenanceRecord>
    fun filterMaintenance(
        query: String = "",
        category: MaintenanceCategory? = null,
        filter: MaintenanceFilter = MaintenanceFilter.ALL
    ): List<MaintenanceRecord>
    fun saveMaintenance(draft: MaintenanceDraft, editingId: Long? = null): AppResult<MaintenanceRecord>
    fun setMaintenanceDone(id: Long, done: Boolean): AppResult<MaintenanceCompletionResult>
    fun deleteMaintenance(id: Long): AppResult<Unit>

    fun getRecentActivity(limit: Int = 20): List<ActivityEntry>
    fun getDashboardSnapshot(): DashboardSnapshot
    fun createBackupSnapshot(
        preferences: com.frostready.app.data.backup.BackupPreferences?,
        reminderSettings: com.frostready.app.reminders.ReminderSettings?
    ): FrostReadyBackup
    fun importBackup(backup: FrostReadyBackup, mode: RestoreMode): AppResult<RestoreSummary>
    fun clearAllData(): AppResult<Unit>
}

class SqliteFrostRepository(
    private val database: FrostDatabase,
    private val clock: Clock = Clock.systemDefaultZone()
) : FrostRepository {

    private val dbLock = Any()

    override fun getTasks(): List<WinterTask> = synchronized(dbLock) {
        val today = DateUtils.today(clock)
        val result = mutableListOf<WinterTask>()
        database.readableDatabase.rawQuery(
            """
            SELECT id, title, description, category, subcategory, priority, due, done, notes,
                   seed_key, linked_supply_id, linked_maintenance_id, created_at, updated_at
            FROM tasks
            """.trimIndent(),
            null
        ).use { c ->
            while (c.moveToNext()) {
                try {
                    result.add(c.toWinterTask())
                } catch (_: Throwable) {
                    // Safely skip corrupt individual row without crashing or discarding other records
                }
            }
        }
        return@synchronized ReadinessCalculator.sortTasksForAttention(result, today)
    }

    override fun filterTasks(
        query: String,
        category: ReadinessCategory?,
        status: TaskStatusFilter
    ): List<WinterTask> {
        val today = DateUtils.today(clock)
        val q = DateUtils.normalizeComparisonKey(query)
        return getTasks().filter { task ->
            val matchesCategory = category == null || task.category == category
            val matchesStatus = when (status) {
                TaskStatusFilter.ALL -> true
                TaskStatusFilter.PENDING -> !task.done
                TaskStatusFilter.COMPLETED -> task.done
                TaskStatusFilter.OVERDUE -> DateUtils.isOverdue(task.dueDate, task.done, today)
                TaskStatusFilter.HIGH_PRIORITY -> !task.done && task.priority == TaskPriority.HIGH
            }
            val matchesQuery = q.isEmpty() ||
                task.title.lowercase().contains(q) ||
                task.description.lowercase().contains(q) ||
                task.subcategory.lowercase().contains(q) ||
                task.notes.lowercase().contains(q)
            matchesCategory && matchesStatus && matchesQuery
        }
    }

    override fun saveTask(draft: TaskDraft, editingId: Long?): AppResult<WinterTask> = synchronized(dbLock) {
        val existing = getTasks()
        val issue = FormValidators.validateTask(
            title = draft.title,
            description = draft.description,
            category = draft.category,
            dueDate = draft.dueDate,
            notes = draft.notes,
            existingTasks = existing,
            editingId = editingId
        )
        if (issue != null) {
            return@synchronized AppResult.Failure(issue.error.name, issue.error)
        }

        val now = DateUtils.nowEpochMillis(clock)
        val cleanTitle = DateUtils.normalizeText(draft.title)
        val cleanDue = DateUtils.normalizeIsoDateOrNull(draft.dueDate)
        val cleanDesc = draft.description.trim()
        val cleanSub = DateUtils.normalizeText(draft.subcategory)
        val cleanNotes = draft.notes.trim()

        val db = database.writableDatabase
        db.beginTransaction()
        try {
            val savedId: Long
            val prior = if (editingId != null) existing.firstOrNull { it.id == editingId } else null
            // Preserve valid references only; clear stale references defensively
            val validSupplyId = draft.linkedSupplyId?.takeIf { id -> rowExists(db, "supplies", id) }
            val validMaintId = draft.linkedMaintenanceId?.takeIf { id -> rowExists(db, "maintenance", id) }

            val values = ContentValues().apply {
                put("title", cleanTitle)
                put("description", cleanDesc)
                put("category", draft.category.storageKey)
                put("subcategory", cleanSub)
                put("priority", draft.priority.storageKey)
                put("due", cleanDue ?: "")
                put("done", if (draft.done) 1 else 0)
                put("notes", cleanNotes)
                if (validSupplyId != null) put("linked_supply_id", validSupplyId) else putNull("linked_supply_id")
                if (validMaintId != null) put("linked_maintenance_id", validMaintId) else putNull("linked_maintenance_id")
                put("updated_at", now)
                // If user changes the title of a seeded task, unlink seed_key so user edits stay untouched
                if (prior != null && prior.title != cleanTitle) {
                    putNull("seed_key")
                }
            }

            if (editingId == null) {
                values.put("created_at", now)
                savedId = db.insertOrThrow("tasks", null, values)
                logActivity(db, ActivityEntityType.TASK, savedId, "created", cleanTitle, now)
            } else {
                db.update("tasks", values, "id=?", arrayOf(editingId.toString()))
                savedId = editingId
                logActivity(db, ActivityEntityType.TASK, savedId, "updated", cleanTitle, now)
            }
            val persisted = readTaskById(db, savedId)
                ?: return@synchronized AppResult.Failure("TASK_NOT_FOUND")
            db.setTransactionSuccessful()
            return@synchronized AppResult.Success(persisted)
        } finally {
            db.endTransaction()
        }
    }

    override fun setTaskDone(id: Long, done: Boolean): AppResult<WinterTask> = synchronized(dbLock) {
        val db = database.writableDatabase
        val now = DateUtils.nowEpochMillis(clock)
        db.beginTransaction()
        try {
            val task = readTaskById(db, id) ?: return@synchronized AppResult.Failure("TASK_NOT_FOUND")
            val values = ContentValues().apply {
                put("done", if (done) 1 else 0)
                put("updated_at", now)
            }
            db.update("tasks", values, "id=?", arrayOf(id.toString()))
            logActivity(
                db,
                ActivityEntityType.TASK,
                id,
                if (done) "completed" else "reopened",
                task.title,
                now
            )
            db.setTransactionSuccessful()
            return@synchronized AppResult.Success(task.copy(done = done, updatedAt = now))
        } finally {
            db.endTransaction()
        }
    }

    override fun deleteTask(id: Long): AppResult<Unit> = synchronized(dbLock) {
        val db = database.writableDatabase
        val now = DateUtils.nowEpochMillis(clock)
        db.beginTransaction()
        try {
            val task = readTaskById(db, id) ?: return@synchronized AppResult.Failure("TASK_NOT_FOUND")
            db.delete("tasks", "id=?", arrayOf(id.toString()))
            logActivity(db, ActivityEntityType.TASK, id, "deleted", task.title, now)
            db.setTransactionSuccessful()
            return@synchronized AppResult.Success(Unit)
        } finally {
            db.endTransaction()
        }
    }

    override fun getSupplies(): List<SupplyItem> = synchronized(dbLock) {
        val result = mutableListOf<SupplyItem>()
        database.readableDatabase.rawQuery(
            """
            SELECT id, title, quantity, quantity_value, unit, min_quantity, category,
                   expiry_date, notes, created_at, updated_at
            FROM supplies
            ORDER BY category ASC, title COLLATE NOCASE ASC
            """.trimIndent(),
            null
        ).use { c ->
            while (c.moveToNext()) {
                try {
                    result.add(c.toSupplyItem())
                } catch (_: Throwable) {
                    // Safely skip corrupt individual row
                }
            }
        }
        return@synchronized result
    }

    override fun filterSupplies(
        query: String,
        category: ReadinessCategory?,
        filter: SupplyFilter
    ): List<SupplyItem> {
        val today = DateUtils.today(clock)
        val q = DateUtils.normalizeComparisonKey(query)
        return getSupplies().filter { item ->
            val status = item.status(today)
            val matchesCategory = category == null || item.category == category
            val matchesFilter = when (filter) {
                SupplyFilter.ALL -> true
                SupplyFilter.ATTENTION -> status != SupplyStatus.IN_STOCK
                SupplyFilter.IN_STOCK -> status == SupplyStatus.IN_STOCK
                SupplyFilter.LOW_STOCK -> status == SupplyStatus.LOW_STOCK
                SupplyFilter.OUT_OF_STOCK -> status == SupplyStatus.OUT_OF_STOCK
                SupplyFilter.EXPIRING_OR_EXPIRED ->
                    status == SupplyStatus.EXPIRING_SOON || status == SupplyStatus.EXPIRED
            }
            val matchesQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.notes.lowercase().contains(q) ||
                item.quantityLabel.lowercase().contains(q)
            matchesCategory && matchesFilter && matchesQuery
        }
    }

    override fun saveSupply(draft: SupplyDraft, editingId: Long?): AppResult<SupplyItem> = synchronized(dbLock) {
        val existing = getSupplies()
        val issue = FormValidators.validateSupply(
            title = draft.title,
            quantityRaw = draft.quantityRaw,
            minQuantityRaw = draft.minQuantityRaw,
            expiryDate = draft.expiryDate,
            notes = draft.notes,
            existingSupplies = existing,
            editingId = editingId
        )
        if (issue != null) return@synchronized AppResult.Failure(issue.error.name, issue.error)

        val quantityVal = FormValidators.parseNonNegativeQuantity(draft.quantityRaw) ?: 0.0
        val minQtyVal = if (draft.minQuantityRaw.isBlank()) {
            0.0
        } else {
            FormValidators.parseNonNegativeQuantity(draft.minQuantityRaw) ?: 0.0
        }
        val cleanTitle = DateUtils.normalizeText(draft.title)
        val cleanExpiry = DateUtils.normalizeIsoDateOrNull(draft.expiryDate)
        val cleanNotes = draft.notes.trim()
        val formattedLabel = formatNumericQuantity(quantityVal)
        val now = DateUtils.nowEpochMillis(clock)

        val db = database.writableDatabase
        db.beginTransaction()
        try {
            val values = ContentValues().apply {
                put("title", cleanTitle)
                put("quantity", formattedLabel)
                put("quantity_value", quantityVal)
                put("unit", draft.unit.storageKey)
                put("min_quantity", minQtyVal)
                put("category", draft.category.storageKey)
                if (cleanExpiry != null) put("expiry_date", cleanExpiry) else putNull("expiry_date")
                put("notes", cleanNotes)
                put("updated_at", now)
            }
            val savedId: Long
            if (editingId == null) {
                values.put("created_at", now)
                savedId = db.insertOrThrow("supplies", null, values)
                logActivity(db, ActivityEntityType.SUPPLY, savedId, "created", cleanTitle, now)
            } else {
                db.update("supplies", values, "id=?", arrayOf(editingId.toString()))
                savedId = editingId
                logActivity(db, ActivityEntityType.SUPPLY, savedId, "updated", cleanTitle, now)
            }
            val persisted = readSupplyById(db, savedId)
                ?: return@synchronized AppResult.Failure("SUPPLY_NOT_FOUND")
            db.setTransactionSuccessful()
            return@synchronized AppResult.Success(persisted)
        } finally {
            db.endTransaction()
        }
    }

    override fun deleteSupply(id: Long): AppResult<Unit> = synchronized(dbLock) {
        val db = database.writableDatabase
        val now = DateUtils.nowEpochMillis(clock)
        db.beginTransaction()
        try {
            val item = readSupplyById(db, id) ?: return@synchronized AppResult.Failure("SUPPLY_NOT_FOUND")
            // Clean up any task links pointing to this supply
            val clearLink = ContentValues().apply { putNull("linked_supply_id") }
            db.update("tasks", clearLink, "linked_supply_id=?", arrayOf(id.toString()))
            db.delete("supplies", "id=?", arrayOf(id.toString()))
            logActivity(db, ActivityEntityType.SUPPLY, id, "deleted", item.title, now)
            db.setTransactionSuccessful()
            return@synchronized AppResult.Success(Unit)
        } finally {
            db.endTransaction()
        }
    }

    override fun getMaintenance(): List<MaintenanceRecord> = synchronized(dbLock) {
        val result = mutableListOf<MaintenanceRecord>()
        database.readableDatabase.rawQuery(
            """
            SELECT id, title, date, notes, category, due_date, completed_date, done,
                   recurrence_days, seed_key, created_at, updated_at
            FROM maintenance
            """.trimIndent(),
            null
        ).use { c ->
            while (c.moveToNext()) {
                try {
                    result.add(c.toMaintenanceRecord())
                } catch (_: Throwable) {
                    // Safely skip corrupt individual row
                }
            }
        }
        val today = DateUtils.today(clock)
        return@synchronized result.sortedWith(
            compareBy<MaintenanceRecord>(
                { it.done },
                { !DateUtils.isOverdue(it.dueDate, it.done, today) },
                { DateUtils.parseIsoDateOrNull(it.dueDate) == null },
                { it.dueDate ?: it.completedDate ?: "9999-12-31" },
                { it.title.lowercase() }
            )
        )
    }

    override fun filterMaintenance(
        query: String,
        category: MaintenanceCategory?,
        filter: MaintenanceFilter
    ): List<MaintenanceRecord> {
        val today = DateUtils.today(clock)
        val q = DateUtils.normalizeComparisonKey(query)
        return getMaintenance().filter { rec ->
            val matchesCategory = category == null || rec.category == category
            val matchesFilter = when (filter) {
                MaintenanceFilter.ALL -> true
                MaintenanceFilter.PENDING -> !rec.done
                MaintenanceFilter.OVERDUE -> !rec.done && DateUtils.isOverdue(rec.dueDate, rec.done, today)
                MaintenanceFilter.COMPLETED -> rec.done
            }
            val matchesQuery = q.isEmpty() ||
                rec.title.lowercase().contains(q) ||
                rec.notes.lowercase().contains(q)
            matchesCategory && matchesFilter && matchesQuery
        }
    }

    override fun saveMaintenance(draft: MaintenanceDraft, editingId: Long?): AppResult<MaintenanceRecord> = synchronized(dbLock) {
        val existing = getMaintenance()
        val issue = FormValidators.validateMaintenance(
            title = draft.title,
            dueDate = draft.dueDate,
            completedDate = draft.completedDate,
            recurrenceRaw = draft.recurrenceRaw,
            notes = draft.notes,
            existingRecords = existing,
            editingId = editingId
        )
        if (issue != null) return@synchronized AppResult.Failure(issue.error.name, issue.error)

        val cleanTitle = DateUtils.normalizeText(draft.title)
        val cleanDue = DateUtils.normalizeIsoDateOrNull(draft.dueDate)
        val cleanCompleted = DateUtils.normalizeIsoDateOrNull(draft.completedDate)
        val recurrence = FormValidators.parseRecurrenceDays(draft.recurrenceRaw)?.takeIf { it > 0 }
        val cleanNotes = draft.notes.trim()
        val effectiveDone = draft.done || (cleanCompleted != null && cleanDue == null)
        val legacyDate = cleanCompleted ?: cleanDue ?: ""
        val now = DateUtils.nowEpochMillis(clock)

        val db = database.writableDatabase
        db.beginTransaction()
        try {
            val values = ContentValues().apply {
                put("title", cleanTitle)
                put("date", legacyDate)
                put("notes", cleanNotes)
                put("category", draft.category.storageKey)
                if (cleanDue != null) put("due_date", cleanDue) else putNull("due_date")
                if (cleanCompleted != null) put("completed_date", cleanCompleted) else putNull("completed_date")
                put("done", if (effectiveDone) 1 else 0)
                if (recurrence != null) put("recurrence_days", recurrence) else putNull("recurrence_days")
                put("updated_at", now)
            }
            val savedId: Long
            if (editingId == null) {
                values.put("created_at", now)
                savedId = db.insertOrThrow("maintenance", null, values)
                logActivity(db, ActivityEntityType.MAINTENANCE, savedId, "created", cleanTitle, now)
            } else {
                db.update("maintenance", values, "id=?", arrayOf(editingId.toString()))
                savedId = editingId
                logActivity(db, ActivityEntityType.MAINTENANCE, savedId, "updated", cleanTitle, now)
            }
            val persisted = readMaintenanceById(db, savedId)
                ?: return@synchronized AppResult.Failure("MAINTENANCE_NOT_FOUND")
            db.setTransactionSuccessful()
            return@synchronized AppResult.Success(persisted)
        } finally {
            db.endTransaction()
        }
    }

    override fun setMaintenanceDone(id: Long, done: Boolean): AppResult<MaintenanceCompletionResult> = synchronized(dbLock) {
        val db = database.writableDatabase
        val now = DateUtils.nowEpochMillis(clock)
        val todayIso = DateUtils.today(clock).format(DateTimeFormatter.ISO_LOCAL_DATE)
        db.beginTransaction()
        try {
            val rec = readMaintenanceById(db, id) ?: return@synchronized AppResult.Failure("MAINTENANCE_NOT_FOUND")
            val completedDate = if (done) (rec.completedDate ?: todayIso) else null
            val values = ContentValues().apply {
                put("done", if (done) 1 else 0)
                if (completedDate != null) {
                    put("completed_date", completedDate)
                    put("date", completedDate)
                } else {
                    putNull("completed_date")
                    put("date", rec.dueDate.orEmpty())
                }
                put("updated_at", now)
            }
            db.update("maintenance", values, "id=?", arrayOf(id.toString()))
            logActivity(
                db,
                ActivityEntityType.MAINTENANCE,
                id,
                if (done) "completed" else "reopened",
                rec.title,
                now
            )

            // If a recurring maintenance record transitions from undone -> done, schedule next cycle atomically
            var nextScheduled: MaintenanceRecord? = null
            if (done && !rec.done && rec.recurrenceDays != null && rec.recurrenceDays > 0 && completedDate != null) {
                val nextDue = ReadinessCalculator.nextMaintenanceDueDate(rec, completedDate)
                if (nextDue != null && !maintenanceExistsWithDue(db, rec.title, nextDue)) {
                    val nextValues = ContentValues().apply {
                        put("title", rec.title)
                        put("date", nextDue)
                        put("notes", rec.notes)
                        put("category", rec.category.storageKey)
                        put("due_date", nextDue)
                        putNull("completed_date")
                        put("done", 0)
                        put("recurrence_days", rec.recurrenceDays)
                        put("created_at", now)
                        put("updated_at", now)
                    }
                    val nextId = db.insertOrThrow("maintenance", null, nextValues)
                    logActivity(db, ActivityEntityType.MAINTENANCE, nextId, "scheduled", rec.title, now)
                    nextScheduled = readMaintenanceById(db, nextId)
                }
            }

            db.setTransactionSuccessful()
            val updated = rec.copy(done = done, completedDate = completedDate, updatedAt = now)
            return@synchronized AppResult.Success(MaintenanceCompletionResult(updated, nextScheduled))
        } finally {
            db.endTransaction()
        }
    }

    override fun deleteMaintenance(id: Long): AppResult<Unit> = synchronized(dbLock) {
        val db = database.writableDatabase
        val now = DateUtils.nowEpochMillis(clock)
        db.beginTransaction()
        try {
            val rec = readMaintenanceById(db, id) ?: return@synchronized AppResult.Failure("MAINTENANCE_NOT_FOUND")
            val clearLink = ContentValues().apply { putNull("linked_maintenance_id") }
            db.update("tasks", clearLink, "linked_maintenance_id=?", arrayOf(id.toString()))
            db.delete("maintenance", "id=?", arrayOf(id.toString()))
            logActivity(db, ActivityEntityType.MAINTENANCE, id, "deleted", rec.title, now)
            db.setTransactionSuccessful()
            return@synchronized AppResult.Success(Unit)
        } finally {
            db.endTransaction()
        }
    }

    override fun getRecentActivity(limit: Int): List<ActivityEntry> = synchronized(dbLock) {
        val result = mutableListOf<ActivityEntry>()
        database.readableDatabase.rawQuery(
            """
            SELECT id, entity_type, entity_id, action, summary, timestamp
            FROM activity_log
            ORDER BY timestamp DESC, id DESC
            LIMIT ?
            """.trimIndent(),
            arrayOf(limit.coerceIn(1, 100).toString())
        ).use { c ->
            while (c.moveToNext()) {
                try {
                    result.add(
                        ActivityEntry(
                            id = c.getLong(0),
                            entityType = ActivityEntityType.fromStorageKey(c.getString(1)),
                            entityId = if (c.isNull(2)) null else c.getLong(2),
                            action = c.getString(3).orEmpty(),
                            summary = c.getString(4).orEmpty(),
                            timestamp = c.getLong(5)
                        )
                    )
                } catch (_: Throwable) {
                    // Safely skip corrupt activity row
                }
            }
        }
        return@synchronized result
    }

    override fun getDashboardSnapshot(): DashboardSnapshot = synchronized(dbLock) {
        val today = DateUtils.today(clock)
        return@synchronized ReadinessCalculator.calculate(
            tasks = getTasks(),
            supplies = getSupplies(),
            maintenance = getMaintenance(),
            recentActivity = getRecentActivity(15),
            today = today
        )
    }

    override fun createBackupSnapshot(
        preferences: com.frostready.app.data.backup.BackupPreferences?,
        reminderSettings: com.frostready.app.reminders.ReminderSettings?
    ): FrostReadyBackup = synchronized(dbLock) {
        return@synchronized FrostReadyBackup(
            exportedAtEpochMs = DateUtils.nowEpochMillis(clock),
            tasks = getTasks(),
            supplies = getSupplies(),
            maintenance = getMaintenance(),
            activityLog = getRecentActivity(100),
            preferences = preferences,
            reminderSettings = reminderSettings
        )
    }

    override fun importBackup(backup: FrostReadyBackup, mode: RestoreMode): AppResult<RestoreSummary> = synchronized(dbLock) {
        val db = database.writableDatabase
        val now = DateUtils.nowEpochMillis(clock)
        db.beginTransaction()
        try {
            val supplyIdMap = mutableMapOf<Long, Long>()
            val maintIdMap = mutableMapOf<Long, Long>()
            val existingSupplyKeys = mutableMapOf<String, Long>()
            val existingMaintKeys = mutableMapOf<String, Long>()
            val existingTaskKeys = mutableSetOf<String>()

            if (mode == RestoreMode.REPLACE) {
                db.delete("reminder_state", null, null)
                db.delete("tasks", null, null)
                db.delete("supplies", null, null)
                db.delete("maintenance", null, null)
                db.delete("activity_log", null, null)
            } else {
                db.rawQuery("SELECT id, title FROM supplies", null).use { c ->
                    while (c.moveToNext()) {
                        existingSupplyKeys[DateUtils.normalizeComparisonKey(c.getString(1).orEmpty())] = c.getLong(0)
                    }
                }
                db.rawQuery("SELECT id, title, due_date, completed_date FROM maintenance", null).use { c ->
                    while (c.moveToNext()) {
                        val key = "${DateUtils.normalizeComparisonKey(c.getString(1).orEmpty())}|${c.getString(2).orEmpty()}|${c.getString(3).orEmpty()}"
                        existingMaintKeys[key] = c.getLong(0)
                    }
                }
                db.rawQuery("SELECT category, title FROM tasks", null).use { c ->
                    while (c.moveToNext()) {
                        val key = "${ReadinessCategory.fromStorageKey(c.getString(0)).storageKey}|${DateUtils.normalizeComparisonKey(c.getString(1).orEmpty())}"
                        existingTaskKeys.add(key)
                    }
                }
            }

            var suppliesImported = 0
            var maintImported = 0
            var tasksImported = 0
            var skippedDuplicates = 0

            for (s in backup.supplies) {
                val key = DateUtils.normalizeComparisonKey(s.title)
                val existingId = existingSupplyKeys[key]
                if (existingId != null) {
                    if (s.id > 0L) supplyIdMap[s.id] = existingId
                    skippedDuplicates++
                    continue
                }
                val label = s.quantityLabel.ifBlank { formatNumericQuantity(s.quantityValue) }
                val values = ContentValues().apply {
                    put("title", s.title)
                    put("quantity", label)
                    put("quantity_value", s.quantityValue)
                    put("unit", s.unit.storageKey)
                    put("min_quantity", s.minQuantity)
                    put("category", s.category.storageKey)
                    if (s.expiryDate != null) put("expiry_date", s.expiryDate) else putNull("expiry_date")
                    put("notes", s.notes)
                    put("created_at", if (s.createdAt > 0L) s.createdAt else now)
                    put("updated_at", if (s.updatedAt > 0L) s.updatedAt else now)
                }
                val newId = db.insertOrThrow("supplies", null, values)
                if (s.id > 0L) supplyIdMap[s.id] = newId
                existingSupplyKeys[key] = newId
                suppliesImported++
            }

            for (m in backup.maintenance) {
                val key = "${DateUtils.normalizeComparisonKey(m.title)}|${m.dueDate.orEmpty()}|${m.completedDate.orEmpty()}"
                val existingId = existingMaintKeys[key]
                if (existingId != null) {
                    if (m.id > 0L) maintIdMap[m.id] = existingId
                    skippedDuplicates++
                    continue
                }
                val values = ContentValues().apply {
                    put("title", m.title)
                    put("date", m.completedDate ?: m.dueDate ?: "")
                    put("notes", m.notes)
                    put("category", m.category.storageKey)
                    if (m.dueDate != null) put("due_date", m.dueDate) else putNull("due_date")
                    if (m.completedDate != null) put("completed_date", m.completedDate) else putNull("completed_date")
                    put("done", if (m.done) 1 else 0)
                    if (m.recurrenceDays != null) put("recurrence_days", m.recurrenceDays) else putNull("recurrence_days")
                    if (m.seedKey != null) put("seed_key", m.seedKey) else putNull("seed_key")
                    put("created_at", if (m.createdAt > 0L) m.createdAt else now)
                    put("updated_at", if (m.updatedAt > 0L) m.updatedAt else now)
                }
                val newId = db.insertOrThrow("maintenance", null, values)
                if (m.id > 0L) maintIdMap[m.id] = newId
                existingMaintKeys[key] = newId
                maintImported++
            }

            for (t in backup.tasks) {
                val key = "${t.category.storageKey}|${DateUtils.normalizeComparisonKey(t.title)}"
                if (key in existingTaskKeys) {
                    skippedDuplicates++
                    continue
                }
                val mappedSupplyId = t.linkedSupplyId?.let { supplyIdMap[it] }
                val mappedMaintId = t.linkedMaintenanceId?.let { maintIdMap[it] }
                val values = ContentValues().apply {
                    put("title", t.title)
                    put("description", t.description)
                    put("category", t.category.storageKey)
                    put("subcategory", t.subcategory)
                    put("priority", t.priority.storageKey)
                    put("due", t.dueDate ?: "")
                    put("done", if (t.done) 1 else 0)
                    put("notes", t.notes)
                    if (t.seedKey != null) put("seed_key", t.seedKey) else putNull("seed_key")
                    if (mappedSupplyId != null) put("linked_supply_id", mappedSupplyId) else putNull("linked_supply_id")
                    if (mappedMaintId != null) put("linked_maintenance_id", mappedMaintId) else putNull("linked_maintenance_id")
                    put("created_at", if (t.createdAt > 0L) t.createdAt else now)
                    put("updated_at", if (t.updatedAt > 0L) t.updatedAt else now)
                }
                db.insertOrThrow("tasks", null, values)
                existingTaskKeys.add(key)
                tasksImported++
            }

            if (mode == RestoreMode.REPLACE) {
                for (a in backup.activityLog.take(100)) {
                    val values = ContentValues().apply {
                        put("entity_type", a.entityType.storageKey)
                        if (a.entityId != null) put("entity_id", a.entityId) else putNull("entity_id")
                        put("action", a.action)
                        put("summary", a.summary.take(120))
                        put("timestamp", if (a.timestamp > 0L) a.timestamp else now)
                    }
                    db.insert("activity_log", null, values)
                }
            }
            logActivity(
                db,
                ActivityEntityType.TASK,
                null,
                if (mode == RestoreMode.REPLACE) "backup_replaced" else "backup_merged",
                "Imported $tasksImported tasks, $suppliesImported supplies, $maintImported records",
                now
            )
            db.setTransactionSuccessful()
            return@synchronized AppResult.Success(
                RestoreSummary(
                    mode = mode,
                    tasksImported = tasksImported,
                    suppliesImported = suppliesImported,
                    maintenanceImported = maintImported,
                    skippedDuplicates = skippedDuplicates,
                    preferencesRestored = (mode == RestoreMode.REPLACE && (backup.preferences != null || backup.reminderSettings != null))
                )
            )
        } finally {
            db.endTransaction()
        }
    }

    override fun clearAllData(): AppResult<Unit> = synchronized(dbLock) {
        val db = database.writableDatabase
        db.beginTransaction()
        try {
            db.delete("reminder_state", null, null)
            db.delete("tasks", null, null)
            db.delete("supplies", null, null)
            db.delete("maintenance", null, null)
            db.delete("activity_log", null, null)
            db.setTransactionSuccessful()
            return@synchronized AppResult.Success(Unit)
        } finally {
            db.endTransaction()
        }
    }

    private fun readTaskById(db: SQLiteDatabase, id: Long): WinterTask? {
        db.rawQuery(
            """
            SELECT id, title, description, category, subcategory, priority, due, done, notes,
                   seed_key, linked_supply_id, linked_maintenance_id, created_at, updated_at
            FROM tasks WHERE id=?
            """.trimIndent(),
            arrayOf(id.toString())
        ).use { c -> return if (c.moveToFirst()) c.toWinterTask() else null }
    }

    private fun readSupplyById(db: SQLiteDatabase, id: Long): SupplyItem? {
        db.rawQuery(
            """
            SELECT id, title, quantity, quantity_value, unit, min_quantity, category,
                   expiry_date, notes, created_at, updated_at
            FROM supplies WHERE id=?
            """.trimIndent(),
            arrayOf(id.toString())
        ).use { c -> return if (c.moveToFirst()) c.toSupplyItem() else null }
    }

    private fun readMaintenanceById(db: SQLiteDatabase, id: Long): MaintenanceRecord? {
        db.rawQuery(
            """
            SELECT id, title, date, notes, category, due_date, completed_date, done,
                   recurrence_days, seed_key, created_at, updated_at
            FROM maintenance WHERE id=?
            """.trimIndent(),
            arrayOf(id.toString())
        ).use { c -> return if (c.moveToFirst()) c.toMaintenanceRecord() else null }
    }

    private fun rowExists(db: SQLiteDatabase, table: String, id: Long): Boolean {
        val safeTable = if (table == "supplies" || table == "maintenance") table else return false
        db.rawQuery("SELECT 1 FROM $safeTable WHERE id=? LIMIT 1", arrayOf(id.toString())).use { c ->
            return c.moveToFirst()
        }
    }

    private fun maintenanceExistsWithDue(db: SQLiteDatabase, title: String, dueDate: String): Boolean {
        db.rawQuery(
            "SELECT 1 FROM maintenance WHERE lower(title)=? AND due_date=? LIMIT 1",
            arrayOf(DateUtils.normalizeComparisonKey(title), dueDate)
        ).use { c -> return c.moveToFirst() }
    }

    private fun logActivity(
        db: SQLiteDatabase,
        type: ActivityEntityType,
        entityId: Long?,
        action: String,
        summary: String,
        timestamp: Long
    ) {
        val values = ContentValues().apply {
            put("entity_type", type.storageKey)
            if (entityId != null) put("entity_id", entityId) else putNull("entity_id")
            put("action", action)
            put("summary", summary.take(120))
            put("timestamp", timestamp)
        }
        db.insert("activity_log", null, values)
        // Keep activity log bounded so local storage stays compact
        db.execSQL(
            """
            DELETE FROM activity_log WHERE id NOT IN (
                SELECT id FROM activity_log ORDER BY timestamp DESC, id DESC LIMIT 200
            )
            """.trimIndent()
        )
    }

    private fun Cursor.toWinterTask(): WinterTask = WinterTask(
        id = getLong(0),
        title = getString(1).orEmpty(),
        description = getString(2).orEmpty(),
        category = ReadinessCategory.fromStorageKey(getString(3)),
        subcategory = getString(4).orEmpty(),
        priority = TaskPriority.fromStorageKey(getString(5)),
        dueDate = DateUtils.normalizeIsoDateOrNull(getString(6)),
        done = getInt(7) == 1,
        notes = getString(8).orEmpty(),
        seedKey = getString(9)?.trim()?.takeIf { it.isNotEmpty() },
        linkedSupplyId = if (isNull(10)) null else getLong(10).takeIf { it > 0L },
        linkedMaintenanceId = if (isNull(11)) null else getLong(11).takeIf { it > 0L },
        createdAt = getLong(12).coerceAtLeast(0L),
        updatedAt = getLong(13).coerceAtLeast(0L)
    )

    private fun Cursor.toSupplyItem(): SupplyItem {
        val rawLabel = getString(2).orEmpty()
        val safeQty = getDouble(3).let { if (it.isFinite() && it >= 0.0) it else 0.0 }
        val safeMin = getDouble(5).let { if (it.isFinite() && it >= 0.0) it else 0.0 }
        return SupplyItem(
            id = getLong(0),
            title = getString(1).orEmpty(),
            quantityLabel = rawLabel,
            quantityValue = safeQty,
            unit = SupplyUnit.fromStorageKey(getString(4)),
            minQuantity = safeMin,
            category = ReadinessCategory.fromStorageKey(getString(6)),
            expiryDate = DateUtils.normalizeIsoDateOrNull(getString(7)),
            notes = getString(8).orEmpty(),
            createdAt = getLong(9).coerceAtLeast(0L),
            updatedAt = getLong(10).coerceAtLeast(0L)
        )
    }

    private fun Cursor.toMaintenanceRecord(): MaintenanceRecord {
        val legacyDate = DateUtils.normalizeIsoDateOrNull(getString(2))
        val explicitDue = DateUtils.normalizeIsoDateOrNull(getString(5))
        val explicitCompleted = DateUtils.normalizeIsoDateOrNull(getString(6))
        val done = getInt(7) == 1
        val safeRecurrence = if (isNull(8)) null else getInt(8).takeIf { it in 1..3650 }
        return MaintenanceRecord(
            id = getLong(0),
            title = getString(1).orEmpty(),
            notes = getString(3).orEmpty(),
            category = MaintenanceCategory.fromStorageKey(getString(4)),
            dueDate = explicitDue,
            completedDate = explicitCompleted ?: if (done) legacyDate else null,
            done = done,
            recurrenceDays = safeRecurrence,
            seedKey = getString(9)?.trim()?.takeIf { it.isNotEmpty() },
            createdAt = getLong(10).coerceAtLeast(0L),
            updatedAt = getLong(11).coerceAtLeast(0L)
        )
    }

    companion object {
        fun formatNumericQuantity(value: Double): String {
            return if (value % 1.0 == 0.0) {
                value.toLong().toString()
            } else {
                String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
            }
        }
    }
}
