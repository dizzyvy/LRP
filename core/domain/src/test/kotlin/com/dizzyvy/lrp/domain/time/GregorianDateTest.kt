package com.dizzyvy.lrp.domain.time

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class GregorianDateTest {
    @Test
    fun validatesGregorianDatesAndLeapYears() {
        assertEquals(true, GregorianDate.isLeapYear(2000))
        assertEquals(false, GregorianDate.isLeapYear(1900))
        assertEquals(true, GregorianDate.isLeapYear(2024))
        assertEquals(false, GregorianDate.isLeapYear(2023))
        assertEquals(GregorianDate(2024, 2, 29), GregorianDate(2024, 2, 28).plusDays(1))

        assertThrows(IllegalArgumentException::class.java) {
            GregorianDate(1900, 2, 29)
        }
    }

    @Test
    fun advancesAcrossMonthYearAndLeapBoundaries() {
        assertEquals(GregorianDate(2024, 3, 1), GregorianDate(2024, 2, 28).plusDays(2))
        assertEquals(GregorianDate(2025, 1, 1), GregorianDate(2024, 12, 31).plusDays(1))
        assertEquals(GregorianDate(2400, 3, 1), GregorianDate(2400, 2, 28).plusDays(2))
    }

    @Test
    fun rejectsInvalidDatesAndBackwardProgression() {
        assertThrows(IllegalArgumentException::class.java) {
            GregorianDate(0, 1, 1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            GregorianDate(2024, 13, 1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            GregorianDate(2024, 4, 31)
        }
        assertThrows(IllegalArgumentException::class.java) {
            GregorianDate(2024, 1, 1).plusDays(-1)
        }
    }
}
