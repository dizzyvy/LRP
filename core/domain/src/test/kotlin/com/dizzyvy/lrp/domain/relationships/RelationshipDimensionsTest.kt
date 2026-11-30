package com.dizzyvy.lrp.domain.relationships

import org.junit.Assert.assertEquals
import org.junit.Test

class RelationshipDimensionsTest {
    @Test
    fun retainsAllFiveIndependentDimensions() {
        assertEquals(
            setOf(
                RelationshipDimension.AFFECTION,
                RelationshipDimension.TRUST,
                RelationshipDimension.LOYALTY,
                RelationshipDimension.ATTRACTION,
                RelationshipDimension.RESENTMENT,
            ),
            RelationshipDimension.entries.toSet(),
        )
    }
}
