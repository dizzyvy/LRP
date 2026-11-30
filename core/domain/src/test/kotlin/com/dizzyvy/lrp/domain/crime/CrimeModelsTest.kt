package com.dizzyvy.lrp.domain.crime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CrimeModelsTest {
    @Test
    fun retainsCrimeAndJusticeOrganizationIdentifiers() {
        assertEquals("org-1", CriminalOrganizationId("org-1").value)
        assertEquals("case-1", JusticeCaseId("case-1").value)
    }

    @Test
    fun rejectsBlankCrimeAndJusticeIds() {
        assertThrows(IllegalArgumentException::class.java) { CriminalOrganizationId("") }
        assertThrows(IllegalArgumentException::class.java) { JusticeCaseId(" ") }
    }
}
