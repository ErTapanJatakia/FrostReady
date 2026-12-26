package com.frostready.app.domain.model

import com.frostready.app.DateUtils
import java.time.LocalDate

enum class ReadinessCategory(val storageKey: String, val sortOrder: Int) {
    HOME_PREP("HomePrep", 0),
    HEATING("Heating", 1),
    INSULATION("Insulation", 2),
    WINDOWS_DOORS("WindowsDoors", 3),
    PLUMBING("Plumbing", 4),
    ELECTRICAL("Electrical", 5),
    SUPPLIES("Supplies", 6),
    CLOTHING("Clothing", 7),
    VEHICLE("Vehicle", 8),
    OUTDOOR("Outdoor", 9),
    FOOD_WATER("FoodWater", 10),
    SAFETY("Safety", 11);

    companion object {
        fun fromStorageKey(raw: String?): ReadinessCategory {
            val normalized = raw?.trim().orEmpty()
            return entries.firstOrNull {
                it.storageKey.equals(normalized, ignoreCase = true) ||
                    it.name.equals(normalized, ignoreCase = true)
            } ?: HOME_PREP
        }
    }
}

enum class TaskPriority(val storageKey: String, val weight: Int, val sortOrder: Int) {
    HIGH("high", weight = 3, sortOrder = 0),
    MEDIUM("medium", weight = 2, sortOrder = 1),
    LOW("low", weight = 1, sortOrder = 2);

    companion object {
        fun fromStorageKey(raw: String?): TaskPriority {
            val normalized = raw?.trim().orEmpty()
            return entries.firstOrNull { it.storageKey.equals(normalized, ignoreCase = true) } ?: MEDIUM
        }
    }
}

enum class MaintenanceCategory(val storageKey: String, val sortOrder: Int) {
    HEATING("heating", 0),
    EQUIPMENT("equipment", 1),
    FILTER("filter", 2),
    INSULATION("insulation", 3),
    PLUMBING("plumbing", 4),
    EMERGENCY("emergency", 5),
    VEHICLE("vehicle", 6),
    CUSTOM("custom", 7);

    companion object {
        fun fromStorageKey(raw: String?): MaintenanceCategory {
            val normalized = raw?.trim().orEmpty()
            return entries.firstOrNull { it.storageKey.equals(normalized, ignoreCase = true) } ?: CUSTOM
        }
    }
}

enum class SupplyUnit(val storageKey: String) {
    PCS("pcs"),
    L("l"),
    KG("kg"),
    G("g"),
    PACK("pack"),
    BOX("box"),
    SET("set"),
    ROLL("roll"),
    BOTTLE("bottle"),
    M("m"),
    OTHER("other");

    companion object {
        fun fromStorageKey(raw: String?): SupplyUnit {
            val normalized = raw?.trim().orEmpty()
            return entries.firstOrNull { it.storageKey.equals(normalized, ignoreCase = true) } ?: PCS
        }
    }
}

enum class SupplyStatus(val storageKey: String) {
    IN_STOCK("in_stock"),
    LOW_STOCK("low_stock"),
    OUT_OF_STOCK("out_of_stock"),
    EXPIRING_SOON("expiring_soon"),
    EXPIRED("expired")
}

enum class ActivityEntityType(val storageKey: String) {
    TASK("task"),
    SUPPLY("supply"),
    MAINTENANCE("maintenance");

    companion object {
        fun fromStorageKey(raw: String?): ActivityEntityType {
            val normalized = raw?.trim().orEmpty()
            return entries.firstOrNull { it.storageKey.equals(normalized, ignoreCase = true) } ?: TASK
        }
    }
}

data class WinterTask(
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val category: ReadinessCategory = ReadinessCategory.HOME_PREP,
    val subcategory: String = "",
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val done: Boolean = false,
    val dueDate: String? = null,
    val notes: String = "",
    val seedKey: String? = null,
    val linkedSupplyId: Long? = null,
    val linkedMaintenanceId: Long? = null,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class SupplyItem(
    val id: Long = 0L,
    val title: String,
    val quantityValue: Double = 0.0,
    val unit: SupplyUnit = SupplyUnit.PCS,
    val quantityLabel: String = "",
    val minQuantity: Double = 0.0,
    val category: ReadinessCategory = ReadinessCategory.SUPPLIES,
    val expiryDate: String? = null,
    val notes: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
) {
    fun status(today: LocalDate, expiryWindowDays: Int = 30): SupplyStatus {
        val daysToExpiry = DateUtils.daysUntil(expiryDate, today)
        if (daysToExpiry != null && daysToExpiry < 0L) return SupplyStatus.EXPIRED
        if (quantityValue <= 0.0) return SupplyStatus.OUT_OF_STOCK
        if (daysToExpiry != null && daysToExpiry <= expiryWindowDays.toLong()) return SupplyStatus.EXPIRING_SOON
        if (minQuantity > 0.0 && quantityValue <= minQuantity) return SupplyStatus.LOW_STOCK
        return SupplyStatus.IN_STOCK
    }

    fun isLowStock(): Boolean = quantityValue <= 0.0 || (minQuantity > 0.0 && quantityValue <= minQuantity)
}

data class MaintenanceRecord(
    val id: Long = 0L,
    val title: String,
    val category: MaintenanceCategory = MaintenanceCategory.CUSTOM,
    val dueDate: String? = null,
    val completedDate: String? = null,
    val done: Boolean = false,
    val notes: String = "",
    val recurrenceDays: Int? = null,
    val seedKey: String? = null,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class ActivityEntry(
    val id: Long = 0L,
    val entityType: ActivityEntityType,
    val entityId: Long? = null,
    val action: String,
    val summary: String,
    val timestamp: Long
)

data class CategoryProgress(
    val category: ReadinessCategory,
    val total: Int,
    val completed: Int,
    val pending: Int,
    val overdue: Int,
    val highPriorityPending: Int,
    val weightedPercent: Int,
    val simplePercent: Int
)

data class InventorySummary(
    val totalItems: Int,
    val inStockCount: Int,
    val lowStockCount: Int,
    val outOfStockCount: Int,
    val expiringSoonCount: Int,
    val expiredCount: Int
)

data class DashboardSnapshot(
    val overallReadinessPercent: Int,
    val taskCompletionPercent: Int,
    val maintenanceReadinessPercent: Int,
    val inventoryHealthPercent: Int,
    val tasksActive: Boolean,
    val maintenanceActive: Boolean,
    val inventoryActive: Boolean,
    val totalTasks: Int,
    val completedTasks: Int,
    val pendingTasks: Int,
    val overdueTasks: Int,
    val dueSoonTasks: Int,
    val highPriorityPendingTasks: Int,
    val overdueMaintenance: List<MaintenanceRecord>,
    val upcomingMaintenance: List<MaintenanceRecord>,
    val upcomingTasks: List<WinterTask>,
    val inventorySummary: InventorySummary,
    val categoryProgress: List<CategoryProgress>,
    val recentActivity: List<ActivityEntry>,
    val calculatedDateIso: String
)

sealed class AppResult<out T> {
    data class Success<T>(val value: T) : AppResult<T>()
    data class Failure(val error: String, val fieldError: com.frostready.app.domain.validation.ValidationError? = null) : AppResult<Nothing>()
}

enum class TaskStatusFilter { ALL, PENDING, COMPLETED, OVERDUE, HIGH_PRIORITY }
enum class SupplyFilter { ALL, ATTENTION, IN_STOCK, LOW_STOCK, OUT_OF_STOCK, EXPIRING_OR_EXPIRED }
enum class MaintenanceFilter { ALL, PENDING, OVERDUE, COMPLETED }
