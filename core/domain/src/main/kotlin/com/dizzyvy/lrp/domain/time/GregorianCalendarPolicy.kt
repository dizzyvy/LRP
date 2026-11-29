package com.dizzyvy.lrp.domain.time

import com.dizzyvy.lrp.domain.lifecycle.Age

object GregorianCalendarPolicy : CalendarPolicy {
    const val VERSION = 1

    override val version: Int = VERSION

    override fun ageOn(birthDate: GregorianDate, currentDate: GregorianDate): Age {
        require(currentDate >= birthDate) { "Current date cannot precede the birth date." }

        val birthdayThisYear = birthdayInYear(birthDate, currentDate.year)
        val years = currentDate.year - birthDate.year
        return Age(if (currentDate < birthdayThisYear) years - 1 else years)
    }

    override fun nextBirthdayAfter(
        birthDate: GregorianDate,
        currentDate: GregorianDate,
    ): GregorianDate {
        require(currentDate >= birthDate) { "Current date cannot precede the birth date." }

        val birthdayThisYear = birthdayInYear(birthDate, currentDate.year)
        if (birthdayThisYear > currentDate) return birthdayThisYear

        require(currentDate.year < Int.MAX_VALUE) { "Next birthday is outside the supported range." }
        return birthdayInYear(birthDate, currentDate.year + 1)
    }

    private fun birthdayInYear(birthDate: GregorianDate, year: Int): GregorianDate {
        val observesFebruary29 = birthDate.month == 2 &&
            birthDate.day == 29 &&
            !GregorianDate.isLeapYear(year)
        return if (observesFebruary29) {
            GregorianDate(year, 3, 1)
        } else {
            GregorianDate(year, birthDate.month, birthDate.day)
        }
    }
}
