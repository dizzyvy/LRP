package com.dizzyvy.lrp.domain.time

import com.dizzyvy.lrp.domain.lifecycle.LifeStage
import com.dizzyvy.lrp.domain.lifecycle.lifeStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class GregorianCalendarPolicyTest {
    @Test
    fun calculatesAgeAtAndAroundTheBirthdayDate() {
        val birthDate = GregorianDate(2000, 5, 10)

        assertEquals(23, GregorianCalendarPolicy.ageOn(birthDate, GregorianDate(2024, 5, 9)).years)
        assertEquals(24, GregorianCalendarPolicy.ageOn(birthDate, GregorianDate(2024, 5, 10)).years)
        assertEquals(24, GregorianCalendarPolicy.ageOn(birthDate, GregorianDate(2024, 5, 11)).years)
        assertEquals(0, GregorianCalendarPolicy.ageOn(birthDate, birthDate).years)
    }

    @Test
    fun derivesEveryConfirmedLifeStageBoundaryFromDates() {
        val birthDate = GregorianDate(2000, 1, 1)
        val ageBoundaries = listOf(
            0 to LifeStage.INFANCY,
            2 to LifeStage.INFANCY,
            3 to LifeStage.CHILDHOOD,
            11 to LifeStage.CHILDHOOD,
            12 to LifeStage.ADOLESCENCE,
            17 to LifeStage.ADOLESCENCE,
            18 to LifeStage.ADULTHOOD,
            64 to LifeStage.ADULTHOOD,
            65 to LifeStage.OLD_AGE,
        )

        ageBoundaries.forEach { (years, expectedStage) ->
            val date = GregorianDate(2000 + years, 1, 1)
            assertEquals(expectedStage, GregorianCalendarPolicy.ageOn(birthDate, date).lifeStage())
        }
    }

    @Test
    fun observesFebruaryTwentyNinthBirthdaysOnMarchFirstInNonLeapYears() {
        val birthDate = GregorianDate(2000, 2, 29)

        assertEquals(22, GregorianCalendarPolicy.ageOn(birthDate, GregorianDate(2023, 2, 28)).years)
        assertEquals(23, GregorianCalendarPolicy.ageOn(birthDate, GregorianDate(2023, 3, 1)).years)
        assertEquals(
            GregorianDate(2023, 3, 1),
            GregorianCalendarPolicy.nextBirthdayAfter(birthDate, GregorianDate(2023, 2, 28)),
        )
        assertEquals(
            GregorianDate(2024, 2, 29),
            GregorianCalendarPolicy.nextBirthdayAfter(birthDate, GregorianDate(2023, 3, 1)),
        )
    }

    @Test
    fun rejectsDatesBeforeBirthAndKeepsCalendarPolicyVersioned() {
        assertEquals(1, GregorianCalendarPolicy.version)
        assertThrows(IllegalArgumentException::class.java) {
            GregorianCalendarPolicy.ageOn(GregorianDate(2000, 1, 2), GregorianDate(2000, 1, 1))
        }
    }
}
