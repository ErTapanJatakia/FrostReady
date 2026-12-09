package com.frostready.app

import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DateValidationTest {
    @Test fun isoDateCanBeParsed() {
        assertTrue(LocalDate.parse("2026-12-09").year == 2026)
    }
}
