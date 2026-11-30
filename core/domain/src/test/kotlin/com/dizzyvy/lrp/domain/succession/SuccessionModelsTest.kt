package com.dizzyvy.lrp.domain.succession

import org.junit.Assert.assertEquals
import org.junit.Test

class SuccessionModelsTest {
    @Test
    fun retainsSuccessionStatusesWithoutSelectingADefault() {
        assertEquals(4, SuccessionStatus.entries.size)
    }
}
