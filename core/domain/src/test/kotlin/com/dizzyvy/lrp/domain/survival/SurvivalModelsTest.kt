package com.dizzyvy.lrp.domain.survival

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SurvivalModelsTest {
    @Test
    fun retainsBothConfirmedExpeditionTypesAndStatuses() {
        assertEquals("expedition-1", ExpeditionId("expedition-1").value)
        assertEquals(2, ExpeditionType.entries.size)
        assertEquals(5, ExpeditionStatus.entries.size)
    }

    @Test
    fun rejectsBlankExpeditionIds() {
        assertThrows(IllegalArgumentException::class.java) { ExpeditionId("") }
    }
}
