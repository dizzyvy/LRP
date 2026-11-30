package com.dizzyvy.lrp.game.life

import com.dizzyvy.lrp.contracts.commands.CommandRequest
import com.dizzyvy.lrp.contracts.life.AdvanceLifePayload
import com.dizzyvy.lrp.contracts.simulation.CommandDisposition
import com.dizzyvy.lrp.domain.attributes.AttributeValue
import com.dizzyvy.lrp.domain.attributes.CharacterAttributes
import com.dizzyvy.lrp.domain.career.EmploymentState
import com.dizzyvy.lrp.domain.career.EmploymentStatus
import com.dizzyvy.lrp.domain.character.CharacterIdentity
import com.dizzyvy.lrp.domain.character.PlayableCharacter
import com.dizzyvy.lrp.domain.character.SocioeconomicBackground
import com.dizzyvy.lrp.domain.education.EducationState
import com.dizzyvy.lrp.domain.education.EducationStatus
import com.dizzyvy.lrp.domain.economy.AccountId
import com.dizzyvy.lrp.domain.economy.AccountBalance
import com.dizzyvy.lrp.domain.economy.LedgerState
import com.dizzyvy.lrp.domain.family.FamilyGraph
import com.dizzyvy.lrp.domain.identity.CommandId
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.life.PlayableLifeState
import com.dizzyvy.lrp.domain.simulation.SimulationRevision
import com.dizzyvy.lrp.domain.time.GregorianDate
import com.dizzyvy.lrp.domain.world.CountryId
import com.dizzyvy.lrp.domain.world.LocationReference
import org.junit.Assert.assertEquals
import org.junit.Test

class AnnualLifeHandlerTest {
    @Test
    fun advancesACommittedLifeRevisionAndReturnsTheNextDate() {
        val lifeId = LifeId("life-handler")
        val state = sampleState(lifeId)
        val nextDate = GregorianDate(2026, 1, 1)
        val request = CommandRequest(
            lifeId = lifeId,
            commandId = CommandId("advance-1-2026"),
            baseRevision = SimulationRevision(1),
            payload = AdvanceLifePayload(nextDate),
        )

        val result = AnnualLifeHandler().handle(
            state,
            state.revision,
            request,
        )

        assertEquals(CommandDisposition.COMPLETED, result.disposition)
        assertEquals(SimulationRevision(2), result.nextState.revision)
        assertEquals(nextDate, result.outcome?.nextDate)
    }

    @Test
    fun rejectsARevisionMismatchAndAnotherLife() {
        val lifeId = LifeId("life-handler")
        val state = sampleState(lifeId)
        val request = CommandRequest(
            lifeId = LifeId("another-life"),
            commandId = CommandId("advance-mismatch"),
            baseRevision = state.revision,
            payload = AdvanceLifePayload(GregorianDate(2026, 1, 1)),
        )

        val result = AnnualLifeHandler().handle(
            state,
            state.revision,
            request,
        )

        assertEquals(CommandDisposition.REJECTED, result.disposition)
        assertEquals(state, result.nextState)
    }

    private fun sampleState(lifeId: LifeId): PlayableLifeState {
        val birthDate = GregorianDate(2025, 1, 1)
        val identity = CharacterIdentity(
            fullName = "Alex Morgan",
            dateOfBirth = birthDate,
            birthplace = "Sample City",
            nationality = "Sample Nationality",
            citizenship = "Sample Citizenship",
            sex = "Sample sex",
            familyOrigins = "Sample origins",
            culturalBackground = "Sample culture",
        )
        val attributes = CharacterAttributes(
            AttributeValue(70),
            AttributeValue(60),
            AttributeValue(65),
            AttributeValue(65),
            AttributeValue(70),
            AttributeValue(60),
            AttributeValue(50),
        )
        val accountId = AccountId("cash")
        return PlayableLifeState(
            lifeId = lifeId,
            character = PlayableCharacter(lifeId, identity, attributes),
            family = FamilyGraph(lifeId, emptyList(), emptyList()),
            location = LocationReference(CountryId("sample-country"), null),
            socioeconomicBackground = SocioeconomicBackground.MIDDLE_CLASS,
            revision = SimulationRevision(1),
            education = EducationState(null, EducationStatus.NOT_ATTENDING),
            employment = EmploymentState(null, EmploymentStatus.NOT_EMPLOYED),
            relationships = emptyList(),
            ledger = LedgerState(
                mapOf(accountId to AccountBalance(accountId, 100000)),
            ),
        )
    }
}
