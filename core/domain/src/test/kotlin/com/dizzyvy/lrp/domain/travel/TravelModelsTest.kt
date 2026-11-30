package com.dizzyvy.lrp.domain.travel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class TravelModelsTest {
    @Test
    fun retainsTravelIdsAndStatuses() {
        assertEquals("travel-1", TravelId("travel-1").value)
        assertEquals(5, TravelStatus.entries.size)
        assertEquals(4, RelocationStatus.entries.size)
    }

    @Test
    fun rejectsBlankTravelIds() {
        assertThrows(IllegalArgumentException::class.java) { TravelId(" ") }
    }
}
