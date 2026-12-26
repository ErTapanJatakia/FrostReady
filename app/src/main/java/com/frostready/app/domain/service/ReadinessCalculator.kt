package com.frostready.app.domain.service

import com.frostready.app.DateUtils
import com.frostready.app.domain.model.ActivityEntry
import com.frostready.app.domain.model.CategoryProgress
import com.frostready.app.domain.model.DashboardSnapshot
import com.frostready.app.domain.model.InventorySummary
import com.frostready.app.domain.model.MaintenanceRecord
import com.frostready.app.domain.model.ReadinessCategory
import com.frostready.app.domain.model.SupplyItem
import com.frostready.app.domain.model.SupplyStatus
import com.frostready.app.domain.model.TaskPriority
import com.frostready.app.domain.model.WinterTask
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/**
 * Computes transparent, real-data household winter readiness metrics.
 *
 * Documented calculation rules:
 * 1. Task score (0..100, weight 60% when tasks exist):
 *    Priority-weighted completion across all persisted tasks (HIGH=3, MEDIUM=2, LOW=1).
 * 2. Maintenance score (0..100, weight 20% when maintenance records exist):
 *    Percentage of completed maintenance records out of total persisted records.
 * 3. Inventory health score (0..100, weight 20% when supplies exist):
 *    Each item contributes 1.0 (IN_STOCK), 0.5 (LOW_STOCK / EXPIRING_SOON), or 0.0 (OUT_OF_STOCK / EXPIRED).
 * 4. Overall readiness (0..100):
 *    Dynamically re-normalized weighted average of active pillars only so empty optional sections
 *    do not distort readiness. Empty database evaluates to 0%.
 */
object ReadinessCalculator {
    const val TASKS_PILLAR_WEIGHT = 0.60
    const val MAINTENANCE_PILLAR_WEIGHT = 0.20
    const val INVENTORY_PILLAR_WEIGHT = 0.20
    const val DEFAULT_DUE_SOON_DAYS = 7
    const val DEFAULT_EXPIRY_SOON_DAYS = 30

    fun calculate(
        tasks: List<WinterTask>,
        supplies: List<SupplyItem>,
        maintenance: List<MaintenanceRecord>,
        recentActivity: List<ActivityEntry>,
        today: LocalDate,
        dueSoonWindowDays: Int = DEFAULT_DUE_SOON_DAYS,
        expiryWindowDays: Int = DEFAULT_EXPIRY_SOON_DAYS
    ): DashboardSnapshot {
        val totalTasks = tasks.size
        val completedTasks = tasks.count { it.done }
        val pendingTasks = totalTasks - completedTasks
        val overdueTasks = tasks.count { DateUtils.isOverdue(it.dueDate, it.done, today) }
        val dueSoonTasks = tasks.count {
            DateUtils.isDueSoon(it.dueDate, it.done, today, dueSoonWindowDays)
        }
        val highPriorityPending = tasks.count { !it.done && it.priority == TaskPriority.HIGH }

        val taskScore = weightedTaskPercent(tasks)
        val maintenanceScore = if (maintenance.isEmpty()) {
            0
        } else {
            ((maintenance.count { it.done }.toDouble() / maintenance.size.toDouble()) * 100.0)
                .roundToInt()
                .coerceIn(0, 100)
        }

        val invSummary = summarizeInventory(supplies, today, expiryWindowDays)
        val inventoryScore = inventoryHealthPercent(supplies, today, expiryWindowDays)

        val tasksActive = tasks.isNotEmpty()
        val maintenanceActive = maintenance.isNotEmpty()
        val inventoryActive = supplies.isNotEmpty()

        val activeWeightSum =
            (if (tasksActive) TASKS_PILLAR_WEIGHT else 0.0) +
                (if (maintenanceActive) MAINTENANCE_PILLAR_WEIGHT else 0.0) +
                (if (inventoryActive) INVENTORY_PILLAR_WEIGHT else 0.0)

        val overall = if (activeWeightSum <= 0.0) {
            0
        } else {
            val weighted =
                (if (tasksActive) taskScore * TASKS_PILLAR_WEIGHT else 0.0) +
                    (if (maintenanceActive) maintenanceScore * MAINTENANCE_PILLAR_WEIGHT else 0.0) +
                    (if (inventoryActive) inventoryScore * INVENTORY_PILLAR_WEIGHT else 0.0)
            (weighted / activeWeightSum).roundToInt().coerceIn(0, 100)
        }

        val categoryProgress = ReadinessCategory.entries
            .sortedBy { it.sortOrder }
            .map { category ->
                val group = tasks.filter { it.category == category }
                val doneCount = group.count { it.done }
                val simple = if (group.isEmpty()) 0 else ((doneCount.toDouble() / group.size) * 100.0).roundToInt()
                CategoryProgress(
                    category = category,
                    total = group.size,
                    completed = doneCount,
                    pending = group.size - doneCount,
                    overdue = group.count { DateUtils.isOverdue(it.dueDate, it.done, today) },
                    highPriorityPending = group.count { !it.done && it.priority == TaskPriority.HIGH },
                    weightedPercent = weightedTaskPercent(group),
                    simplePercent = simple.coerceIn(0, 100)
                )
            }
            .filter { it.total > 0 }

        val upcomingTasks = sortTasksForAttention(
            tasks.filter { !it.done && DateUtils.parseIsoDateOrNull(it.dueDate) != null },
            today
        )

        val overdueMaintenance = maintenance
            .filter { !it.done && DateUtils.isOverdue(it.dueDate, it.done, today) }
            .sortedBy { it.dueDate }

        val upcomingMaintenance = maintenance
            .filter { !it.done && !DateUtils.isOverdue(it.dueDate, it.done, today) }
            .sortedWith(
                compareBy<MaintenanceRecord>(
                    { DateUtils.parseIsoDateOrNull(it.dueDate) == null },
                    { it.dueDate ?: "9999-12-31" },
                    { it.title.lowercase() }
                )
            )

        return DashboardSnapshot(
            overallReadinessPercent = overall,
            taskCompletionPercent = taskScore,
            maintenanceReadinessPercent = maintenanceScore,
            inventoryHealthPercent = inventoryScore,
            tasksActive = tasksActive,
            maintenanceActive = maintenanceActive,
            inventoryActive = inventoryActive,
            totalTasks = totalTasks,
            completedTasks = completedTasks,
            pendingTasks = pendingTasks,
            overdueTasks = overdueTasks,
            dueSoonTasks = dueSoonTasks,
            highPriorityPendingTasks = highPriorityPending,
            overdueMaintenance = overdueMaintenance,
            upcomingMaintenance = upcomingMaintenance,
            upcomingTasks = upcomingTasks,
            inventorySummary = invSummary,
            categoryProgress = categoryProgress,
            recentActivity = recentActivity.take(15),
            calculatedDateIso = today.format(DateTimeFormatter.ISO_LOCAL_DATE)
        )
    }

    fun weightedTaskPercent(tasks: List<WinterTask>): Int {
        if (tasks.isEmpty()) return 0
        val totalWeight = tasks.sumOf { it.priority.weight }
        if (totalWeight <= 0) return 0
        val completedWeight = tasks.filter { it.done }.sumOf { it.priority.weight }
        return ((completedWeight.toDouble() / totalWeight.toDouble()) * 100.0)
            .roundToInt()
            .coerceIn(0, 100)
    }

    fun summarizeInventory(
        supplies: List<SupplyItem>,
        today: LocalDate,
        expiryWindowDays: Int = DEFAULT_EXPIRY_SOON_DAYS
    ): InventorySummary {
        var inStock = 0
        var lowStock = 0
        var outOfStock = 0
        var expiring = 0
        var expired = 0
        for (item in supplies) {
            when (item.status(today, expiryWindowDays)) {
                SupplyStatus.IN_STOCK -> inStock++
                SupplyStatus.LOW_STOCK -> lowStock++
                SupplyStatus.OUT_OF_STOCK -> outOfStock++
                SupplyStatus.EXPIRING_SOON -> expiring++
                SupplyStatus.EXPIRED -> expired++
            }
        }
        return InventorySummary(
            totalItems = supplies.size,
            inStockCount = inStock,
            lowStockCount = lowStock,
            outOfStockCount = outOfStock,
            expiringSoonCount = expiring,
            expiredCount = expired
        )
    }

    fun inventoryHealthPercent(
        supplies: List<SupplyItem>,
        today: LocalDate,
        expiryWindowDays: Int = DEFAULT_EXPIRY_SOON_DAYS
    ): Int {
        if (supplies.isEmpty()) return 0
        val score = supplies.sumOf { item ->
            when (item.status(today, expiryWindowDays)) {
                SupplyStatus.IN_STOCK -> 1.0
                SupplyStatus.LOW_STOCK, SupplyStatus.EXPIRING_SOON -> 0.5
                SupplyStatus.OUT_OF_STOCK, SupplyStatus.EXPIRED -> 0.0
            }
        }
        return ((score / supplies.size.toDouble()) * 100.0).roundToInt().coerceIn(0, 100)
    }

    fun sortTasksForAttention(tasks: List<WinterTask>, today: LocalDate): List<WinterTask> =
        tasks.sortedWith(
            compareBy<WinterTask>(
                { it.done },
                { !DateUtils.isOverdue(it.dueDate, it.done, today) },
                { DateUtils.parseIsoDateOrNull(it.dueDate) == null },
                { it.dueDate ?: "9999-12-31" },
                { it.priority.sortOrder },
                { it.category.sortOrder },
                { it.title.lowercase() }
            )
        )

    fun nextMaintenanceDueDate(record: MaintenanceRecord, completedOnIso: String): String? {
        val interval = record.recurrenceDays ?: return null
        if (interval <= 0) return null
        return DateUtils.addDays(completedOnIso, interval)
    }
}
