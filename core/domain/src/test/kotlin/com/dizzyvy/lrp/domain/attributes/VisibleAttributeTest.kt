package com.dizzyvy.lrp.domain.attributes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class VisibleAttributeTest {
    @Test
    fun exposesTheSevenConfirmedVisibleAttributes() {
        assertEquals(
            listOf(
                VisibleAttribute.HEALTH,
                VisibleAttribute.FITNESS,
                VisibleAttribute.APPEARANCE,
                VisibleAttribute.INTELLIGENCE,
                VisibleAttribute.HAPPINESS,
                VisibleAttribute.CHARISMA,
                VisibleAttribute.REPUTATION,
            ),
            VisibleAttribute.entries,
        )
    }

    @Test
    fun acceptsTheConfirmedScaleBoundaries() {
        assertEquals(0, AttributeValue(0).value)
        assertEquals(100, AttributeValue(100).value)
    }

    @Test
    fun rejectsValuesOutsideTheConfirmedScale() {
        assertThrows(IllegalArgumentException::class.java) {
            AttributeValue(-1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            AttributeValue(101)
        }
    }
}
