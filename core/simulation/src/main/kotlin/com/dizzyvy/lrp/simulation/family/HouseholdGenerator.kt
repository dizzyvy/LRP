package com.dizzyvy.lrp.simulation.family

import com.dizzyvy.lrp.domain.attributes.AttributeValue
import com.dizzyvy.lrp.domain.attributes.CharacterAttributes
import com.dizzyvy.lrp.domain.character.CharacterIdentity
import com.dizzyvy.lrp.domain.family.FamilyEdge
import com.dizzyvy.lrp.domain.family.FamilyEdgeKind
import com.dizzyvy.lrp.domain.family.FamilyGraph
import com.dizzyvy.lrp.domain.family.FamilyMember
import com.dizzyvy.lrp.domain.identity.FamilyMemberId
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.time.GregorianDate

data class HouseholdGenerationRequest(
    val lifeId: LifeId,
    val birthDate: GregorianDate,
    val parentCount: Int,
    val siblingCount: Int = 0,
)

object HouseholdGenerator {
    fun generate(request: HouseholdGenerationRequest): FamilyGraph {
        require(request.parentCount in 1..2) {
            "Household parent count must be one or two."
        }
        require(request.siblingCount >= 0) {
            "Household sibling count cannot be negative."
        }

        val members = mutableListOf<FamilyMember>()
        members += member(
            id = "playable",
            fullName = "Playable Character",
            birthDate = request.birthDate,
            location = "Sample City",
        )
        repeat(request.parentCount) { index ->
            members += member(
                id = "parent-${index + 1}",
                fullName = "Parent ${index + 1}",
                birthDate = GregorianDate(
                    request.birthDate.year - 25,
                    request.birthDate.month,
                    request.birthDate.day,
                ),
                location = "Sample City",
            )
        }
        repeat(request.siblingCount) { index ->
            val siblingBirthYear = request.birthDate.year - (index + 1)
            require(siblingBirthYear >= 1) {
                "Sibling birth year cannot precede the supported calendar range."
            }
            members += member(
                id = "sibling-${index + 1}",
                fullName = "Sibling ${index + 1}",
                birthDate = GregorianDate(
                    siblingBirthYear,
                    request.birthDate.month,
                    request.birthDate.day,
                ),
                location = "Sample City",
            )
        }

        val edges = mutableListOf<FamilyEdge>()
        members.filter { it.memberId.value.startsWith("parent") }.forEach { parent ->
            edges += FamilyEdge(
                parent.memberId,
                FamilyMemberId("playable"),
                FamilyEdgeKind.PARENT_OF,
            )
        }
        val siblings = members.filter { it.memberId.value.startsWith("sibling") }
        siblings.forEachIndexed { index, sibling ->
            siblings.drop(index + 1).forEach { other ->
                edges += FamilyEdge(
                    sibling.memberId,
                    other.memberId,
                    FamilyEdgeKind.SIBLING_OF,
                )
            }
        }

        return FamilyGraph(request.lifeId, members, edges)
    }

    private fun member(
        id: String,
        fullName: String,
        birthDate: GregorianDate,
        location: String,
    ) = FamilyMember(
        memberId = FamilyMemberId(id),
        identity = CharacterIdentity(
            fullName = fullName,
            dateOfBirth = birthDate,
            birthplace = location,
            nationality = "Sample Nationality",
            citizenship = "Sample Citizenship",
            sex = "Sample sex",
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
}
