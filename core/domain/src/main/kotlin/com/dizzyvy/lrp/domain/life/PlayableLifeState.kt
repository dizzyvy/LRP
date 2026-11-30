package com.dizzyvy.lrp.domain.life

import com.dizzyvy.lrp.domain.character.PlayableCharacter
import com.dizzyvy.lrp.domain.character.SocioeconomicBackground
import com.dizzyvy.lrp.domain.career.EmploymentState
import com.dizzyvy.lrp.domain.education.EducationState
import com.dizzyvy.lrp.domain.relationships.RelationshipState
import com.dizzyvy.lrp.domain.economy.LedgerState
import com.dizzyvy.lrp.domain.crime.CriminalOperation
import com.dizzyvy.lrp.domain.crime.JusticeCase
import com.dizzyvy.lrp.domain.family.FamilyGraph
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.simulation.SimulationRevision
import com.dizzyvy.lrp.domain.world.LocationReference

data class PlayableLifeState(
    val lifeId: LifeId,
    val character: PlayableCharacter,
    val family: FamilyGraph,
    val location: LocationReference,
    val socioeconomicBackground: SocioeconomicBackground,
    val revision: SimulationRevision,
    val education: EducationState,
    val employment: EmploymentState,
    val relationships: List<RelationshipState>,
    val ledger: LedgerState,
    val criminalOperations: List<CriminalOperation> = emptyList(),
    val justiceCases: List<JusticeCase> = emptyList(),
) {
    init {
        require(character.lifeId == lifeId) { "Playable character belongs to a different life." }
        require(family.lifeId == lifeId) { "Family graph belongs to a different life." }
        relationships.forEach { relationship ->
            require(relationship.lifeId == lifeId) {
                "Relationship belongs to a different life."
            }
            require(
                relationship.actorId in family.members.map { it.memberId } &&
                    relationship.targetId in family.members.map { it.memberId },
            ) {
                "Relationship must reference family members in this life."
            }
        }
        criminalOperations.forEach { operation ->
            require(operation.lifeId == lifeId) { "Criminal operation belongs to a different life." }
        }
        justiceCases.forEach { case ->
            require(case.lifeId == lifeId) { "Justice case belongs to a different life." }
        }
    }
}
