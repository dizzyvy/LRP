package com.dizzyvy.lrp.contracts.random

/** Random draws injected for one scoped simulation operation. */
interface RandomSource {
    fun nextLong(): Long

    fun nextInt(bound: Int): Int

    fun nextDouble(): Double
}
