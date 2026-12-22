package com.frostready.app

import java.time.LocalDate
import java.time.format.DateTimeParseException

/** Input rules shared by presentation and persistence layers. */
internal object FrostValidation {
    fun isValidIsoDate(value: String): Boolean = try {
        LocalDate.parse(value)
        true
    } catch (_: DateTimeParseException) {
        false
    }

    fun requiredText(value: String): String? = value.trim().takeIf { it.isNotEmpty() }

    fun optionalIsoDate(value: String): String? {
        val normalized = value.trim()
        if (normalized.isEmpty()) return null
        require(isValidIsoDate(normalized)) { "Date must use yyyy-MM-dd and be a real calendar date" }
        return normalized
    }

    fun requiredCategory(value: String): String {
        val normalized = value.trim()
        require(normalized in setOf("Heating", "Insulation", "Safety", "Supplies")) {
            "Unsupported checklist category"
        }
        return normalized
    }
}
