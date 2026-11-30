package com.dizzyvy.lrp.game.relationships

import com.dizzyvy.lrp.contracts.commands.CommandRequest
import com.dizzyvy.lrp.contracts.relationships.UpdateRelationshipPayload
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
import com.dizzyvy.lrp.domain.economy.AccountBalance
import com.dizzyvy.lrp.domain.economy.AccountId
import com.dizzyvy.lrp.domain.economy.LedgerState
import com.dizzyvy.lrp.domain.family.FamilyGraph
import com.dizzyvy.lrp.domain.family.FamilyMember
import com.dizzyvy.lrp.domain.identity.CommandId
import com.dizzyvy.lrp.domain.identity.FamilyMemberId
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.life.PlayableLifeState
import com.dizzyvy.lrp.domain.relationships.RelationshipDimension
import com.dizzyvy.lrp.domain.relationships.RelationshipValue
import com.dizzyvy.lrp.domain.simulation.SimulationRevision
import com.dizzyvy.lrp.domain.time.GregorianDate
import com.dizzyvy.lrp.domain.world.CountryId
import com.dizzyvy.lrp.domain.world.LocationReference
import org.junit.Assert.assertEquals
import org.junit.Test

class RelationshipHandlerTest {
    @Test
    fun updatesIndependentFamilyRelationshipDimension() {
        val lifeId = LifeId("life-relationship")
        val state = sampleState(lifeId)
        val actorId = FamilyMemberId("playable")
        val targetId = FamilyMemberId("parent-1")
        val request = CommandRequest(
            lifeId = lifeId,
            commandId = CommandId("relationship-affection"),
            baseRevision = state.revision,
            payload = UpdateRelationshipPayload(
                actorId,
                targetId,
                RelationshipDimension.AFFECTION,
                RelationshipValue(65),
            ),
        )

        val result = RelationshipHandler().handle(
            state,
            state.revision,
            request,
        )

        assertEquals(CommandDisposition.COMPLETED, result.disposition)
        assertEquals(SimulationRevision(2), result.nextState.revision)
        val relationship = result.nextState.relationships.single()
        assertEquals(65, relationship.dimension(RelationshipDimension.AFFECTION)?.value)
    }

    private fun sampleState(lifeId: LifeId): PlayableLifeState {
        val birthDate = GregorianDate(2025, 1, 1)
        val identity = CharacterIdentity(
            "Alex Morgan", birthDate, "Sample City", "Sample Nationality",
            "Sample Citizenship", "Sample sex", "Sample origins", "Sample culture",
        )
        val attributes = CharacterAttributes(
            AttributeValue(70), AttributeValue(60), AttributeValue(65),
            AttributeValue(65), AttributeValue(70), AttributeValue(60),
            AttributeValue(50),
        )
        val member = FamilyMember(
            FamilyMemberId("parent-1"),
            identity.copy(fullName = "Parent 1"),
            attributes,
        )
        val accountId = AccountId("cash")
        return PlayableLifeState(
            lifeId = lifeId,
            character = PlayableCharacter(lifeId, identity, attributes),
            family = FamilyGraph(
                lifeId,
                listOf(
                    FamilyMember(FamilyMemberId("playable"), identity, attributes),
                    member,
                ),
                emptyList(),
            ),
            location = LocationReference(CountryId("sample-country"), null),
            socioeconomicBackground = SocioeconomicBackground.MIDDLE_CLASS,
            revision = SimulationRevision(1),
            education = EducationState(null, EducationStatus.NOT_ATTENDING),
            employment = EmploymentState(null, EmploymentStatus.NOT_EMPLOYED),
            relationships = emptyList(),
            ledger = LedgerState(mapOf(accountId to AccountBalance(accountId, 100000))),
        )
    }
}
