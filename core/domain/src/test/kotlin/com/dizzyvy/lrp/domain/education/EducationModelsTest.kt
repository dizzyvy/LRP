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

    @Test
    fun qualificationExistsOnlyForCompletedEducation() {
        assertEquals(
            null,
            EducationState(null, EducationStatus.NOT_ATTENDING).qualificationId,
        )
        assertEquals(
            QualificationId("qualification-1"),
            EducationState(
                QualificationId("qualification-1"),
                EducationStatus.COMPLETED,
            ).qualificationId,
        )
        assertThrows(IllegalArgumentException::class.java) {
            EducationState(QualificationId("qualification-1"), EducationStatus.ATTENDING)
        }
    }
}
