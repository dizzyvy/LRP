package com.dizzyvy.lrp.domain.time

import com.dizzyvy.lrp.domain.lifecycle.Age

interface CalendarPolicy {
    val version: Int

    fun ageOn(birthDate: GregorianDate, currentDate: GregorianDate): Age

    fun nextBirthdayAfter(birthDate: GregorianDate, currentDate: GregorianDate): GregorianDate
}
