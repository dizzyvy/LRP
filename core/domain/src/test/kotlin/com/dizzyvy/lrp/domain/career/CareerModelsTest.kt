package com.dizzyvy.lrp.domain.career

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CareerModelsTest {
    @Test
    fun retainsJobIdentityAndEmploymentStatuses() {
        assertEquals("job-1", JobId("job-1").value)
        assertEquals(5, EmploymentStatus.entries.size)
    }

    @Test
    fun rejectsBlankJobIds() {
        assertThrows(IllegalArgumentException::class.java) {
            JobId("")
        }
    }
}
