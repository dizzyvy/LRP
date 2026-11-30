package com.dizzyvy.lrp.domain.business

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BusinessModelsTest {
    @Test
    fun retainsBusinessIdAndLifecycleStatuses() {
        assertEquals("business-1", BusinessId("business-1").value)
        assertEquals(6, BusinessStatus.entries.size)
    }

    @Test
    fun rejectsBlankBusinessIds() {
        assertThrows(IllegalArgumentException::class.java) { BusinessId(" ") }
    }
}
