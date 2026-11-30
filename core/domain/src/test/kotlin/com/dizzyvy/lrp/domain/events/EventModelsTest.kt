package com.dizzyvy.lrp.domain.events

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class EventModelsTest {
    @Test
    fun retainsEventAndChainIdentifiers() {
        assertEquals("event-1", EventId("event-1").value)
        assertEquals("chain-1", EventChainId("chain-1").value)
        assertEquals(5, EventInstanceStatus.entries.size)
    }

    @Test
    fun rejectsBlankEventIdentifiers() {
        assertThrows(IllegalArgumentException::class.java) { EventId(" ") }
        assertThrows(IllegalArgumentException::class.java) { EventChainId("") }
    }
}
