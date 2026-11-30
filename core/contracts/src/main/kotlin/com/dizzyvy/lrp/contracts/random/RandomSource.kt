package com.dizzyvy.lrp.contracts.random

data class RandomSourceState(
    val algorithmVersion: Int,
    val state: Long,
) {
    init {
        require(algorithmVersion > 0) { "Random algorithm version must be positive." }
    }
}

/** Random draws injected for one scoped simulation operation. */
interface RandomSource {
    fun nextLong(): Long

    fun nextInt(bound: Int): Int

    fun nextDouble(): Double

    fun snapshot(): RandomSourceState
}
