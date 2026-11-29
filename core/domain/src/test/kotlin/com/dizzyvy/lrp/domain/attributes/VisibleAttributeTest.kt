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

    @Test
    fun characterAttributesRetainEachNamedValue() {
        val attributes = CharacterAttributes(
            health = AttributeValue(10),
            fitness = AttributeValue(20),
            appearance = AttributeValue(30),
            intelligence = AttributeValue(40),
            happiness = AttributeValue(50),
            charisma = AttributeValue(60),
            reputation = AttributeValue(70),
        )

        VisibleAttribute.entries.forEachIndexed { index, attribute ->
            assertEquals(AttributeValue((index + 1) * 10), attributes[attribute])
        }
    }
}
