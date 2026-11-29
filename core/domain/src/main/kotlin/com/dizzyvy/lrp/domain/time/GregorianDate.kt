package com.dizzyvy.lrp.domain.time

data class GregorianDate(
    val year: Int,
    val month: Int,
    val day: Int,
) : Comparable<GregorianDate> {
    init {
        require(year >= 1) { "Year must be positive." }
        require(month in 1..12) { "Month must be between 1 and 12." }
        require(day in 1..daysInMonth(year, month)) { "Day is invalid for the month." }
    }

    override fun compareTo(other: GregorianDate): Int =
        compareValuesBy(this, other, GregorianDate::year, GregorianDate::month, GregorianDate::day)

    fun plusDays(days: Long): GregorianDate {
        require(days >= 0) { "Date progression cannot move backwards." }
        return fromDayNumber(Math.addExact(toDayNumber(), days))
    }

    private fun toDayNumber(): Long {
        val previousYears = year.toLong() - 1
        var days = previousYears * 365 +
            previousYears / 4 -
            previousYears / 100 +
            previousYears / 400

        for (monthBefore in 1 until month) {
            days += daysInMonth(year, monthBefore)
        }

        return days + day - 1
    }

    companion object {
        fun isLeapYear(year: Int): Boolean {
            require(year >= 1) { "Year must be positive." }
            return isLeapYear(year.toLong())
        }

        fun daysInMonth(year: Int, month: Int): Int {
            require(year >= 1) { "Year must be positive." }
            return when (month) {
                1, 3, 5, 7, 8, 10, 12 -> 31
                4, 6, 9, 11 -> 30
                2 -> if (isLeapYear(year.toLong())) 29 else 28
                else -> throw IllegalArgumentException("Month must be between 1 and 12.")
            }
        }

        private fun fromDayNumber(dayNumber: Long): GregorianDate {
            require(dayNumber >= 0) { "Date is outside the supported range." }

            var year = (dayNumber / DAYS_PER_400_YEARS) * 400 + 1
            var remainingDays = dayNumber % DAYS_PER_400_YEARS

            while (true) {
                require(year <= Int.MAX_VALUE) { "Date is outside the supported range." }
                val daysInYear = if (isLeapYear(year)) 366 else 365
                if (remainingDays < daysInYear) break
                remainingDays -= daysInYear
                year++
            }

            var month = 1
            while (true) {
                val daysInMonth = daysInMonth(year.toInt(), month)
                if (remainingDays < daysInMonth) break
                remainingDays -= daysInMonth
                month++
            }

            return GregorianDate(year.toInt(), month, remainingDays.toInt() + 1)
        }

        private fun isLeapYear(year: Long): Boolean =
            year % 4 == 0L && (year % 100 != 0L || year % 400 == 0L)

        private const val DAYS_PER_400_YEARS = 146097L
    }
}
