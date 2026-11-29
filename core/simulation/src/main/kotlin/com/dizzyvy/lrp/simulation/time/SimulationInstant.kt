package com.dizzyvy.lrp.simulation.time

import com.dizzyvy.lrp.domain.time.GregorianDate

data class SimulationInstant(
    val date: GregorianDate,
    val sequence: Long = 0,
) : Comparable<SimulationInstant> {
    init {
        require(sequence >= 0) { "Within-date sequence cannot be negative." }
    }

    fun nextSequence(): SimulationInstant =
        copy(sequence = Math.addExact(sequence, 1L))

    override fun compareTo(other: SimulationInstant): Int {
        val dateOrder = date.compareTo(other.date)
        return if (dateOrder != 0) dateOrder else sequence.compareTo(other.sequence)
    }
}
