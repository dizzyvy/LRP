package com.dizzyvy.lrp.simulation.random

import com.dizzyvy.lrp.contracts.random.RandomSource
import com.dizzyvy.lrp.contracts.random.RandomSourceState
import com.dizzyvy.lrp.domain.identity.LifeId

data class RandomStreamScope(
    val lifeId: LifeId,
    val rulesetVersion: String,
    val commandOrEventId: String,
    val systemKey: String,
) {
    init {
        require(rulesetVersion.isNotBlank()) { "Ruleset version cannot be blank." }
        require(commandOrEventId.isNotBlank()) { "Command or event ID cannot be blank." }
        require(systemKey.isNotBlank()) { "System key cannot be blank." }
    }
}

data class RandomDraw<T>(
    val value: T,
    val nextState: RandomSourceState,
)

object DeterministicRandom {
    // Version 1 uses SplitMix64 so a persisted state keeps an explicit replay algorithm.
    const val ALGORITHM_VERSION = 1

    fun createSource(rootSeed: Long, scope: RandomStreamScope): SplitMix64RandomSource =
        resumeSource(initialState(rootSeed, scope))

    fun resumeSource(state: RandomSourceState): SplitMix64RandomSource {
        requireSupportedVersion(state)
        return SplitMix64RandomSource(state)
    }

    fun initialState(rootSeed: Long, scope: RandomStreamScope): RandomSourceState {
        var derivedSeed = rootSeed
        val scopeParts = listOf(
            scope.lifeId.value,
            scope.rulesetVersion,
            scope.commandOrEventId,
            scope.systemKey,
        )

        scopeParts.forEach { part ->
            val bytes = part.encodeToByteArray()
            derivedSeed = mix64(derivedSeed xor bytes.size.toLong())
            bytes.forEach { byte ->
                derivedSeed = mix64(derivedSeed xor (byte.toLong() and 0xffL))
            }
        }

        return RandomSourceState(ALGORITHM_VERSION, derivedSeed)
    }

    fun nextLong(state: RandomSourceState): RandomDraw<Long> {
        requireSupportedVersion(state)
        val nextValue = state.state + GOLDEN_GAMMA
        return RandomDraw(
            value = mix64(nextValue),
            nextState = RandomSourceState(ALGORITHM_VERSION, nextValue),
        )
    }

    fun nextInt(state: RandomSourceState, bound: Int): RandomDraw<Int> {
        require(bound > 0) { "Random bound must be positive." }
        requireSupportedVersion(state)

        val unsignedBound = bound.toULong()
        val rejectionThreshold = (0uL - unsignedBound) % unsignedBound
        var currentState = state

        while (true) {
            val draw = nextLong(currentState)
            currentState = draw.nextState
            val sample = draw.value.toULong()
            if (sample >= rejectionThreshold) {
                return RandomDraw(
                    value = (sample % unsignedBound).toInt(),
                    nextState = currentState,
                )
            }
        }
    }

    fun nextDouble(state: RandomSourceState): RandomDraw<Double> {
        val draw = nextLong(state)
        val fraction = (draw.value ushr 11).toDouble() * DOUBLE_UNIT
        return RandomDraw(fraction, draw.nextState)
    }

    private fun requireSupportedVersion(state: RandomSourceState) {
        require(state.algorithmVersion == ALGORITHM_VERSION) {
            "Unsupported random algorithm version: ${state.algorithmVersion}."
        }
    }

    private fun mix64(value: Long): Long {
        var mixed = value
        mixed = (mixed xor (mixed ushr 30)) * MIX_MULTIPLIER_1
        mixed = (mixed xor (mixed ushr 27)) * MIX_MULTIPLIER_2
        return mixed xor (mixed ushr 31)
    }

    private const val GOLDEN_GAMMA = -7046029254386353131L
    private const val MIX_MULTIPLIER_1 = -4658895280553007687L
    private const val MIX_MULTIPLIER_2 = -7723592293110705685L
    private const val DOUBLE_UNIT = 1.0 / 9007199254740992.0
}

class SplitMix64RandomSource(initialState: RandomSourceState) : RandomSource {
    private var state = initialState

    override fun nextLong(): Long {
        val draw = DeterministicRandom.nextLong(state)
        state = draw.nextState
        return draw.value
    }

    override fun nextInt(bound: Int): Int {
        val draw = DeterministicRandom.nextInt(state, bound)
        state = draw.nextState
        return draw.value
    }

    override fun nextDouble(): Double {
        val draw = DeterministicRandom.nextDouble(state)
        state = draw.nextState
        return draw.value
    }

    override fun snapshot(): RandomSourceState = state
}
