package com.dizzyvy.lrp.simulation.time

import com.dizzyvy.lrp.domain.lifecycle.Age
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.time.CalendarPolicy
import com.dizzyvy.lrp.domain.time.GregorianDate

data class SimulationClock(
    val lifeId: LifeId,
    val instant: SimulationInstant,
    val calendarPolicyVersion: Int,
) {
    init {
        require(calendarPolicyVersion > 0) { "Calendar policy version must be positive." }
    }

    fun ageOf(birthDate: GregorianDate, calendarPolicy: CalendarPolicy): Age {
        requireMatchingPolicy(calendarPolicy)
        return calendarPolicy.ageOn(birthDate, instant.date)
    }

    fun nextBirthdayAfter(
        birthDate: GregorianDate,
        calendarPolicy: CalendarPolicy,
    ): GregorianDate {
        requireMatchingPolicy(calendarPolicy)
        return calendarPolicy.nextBirthdayAfter(birthDate, instant.date)
    }

    fun nextWithinDate(): SimulationClock =
        copy(instant = instant.nextSequence())

    fun advanceByDays(days: Long): SimulationClock {
        require(days > 0) { "Simulation time must advance by at least one day." }
        return advanceTo(instant.date.plusDays(days))
    }

    fun advanceTo(date: GregorianDate): SimulationClock {
        require(date > instant.date) { "Simulation time cannot move backwards or remain on the same date." }
        return copy(instant = SimulationInstant(date))
    }

    private fun requireMatchingPolicy(calendarPolicy: CalendarPolicy) {
        require(calendarPolicy.version == calendarPolicyVersion) {
            "Calendar policy version ${calendarPolicy.version} does not match clock version $calendarPolicyVersion."
        }
    }
}
