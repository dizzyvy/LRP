package com.dizzyvy.lrp.domain.family

import com.dizzyvy.lrp.domain.attributes.CharacterAttributes
import com.dizzyvy.lrp.domain.character.CharacterIdentity
import com.dizzyvy.lrp.domain.identity.FamilyMemberId
import com.dizzyvy.lrp.domain.identity.LifeId

enum class FamilyEdgeKind {
    PARENT_OF,
    SPOUSE_OF,
    SIBLING_OF,
    HALF_SIBLING_OF,
    STEP_SIBLING_OF,
    TWIN_OF,
    GRANDPARENT_OF,
    AUNT_OR_UNCLE_OF,
    COUSIN_OF,
    STEP_PARENT_OF,
    GUARDIAN_OF,
}

data class FamilyMember(
    val memberId: FamilyMemberId,
    val identity: CharacterIdentity,
    val attributes: CharacterAttributes,
)

data class FamilyEdge(
    val fromMemberId: FamilyMemberId,
    val toMemberId: FamilyMemberId,
    val kind: FamilyEdgeKind,
) {
    init {
        require(fromMemberId != toMemberId) { "Family member cannot have a self-edge." }
    }
}

data class FamilyGraph(
    val lifeId: LifeId,
    val members: List<FamilyMember>,
    val edges: List<FamilyEdge>,
) {
    init {
        val memberIds = members.map { it.memberId }
        require(memberIds.distinct().size == memberIds.size) {
            "Family member IDs must be unique."
        }

        val memberIdSet = memberIds.toSet()
        edges.forEach { edge ->
            require(edge.fromMemberId in memberIdSet) {
                "Family edge references an unknown source member."
            }
            require(edge.toMemberId in memberIdSet) {
                "Family edge references an unknown target member."
            }
        }

        val edgeKeys = edges.map { Triple(it.fromMemberId, it.toMemberId, it.kind) }
        require(edgeKeys.distinct().size == edgeKeys.size) {
            "Duplicate family edges are not allowed."
        }
    }

    fun withMember(member: FamilyMember): FamilyGraph =
        FamilyGraph(lifeId, members + member, edges)

    fun withEdge(edge: FamilyEdge): FamilyGraph =
        FamilyGraph(lifeId, members, edges + edge)
}
