package com.dizzyvy.lrp.simulation.life

import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.lifecycle.lifeStage
import com.dizzyvy.lrp.domain.time.GregorianCalendarPolicy
import com.dizzyvy.lrp.domain.time.GregorianDate
import org.junit.Assert.assertEquals
import org.junit.Test

class LifeApplicationServiceTest {
    @Test
    fun createsAndAdvancesOneYearWithoutChangingLifeOwnership() {
        val service = LifeApplicationService()
        val lifeId = LifeId("life-1")
        val initial = service.createSeedLife(lifeId, GregorianDate(2025, 1, 1))
        val advanced = service.advanceOneYear(initial)

        assertEquals(lifeId, initial.state.lifeId)
        assertEquals(3, initial.state.family.members.size)
        assertEquals(GregorianDate(2026, 1, 1), advanced.currentDate)
        assertEquals(2, advanced.state.revision.value)
        assertEquals(
            1,
            GregorianCalendarPolicy
                .ageOn(initial.state.character.identity.dateOfBirth, advanced.currentDate)
                .years,
        )
        assertEquals(2, advanced.timeline.size)
    }

    @Test
    fun derivesTheConfirmedLifeStageAfterAdvancement() {
        val service = LifeApplicationService()
        var session = service.createSeedLife(
            LifeId("life-1"),
            GregorianDate(2025, 1, 1),
        )
        repeat(11) { session = service.advanceOneYear(session) }

        val age = GregorianCalendarPolicy.ageOn(
            session.state.character.identity.dateOfBirth,
            session.currentDate,
        )
        assertEquals(11, age.years)
        assertEquals("CHILDHOOD", age.lifeStage().name)
    }
}
