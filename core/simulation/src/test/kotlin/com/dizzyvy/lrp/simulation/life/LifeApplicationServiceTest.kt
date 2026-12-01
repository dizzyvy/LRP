package com.dizzyvy.lrp.simulation.life

import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.lifecycle.lifeStage
import com.dizzyvy.lrp.domain.time.GregorianCalendarPolicy
import com.dizzyvy.lrp.domain.time.GregorianDate
import com.dizzyvy.lrp.domain.relationships.RelationshipDimension
import com.dizzyvy.lrp.domain.relationships.RelationshipValue
import com.dizzyvy.lrp.domain.identity.FamilyMemberId
import com.dizzyvy.lrp.domain.career.EmploymentState
import com.dizzyvy.lrp.domain.career.EmploymentStatus
import com.dizzyvy.lrp.domain.career.JobId
import com.dizzyvy.lrp.domain.education.EducationState
import com.dizzyvy.lrp.domain.education.EducationStatus
import com.dizzyvy.lrp.domain.education.QualificationId
import com.dizzyvy.lrp.domain.crime.CriminalActivityType
import com.dizzyvy.lrp.domain.crime.CriminalRisk
import com.dizzyvy.lrp.domain.crime.CriminalOperationStatus
import com.dizzyvy.lrp.domain.crime.JusticeCaseStatus
import com.dizzyvy.lrp.domain.survival.ExpeditionType
import com.dizzyvy.lrp.domain.succession.SuccessionStatus
import com.dizzyvy.lrp.domain.business.BusinessIndustry
import com.dizzyvy.lrp.domain.business.BusinessStatus
import com.dizzyvy.lrp.domain.travel.TravelStatus
import com.dizzyvy.lrp.domain.survival.ExpeditionStatus
import com.dizzyvy.lrp.domain.character.SocioeconomicBackground
import com.dizzyvy.lrp.domain.simulation.SimulationRevision
import com.dizzyvy.lrp.game.life.AnnualLifeHandler
import com.dizzyvy.lrp.game.relationships.RelationshipHandler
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
    fun annualCoordinatorDeduplicatesRetryForTheSameCommand() {
        val service = LifeApplicationService(AnnualLifeHandler())
        val initial = service.createSeedLife(
            LifeId("life-coordinator"),
            GregorianDate(2025, 1, 1),
        )

        val first = service.advanceOneYear(initial)
        val duplicate = service.advanceOneYear(initial)

        assertEquals(GregorianDate(2026, 1, 1), first.currentDate)
        assertEquals(GregorianDate(2026, 1, 1), duplicate.currentDate)
        assertEquals(SimulationRevision(2), duplicate.state.revision)
    }

    @Test
    fun advancesPlayableAndParentFamilyAgesWithTheLifeDate() {
        val service = LifeApplicationService()
        val initial = service.createSeedLife(
            LifeId("life-family-age"),
            GregorianDate(2025, 1, 1),
        )
        val advanced = service.advanceOneYear(initial)
        val playable = advanced.state.family.members.single {
            it.memberId == FamilyMemberId("playable")
        }
        val parent = advanced.state.family.members.single {
            it.memberId == FamilyMemberId("parent-1")
        }

        assertEquals(
            1,
            GregorianCalendarPolicy.ageOn(
                playable.identity.dateOfBirth,
                advanced.currentDate,
            ).years,
        )
        assertEquals(
            26,
            GregorianCalendarPolicy.ageOn(
                parent.identity.dateOfBirth,
                advanced.currentDate,
            ).years,
        )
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

    @Test
    fun createsSelectedSocioeconomicAndHouseholdComposition() {
        val service = LifeApplicationService()
        val initial = service.createSeedLife(
            LifeId("life-custom"),
            GregorianDate(2025, 1, 1),
            SocioeconomicBackground.WORKING_CLASS,
            parentCount = 1,
            siblingCount = 2,
        )

        assertEquals(SocioeconomicBackground.WORKING_CLASS, initial.state.socioeconomicBackground)
        assertEquals(4, initial.state.family.members.size)
        assertEquals(1, initial.state.family.edges.count {
            it.kind == com.dizzyvy.lrp.domain.family.FamilyEdgeKind.PARENT_OF
        })
    }

    @Test
    fun updatesRelationshipDimensionsIndependentlyAndAdvancesRevision() {
        val service = LifeApplicationService()
        val initial = service.createSeedLife(
            LifeId("life-1"),
            GregorianDate(2025, 1, 1),
        )
        val actor = FamilyMemberId("playable")
        val target = FamilyMemberId("parent-1")

        val affection = service.updateRelationshipDimension(
            initial,
            actor,
            target,
            RelationshipDimension.AFFECTION,
            RelationshipValue(60),
        )
        val trust = service.updateRelationshipDimension(
            affection,
            actor,
            target,
            RelationshipDimension.TRUST,
            RelationshipValue(70),
        )

        val relationship = trust.state.relationships.single()
        assertEquals(60, relationship.dimension(RelationshipDimension.AFFECTION)?.value)
        assertEquals(70, relationship.dimension(RelationshipDimension.TRUST)?.value)
        assertEquals(3, trust.state.revision.value)
    }

    @Test
    fun relationshipCoordinatorDeduplicatesRetryForTheSameCommand() {
        val service = LifeApplicationService(
            relationshipHandler = RelationshipHandler(),
        )
        val initial = service.createSeedLife(
            LifeId("life-relationship-coordinator"),
            GregorianDate(2025, 1, 1),
        )
        val first = service.updateRelationshipDimension(
            initial,
            FamilyMemberId("playable"),
            FamilyMemberId("parent-1"),
            RelationshipDimension.AFFECTION,
            RelationshipValue(65),
        )
        val duplicate = service.updateRelationshipDimension(
            initial,
            FamilyMemberId("playable"),
            FamilyMemberId("parent-1"),
            RelationshipDimension.AFFECTION,
            RelationshipValue(65),
        )

        assertEquals(65, first.state.relationships.single()
            .dimension(RelationshipDimension.AFFECTION)?.value)
        assertEquals(SimulationRevision(2), duplicate.state.revision)
        assertEquals(65, duplicate.state.relationships.single()
            .dimension(RelationshipDimension.AFFECTION)?.value)
    }

    @Test
    fun updatesEducationAndEmploymentAsTypedLifeState() {
        val service = LifeApplicationService()
        val initial = service.createSeedLife(
            LifeId("life-1"),
            GregorianDate(2025, 1, 1),
        )
        val educated = service.updateEducation(
            initial,
            EducationState(
                QualificationId("qualification-1"),
                EducationStatus.COMPLETED,
            ),
        )
        val employed = service.updateEmployment(
            educated,
            EmploymentState(JobId("job-1"), EmploymentStatus.EMPLOYED),
        )

        assertEquals(QualificationId("qualification-1"), employed.state.education.qualificationId)
        assertEquals(JobId("job-1"), employed.state.employment.jobId)
        assertEquals(3, employed.state.revision.value)
    }

    @Test
    fun employedLifeReceivesAnnualIncomeThroughTheLedger() {
        val service = LifeApplicationService()
        val initial = service.createSeedLife(
            LifeId("life-income"),
            GregorianDate(2025, 1, 1),
        )
        val employed = service.updateEmployment(
            initial,
            EmploymentState(JobId("basic-job"), EmploymentStatus.EMPLOYED),
        )
        val advanced = service.advanceOneYear(employed)

        assertEquals(
            150000,
            advanced.state.ledger.balances.getValue(
                com.dizzyvy.lrp.domain.economy.AccountId("cash"),
            ).balanceMinorUnits,
        )
    }

    @Test
    fun updatesIdentityAndPlayableFamilyMemberTogether() {
        val service = LifeApplicationService()
        val initial = service.createSeedLife(
            LifeId("life-identity"),
            GregorianDate(2025, 1, 1),
        )
        val updated = service.updateIdentity(
            initial,
            "Jordan Morgan",
            "Northfield",
            "Northland",
            "Northland",
            "Sample sex",
            "Morgan family",
            "Northland culture",
        )
        val playable = updated.state.family.members.single {
            it.memberId == FamilyMemberId("playable")
        }

        assertEquals("Jordan Morgan", updated.state.character.identity.fullName)
        assertEquals("Northfield", updated.state.character.identity.birthplace)
        assertEquals("Jordan Morgan", playable.identity.fullName)
        assertEquals("Northfield", playable.identity.birthplace)
        assertEquals("Northland", updated.state.character.identity.nationality)
        assertEquals("Northland", updated.state.character.identity.citizenship)
        assertEquals("Morgan family", updated.state.character.identity.familyOrigins)
        assertEquals("Northland culture", updated.state.character.identity.culturalBackground)
        assertEquals(2, updated.state.revision.value)
    }

    @Test
    fun criminalOperationCreatesIntegratedProceedsAndJusticeCase() {
        val service = LifeApplicationService()
        val initial = service.createSeedLife(
            LifeId("life-1"),
            GregorianDate(2025, 1, 1),
        )
        val started = service.startCriminalOperation(
            initial,
            "Neighborhood network",
            CriminalActivityType.PETTY_THEFT,
            CriminalRisk.MODERATE,
        )
        val operation = started.state.criminalOperations.single()
        val committed = service.commitCriminalOperation(
            started,
            operation.operationId,
            2500,
        )

        assertEquals(CriminalOperationStatus.ACTIVE, committed.state.criminalOperations.single().status)
        assertEquals(25, committed.state.criminalOperations.single().heat)
        assertEquals(102500, committed.state.ledger.balances.getValue(
            com.dizzyvy.lrp.domain.economy.AccountId("cash"),
        ).balanceMinorUnits)
        assertEquals(0, committed.state.justiceCases.size)
        assertEquals(3, committed.state.revision.value)
    }

    @Test
    fun severeOperationCreatesAnInvestigativeJusticeCase() {
        val service = LifeApplicationService()
        val initial = service.createSeedLife(
            LifeId("life-1"),
            GregorianDate(2025, 1, 1),
        )
        val started = service.startCriminalOperation(
            initial,
            "High-risk network",
            CriminalActivityType.ROBBERY,
            CriminalRisk.SEVERE,
        )
        val committed = service.commitCriminalOperation(
            started,
            started.state.criminalOperations.single().operationId,
            10000,
        )

        assertEquals(65, committed.state.criminalOperations.single().heat)
        assertEquals(JusticeCaseStatus.UNDER_INVESTIGATION, committed.state.justiceCases.single().status)
        assertEquals(65, committed.state.justiceCases.single().evidence)
    }

    @Test
    fun worldAndSuccessionActionsCreateIntegratedLifeState() {
        val service = LifeApplicationService()
        val initial = service.createSeedLife(
            LifeId("life-world"),
            GregorianDate(2025, 1, 1),
        )
        val travelled = service.planTravel(initial, "Sample destination")
        val expedition = service.startExpedition(
            travelled,
            "Mountain route",
            ExpeditionType.SHORT_CONTAINED,
        )
        val successor = service.selectSuccessor(
            expedition,
            FamilyMemberId("playable"),
        )

        assertEquals("Sample destination", successor.state.travelPlans.single().destination)
        assertEquals(ExpeditionType.SHORT_CONTAINED, successor.state.expeditions.single().type)
        assertEquals(SuccessionStatus.SELECTED, successor.state.successionCandidates.single().status)
        assertEquals(70, successor.state.health?.health)
        assertEquals(4, successor.state.revision.value)
    }

    @Test
    fun businessCycleUpdatesOperatingStateAndLedger() {
        val service = LifeApplicationService()
        val initial = service.createSeedLife(
            LifeId("life-business"),
            GregorianDate(2025, 1, 1),
        )
        val started = service.startBusiness(
            initial,
            "Morgan Workshop",
            BusinessIndustry.SERVICES,
        )
        val operated = service.operateBusiness(
            started,
            started.state.businesses.single().businessId,
            20000,
            12000,
        )

        assertEquals(BusinessStatus.OPERATING, operated.state.businesses.single().status)
        assertEquals(8000, operated.state.businesses.single().profitMinorUnits)
        assertEquals(92000, operated.state.ledger.balances.getValue(
            com.dizzyvy.lrp.domain.economy.AccountId("cash"),
        ).balanceMinorUnits)
        assertEquals(8000, operated.state.ledger.balances.getValue(
            com.dizzyvy.lrp.domain.economy.AccountId("business-cash"),
        ).balanceMinorUnits)
    }

    @Test
    fun completesTravelAndExpeditionWithoutLosingLifeState() {
        val service = LifeApplicationService()
        val initial = service.createSeedLife(
            LifeId("life-completion"),
            GregorianDate(2025, 1, 1),
        )
        val travelled = service.planTravel(initial, "Northfield")
        val expedition = service.startExpedition(
            travelled,
            "Forest route",
            ExpeditionType.SHORT_CONTAINED,
        )
        val travelCompleted = service.completeTravel(
            expedition,
            expedition.state.travelPlans.single().travelId,
        )
        val completed = service.completeExpedition(
            travelCompleted,
            travelCompleted.state.expeditions.single().expeditionId,
        )

        assertEquals(TravelStatus.COMPLETED, completed.state.travelPlans.single().status)
        assertEquals(ExpeditionStatus.RETURNED, completed.state.expeditions.single().status)
        assertEquals(50, completed.state.expeditions.single().supplies)
        assertEquals(5, completed.state.revision.value)
    }

    @Test
    fun resolvesJusticeCaseAndDisruptsConvictedOperation() {
        val service = LifeApplicationService()
        val initial = service.createSeedLife(
            LifeId("life-justice"),
            GregorianDate(2025, 1, 1),
        )
        val started = service.startCriminalOperation(
            initial,
            "Major network",
            CriminalActivityType.ROBBERY,
            CriminalRisk.SEVERE,
        )
        val committed = service.commitCriminalOperation(
            started,
            started.state.criminalOperations.single().operationId,
            10000,
        )
        val resolved = service.resolveJusticeCase(
            committed,
            committed.state.justiceCases.single().caseId,
            convicted = true,
        )

        assertEquals(JusticeCaseStatus.CONVICTED, resolved.state.justiceCases.single().status)
        assertEquals(
            CriminalOperationStatus.DISRUPTED,
            resolved.state.criminalOperations.single().status,
        )
    }
}
