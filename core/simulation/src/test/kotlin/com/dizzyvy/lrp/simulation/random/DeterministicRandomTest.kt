package com.dizzyvy.lrp.simulation.random

import com.dizzyvy.lrp.contracts.random.RandomSource
import com.dizzyvy.lrp.contracts.random.RandomSourceState
import com.dizzyvy.lrp.domain.identity.LifeId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class DeterministicRandomTest {
    @Test
    fun scopedSeedDerivationMatchesItsStableTestVector() {
        val state = DeterministicRandom.initialState(42L, scope())

        assertEquals(DeterministicRandom.ALGORITHM_VERSION, state.algorithmVersion)
        assertEquals(-1559082821609074345L, state.state)
    }

    @Test
    fun splitMix64VersionOneMatchesItsStableTestVector() {
        val draw = DeterministicRandom.nextLong(
            RandomSourceState(
                algorithmVersion = DeterministicRandom.ALGORITHM_VERSION,
                state = 0L,
            ),
        )

        assertEquals("e220a8397b1dcdaf", java.lang.Long.toUnsignedString(draw.value, 16))
        assertEquals(-7046029254386353131L, draw.nextState.state)
    }

    @Test
    fun identicalRootSeedAndScopeReproduceTheSameSequence() {
        var first = DeterministicRandom.initialState(42L, scope())
        var second = DeterministicRandom.initialState(42L, scope())

        repeat(8) {
            val firstDraw = DeterministicRandom.nextLong(first)
            val secondDraw = DeterministicRandom.nextLong(second)
            assertEquals(firstDraw.value, secondDraw.value)
            first = firstDraw.nextState
            second = secondDraw.nextState
        }
    }

    @Test
    fun differentSystemKeysProduceIndependentStreams() {
        val first = DeterministicRandom.initialState(42L, scope(systemKey = "life"))
        val second = DeterministicRandom.initialState(42L, scope(systemKey = "events"))

        assertNotEquals(
            DeterministicRandom.nextLong(first).value,
            DeterministicRandom.nextLong(second).value,
        )
    }

    @Test
    fun scopedSeedDependsOnEveryIdentityComponent() {
        val baseline = DeterministicRandom.initialState(42L, scope())
        val alternatives = listOf(
            scope(lifeId = LifeId("life-2")),
            scope(rulesetVersion = "rules-2"),
            scope(commandOrEventId = "command-2"),
            scope(systemKey = "events"),
        )

        alternatives.forEach { alternative ->
            assertNotEquals(baseline, DeterministicRandom.initialState(42L, alternative))
        }
    }

    @Test
    fun savedStreamStateResumesTheSameSequence() {
        var uninterrupted = DeterministicRandom.initialState(73L, scope())
        repeat(4) {
            uninterrupted = DeterministicRandom.nextLong(uninterrupted).nextState
        }
        val savedState = uninterrupted
        var resumedState = savedState

        repeat(4) {
            val uninterruptedDraw = DeterministicRandom.nextLong(uninterrupted)
            val resumedDraw = DeterministicRandom.nextLong(resumedState)
            assertEquals(uninterruptedDraw, resumedDraw)
            uninterrupted = uninterruptedDraw.nextState
            resumedState = resumedDraw.nextState
        }
    }

    @Test
    fun randomSourceImplementsContractAndExposesResumableState() {
        val source = DeterministicRandom.createSource(42L, scope())
        val contract: RandomSource = source
        val expected = DeterministicRandom.nextLong(source.snapshot())

        assertEquals(expected.value, contract.nextLong())
        assertEquals(expected.nextState, source.snapshot())
    }

    @Test
    fun consumerContractSnapshotCanResumeTheSameRandomStream() {
        val source: RandomSource = DeterministicRandom.createSource(42L, scope())
        source.nextLong()
        val snapshot = source.snapshot()

        assertEquals(
            source.nextLong(),
            DeterministicRandom.resumeSource(snapshot).nextLong(),
        )
    }

    @Test
    fun boundedDrawsStayInRangeAndRejectInvalidBounds() {
        var state = DeterministicRandom.initialState(11L, scope())
        repeat(100) {
            val draw = DeterministicRandom.nextInt(state, 7)
            assertTrue(draw.value in 0 until 7)
            state = draw.nextState
        }

        assertThrows(IllegalArgumentException::class.java) {
            DeterministicRandom.nextInt(state, 0)
        }
    }

    @Test
    fun doubleDrawsStayInTheHalfOpenUnitInterval() {
        var state = DeterministicRandom.initialState(19L, scope())
        repeat(100) {
            val draw = DeterministicRandom.nextDouble(state)
            assertTrue(draw.value >= 0.0)
            assertTrue(draw.value < 1.0)
            state = draw.nextState
        }
    }

    @Test
    fun unsupportedAlgorithmVersionsAreRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            DeterministicRandom.nextLong(RandomSourceState(2, 0L))
        }
        assertThrows(IllegalArgumentException::class.java) {
            DeterministicRandom.resumeSource(RandomSourceState(2, 0L))
        }
    }

    private fun scope(
        lifeId: LifeId = LifeId("life-1"),
        rulesetVersion: String = "rules-1",
        commandOrEventId: String = "command-1",
        systemKey: String = "life",
    ) = RandomStreamScope(
        lifeId = lifeId,
        rulesetVersion = rulesetVersion,
        commandOrEventId = commandOrEventId,
        systemKey = systemKey,
    )
}
