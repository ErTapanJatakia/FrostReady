package com.frostready.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DateValidationTest {
    @Test fun acceptsValidIsoDate() {
        assertTrue(FrostValidation.isValidIsoDate("2026-12-09"))
    }

    @Test fun rejectsImpossibleCalendarDate() {
        assertFalse(FrostValidation.isValidIsoDate("2026-02-30"))
    }

    @Test fun acceptsLeapDayInLeapYear() {
        assertTrue(FrostValidation.isValidIsoDate("2024-02-29"))
    }

    @Test fun rejectsLeapDayOutsideLeapYear() {
        assertFalse(FrostValidation.isValidIsoDate("2025-02-29"))
    }

    @Test fun rejectsNonIsoAndEmptyValues() {
        assertFalse(FrostValidation.isValidIsoDate("09/12/2026"))
        assertFalse(FrostValidation.isValidIsoDate(""))
    }
}
