package com.dizzyvy.lrp.simulation.time

import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.time.GregorianCalendarPolicy
import com.dizzyvy.lrp.domain.time.GregorianDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SimulationClockTest {
    @Test
    fun ordersSameDateInstantsBySequenceThenByDate() {
        val first = SimulationInstant(GregorianDate(2024, 6, 1))
        val second = first.nextSequence()
        val nextDate = SimulationInstant(GregorianDate(2024, 6, 2))

        assertEquals(true, first < second)
        assertEquals(true, second < nextDate)
    }

    @Test
    fun advancesMonotonicallyAndResetsWithinDateSequence() {
        val clock = SimulationClock(
            lifeId = LifeId("life-1"),
            instant = SimulationInstant(GregorianDate(2024, 6, 1)).nextSequence(),
            calendarPolicyVersion = GregorianCalendarPolicy.VERSION,
        )

        val sameDateAdvance = clock.nextWithinDate()
        val nextDateAdvance = clock.advanceTo(GregorianDate(2024, 6, 2))

        assertEquals(2L, sameDateAdvance.instant.sequence)
        assertEquals(SimulationInstant(GregorianDate(2024, 6, 2)), nextDateAdvance.instant)
        assertEquals(GregorianCalendarPolicy.VERSION, nextDateAdvance.calendarPolicyVersion)
        assertThrows(IllegalArgumentException::class.java) {
            clock.advanceTo(GregorianDate(2024, 6, 1))
        }
    }

    @Test
    fun advancesByElapsedDaysAndRejectsZeroOrNegativeProgression() {
        val clock = SimulationClock(
            lifeId = LifeId("life-1"),
            instant = SimulationInstant(GregorianDate(2024, 2, 28)),
            calendarPolicyVersion = GregorianCalendarPolicy.VERSION,
        )

        assertEquals(
            SimulationInstant(GregorianDate(2024, 3, 1)),
            clock.advanceByDays(2).instant,
        )
        assertThrows(IllegalArgumentException::class.java) {
            clock.advanceByDays(0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            clock.advanceByDays(-1)
        }
    }

    @Test
    fun derivesAgeAndNextBirthdayUsingItsCalendarPolicy() {
        val birthDate = GregorianDate(2000, 2, 29)
        val clock = SimulationClock(
            lifeId = LifeId("life-1"),
            instant = SimulationInstant(GregorianDate(2023, 2, 28)),
            calendarPolicyVersion = GregorianCalendarPolicy.VERSION,
        )

        assertEquals(22, clock.ageOf(birthDate, GregorianCalendarPolicy).years)
        assertEquals(
            GregorianDate(2023, 3, 1),
            clock.nextBirthdayAfter(birthDate, GregorianCalendarPolicy),
        )
    }

    @Test
    fun rejectsCalendarPolicyVersionMismatches() {
        val clock = SimulationClock(
            lifeId = LifeId("life-1"),
            instant = SimulationInstant(GregorianDate(2023, 2, 28)),
            calendarPolicyVersion = GregorianCalendarPolicy.VERSION + 1,
        )

        assertThrows(IllegalArgumentException::class.java) {
            clock.ageOf(GregorianDate(2000, 2, 29), GregorianCalendarPolicy)
        }
    }
}
