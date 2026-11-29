package com.dizzyvy.lrp.domain.identity

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LifeIdTest {
    @Test
    fun preservesOpaqueIdentifierValue() {
        assertEquals("life-1", LifeId("life-1").value)
    }

    @Test
    fun rejectsBlankIdentifier() {
        assertThrows(IllegalArgumentException::class.java) {
            LifeId(" ")
        }
    }
}
