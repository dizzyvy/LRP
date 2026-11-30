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
import com.dizzyvy.lrp.simulation.life.LifeApplicationSession
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream

object PlayableLifeSnapshotCodec {
    const val SNAPSHOT_SCHEMA_VERSION = 1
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
            data.writeInt(session.timeline.size)
            session.timeline.forEach(data::writeUTF)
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
        require(snapshot.snapshotSchemaVersion == SNAPSHOT_SCHEMA_VERSION) {
            "Unsupported life snapshot schema: ${snapshot.snapshotSchemaVersion}"
        }
        val input = ByteArrayInputStream(snapshot.payload)
        val data = DataInputStream(input)
        data.use {
            require(it.readInt() == MAGIC) { "Invalid life snapshot payload." }
            require(it.readInt() == SNAPSHOT_SCHEMA_VERSION) {
                "Unsupported life snapshot payload version."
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
            val timelineSize = it.readInt()
            require(timelineSize >= 0) { "Snapshot timeline size cannot be negative." }
            val timeline = (0 until timelineSize).map { _ -> it.readUTF() }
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
            )
            require(input.available() == 0) { "Snapshot payload contains trailing data." }
            return LifeApplicationSession(state, currentDate, timeline)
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
