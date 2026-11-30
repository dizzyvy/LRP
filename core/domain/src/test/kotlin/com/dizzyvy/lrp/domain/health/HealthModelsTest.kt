package com.dizzyvy.lrp.domain.health

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class HealthModelsTest {
    @Test
    fun retainsHealthIdentifiersAndMortalityStatus() {
        assertEquals("condition-1", HealthConditionId("condition-1").value)
        assertEquals(2, MortalityStatus.entries.size)
    }

    @Test
    fun rejectsBlankHealthConditionIds() {
        assertThrows(IllegalArgumentException::class.java) { HealthConditionId(" ") }
    }
}
