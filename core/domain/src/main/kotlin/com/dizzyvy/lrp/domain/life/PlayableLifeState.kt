package com.dizzyvy.lrp.domain.life

import com.dizzyvy.lrp.domain.character.PlayableCharacter
import com.dizzyvy.lrp.domain.character.SocioeconomicBackground
import com.dizzyvy.lrp.domain.career.EmploymentState
import com.dizzyvy.lrp.domain.education.EducationState
import com.dizzyvy.lrp.domain.relationships.RelationshipState
import com.dizzyvy.lrp.domain.economy.LedgerState
import com.dizzyvy.lrp.domain.crime.CriminalOperation
import com.dizzyvy.lrp.domain.crime.JusticeCase
import com.dizzyvy.lrp.domain.health.HealthState
import com.dizzyvy.lrp.domain.succession.SuccessionCandidate
import com.dizzyvy.lrp.domain.survival.SurvivalExpedition
import com.dizzyvy.lrp.domain.travel.RelocationPlan
import com.dizzyvy.lrp.domain.travel.TravelPlan
import com.dizzyvy.lrp.domain.business.Business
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
    val health: HealthState? = null,
    val travelPlans: List<TravelPlan> = emptyList(),
    val relocations: List<RelocationPlan> = emptyList(),
    val expeditions: List<SurvivalExpedition> = emptyList(),
    val successionCandidates: List<SuccessionCandidate> = emptyList(),
    val businesses: List<Business> = emptyList(),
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
        health?.let {
            require(it.lifeId == lifeId) { "Health state belongs to a different life." }
        }
        travelPlans.forEach { plan ->
            require(plan.lifeId == lifeId) { "Travel plan belongs to a different life." }
        }
        relocations.forEach { plan ->
            require(plan.lifeId == lifeId) { "Relocation plan belongs to a different life." }
        }
        expeditions.forEach { expedition ->
            require(expedition.lifeId == lifeId) { "Expedition belongs to a different life." }
        }
        successionCandidates.forEach { candidate ->
            require(candidate.lifeId == lifeId) { "Succession candidate belongs to a different life." }
        }
        businesses.forEach { business ->
            require(business.lifeId == lifeId) { "Business belongs to a different life." }
        }
    }
}
