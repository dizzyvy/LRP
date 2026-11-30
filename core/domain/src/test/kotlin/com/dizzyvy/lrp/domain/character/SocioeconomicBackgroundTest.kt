package com.dizzyvy.lrp.domain.character

import org.junit.Assert.assertEquals
import org.junit.Test

class SocioeconomicBackgroundTest {
    @Test
    fun retainsAllSevenConfirmedChoices() {
        assertEquals(
            setOf(
                SocioeconomicBackground.EXTREMELY_POOR,
                SocioeconomicBackground.POOR,
                SocioeconomicBackground.WORKING_CLASS,
                SocioeconomicBackground.MIDDLE_CLASS,
                SocioeconomicBackground.UPPER_MIDDLE_CLASS,
                SocioeconomicBackground.WEALTHY,
                SocioeconomicBackground.EXTREMELY_WEALTHY,
            ),
            SocioeconomicBackground.entries.toSet(),
        )
    }
}
