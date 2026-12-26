package com.frostready.app.domain.validation

import com.frostready.app.DateUtils
import com.frostready.app.domain.model.MaintenanceRecord
import com.frostready.app.domain.model.ReadinessCategory
import com.frostready.app.domain.model.SupplyItem
import com.frostready.app.domain.model.WinterTask
import com.frostready.app.isValidIsoDate

enum class ValidationError {
    TITLE_REQUIRED,
    TITLE_TOO_LONG,
    DESCRIPTION_TOO_LONG,
    NOTES_TOO_LONG,
    INVALID_DUE_DATE,
    INVALID_COMPLETED_DATE,
    INVALID_EXPIRY_DATE,
    INVALID_QUANTITY,
    INVALID_MIN_STOCK,
    INVALID_RECURRENCE,
    DUPLICATE_TASK,
    DUPLICATE_SUPPLY,
    DUPLICATE_MAINTENANCE
}

data class ValidationIssue(
    val field: String,
    val error: ValidationError
)

object FormValidators {
    const val MAX_TITLE_LENGTH = 120
    const val MAX_DESCRIPTION_LENGTH = 400
    const val MAX_NOTES_LENGTH = 600
    const val MAX_QUANTITY = 1_000_000.0
    const val MAX_RECURRENCE_DAYS = 3650

    /**
     * Parses numeric quantity input accepting both dot and comma decimal separators (e.g., `1,5` for ru-RU).
     * Returns null if malformed, negative, NaN, infinite, or out of range.
     */
    fun parseNonNegativeQuantity(raw: String?): Double? {
        val cleaned = raw?.trim()?.replace(" ", "")?.replace(',', '.').orEmpty()
        if (cleaned.isEmpty()) return null
        val parsed = cleaned.toDoubleOrNull() ?: return null
        if (!parsed.isFinite() || parsed < 0.0 || parsed > MAX_QUANTITY) return null
        return parsed
    }

    /**
     * Extracts leading non-negative numeric value from legacy V1 free-text supply quantities (e.g., `"2 packs"` -> `2.0`).
     * Falls back to `1.0` for non-blank text without numeric prefix, or `0.0` when completely blank.
     */
    fun parseLegacyQuantity(raw: String?): Double {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return 0.0
        val match = Regex("^([0-9]+(?:[.,][0-9]+)?)").find(trimmed)
        if (match != null) {
            val value = match.groupValues[1].replace(',', '.').toDoubleOrNull()
            if (value != null && value.isFinite() && value in 0.0..MAX_QUANTITY) return value
        }
        return 1.0
    }

    fun parseRecurrenceDays(raw: String?): Int? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        val value = trimmed.toIntOrNull() ?: return -1
        return if (value in 1..MAX_RECURRENCE_DAYS) value else -1
    }

    fun validateTask(
        title: String,
        description: String,
        category: ReadinessCategory,
        dueDate: String?,
        notes: String,
        existingTasks: List<WinterTask>,
        editingId: Long? = null
    ): ValidationIssue? {
        val cleanTitle = DateUtils.normalizeText(title)
        if (cleanTitle.isEmpty()) return ValidationIssue("title", ValidationError.TITLE_REQUIRED)
        if (cleanTitle.length > MAX_TITLE_LENGTH) return ValidationIssue("title", ValidationError.TITLE_TOO_LONG)
        if (description.trim().length > MAX_DESCRIPTION_LENGTH) {
            return ValidationIssue("description", ValidationError.DESCRIPTION_TOO_LONG)
        }
        if (notes.trim().length > MAX_NOTES_LENGTH) {
            return ValidationIssue("notes", ValidationError.NOTES_TOO_LONG)
        }
        val cleanDue = dueDate?.trim().orEmpty()
        if (cleanDue.isNotEmpty() && !isValidIsoDate(cleanDue)) {
            return ValidationIssue("due", ValidationError.INVALID_DUE_DATE)
        }
        val key = DateUtils.normalizeComparisonKey(cleanTitle)
        val duplicate = existingTasks.any {
            it.id != editingId &&
                it.category == category &&
                DateUtils.normalizeComparisonKey(it.title) == key
        }
        if (duplicate) return ValidationIssue("title", ValidationError.DUPLICATE_TASK)
        return null
    }

    fun validateSupply(
        title: String,
        quantityRaw: String,
        minQuantityRaw: String,
        expiryDate: String?,
        notes: String,
        existingSupplies: List<SupplyItem>,
        editingId: Long? = null
    ): ValidationIssue? {
        val cleanTitle = DateUtils.normalizeText(title)
        if (cleanTitle.isEmpty()) return ValidationIssue("title", ValidationError.TITLE_REQUIRED)
        if (cleanTitle.length > MAX_TITLE_LENGTH) return ValidationIssue("title", ValidationError.TITLE_TOO_LONG)
        val quantity = parseNonNegativeQuantity(quantityRaw)
        if (quantity == null) return ValidationIssue("quantity", ValidationError.INVALID_QUANTITY)
        val cleanMin = minQuantityRaw.trim()
        if (cleanMin.isNotEmpty() && parseNonNegativeQuantity(cleanMin) == null) {
            return ValidationIssue("minQuantity", ValidationError.INVALID_MIN_STOCK)
        }
        val cleanExpiry = expiryDate?.trim().orEmpty()
        if (cleanExpiry.isNotEmpty() && !isValidIsoDate(cleanExpiry)) {
            return ValidationIssue("expiry", ValidationError.INVALID_EXPIRY_DATE)
        }
        if (notes.trim().length > MAX_NOTES_LENGTH) {
            return ValidationIssue("notes", ValidationError.NOTES_TOO_LONG)
        }
        val key = DateUtils.normalizeComparisonKey(cleanTitle)
        val duplicate = existingSupplies.any {
            it.id != editingId && DateUtils.normalizeComparisonKey(it.title) == key
        }
        if (duplicate) return ValidationIssue("title", ValidationError.DUPLICATE_SUPPLY)
        return null
    }

    fun validateMaintenance(
        title: String,
        dueDate: String?,
        completedDate: String?,
        recurrenceRaw: String?,
        notes: String,
        existingRecords: List<MaintenanceRecord>,
        editingId: Long? = null
    ): ValidationIssue? {
        val cleanTitle = DateUtils.normalizeText(title)
        if (cleanTitle.isEmpty()) return ValidationIssue("title", ValidationError.TITLE_REQUIRED)
        if (cleanTitle.length > MAX_TITLE_LENGTH) return ValidationIssue("title", ValidationError.TITLE_TOO_LONG)
        val cleanDue = dueDate?.trim().orEmpty()
        if (cleanDue.isNotEmpty() && !isValidIsoDate(cleanDue)) {
            return ValidationIssue("due", ValidationError.INVALID_DUE_DATE)
        }
        val cleanCompleted = completedDate?.trim().orEmpty()
        if (cleanCompleted.isNotEmpty() && !isValidIsoDate(cleanCompleted)) {
            return ValidationIssue("completed", ValidationError.INVALID_COMPLETED_DATE)
        }
        val recurrence = parseRecurrenceDays(recurrenceRaw)
        if (recurrence == -1) return ValidationIssue("recurrence", ValidationError.INVALID_RECURRENCE)
        if (notes.trim().length > MAX_NOTES_LENGTH) {
            return ValidationIssue("notes", ValidationError.NOTES_TOO_LONG)
        }
        val key = DateUtils.normalizeComparisonKey(cleanTitle)
        val duplicate = existingRecords.any {
            it.id != editingId &&
                DateUtils.normalizeComparisonKey(it.title) == key &&
                it.dueDate.orEmpty() == cleanDue &&
                it.completedDate.orEmpty() == cleanCompleted
        }
        if (duplicate) return ValidationIssue("title", ValidationError.DUPLICATE_MAINTENANCE)
        return null
    }
}
