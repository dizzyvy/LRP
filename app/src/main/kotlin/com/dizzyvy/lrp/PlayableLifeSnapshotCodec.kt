package com.dizzyvy.lrp

import com.dizzyvy.lrp.contracts.persistence.LifeSnapshot
import com.dizzyvy.lrp.domain.attributes.AttributeValue
import com.dizzyvy.lrp.domain.attributes.CharacterAttributes
import com.dizzyvy.lrp.domain.character.CharacterIdentity
import com.dizzyvy.lrp.domain.character.PlayableCharacter
import com.dizzyvy.lrp.domain.character.SocioeconomicBackground
import com.dizzyvy.lrp.domain.career.EmploymentState
import com.dizzyvy.lrp.domain.career.EmploymentStatus
import com.dizzyvy.lrp.domain.career.JobId
import com.dizzyvy.lrp.domain.education.EducationState
import com.dizzyvy.lrp.domain.education.EducationStatus
import com.dizzyvy.lrp.domain.education.QualificationId
import com.dizzyvy.lrp.domain.family.FamilyGraph
import com.dizzyvy.lrp.domain.family.FamilyEdge
import com.dizzyvy.lrp.domain.family.FamilyEdgeKind
import com.dizzyvy.lrp.domain.family.FamilyMember
import com.dizzyvy.lrp.domain.economy.AccountBalance
import com.dizzyvy.lrp.domain.economy.AccountId
import com.dizzyvy.lrp.domain.economy.LedgerState
import com.dizzyvy.lrp.domain.identity.FamilyMemberId
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.life.PlayableLifeState
import com.dizzyvy.lrp.domain.relationships.RelationshipDimension
import com.dizzyvy.lrp.domain.relationships.RelationshipState
import com.dizzyvy.lrp.domain.relationships.RelationshipValue
import com.dizzyvy.lrp.domain.simulation.SimulationRevision
import com.dizzyvy.lrp.domain.time.GregorianDate
import com.dizzyvy.lrp.domain.world.CityId
import com.dizzyvy.lrp.domain.world.CountryId
import com.dizzyvy.lrp.domain.world.LocationReference
import com.dizzyvy.lrp.domain.crime.CriminalActivityType
import com.dizzyvy.lrp.domain.crime.CriminalOperation
import com.dizzyvy.lrp.domain.crime.CriminalOperationId
import com.dizzyvy.lrp.domain.crime.CriminalOperationStatus
import com.dizzyvy.lrp.domain.crime.CriminalRisk
import com.dizzyvy.lrp.domain.crime.CriminalOrganizationId
import com.dizzyvy.lrp.domain.crime.JusticeCase
import com.dizzyvy.lrp.domain.crime.JusticeCaseId
import com.dizzyvy.lrp.domain.crime.JusticeCaseStatus
import com.dizzyvy.lrp.domain.health.HealthCondition
import com.dizzyvy.lrp.domain.health.HealthConditionId
import com.dizzyvy.lrp.domain.health.HealthState
import com.dizzyvy.lrp.domain.health.MortalityStatus
import com.dizzyvy.lrp.domain.travel.TravelPlan
import com.dizzyvy.lrp.domain.travel.TravelId
import com.dizzyvy.lrp.domain.travel.TravelStatus
import com.dizzyvy.lrp.domain.travel.RelocationPlan
import com.dizzyvy.lrp.domain.travel.RelocationStatus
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
import com.dizzyvy.lrp.simulation.life.LifeApplicationSession
import com.dizzyvy.lrp.contracts.random.RandomSourceState
import com.dizzyvy.lrp.simulation.scheduler.ScheduledEvent
import com.dizzyvy.lrp.simulation.time.SimulationInstant
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream

object PlayableLifeSnapshotCodec {
    const val SNAPSHOT_SCHEMA_VERSION = 5
    const val RULESET_VERSION = "lrp-rules-v1"
    const val CONTENT_SET_VERSION = "lrp-content-v0"
    private const val MAGIC = 0x4C525048

    fun encode(session: LifeApplicationSession): LifeSnapshot {
        val output = ByteArrayOutputStream()
        DataOutputStream(output).use { data ->
            data.writeInt(MAGIC)
            data.writeInt(SNAPSHOT_SCHEMA_VERSION)
            data.writeUTF(session.state.lifeId.value)
            data.writeLong(session.state.revision.value)
            writeDate(data, session.state.character.identity.dateOfBirth)
            writeDate(data, session.currentDate)
            data.writeUTF(session.state.character.identity.fullName)
            data.writeUTF(session.state.character.identity.birthplace)
            data.writeUTF(session.state.character.identity.nationality)
            data.writeUTF(session.state.character.identity.citizenship)
            data.writeUTF(session.state.character.identity.sex)
            data.writeUTF(session.state.character.identity.familyOrigins)
            data.writeUTF(session.state.character.identity.culturalBackground)
            val attributes = session.state.character.attributes
            data.writeInt(attributes.health.value)
            data.writeInt(attributes.fitness.value)
            data.writeInt(attributes.appearance.value)
            data.writeInt(attributes.intelligence.value)
            data.writeInt(attributes.happiness.value)
            data.writeInt(attributes.charisma.value)
            data.writeInt(attributes.reputation.value)
            data.writeUTF(session.state.socioeconomicBackground.name)
            data.writeUTF(session.state.education.status.name)
            data.writeBoolean(session.state.education.qualificationId != null)
            session.state.education.qualificationId?.let { data.writeUTF(it.value) }
            data.writeUTF(session.state.employment.status.name)
            data.writeBoolean(session.state.employment.jobId != null)
            session.state.employment.jobId?.let { data.writeUTF(it.value) }
            data.writeInt(session.state.family.members.size)
            session.state.family.members.forEach { member ->
                data.writeUTF(member.memberId.value)
                data.writeUTF(member.identity.fullName)
                writeDate(data, member.identity.dateOfBirth)
                data.writeUTF(member.identity.birthplace)
                data.writeUTF(member.identity.nationality)
                data.writeUTF(member.identity.citizenship)
                data.writeUTF(member.identity.sex)
                data.writeUTF(member.identity.familyOrigins)
                data.writeUTF(member.identity.culturalBackground)
                data.writeInt(member.attributes.health.value)
                data.writeInt(member.attributes.fitness.value)
                data.writeInt(member.attributes.appearance.value)
                data.writeInt(member.attributes.intelligence.value)
                data.writeInt(member.attributes.happiness.value)
                data.writeInt(member.attributes.charisma.value)
                data.writeInt(member.attributes.reputation.value)
            }
            data.writeInt(session.state.family.edges.size)
            session.state.family.edges.forEach { edge ->
                data.writeUTF(edge.fromMemberId.value)
                data.writeUTF(edge.toMemberId.value)
                data.writeUTF(edge.kind.name)
            }
            data.writeInt(session.state.relationships.size)
            session.state.relationships.forEach { relationship ->
                data.writeUTF(relationship.actorId.value)
                data.writeUTF(relationship.targetId.value)
                data.writeInt(relationship.values.size)
                relationship.values.forEach { (dimension, value) ->
                    data.writeUTF(dimension.name)
                    data.writeInt(value.value)
                }
            }
            data.writeInt(session.state.ledger.balances.size)
            session.state.ledger.balances.values.forEach { balance ->
                data.writeUTF(balance.accountId.value)
                data.writeLong(balance.balanceMinorUnits)
            }
            data.writeUTF(session.state.location.countryId.value)
            data.writeBoolean(session.state.location.cityId != null)
            session.state.location.cityId?.let { data.writeUTF(it.value) }
            data.writeInt(session.state.criminalOperations.size)
            session.state.criminalOperations.forEach { operation ->
                data.writeUTF(operation.operationId.value)
                data.writeBoolean(operation.organizationId != null)
                operation.organizationId?.let { data.writeUTF(it.value) }
                data.writeUTF(operation.name)
                data.writeUTF(operation.activity.name)
                data.writeUTF(operation.risk.name)
                data.writeUTF(operation.status.name)
                data.writeInt(operation.heat)
            }
            data.writeInt(session.state.justiceCases.size)
            session.state.justiceCases.forEach { case ->
                data.writeUTF(case.caseId.value)
                data.writeBoolean(case.operationId != null)
                case.operationId?.let { data.writeUTF(it.value) }
                data.writeUTF(case.status.name)
                data.writeInt(case.evidence)
            }
            data.writeBoolean(session.state.health != null)
            session.state.health?.let { health ->
                data.writeInt(health.health)
                data.writeUTF(health.mortalityStatus.name)
                data.writeInt(health.conditions.size)
                health.conditions.forEach { condition ->
                    data.writeUTF(condition.conditionId.value)
                    data.writeUTF(condition.name)
                    data.writeInt(condition.severity)
                    data.writeBoolean(condition.active)
                }
            }
            data.writeInt(session.state.travelPlans.size)
            session.state.travelPlans.forEach { plan ->
                data.writeUTF(plan.travelId.value)
                data.writeUTF(plan.destination)
                data.writeUTF(plan.status.name)
            }
            data.writeInt(session.state.relocations.size)
            session.state.relocations.forEach { plan ->
                data.writeUTF(plan.travelId.value)
                data.writeUTF(plan.destination)
                data.writeUTF(plan.status.name)
            }
            data.writeInt(session.state.expeditions.size)
            session.state.expeditions.forEach { expedition ->
                data.writeUTF(expedition.expeditionId.value)
                data.writeUTF(expedition.name)
                data.writeUTF(expedition.type.name)
                data.writeUTF(expedition.status.name)
                data.writeInt(expedition.supplies)
            }
            data.writeInt(session.state.successionCandidates.size)
            session.state.successionCandidates.forEach { candidate ->
                data.writeUTF(candidate.memberId.value)
                data.writeUTF(candidate.status.name)
            }
            data.writeInt(session.state.businesses.size)
            session.state.businesses.forEach { business ->
                data.writeUTF(business.businessId.value)
                data.writeUTF(business.name)
                data.writeUTF(business.industry.name)
                data.writeUTF(business.status.name)
                data.writeInt(business.employees)
                data.writeLong(business.revenueMinorUnits)
                data.writeLong(business.expensesMinorUnits)
            }
            data.writeInt(session.timeline.size)
            session.timeline.forEach(data::writeUTF)
            data.writeInt(session.randomState.algorithmVersion)
            data.writeLong(session.randomState.state)
            data.writeInt(session.scheduledEvents.size)
            session.scheduledEvents.forEach { event ->
                data.writeUTF(event.scheduleId)
                data.writeUTF(event.ownerId)
                writeDate(data, event.dueInstant.date)
                data.writeLong(event.dueInstant.sequence)
                data.writeInt(event.priorityClass)
                data.writeInt(event.systemPhase)
                data.writeUTF(event.sequenceId)
                data.writeUTF(event.payload)
            }
        }
        return LifeSnapshot(
            lifeId = session.state.lifeId,
            revision = session.state.revision,
            snapshotSchemaVersion = SNAPSHOT_SCHEMA_VERSION,
            rulesetVersion = RULESET_VERSION,
            contentSetVersion = CONTENT_SET_VERSION,
            payload = output.toByteArray(),
        )
    }

    fun decode(snapshot: LifeSnapshot): LifeApplicationSession {
        require(snapshot.snapshotSchemaVersion in 1..SNAPSHOT_SCHEMA_VERSION) {
            "Unsupported life snapshot schema: ${snapshot.snapshotSchemaVersion}"
        }
        val input = ByteArrayInputStream(snapshot.payload)
        val data = DataInputStream(input)
        data.use {
            require(it.readInt() == MAGIC) { "Invalid life snapshot payload." }
            val payloadSchemaVersion = it.readInt()
            require(payloadSchemaVersion in 1..SNAPSHOT_SCHEMA_VERSION) {
                "Unsupported life snapshot payload version."
            }
            require(payloadSchemaVersion == snapshot.snapshotSchemaVersion) {
                "Snapshot schema metadata does not match payload."
            }
            val lifeId = LifeId(it.readUTF())
            require(lifeId == snapshot.lifeId) { "Snapshot life ID does not match payload." }
            val revision = SimulationRevision(it.readLong())
            require(revision == snapshot.revision) {
                "Snapshot revision does not match payload."
            }
            val birthDate = readDate(it)
            val currentDate = readDate(it)
            val identity = CharacterIdentity(
                fullName = it.readUTF(),
                dateOfBirth = birthDate,
                birthplace = it.readUTF(),
                nationality = it.readUTF(),
                citizenship = it.readUTF(),
                sex = it.readUTF(),
                familyOrigins = it.readUTF(),
                culturalBackground = it.readUTF(),
            )
            val attributes = CharacterAttributes(
                health = AttributeValue(it.readInt()),
                fitness = AttributeValue(it.readInt()),
                appearance = AttributeValue(it.readInt()),
                intelligence = AttributeValue(it.readInt()),
                happiness = AttributeValue(it.readInt()),
                charisma = AttributeValue(it.readInt()),
                reputation = AttributeValue(it.readInt()),
            )
            val background = SocioeconomicBackground.valueOf(it.readUTF())
            val educationStatus = EducationStatus.valueOf(it.readUTF())
            val educationQualification = if (it.readBoolean()) {
                QualificationId(it.readUTF())
            } else {
                null
            }
            val education = EducationState(educationQualification, educationStatus)
            val employmentStatus = EmploymentStatus.valueOf(it.readUTF())
            val employmentJob = if (it.readBoolean()) {
                JobId(it.readUTF())
            } else {
                null
            }
            val employment = EmploymentState(employmentJob, employmentStatus)
            val familyMemberCount = it.readInt()
            require(familyMemberCount >= 0) { "Snapshot family member count cannot be negative." }
            val familyMembers = (0 until familyMemberCount).map { _ ->
                val memberId = FamilyMemberId(it.readUTF())
                val memberIdentity = CharacterIdentity(
                    fullName = it.readUTF(),
                    dateOfBirth = readDate(it),
                    birthplace = it.readUTF(),
                    nationality = it.readUTF(),
                    citizenship = it.readUTF(),
                    sex = it.readUTF(),
                    familyOrigins = it.readUTF(),
                    culturalBackground = it.readUTF(),
                )
                val memberAttributes = CharacterAttributes(
                    health = AttributeValue(it.readInt()),
                    fitness = AttributeValue(it.readInt()),
                    appearance = AttributeValue(it.readInt()),
                    intelligence = AttributeValue(it.readInt()),
                    happiness = AttributeValue(it.readInt()),
                    charisma = AttributeValue(it.readInt()),
                    reputation = AttributeValue(it.readInt()),
                )
                FamilyMember(memberId, memberIdentity, memberAttributes)
            }
            val familyEdgeCount = it.readInt()
            require(familyEdgeCount >= 0) { "Snapshot family edge count cannot be negative." }
            val familyEdges = (0 until familyEdgeCount).map { _ ->
                FamilyEdge(
                    FamilyMemberId(it.readUTF()),
                    FamilyMemberId(it.readUTF()),
                    FamilyEdgeKind.valueOf(it.readUTF()),
                )
            }
            val family = FamilyGraph(lifeId, familyMembers, familyEdges)
            val relationshipCount = it.readInt()
            require(relationshipCount >= 0) { "Snapshot relationship count cannot be negative." }
            val relationships = (0 until relationshipCount).map { _ ->
                val actorId = FamilyMemberId(it.readUTF())
                val targetId = FamilyMemberId(it.readUTF())
                val dimensionCount = it.readInt()
                require(dimensionCount >= 0) { "Snapshot relationship value count cannot be negative." }
                val values = (0 until dimensionCount).associate { _ ->
                    RelationshipDimension.valueOf(it.readUTF()) to
                        RelationshipValue(it.readInt())
                }
                RelationshipState(lifeId, actorId, targetId, values)
            }
            val accountCount = it.readInt()
            require(accountCount >= 0) { "Snapshot ledger account count cannot be negative." }
            val balances = (0 until accountCount).associate { _ ->
                val accountId = AccountId(it.readUTF())
                val balance = AccountBalance(accountId, it.readLong())
                accountId to balance
            }
            val ledger = LedgerState(balances)
            val countryId = CountryId(it.readUTF())
            val cityId = if (it.readBoolean()) CityId(it.readUTF()) else null
            val criminalOperations = if (payloadSchemaVersion >= 2) {
                val operationCount = it.readInt()
                require(operationCount >= 0) { "Snapshot criminal operation count cannot be negative." }
                (0 until operationCount).map { _ ->
                    val operationId = CriminalOperationId(it.readUTF())
                    val organizationId = if (it.readBoolean()) {
                        CriminalOrganizationId(it.readUTF())
                    } else {
                        null
                    }
                    CriminalOperation(
                        lifeId = lifeId,
                        operationId = operationId,
                        organizationId = organizationId,
                        name = it.readUTF(),
                        activity = CriminalActivityType.valueOf(it.readUTF()),
                        risk = CriminalRisk.valueOf(it.readUTF()),
                        status = CriminalOperationStatus.valueOf(it.readUTF()),
                        heat = it.readInt(),
                    )
                }
            } else {
                emptyList()
            }
            val justiceCases = if (payloadSchemaVersion >= 2) {
                val caseCount = it.readInt()
                require(caseCount >= 0) { "Snapshot justice case count cannot be negative." }
                (0 until caseCount).map { _ ->
                    val caseId = JusticeCaseId(it.readUTF())
                    val operationId = if (it.readBoolean()) {
                        CriminalOperationId(it.readUTF())
                    } else {
                        null
                    }
                    JusticeCase(
                        lifeId = lifeId,
                        caseId = caseId,
                        operationId = operationId,
                        status = JusticeCaseStatus.valueOf(it.readUTF()),
                        evidence = it.readInt(),
                    )
                }
            } else {
                emptyList()
            }
            val health = if (payloadSchemaVersion >= 3) {
                if (it.readBoolean()) {
                    val healthValue = it.readInt()
                    val mortalityStatus = MortalityStatus.valueOf(it.readUTF())
                    val conditionCount = it.readInt()
                    require(conditionCount >= 0) { "Snapshot health condition count cannot be negative." }
                    val conditions = (0 until conditionCount).map { _ ->
                        HealthCondition(
                            lifeId = lifeId,
                            conditionId = HealthConditionId(it.readUTF()),
                            name = it.readUTF(),
                            severity = it.readInt(),
                            active = it.readBoolean(),
                        )
                    }
                    HealthState(lifeId, healthValue, mortalityStatus, conditions)
                } else {
                    null
                }
            } else {
                null
            }
            val travelPlans = if (payloadSchemaVersion >= 3) {
                val count = it.readInt()
                require(count >= 0) { "Snapshot travel plan count cannot be negative." }
                (0 until count).map { _ ->
                    TravelPlan(
                        lifeId,
                        TravelId(it.readUTF()),
                        it.readUTF(),
                        TravelStatus.valueOf(it.readUTF()),
                    )
                }
            } else {
                emptyList()
            }
            val relocations = if (payloadSchemaVersion >= 3) {
                val count = it.readInt()
                require(count >= 0) { "Snapshot relocation plan count cannot be negative." }
                (0 until count).map { _ ->
                    RelocationPlan(
                        lifeId,
                        TravelId(it.readUTF()),
                        it.readUTF(),
                        RelocationStatus.valueOf(it.readUTF()),
                    )
                }
            } else {
                emptyList()
            }
            val expeditions = if (payloadSchemaVersion >= 3) {
                val count = it.readInt()
                require(count >= 0) { "Snapshot expedition count cannot be negative." }
                (0 until count).map { _ ->
                    SurvivalExpedition(
                        lifeId,
                        ExpeditionId(it.readUTF()),
                        it.readUTF(),
                        ExpeditionType.valueOf(it.readUTF()),
                        ExpeditionStatus.valueOf(it.readUTF()),
                        it.readInt(),
                    )
                }
            } else {
                emptyList()
            }
            val successionCandidates = if (payloadSchemaVersion >= 3) {
                val count = it.readInt()
                require(count >= 0) { "Snapshot succession candidate count cannot be negative." }
                (0 until count).map { _ ->
                    SuccessionCandidate(
                        lifeId,
                        FamilyMemberId(it.readUTF()),
                        SuccessionStatus.valueOf(it.readUTF()),
                    )
                }
            } else {
                emptyList()
            }
            val businesses = if (payloadSchemaVersion >= 4) {
                val count = it.readInt()
                require(count >= 0) { "Snapshot business count cannot be negative." }
                (0 until count).map { _ ->
                    Business(
                        lifeId = lifeId,
                        businessId = BusinessId(it.readUTF()),
                        name = it.readUTF(),
                        industry = BusinessIndustry.valueOf(it.readUTF()),
                        status = BusinessStatus.valueOf(it.readUTF()),
                        employees = it.readInt(),
                        revenueMinorUnits = it.readLong(),
                        expensesMinorUnits = it.readLong(),
                    )
                }
            } else {
                emptyList()
            }
            val timelineSize = it.readInt()
            require(timelineSize >= 0) { "Snapshot timeline size cannot be negative." }
            val timeline = (0 until timelineSize).map { _ -> it.readUTF() }
            val stream = it
            val randomState =
                if (payloadSchemaVersion >= 5) {
                    RandomSourceState(
                        algorithmVersion = stream.readInt(),
                        state = stream.readLong(),
                    )
                } else {
                    RandomSourceState(algorithmVersion = 1, state = 0L)
                }
            val scheduledEvents =
                if (payloadSchemaVersion >= 5) {
                    val scheduleSize = stream.readInt()
                    require(scheduleSize >= 0) { "Snapshot schedule size cannot be negative." }
                    (0 until scheduleSize).map { _ ->
                        ScheduledEvent(
                            scheduleId = stream.readUTF(),
                            ownerId = stream.readUTF(),
                            dueInstant = SimulationInstant(
                                date = readDate(stream),
                                sequence = stream.readLong(),
                            ),
                            priorityClass = stream.readInt(),
                            systemPhase = stream.readInt(),
                            sequenceId = stream.readUTF(),
                            payload = stream.readUTF(),
                        )
                    }
                } else {
                    emptyList()
                }
            val state = PlayableLifeState(
                lifeId = lifeId,
                character = PlayableCharacter(lifeId, identity, attributes),
                family = family,
                location = LocationReference(countryId, cityId),
                socioeconomicBackground = background,
                revision = revision,
                education = education,
                employment = employment,
                relationships = relationships,
                ledger = ledger,
                criminalOperations = criminalOperations,
                justiceCases = justiceCases,
                health = health,
                travelPlans = travelPlans,
                relocations = relocations,
                expeditions = expeditions,
                successionCandidates = successionCandidates,
                businesses = businesses,
            )
            require(input.available() == 0) { "Snapshot payload contains trailing data." }
            return LifeApplicationSession(
                state = state,
                currentDate = currentDate,
                timeline = timeline,
                randomState = randomState,
                scheduledEvents = scheduledEvents,
            )
        }
    }

    private fun writeDate(data: DataOutputStream, date: GregorianDate) {
        data.writeInt(date.year)
        data.writeInt(date.month)
        data.writeInt(date.day)
    }

    private fun readDate(data: DataInputStream): GregorianDate =
        GregorianDate(data.readInt(), data.readInt(), data.readInt())
}
