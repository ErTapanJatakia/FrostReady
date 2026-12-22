package com.frostready.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FrostValidationTest {
    @Test fun acceptsRealIsoCalendarDates() {
        assertTrue(FrostValidation.isValidIsoDate("2024-02-29"))
        assertTrue(FrostValidation.isValidIsoDate("2026-12-23"))
    }

    @Test fun rejectsImpossibleAndNonIsoDates() {
        assertFalse(FrostValidation.isValidIsoDate("2025-02-29"))
        assertFalse(FrostValidation.isValidIsoDate("2026-02-30"))
        assertFalse(FrostValidation.isValidIsoDate("23/12/2026"))
        assertFalse(FrostValidation.isValidIsoDate(""))
    }

    @Test fun normalizesOptionalDatesAndRejectsInvalidValues() {
        assertNull(FrostValidation.optionalIsoDate("  "))
        assertEquals("2026-12-23", FrostValidation.optionalIsoDate(" 2026-12-23 "))
        assertTrue(runCatching { FrostValidation.optionalIsoDate("2026-02-30") }.isFailure)
    }

    @Test fun requiredTextRejectsBlankAndTrimsInput() {
        assertNull(FrostValidation.requiredText("   "))
        assertEquals("Firewood", FrostValidation.requiredText(" Firewood "))
    }

    @Test fun onlyKnownChecklistCategoriesAreAccepted() {
        listOf("Heating", "Insulation", "Safety", "Supplies").forEach { category ->
            assertEquals(category, FrostValidation.requiredCategory(" $category "))
        }
        listOf("", "Other", "heating", "Heating & Cooling").forEach { category ->
            assertTrue(runCatching { FrostValidation.requiredCategory(category) }.isFailure)
        }
    }

    @Test fun rejectsAdditionalImpossibleCalendarDates() {
        assertFalse(FrostValidation.isValidIsoDate("2026-13-01"))
        assertFalse(FrostValidation.isValidIsoDate("2026-04-31"))
        assertFalse(FrostValidation.isValidIsoDate("not-a-date"))
    }

    @Test fun malformedNonEmptyOptionalDateFailsWithActionableMessage() {
        val error = runCatching { FrostValidation.optionalIsoDate("2026-02-30") }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
        assertTrue(error?.message?.contains("yyyy-MM-dd") == true)
    }
}
