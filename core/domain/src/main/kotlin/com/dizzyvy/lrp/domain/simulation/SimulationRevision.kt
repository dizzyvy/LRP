package com.dizzyvy.lrp.domain.simulation

@JvmInline
value class SimulationRevision(val value: Long) : Comparable<SimulationRevision> {
    init {
        require(value >= 0) { "Simulation revision cannot be negative." }
    }

    fun next(): SimulationRevision =
        SimulationRevision(Math.addExact(value, 1L))

    override fun compareTo(other: SimulationRevision): Int =
        value.compareTo(other.value)
}
