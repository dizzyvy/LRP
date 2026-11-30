package com.dizzyvy.lrp.domain.identity

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LifeHistoryIdTest {
    @Test
    fun retainsOpaqueStableHistoryIdentifier() {
        assertEquals("history-1", LifeHistoryId("history-1").value)
    }

    @Test
    fun rejectsBlankIdentifiers() {
        assertThrows(IllegalArgumentException::class.java) {
            LifeHistoryId(" ")
        }
    }
}
