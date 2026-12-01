package com.dizzyvy.lrp

import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.attributes.AttributeValue
import com.dizzyvy.lrp.domain.attributes.CharacterAttributes
import com.dizzyvy.lrp.domain.character.CharacterIdentity
import com.dizzyvy.lrp.domain.family.FamilyMember
import com.dizzyvy.lrp.domain.identity.FamilyMemberId
import com.dizzyvy.lrp.domain.time.GregorianDate
import com.dizzyvy.lrp.simulation.life.LifeApplicationService
import com.dizzyvy.lrp.domain.crime.CriminalActivityType
import com.dizzyvy.lrp.domain.crime.CriminalRisk
import com.dizzyvy.lrp.domain.business.BusinessIndustry
import com.dizzyvy.lrp.domain.character.SocioeconomicBackground
import com.dizzyvy.lrp.game.life.AnnualLifeHandler
import com.dizzyvy.lrp.game.relationships.RelationshipHandler
import com.dizzyvy.lrp.domain.relationships.RelationshipDimension
import com.dizzyvy.lrp.domain.relationships.RelationshipValue
import com.dizzyvy.lrp.game.career.EducationHandler
import com.dizzyvy.lrp.game.career.EmploymentHandler
import com.dizzyvy.lrp.domain.education.EducationState
import com.dizzyvy.lrp.domain.education.EducationStatus
import com.dizzyvy.lrp.domain.career.EmploymentState
import com.dizzyvy.lrp.domain.career.EmploymentStatus
import com.dizzyvy.lrp.domain.career.JobId
import com.dizzyvy.lrp.domain.education.QualificationId
import com.dizzyvy.lrp.contracts.random.RandomSourceState
import com.dizzyvy.lrp.simulation.scheduler.ScheduledEvent
import com.dizzyvy.lrp.simulation.time.SimulationInstant
import org.junit.Assert.assertEquals
import org.junit.Test

class PlayableLifeSnapshotCodecTest {
    @Test
    fun roundTripsRandomAndScheduledSimulationState() {
        val service = LifeApplicationService()
        val initial = service.createSeedLife(
            LifeId("life-rng"),
            GregorianDate(2025, 1, 1),
        ).copy(
            randomState = RandomSourceState(1, 123456789L),
            scheduledEvents = listOf(
                ScheduledEvent(
                    scheduleId = "birthday",
                    ownerId = "life-rng",
                    dueInstant = SimulationInstant(GregorianDate(2026, 1, 1), 3),
                    priorityClass = 10,
                    systemPhase = 20,
                    sequenceId = "sequence-1",
                    payload = "age-up",
                ),
            ),
        )

        val restored = PlayableLifeSnapshotCodec.decode(
            PlayableLifeSnapshotCodec.encode(initial),
        )

        assertEquals(initial.randomState, restored.randomState)
        assertEquals(initial.scheduledEvents, restored.scheduledEvents)
    }
    @Test
    fun roundTripsTheActiveMvpLifeAndTimeline() {
        val service = LifeApplicationService()
        val initial = service.createSeedLife(
            LifeId("life-1"),
            GregorianDate(2025, 1, 1),
        )
        val advanced = service.advanceOneYear(initial)

        val restored = PlayableLifeSnapshotCodec.decode(
            PlayableLifeSnapshotCodec.encode(advanced),
        )

        assertEquals(advanced, restored)
    }

    @Test
    fun roundTripsFamilyMembersAndEdges() {
        val service = LifeApplicationService()
        val initial = service.createSeedLife(
            LifeId("life-1"),
            GregorianDate(2025, 1, 1),
        )
        val parent = FamilyMember(
            FamilyMemberId("parent"),
            CharacterIdentity(
                fullName = "Parent",
                dateOfBirth = GregorianDate(1990, 1, 1),
                birthplace = "Sample City",
                nationality = "Sample Nationality",
                citizenship = "Sample Citizenship",
                sex = "Sample sex",
                familyOrigins = "Sample origins",
                culturalBackground = "Sample culture",
            ),
            CharacterAttributes(
                AttributeValue(50),
                AttributeValue(50),
                AttributeValue(50),
                AttributeValue(50),
                AttributeValue(50),
                AttributeValue(50),
                AttributeValue(50),
            ),
        )
        val child = parent.copy(memberId = FamilyMemberId("child"), identity = parent.identity.copy(fullName = "Child"))
        val family = initial.state.family
            .withMember(parent)
            .withMember(child)
        val withFamily = initial.copy(state = initial.state.copy(family = family))

        val restored = PlayableLifeSnapshotCodec.decode(
            PlayableLifeSnapshotCodec.encode(withFamily),
        )

        assertEquals(5, restored.state.family.members.size)
    }

    @Test
    fun roundTripsCriminalOperationsAndJusticeCases() {
        val service = LifeApplicationService()
        val initial = service.createSeedLife(
            LifeId("life-crime"),
            GregorianDate(2025, 1, 1),
        )
        val started = service.startCriminalOperation(
            initial,
            "Robbery network",
            CriminalActivityType.ROBBERY,
            CriminalRisk.SEVERE,
        )
        val committed = service.commitCriminalOperation(
            started,
            started.state.criminalOperations.single().operationId,
            10000,
        )

        val restored = PlayableLifeSnapshotCodec.decode(
            PlayableLifeSnapshotCodec.encode(committed),
        )

        assertEquals(committed, restored)
    }

    @Test
    fun roundTripsBusinessAndLifeContinuityState() {
        val service = LifeApplicationService()
        val initial = service.createSeedLife(
            LifeId("life-business"),
            GregorianDate(2025, 1, 1),
        )
        val withBusiness = service.startBusiness(
            initial,
            "Morgan Workshop",
            BusinessIndustry.SERVICES,
        )
        val withWorld = service.planTravel(withBusiness, "Sample destination")

        val restored = PlayableLifeSnapshotCodec.decode(
            PlayableLifeSnapshotCodec.encode(withWorld),
        )

        assertEquals(withWorld, restored)
    }

    @Test
    fun annualApplicationServiceUsesTheSystemHandler() {
        val service = LifeApplicationService(AnnualLifeHandler())
        val initial = service.createSeedLife(
            LifeId("life-handler"),
            GregorianDate(2025, 1, 1),
        )

        val advanced = service.advanceOneYear(initial)

        assertEquals(GregorianDate(2026, 1, 1), advanced.currentDate)
        assertEquals(2, advanced.state.revision.value)
    }

    @Test
    fun roundTripsSelectedSocioeconomicAndHouseholdComposition() {
        val service = LifeApplicationService()
        val initial = service.createSeedLife(
            LifeId("life-custom"),
            GregorianDate(2025, 1, 1),
            SocioeconomicBackground.WORKING_CLASS,
            parentCount = 1,
            siblingCount = 2,
        )

        val restored = PlayableLifeSnapshotCodec.decode(
            PlayableLifeSnapshotCodec.encode(initial),
        )

        assertEquals(initial, restored)
        assertEquals(SocioeconomicBackground.WORKING_CLASS,
            restored.state.socioeconomicBackground)
        assertEquals(4, restored.state.family.members.size)
    }

    @Test
    fun relationshipApplicationServiceUsesTheSystemHandler() {
        val service = LifeApplicationService(
            AnnualLifeHandler(),
            RelationshipHandler(),
        )
        val initial = service.createSeedLife(
            LifeId("life-handler-relationship"),
            GregorianDate(2025, 1, 1),
        )

        val updated = service.updateRelationshipDimension(
            initial,
            FamilyMemberId("playable"),
            FamilyMemberId("parent-1"),
            RelationshipDimension.AFFECTION,
            RelationshipValue(65),
        )

        assertEquals(65, updated.state.relationships.single()
            .dimension(RelationshipDimension.AFFECTION)?.value)
        assertEquals(2, updated.state.revision.value)
    }

    @Test
    fun careerApplicationServiceUsesTheSystemHandlers() {
        val service = LifeApplicationService(
            AnnualLifeHandler(),
            RelationshipHandler(),
            EducationHandler(),
            EmploymentHandler(),
        )
        val initial = service.createSeedLife(
            LifeId("life-handler-career"),
            GregorianDate(2025, 1, 1),
        )
        val educated = service.updateEducation(
            initial,
            EducationState(QualificationId("qualification-1"), EducationStatus.COMPLETED),
        )
        val employed = service.updateEmployment(
            educated,
            EmploymentState(JobId("job-1"), EmploymentStatus.EMPLOYED),
        )

        assertEquals(EducationStatus.COMPLETED, employed.state.education.status)
        assertEquals(EmploymentStatus.EMPLOYED, employed.state.employment.status)
        assertEquals(3, employed.state.revision.value)
    }
}
