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
import com.dizzyvy.lrp.domain.education.QualificationId
import com.dizzyvy.lrp.domain.career.JobId
import com.dizzyvy.lrp.domain.crime.CriminalActivityType
import com.dizzyvy.lrp.domain.crime.CriminalOperation
import com.dizzyvy.lrp.domain.crime.CriminalOperationId
import com.dizzyvy.lrp.domain.crime.CriminalOperationStatus
import com.dizzyvy.lrp.domain.crime.CriminalRisk
import com.dizzyvy.lrp.domain.crime.JusticeCase
import com.dizzyvy.lrp.domain.crime.JusticeCaseId
import com.dizzyvy.lrp.domain.crime.JusticeCaseStatus
import com.dizzyvy.lrp.domain.economy.LedgerEntryId
import com.dizzyvy.lrp.domain.economy.LedgerPosting
import com.dizzyvy.lrp.domain.economy.LedgerTransaction
import com.dizzyvy.lrp.domain.economy.MonetaryAmount
import com.dizzyvy.lrp.domain.health.HealthState
import com.dizzyvy.lrp.domain.health.MortalityStatus
import com.dizzyvy.lrp.domain.travel.TravelPlan
import com.dizzyvy.lrp.domain.travel.TravelId
import com.dizzyvy.lrp.domain.travel.TravelStatus
import com.dizzyvy.lrp.domain.survival.SurvivalExpedition
import com.dizzyvy.lrp.domain.survival.ExpeditionId
import com.dizzyvy.lrp.domain.survival.ExpeditionType
import com.dizzyvy.lrp.domain.survival.ExpeditionStatus
import com.dizzyvy.lrp.domain.succession.SuccessionCandidate
import com.dizzyvy.lrp.domain.succession.SuccessionStatus
import com.dizzyvy.lrp.domain.business.Business
import com.dizzyvy.lrp.domain.business.BusinessId
import com.dizzyvy.lrp.domain.business.BusinessIndustry
import com.dizzyvy.lrp.domain.business.BusinessStatus
import com.dizzyvy.lrp.contracts.commands.CommandRequest
import com.dizzyvy.lrp.contracts.life.AdvanceLifeOutcome
import com.dizzyvy.lrp.contracts.life.AdvanceLifePayload
import com.dizzyvy.lrp.contracts.simulation.SystemCommandHandler
import com.dizzyvy.lrp.domain.identity.CommandId
import com.dizzyvy.lrp.contracts.relationships.UpdateRelationshipPayload
import com.dizzyvy.lrp.contracts.relationships.UpdateRelationshipOutcome
import com.dizzyvy.lrp.contracts.career.UpdateEducationPayload
import com.dizzyvy.lrp.contracts.career.UpdateEducationOutcome
import com.dizzyvy.lrp.contracts.career.UpdateEmploymentPayload
import com.dizzyvy.lrp.contracts.career.UpdateEmploymentOutcome
import com.dizzyvy.lrp.simulation.coordinator.CoordinatorResult
import com.dizzyvy.lrp.simulation.coordinator.SimulationCoordinator
import com.dizzyvy.lrp.contracts.random.RandomSourceState
import com.dizzyvy.lrp.simulation.scheduler.ScheduledEvent
import com.dizzyvy.lrp.simulation.random.DeterministicRandom
import com.dizzyvy.lrp.simulation.random.RandomStreamScope

data class LifeApplicationSession(
    val state: PlayableLifeState,
    val currentDate: GregorianDate,
    val timeline: List<String>,
    val randomState: RandomSourceState =
        RandomSourceState(algorithmVersion = 1, state = 0L),
    val scheduledEvents: List<ScheduledEvent<String>> = emptyList(),
)

class LifeApplicationService(
    private val annualLifeHandler:
        SystemCommandHandler<PlayableLifeState, AdvanceLifePayload, AdvanceLifeOutcome>? = null,
    private val relationshipHandler:
        SystemCommandHandler<PlayableLifeState, UpdateRelationshipPayload, UpdateRelationshipOutcome>? = null,
    private val educationHandler:
        SystemCommandHandler<PlayableLifeState, UpdateEducationPayload, UpdateEducationOutcome>? = null,
    private val employmentHandler:
        SystemCommandHandler<PlayableLifeState, UpdateEmploymentPayload, UpdateEmploymentOutcome>? = null,
) {
    private val annualCoordinators =
        mutableMapOf<LifeId, SimulationCoordinator<PlayableLifeState, AdvanceLifePayload, AdvanceLifeOutcome>>()
    private val relationshipCoordinators =
        mutableMapOf<LifeId, SimulationCoordinator<PlayableLifeState, UpdateRelationshipPayload, UpdateRelationshipOutcome>>()
    private val educationCoordinators =
        mutableMapOf<LifeId, SimulationCoordinator<PlayableLifeState, UpdateEducationPayload, UpdateEducationOutcome>>()
    private val employmentCoordinators =
        mutableMapOf<LifeId, SimulationCoordinator<PlayableLifeState, UpdateEmploymentPayload, UpdateEmploymentOutcome>>()
    fun createSeedLife(
        lifeId: LifeId,
        birthDate: GregorianDate,
        socioeconomicBackground: SocioeconomicBackground = SocioeconomicBackground.MIDDLE_CLASS,
        parentCount: Int = 2,
        siblingCount: Int = 0,
    ): LifeApplicationSession {
        require(parentCount in 1..2) { "Household parent count must be one or two." }
        require(siblingCount >= 0) { "Household sibling count cannot be negative." }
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
                    parentCount = parentCount,
                    siblingCount = siblingCount,
                ),
            ),
            location = LocationReference(CountryId("sample-country"), null),
            socioeconomicBackground = socioeconomicBackground,
            revision = SimulationRevision(1),
            education = EducationState(null, EducationStatus.NOT_ATTENDING),
            employment = EmploymentState(null, EmploymentStatus.NOT_EMPLOYED),
            relationships = emptyList(),
            ledger = LedgerState(
                mapOf(
                    AccountId("cash") to AccountBalance(AccountId("cash"), 100000),
                    AccountId("crime-funds") to AccountBalance(AccountId("crime-funds"), 0),
                    AccountId("business-cash") to AccountBalance(AccountId("business-cash"), 0),
                    AccountId("income") to AccountBalance(AccountId("income"), 0),
                ),
            ),
            health = HealthState(
                lifeId = lifeId,
                health = 70,
                mortalityStatus = MortalityStatus.ALIVE,
                conditions = emptyList(),
            ),
        )
        return LifeApplicationSession(
            state = state,
            currentDate = birthDate,
            timeline = listOf("Birth: Alex Morgan was born in Sample City."),
            randomState = DeterministicRandom.initialState(
                rootSeed = 0x4C52504C49534545L,
                scope = RandomStreamScope(
                    lifeId = lifeId,
                    rulesetVersion = "lrp-rules-v1",
                    commandOrEventId = "life-root",
                    systemKey = "simulation",
                ),
            ),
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
        val employmentLedger = if (session.state.employment.status == EmploymentStatus.EMPLOYED) {
            session.state.ledger.post(
                LedgerTransaction(
                    entryId = LedgerEntryId("employment-income-${nextDate.year}"),
                    postings = listOf(
                        LedgerPosting(AccountId("cash"), MonetaryAmount(50000)),
                        LedgerPosting(AccountId("income"), MonetaryAmount(-50000)),
                    ),
                ),
            )
        } else {
            session.state.ledger
        }
        if (annualLifeHandler != null) {
            val request = CommandRequest(
                lifeId = session.state.lifeId,
                commandId = CommandId("advance-${session.state.revision.value}-${nextDate.year}"),
                baseRevision = session.state.revision,
                payload = AdvanceLifePayload(nextDate),
            )
            val coordinator = annualCoordinators.getOrPut(session.state.lifeId) {
                SimulationCoordinator(
                    session.state.lifeId,
                    session.state,
                    session.state.revision,
                )
            }
            val result = coordinator.execute(
                request,
                annualLifeHandler,
            )
            return when (result) {
                is CoordinatorResult.Committed -> {
                    val state = coordinator.snapshot().state.copy(
                        ledger = employmentLedger,
                    )
                    session.copy(
                        state = state,
                        currentDate = result.receipt.outcome.nextDate,
                        timeline = session.timeline +
                            "Age ${nextAge.years}: A new year of life began.",
                    )
                }
                is CoordinatorResult.Rejected -> throw IllegalStateException(result.reason)
                is CoordinatorResult.Cancelled -> throw IllegalStateException(result.reason)
            }
        }
        return session.copy(
            state = session.state.copy(
                ledger = employmentLedger,
                revision = session.state.revision.next(),
            ),
            currentDate = nextDate,
            timeline = session.timeline +
                "Age ${nextAge.years}: A new year of life began.",
        )
    }

    fun updateEducation(
        session: LifeApplicationSession,
        education: EducationState,
    ): LifeApplicationSession {
        if (educationHandler != null) {
            val request = CommandRequest(
                lifeId = session.state.lifeId,
                commandId = CommandId("education-${session.state.revision.value}-${education.status.name}"),
                baseRevision = session.state.revision,
                payload = UpdateEducationPayload(education),
            )
            val coordinator = educationCoordinators.getOrPut(session.state.lifeId) {
                SimulationCoordinator(
                    session.state.lifeId,
                    session.state,
                    session.state.revision,
                )
            }
            val result = coordinator.execute(
                request,
                educationHandler,
            )
            return when (result) {
                is CoordinatorResult.Committed -> session.copy(
                    state = coordinator.snapshot().state,
                )
                is CoordinatorResult.Rejected -> throw IllegalArgumentException(result.reason)
                is CoordinatorResult.Cancelled -> throw IllegalArgumentException(result.reason)
            }
        }
        return session.copy(
            state = session.state.copy(
                education = education,
                revision = session.state.revision.next(),
            ),
        )
    }

    fun updateEmployment(
        session: LifeApplicationSession,
        employment: EmploymentState,
    ): LifeApplicationSession {
        if (employmentHandler != null) {
            val request = CommandRequest(
                lifeId = session.state.lifeId,
                commandId = CommandId("employment-${session.state.revision.value}-${employment.status.name}"),
                baseRevision = session.state.revision,
                payload = UpdateEmploymentPayload(employment),
            )
            val coordinator = employmentCoordinators.getOrPut(session.state.lifeId) {
                SimulationCoordinator(
                    session.state.lifeId,
                    session.state,
                    session.state.revision,
                )
            }
            val result = coordinator.execute(
                request,
                employmentHandler,
            )
            return when (result) {
                is CoordinatorResult.Committed -> session.copy(
                    state = coordinator.snapshot().state,
                )
                is CoordinatorResult.Rejected -> throw IllegalArgumentException(result.reason)
                is CoordinatorResult.Cancelled -> throw IllegalArgumentException(result.reason)
            }
        }
        return session.copy(
            state = session.state.copy(
                employment = employment,
                revision = session.state.revision.next(),
            ),
        )
    }

    fun updateIdentity(
        session: LifeApplicationSession,
        fullName: String,
        birthplace: String,
        nationality: String,
        citizenship: String,
        sex: String,
        familyOrigins: String,
        culturalBackground: String,
    ): LifeApplicationSession {
        require(fullName.isNotBlank()) { "Character full name cannot be blank." }
        require(birthplace.isNotBlank()) { "Birthplace cannot be blank." }
        require(nationality.isNotBlank()) { "Nationality cannot be blank." }
        require(citizenship.isNotBlank()) { "Citizenship cannot be blank." }
        require(sex.isNotBlank()) { "Sex field cannot be blank." }
        require(familyOrigins.isNotBlank()) { "Family origins cannot be blank." }
        require(culturalBackground.isNotBlank()) { "Cultural background cannot be blank." }
        val identity = session.state.character.identity.copy(
            fullName = fullName,
            birthplace = birthplace,
            nationality = nationality,
            citizenship = citizenship,
            sex = sex,
            familyOrigins = familyOrigins,
            culturalBackground = culturalBackground,
        )
        val family = session.state.family.copy(
            members = session.state.family.members.map { member ->
                if (member.memberId == FamilyMemberId("playable")) {
                    member.copy(identity = member.identity.copy(
                        fullName = fullName,
                        birthplace = birthplace,
                        nationality = nationality,
                        citizenship = citizenship,
                        sex = sex,
                        familyOrigins = familyOrigins,
                        culturalBackground = culturalBackground,
                    ))
                } else {
                    member
                }
            },
        )
        return session.copy(
            state = session.state.copy(
                character = session.state.character.copy(identity = identity),
                family = family,
                revision = session.state.revision.next(),
            ),
            timeline = session.timeline +
                "Identity: $fullName was born in $birthplace.",
        )
    }

    fun updateRelationshipDimension(
        session: LifeApplicationSession,
        actorId: FamilyMemberId,
        targetId: FamilyMemberId,
        dimension: RelationshipDimension,
        value: RelationshipValue,
    ): LifeApplicationSession {
        if (relationshipHandler != null) {
            val request = CommandRequest(
                lifeId = session.state.lifeId,
                commandId = CommandId(
                    "relationship-${session.state.revision.value}-${actorId.value}-${targetId.value}-${dimension.name}",
                ),
                baseRevision = session.state.revision,
                payload = UpdateRelationshipPayload(actorId, targetId, dimension, value),
            )
            val coordinator = relationshipCoordinators.getOrPut(session.state.lifeId) {
                SimulationCoordinator(
                    session.state.lifeId,
                    session.state,
                    session.state.revision,
                )
            }
            val result = coordinator.execute(
                request,
                relationshipHandler,
            )
            return when (result) {
                is CoordinatorResult.Committed -> session.copy(
                    state = coordinator.snapshot().state,
                )
                is CoordinatorResult.Rejected -> throw IllegalArgumentException(result.reason)
                is CoordinatorResult.Cancelled -> throw IllegalArgumentException(result.reason)
            }
        }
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

    fun startCriminalOperation(
        session: LifeApplicationSession,
        name: String,
        activity: CriminalActivityType,
        risk: CriminalRisk,
    ): LifeApplicationSession {
        require(name.isNotBlank()) { "Criminal operation name cannot be blank." }
        val operationId = CriminalOperationId(
            "${session.state.lifeId.value}-crime-${session.state.criminalOperations.size + 1}",
        )
        val operation = CriminalOperation(
            lifeId = session.state.lifeId,
            operationId = operationId,
            organizationId = null,
            name = name,
            activity = activity,
            risk = risk,
            status = CriminalOperationStatus.PLANNING,
            heat = 0,
        )
        val updated = session.state.copy(
            criminalOperations = session.state.criminalOperations + operation,
            revision = session.state.revision.next(),
        )
        return session.copy(
            state = updated,
            timeline = session.timeline +
                "Crime: $name began planning ${activity.name.lowercase().replace('_', ' ')}.",
        )
    }

    fun commitCriminalOperation(
        session: LifeApplicationSession,
        operationId: CriminalOperationId,
        proceedsMinorUnits: Long,
    ): LifeApplicationSession {
        require(proceedsMinorUnits >= 0) { "Criminal proceeds cannot be negative." }
        val operation = session.state.criminalOperations.singleOrNull {
            it.operationId == operationId
        } ?: throw IllegalArgumentException("Criminal operation not found.")
        val heatGain = when (operation.risk) {
            CriminalRisk.LOW -> 12
            CriminalRisk.MODERATE -> 25
            CriminalRisk.HIGH -> 40
            CriminalRisk.SEVERE -> 65
        }
        val updatedOperation = operation.copy(
            status = CriminalOperationStatus.ACTIVE,
            heat = (operation.heat + heatGain).coerceAtMost(100),
        )
        val operations = session.state.criminalOperations
            .filterNot { it.operationId == operationId } + updatedOperation
        val ledger = if (proceedsMinorUnits == 0L) {
            session.state.ledger
        } else {
            session.state.ledger.post(
                LedgerTransaction(
                    entryId = LedgerEntryId("crime-${operationId.value}-proceeds"),
                    postings = listOf(
                        LedgerPosting(AccountId("cash"), MonetaryAmount(proceedsMinorUnits)),
                        LedgerPosting(AccountId("crime-funds"), MonetaryAmount(-proceedsMinorUnits)),
                    ),
                ),
            )
        }
        val justiceCases = if (updatedOperation.heat >= 50) {
            val existing = session.state.justiceCases.any { it.operationId == operationId }
            if (existing) {
                session.state.justiceCases
            } else {
                session.state.justiceCases + JusticeCase(
                    lifeId = session.state.lifeId,
                    caseId = JusticeCaseId("${session.state.lifeId.value}-case-${session.state.justiceCases.size + 1}"),
                    operationId = operationId,
                    status = JusticeCaseStatus.UNDER_INVESTIGATION,
                    evidence = updatedOperation.heat,
                )
            }
        } else {
            session.state.justiceCases
        }
        return session.copy(
            state = session.state.copy(
                criminalOperations = operations,
                justiceCases = justiceCases,
                ledger = ledger,
                revision = session.state.revision.next(),
            ),
            timeline = session.timeline +
                "Crime: ${operation.name} became active with heat ${updatedOperation.heat}.",
        )
    }

    fun planTravel(
        session: LifeApplicationSession,
        destination: String,
    ): LifeApplicationSession {
        require(destination.isNotBlank()) { "Travel destination cannot be blank." }
        val plan = TravelPlan(
            lifeId = session.state.lifeId,
            travelId = TravelId("${session.state.lifeId.value}-travel-${session.state.travelPlans.size + 1}"),
            destination = destination,
            status = TravelStatus.PLANNED,
        )
        return session.copy(
            state = session.state.copy(
                travelPlans = session.state.travelPlans + plan,
                revision = session.state.revision.next(),
            ),
            timeline = session.timeline + "Travel: planned a trip to $destination.",
        )
    }

    fun startExpedition(
        session: LifeApplicationSession,
        name: String,
        type: ExpeditionType,
    ): LifeApplicationSession {
        require(name.isNotBlank()) { "Expedition name cannot be blank." }
        val expedition = SurvivalExpedition(
            lifeId = session.state.lifeId,
            expeditionId = ExpeditionId("${session.state.lifeId.value}-expedition-${session.state.expeditions.size + 1}"),
            name = name,
            type = type,
            status = ExpeditionStatus.PLANNING,
            supplies = 100,
        )
        return session.copy(
            state = session.state.copy(
                expeditions = session.state.expeditions + expedition,
                revision = session.state.revision.next(),
            ),
            timeline = session.timeline + "Survival: $name expedition entered planning.",
        )
    }

    fun selectSuccessor(
        session: LifeApplicationSession,
        memberId: FamilyMemberId,
    ): LifeApplicationSession {
        require(session.state.family.members.any { it.memberId == memberId }) {
            "Successor must be a member of this life."
        }
        val candidate = SuccessionCandidate(
            lifeId = session.state.lifeId,
            memberId = memberId,
            status = SuccessionStatus.SELECTED,
        )
        val candidates = session.state.successionCandidates
            .filterNot { it.memberId == memberId } + candidate
        return session.copy(
            state = session.state.copy(
                successionCandidates = candidates,
                revision = session.state.revision.next(),
            ),
            timeline = session.timeline + "Succession: a family member was selected as successor.",
        )
    }

    fun completeTravel(
        session: LifeApplicationSession,
        travelId: TravelId,
    ): LifeApplicationSession {
        val plan = session.state.travelPlans.singleOrNull { it.travelId == travelId }
            ?: throw IllegalArgumentException("Travel plan not found.")
        val updated = plan.copy(status = TravelStatus.COMPLETED)
        val plans = session.state.travelPlans
            .filterNot { it.travelId == travelId } + updated
        return session.copy(
            state = session.state.copy(
                travelPlans = plans,
                revision = session.state.revision.next(),
            ),
            timeline = session.timeline +
                "Travel: completed the journey to ${plan.destination}.",
        )
    }

    fun completeExpedition(
        session: LifeApplicationSession,
        expeditionId: ExpeditionId,
    ): LifeApplicationSession {
        val expedition = session.state.expeditions.singleOrNull {
            it.expeditionId == expeditionId
        } ?: throw IllegalArgumentException("Expedition not found.")
        val updated = expedition.copy(
            status = ExpeditionStatus.RETURNED,
            supplies = expedition.supplies / 2,
        )
        val expeditions = session.state.expeditions
            .filterNot { it.expeditionId == expeditionId } + updated
        return session.copy(
            state = session.state.copy(
                expeditions = expeditions,
                revision = session.state.revision.next(),
            ),
            timeline = session.timeline +
                "Survival: ${expedition.name} returned safely.",
        )
    }

    fun resolveJusticeCase(
        session: LifeApplicationSession,
        caseId: JusticeCaseId,
        convicted: Boolean,
    ): LifeApplicationSession {
        val case = session.state.justiceCases.singleOrNull { it.caseId == caseId }
            ?: throw IllegalArgumentException("Justice case not found.")
        val updated = case.copy(
            status =
                if (convicted) JusticeCaseStatus.CONVICTED
                else JusticeCaseStatus.ACQUITTED,
        )
        val cases = session.state.justiceCases
            .filterNot { it.caseId == caseId } + updated
        val operations = if (convicted) {
            val operationId = case.operationId
            session.state.criminalOperations.map { operation ->
                if (operation.operationId == operationId) {
                    operation.copy(status = CriminalOperationStatus.DISRUPTED)
                } else {
                    operation
                }
            }
        } else {
            session.state.criminalOperations
        }
        return session.copy(
            state = session.state.copy(
                justiceCases = cases,
                criminalOperations = operations,
                revision = session.state.revision.next(),
            ),
            timeline = session.timeline +
                "Justice: case resolved as ${if (convicted) "convicted" else "acquitted"}.",
        )
    }

    fun startBusiness(
        session: LifeApplicationSession,
        name: String,
        industry: BusinessIndustry,
    ): LifeApplicationSession {
        require(name.isNotBlank()) { "Business name cannot be blank." }
        val business = Business(
            lifeId = session.state.lifeId,
            businessId = BusinessId("${session.state.lifeId.value}-business-${session.state.businesses.size + 1}"),
            name = name,
            industry = industry,
            status = BusinessStatus.PLANNING,
            employees = 0,
            revenueMinorUnits = 0,
            expensesMinorUnits = 0,
        )
        return session.copy(
            state = session.state.copy(
                businesses = session.state.businesses + business,
                revision = session.state.revision.next(),
            ),
            timeline = session.timeline + "Business: $name entered planning.",
        )
    }

    fun operateBusiness(
        session: LifeApplicationSession,
        businessId: BusinessId,
        revenueMinorUnits: Long,
        expensesMinorUnits: Long,
    ): LifeApplicationSession {
        require(revenueMinorUnits >= 0) { "Business revenue cannot be negative." }
        require(expensesMinorUnits >= 0) { "Business expenses cannot be negative." }
        val business = session.state.businesses.singleOrNull { it.businessId == businessId }
            ?: throw IllegalArgumentException("Business not found.")
        val profit = revenueMinorUnits - expensesMinorUnits
        val updated = business.copy(
            status = if (profit >= 0) BusinessStatus.OPERATING else BusinessStatus.STRUGGLING,
            employees = business.employees.coerceAtLeast(1),
            revenueMinorUnits = business.revenueMinorUnits + revenueMinorUnits,
            expensesMinorUnits = business.expensesMinorUnits + expensesMinorUnits,
        )
        val businesses = session.state.businesses
            .filterNot { it.businessId == businessId } + updated
        val ledger = if (profit == 0L) {
            session.state.ledger
        } else {
            session.state.ledger.post(
                LedgerTransaction(
                    entryId = LedgerEntryId("business-${businessId.value}-operation"),
                    postings = listOf(
                        LedgerPosting(AccountId("business-cash"), MonetaryAmount(profit)),
                        LedgerPosting(AccountId("cash"), MonetaryAmount(-profit)),
                    ),
                ),
            )
        }
        return session.copy(
            state = session.state.copy(
                businesses = businesses,
                ledger = ledger,
                revision = session.state.revision.next(),
            ),
            timeline = session.timeline +
                "Business: ${business.name} recorded ${if (profit >= 0) "profit" else "loss"}.",
        )
    }
}
