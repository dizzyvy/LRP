package com.dizzyvy.lrp.domain.lifecycle

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AgeLifeStageTest {
    @Test
    fun ageMapsToConfirmedLifeStageRanges() {
        val expectedStages = mapOf(
            0 to LifeStage.INFANCY,
            2 to LifeStage.INFANCY,
            3 to LifeStage.CHILDHOOD,
            11 to LifeStage.CHILDHOOD,
            12 to LifeStage.ADOLESCENCE,
            17 to LifeStage.ADOLESCENCE,
            18 to LifeStage.ADULTHOOD,
            64 to LifeStage.ADULTHOOD,
            65 to LifeStage.OLD_AGE,
        )

        expectedStages.forEach { (years, expectedStage) ->
            assertEquals(expectedStage, Age(years).lifeStage())
        }
    }

    @Test
    fun negativeAgeIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            Age(-1)
        }
    }
}
