package com.dizzyvy.lrp.domain.life

import com.dizzyvy.lrp.domain.attributes.AttributeValue
import com.dizzyvy.lrp.domain.attributes.CharacterAttributes
import com.dizzyvy.lrp.domain.character.CharacterIdentity
import com.dizzyvy.lrp.domain.character.PlayableCharacter
import com.dizzyvy.lrp.domain.character.SocioeconomicBackground
import com.dizzyvy.lrp.domain.career.EmploymentState
import com.dizzyvy.lrp.domain.career.EmploymentStatus
import com.dizzyvy.lrp.domain.education.EducationState
import com.dizzyvy.lrp.domain.education.EducationStatus
import com.dizzyvy.lrp.domain.economy.AccountBalance
import com.dizzyvy.lrp.domain.economy.AccountId
import com.dizzyvy.lrp.domain.economy.LedgerState
import com.dizzyvy.lrp.domain.family.FamilyGraph
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.simulation.SimulationRevision
import com.dizzyvy.lrp.domain.time.GregorianDate
import com.dizzyvy.lrp.domain.world.CountryId
import com.dizzyvy.lrp.domain.world.LocationReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PlayableLifeStateTest {
    @Test
    fun composesCharacterFamilyLocationAndRevisionForOneLife() {
        val lifeId = LifeId("life-1")
        val character = character(lifeId)
        val family = FamilyGraph(lifeId, emptyList(), emptyList())
        val state = PlayableLifeState(
            lifeId = lifeId,
            character = character,
            family = family,
            location = LocationReference(CountryId("country-1"), null),
            socioeconomicBackground = SocioeconomicBackground.MIDDLE_CLASS,
            revision = SimulationRevision(1),
            education = EducationState(null, EducationStatus.NOT_ATTENDING),
            employment = EmploymentState(null, EmploymentStatus.NOT_EMPLOYED),
            relationships = emptyList(),
            ledger = testLedger(),
        )

        assertEquals(lifeId, state.lifeId)
        assertEquals(character, state.character)
        assertEquals(family, state.family)
        assertEquals(SimulationRevision(1), state.revision)
    }

    @Test
    fun rejectsCharacterOrFamilyOwnedByAnotherLife() {
        val lifeId = LifeId("life-1")
        val character = character(LifeId("life-2"))

        assertThrows(IllegalArgumentException::class.java) {
            PlayableLifeState(
                lifeId = lifeId,
                character = character,
                family = FamilyGraph(lifeId, emptyList(), emptyList()),
                location = LocationReference(CountryId("country-1"), null),
                socioeconomicBackground = SocioeconomicBackground.POOR,
                revision = SimulationRevision(1),
                education = EducationState(null, EducationStatus.NOT_ATTENDING),
                employment = EmploymentState(null, EmploymentStatus.NOT_EMPLOYED),
                relationships = emptyList(),
                ledger = testLedger(),
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            PlayableLifeState(
                lifeId = lifeId,
                character = character(lifeId),
                family = FamilyGraph(LifeId("life-2"), emptyList(), emptyList()),
                location = LocationReference(CountryId("country-1"), null),
                socioeconomicBackground = SocioeconomicBackground.POOR,
                revision = SimulationRevision(1),
                education = EducationState(null, EducationStatus.NOT_ATTENDING),
                employment = EmploymentState(null, EmploymentStatus.NOT_EMPLOYED),
                relationships = emptyList(),
                ledger = testLedger(),
            )
        }
    }

    private fun character(lifeId: LifeId) = PlayableCharacter(
        lifeId = lifeId,
        identity = CharacterIdentity(
            fullName = "Sample Character",
            dateOfBirth = GregorianDate(2025, 1, 1),
            birthplace = "Sample City",
            nationality = "Sample Nationality",
            citizenship = "Sample Citizenship",
            sex = "Sample sex value",
            familyOrigins = "Sample origins",
            culturalBackground = "Sample culture",
        ),
        attributes = CharacterAttributes(
            health = AttributeValue(50),
            fitness = AttributeValue(50),
            appearance = AttributeValue(50),
            intelligence = AttributeValue(50),
            happiness = AttributeValue(50),
            charisma = AttributeValue(50),
            reputation = AttributeValue(50),
        ),
    )

    private fun testLedger() = LedgerState(
        mapOf(
            AccountId("cash") to AccountBalance(AccountId("cash"), 100000),
        ),
    )
}
