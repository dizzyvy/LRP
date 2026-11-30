package com.dizzyvy.lrp.domain.education

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class EducationModelsTest {
    @Test
    fun retainsQualificationIdentityAndStatuses() {
        assertEquals("qualification-1", QualificationId("qualification-1").value)
        assertEquals(4, EducationStatus.entries.size)
    }

    @Test
    fun rejectsBlankQualificationIds() {
        assertThrows(IllegalArgumentException::class.java) {
            QualificationId(" ")
        }
    }
}
