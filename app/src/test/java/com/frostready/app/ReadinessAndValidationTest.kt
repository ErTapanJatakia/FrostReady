package com.frostready.app

import com.frostready.app.domain.model.MaintenanceCategory
import com.frostready.app.domain.model.MaintenanceRecord
import com.frostready.app.domain.model.ReadinessCategory
import com.frostready.app.domain.model.SupplyItem
import com.frostready.app.domain.model.SupplyStatus
import com.frostready.app.domain.model.SupplyUnit
import com.frostready.app.domain.model.TaskPriority
import com.frostready.app.domain.model.WinterTask
import com.frostready.app.domain.service.ReadinessCalculator
import com.frostready.app.domain.validation.FormValidators
import com.frostready.app.domain.validation.ValidationError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ReadinessAndValidationTest {

    private val today = LocalDate.of(2026, 12, 15)

    @Test
    fun emptyDatabaseCalculatesZeroPercent() {
        val snap = ReadinessCalculator.calculate(emptyList(), emptyList(), emptyList(), emptyList(), today)
        assertEquals(0, snap.overallReadinessPercent)
        assertEquals(0, snap.taskCompletionPercent)
        assertEquals(0, snap.inventoryHealthPercent)
        assertEquals(0, snap.maintenanceReadinessPercent)
        assertFalse(snap.tasksActive)
        assertFalse(snap.inventoryActive)
        assertFalse(snap.maintenanceActive)
    }

    @Test
    fun taskReadinessWeightsHighPriorityMoreThanLow() {
        val tasks = listOf(
            WinterTask(id = 1, title = "Boiler check", priority = TaskPriority.HIGH, done = true),
            WinterTask(id = 2, title = "Porch broom", priority = TaskPriority.LOW, done = false)
        )
        // HIGH=3 done / total=4 -> 75%
        assertEquals(75, ReadinessCalculator.weightedTaskPercent(tasks))
        val snap = ReadinessCalculator.calculate(tasks, emptyList(), emptyList(), emptyList(), today)
        assertEquals(75, snap.overallReadinessPercent)
        assertEquals(1, snap.completedTasks)
        assertEquals(1, snap.pendingTasks)
        assertEquals(0, snap.highPriorityPendingTasks)
    }

    @Test
    fun overallReadinessRenormalizesActivePillars() {
        val tasks = listOf(WinterTask(id = 1, title = "T1", priority = TaskPriority.MEDIUM, done = true))
        val supplies = listOf(
            SupplyItem(id = 1, title = "Salt", quantityValue = 1.0, minQuantity = 2.0), // LOW_STOCK -> 0.5
            SupplyItem(id = 2, title = "Batteries", quantityValue = 8.0, minQuantity = 2.0) // IN_STOCK -> 1.0
        )
        // Tasks: 100% (weight 0.60), Inventory: 75% (weight 0.20), Maintenance inactive
        // Expected: (100*0.60 + 75*0.20) / 0.80 = 75 / 0.80 = 93.75 -> 94%
        val snap = ReadinessCalculator.calculate(tasks, supplies, emptyList(), emptyList(), today)
        assertEquals(100, snap.taskCompletionPercent)
        assertEquals(75, snap.inventoryHealthPercent)
        assertEquals(94, snap.overallReadinessPercent)
    }

    @Test
    fun supplyStatusesHandleExpiredOutOfStockLowAndExpiringSoon() {
        val expired = SupplyItem(id = 1, title = "Old meds", quantityValue = 2.0, expiryDate = "2026-12-10")
        val outOfStock = SupplyItem(id = 2, title = "Candles", quantityValue = 0.0, minQuantity = 2.0)
        val expiring = SupplyItem(id = 3, title = "Water", quantityValue = 10.0, expiryDate = "2026-12-25")
        val low = SupplyItem(id = 4, title = "Fuel", quantityValue = 2.0, minQuantity = 5.0)
        val healthy = SupplyItem(id = 5, title = "Tape", quantityValue = 4.0, minQuantity = 1.0)

        assertEquals(SupplyStatus.EXPIRED, expired.status(today))
        assertEquals(SupplyStatus.OUT_OF_STOCK, outOfStock.status(today))
        assertEquals(SupplyStatus.EXPIRING_SOON, expiring.status(today))
        assertEquals(SupplyStatus.LOW_STOCK, low.status(today))
        assertEquals(SupplyStatus.IN_STOCK, healthy.status(today))
    }

    @Test
    fun overdueAndDueSoonIgnoreCompletedAndMalformedDates() {
        assertTrue(DateUtils.isOverdue("2026-12-14", false, today))
        assertFalse(DateUtils.isOverdue("2026-12-14", true, today))
        assertFalse(DateUtils.isOverdue("2026-12-15", false, today))
        assertFalse(DateUtils.isOverdue("not-a-date", false, today))

        assertTrue(DateUtils.isDueSoon("2026-12-15", false, today, 7))
        assertTrue(DateUtils.isDueSoon("2026-12-22", false, today, 7))
        assertFalse(DateUtils.isDueSoon("2026-12-23", false, today, 7))
        assertFalse(DateUtils.isDueSoon("2026-12-14", false, today, 7))
    }

    @Test
    fun quantityParserAcceptsRussianCommaDecimalAndRejectsInvalidValues() {
        assertEquals(1.5, FormValidators.parseNonNegativeQuantity("1,5")!!, 0.0001)
        assertEquals(2.25, FormValidators.parseNonNegativeQuantity("2.25")!!, 0.0001)
        assertEquals(0.0, FormValidators.parseNonNegativeQuantity("0")!!, 0.0001)
        assertNull(FormValidators.parseNonNegativeQuantity("-1"))
        assertNull(FormValidators.parseNonNegativeQuantity("abc"))
        assertNull(FormValidators.parseNonNegativeQuantity("NaN"))
        assertNull(FormValidators.parseNonNegativeQuantity("1000001"))

        assertEquals(2.0, FormValidators.parseLegacyQuantity("2 packs"), 0.0001)
        assertEquals(1.5, FormValidators.parseLegacyQuantity("1,5 л"), 0.0001)
        assertEquals(1.0, FormValidators.parseLegacyQuantity("several"), 0.0001)
        assertEquals(0.0, FormValidators.parseLegacyQuantity(""), 0.0001)
    }

    @Test
    fun duplicateValidationBlocksSameTitleButAllowsEditingSelf() {
        val existingTask = WinterTask(id = 10, title = "Check boiler", category = ReadinessCategory.HEATING)
        val dup = FormValidators.validateTask(
            title = "  check   BOILER ",
            description = "",
            category = ReadinessCategory.HEATING,
            dueDate = null,
            notes = "",
            existingTasks = listOf(existingTask),
            editingId = null
        )
        assertNotNull(dup)
        assertEquals(ValidationError.DUPLICATE_TASK, dup?.error)

        val selfEdit = FormValidators.validateTask(
            title = "Check boiler",
            description = "Updated",
            category = ReadinessCategory.HEATING,
            dueDate = "2026-12-20",
            notes = "",
            existingTasks = listOf(existingTask),
            editingId = 10L
        )
        assertNull(selfEdit)

        val differentCategory = FormValidators.validateTask(
            title = "Check boiler",
            description = "",
            category = ReadinessCategory.SAFETY,
            dueDate = null,
            notes = "",
            existingTasks = listOf(existingTask)
        )
        assertNull(differentCategory)
    }

    @Test
    fun maintenanceRecurrenceHandlesYearBoundaryAndLeapYears() {
        val rec = MaintenanceRecord(id = 1, title = "Filter", category = MaintenanceCategory.FILTER, recurrenceDays = 30)
        assertEquals("2027-01-14", ReadinessCalculator.nextMaintenanceDueDate(rec, "2026-12-15"))

        val yearly = MaintenanceRecord(id = 2, title = "Chimney", recurrenceDays = 365)
        assertEquals("2025-02-28", ReadinessCalculator.nextMaintenanceDueDate(yearly, "2024-02-29"))
    }

    @Test
    fun allTwelveReadinessCategoriesRoundTripStorageKeysSafely() {
        assertEquals(12, ReadinessCategory.entries.size)
        ReadinessCategory.entries.forEach { cat ->
            assertEquals(cat, ReadinessCategory.fromStorageKey(cat.storageKey))
        }
        assertEquals(ReadinessCategory.HOME_PREP, ReadinessCategory.fromStorageKey("unknown_legacy"))
        assertEquals(SupplyUnit.PCS, SupplyUnit.fromStorageKey("unknown"))
    }
}
