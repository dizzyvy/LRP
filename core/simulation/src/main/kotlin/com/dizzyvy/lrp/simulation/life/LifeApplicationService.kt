package com.dizzyvy.lrp.simulation.life

import com.dizzyvy.lrp.domain.attributes.AttributeValue
import com.dizzyvy.lrp.domain.attributes.CharacterAttributes
import com.dizzyvy.lrp.domain.character.CharacterIdentity
import com.dizzyvy.lrp.domain.character.PlayableCharacter
import com.dizzyvy.lrp.domain.character.SocioeconomicBackground
import com.dizzyvy.lrp.domain.career.EmploymentState
import com.dizzyvy.lrp.domain.career.EmploymentStatus
import com.dizzyvy.lrp.domain.education.EducationState
import com.dizzyvy.lrp.domain.education.EducationStatus
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.life.PlayableLifeState
import com.dizzyvy.lrp.domain.simulation.SimulationRevision
import com.dizzyvy.lrp.domain.time.GregorianCalendarPolicy
import com.dizzyvy.lrp.domain.time.GregorianDate
import com.dizzyvy.lrp.domain.world.CountryId
import com.dizzyvy.lrp.domain.world.LocationReference
import com.dizzyvy.lrp.simulation.family.HouseholdGenerationRequest
import com.dizzyvy.lrp.simulation.family.HouseholdGenerator
import com.dizzyvy.lrp.domain.economy.AccountBalance
import com.dizzyvy.lrp.domain.economy.AccountId
import com.dizzyvy.lrp.domain.economy.LedgerState
import com.dizzyvy.lrp.domain.identity.FamilyMemberId
import com.dizzyvy.lrp.domain.relationships.RelationshipDimension
import com.dizzyvy.lrp.domain.relationships.RelationshipState
import com.dizzyvy.lrp.domain.relationships.RelationshipValue
import com.dizzyvy.lrp.domain.education.EducationState
import com.dizzyvy.lrp.domain.career.EmploymentState
import com.dizzyvy.lrp.domain.education.QualificationId
import com.dizzyvy.lrp.domain.career.JobId

data class LifeApplicationSession(
    val state: PlayableLifeState,
    val currentDate: GregorianDate,
    val timeline: List<String>,
)

class LifeApplicationService {
    fun createSeedLife(lifeId: LifeId, birthDate: GregorianDate): LifeApplicationSession {
        val attributes = CharacterAttributes(
            health = AttributeValue(70),
            fitness = AttributeValue(60),
            appearance = AttributeValue(65),
            intelligence = AttributeValue(65),
            happiness = AttributeValue(70),
            charisma = AttributeValue(60),
            reputation = AttributeValue(50),
        )
        val identity = CharacterIdentity(
            fullName = "Alex Morgan",
            dateOfBirth = birthDate,
            birthplace = "Sample City",
            nationality = "Sample Nationality",
            citizenship = "Sample Citizenship",
            sex = "Sample sex",
            familyOrigins = "Sample family origins",
            culturalBackground = "Sample cultural background",
        )
        val state = PlayableLifeState(
            lifeId = lifeId,
            character = PlayableCharacter(lifeId, identity, attributes),
            family = HouseholdGenerator.generate(
                HouseholdGenerationRequest(
                    lifeId = lifeId,
                    birthDate = birthDate,
                    parentCount = 2,
                    siblingCount = 0,
                ),
            ),
            location = LocationReference(CountryId("sample-country"), null),
            socioeconomicBackground = SocioeconomicBackground.MIDDLE_CLASS,
            revision = SimulationRevision(1),
            education = EducationState(null, EducationStatus.NOT_ATTENDING),
            employment = EmploymentState(null, EmploymentStatus.NOT_EMPLOYED),
            relationships = emptyList(),
            ledger = LedgerState(
                mapOf(
                    AccountId("cash") to AccountBalance(AccountId("cash"), 100000),
                ),
            ),
        )
        return LifeApplicationSession(
            state = state,
            currentDate = birthDate,
            timeline = listOf("Birth: Alex Morgan was born in Sample City."),
        )
    }

    fun advanceOneYear(session: LifeApplicationSession): LifeApplicationSession {
        require(session.currentDate.year < Int.MAX_VALUE) {
            "Advancing one year exceeds the supported calendar range."
        }
        val nextYear = session.currentDate.year + 1
        val nextDate =
            if (
                session.currentDate.month == 2 &&
                session.currentDate.day == 29 &&
                !GregorianDate.isLeapYear(nextYear)
            ) {
                GregorianDate(nextYear, 3, 1)
            } else {
                GregorianDate(
                    nextYear,
                    session.currentDate.month,
                    session.currentDate.day,
                )
            }
        require(nextDate >= session.state.character.identity.dateOfBirth)
        val nextAge = GregorianCalendarPolicy.ageOn(
            session.state.character.identity.dateOfBirth,
            nextDate,
        )
        return session.copy(
            state = session.state.copy(revision = session.state.revision.next()),
            currentDate = nextDate,
            timeline = session.timeline +
                "Age ${nextAge.years}: A new year of life began.",
        )
    }

    fun updateEducation(
        session: LifeApplicationSession,
        education: EducationState,
    ): LifeApplicationSession =
        session.copy(
            state = session.state.copy(
                education = education,
                revision = session.state.revision.next(),
            ),
        )

    fun updateEmployment(
        session: LifeApplicationSession,
        employment: EmploymentState,
    ): LifeApplicationSession =
        session.copy(
            state = session.state.copy(
                employment = employment,
                revision = session.state.revision.next(),
            ),
        )

    fun updateRelationshipDimension(
        session: LifeApplicationSession,
        actorId: FamilyMemberId,
        targetId: FamilyMemberId,
        dimension: RelationshipDimension,
        value: RelationshipValue,
    ): LifeApplicationSession {
        val existing = session.state.relationships.find {
            it.actorId == actorId && it.targetId == targetId
        }
        val relationship = if (existing == null) {
            RelationshipState(
                lifeId = session.state.lifeId,
                actorId = actorId,
                targetId = targetId,
                values = mapOf(dimension to value),
            )
        } else {
            existing.withDimension(dimension, value)
        }
        val relationships = session.state.relationships
            .filterNot { it.actorId == actorId && it.targetId == targetId } +
            relationship
        return session.copy(
            state = session.state.copy(
                relationships = relationships,
                revision = session.state.revision.next(),
            ),
        )
    }
}
