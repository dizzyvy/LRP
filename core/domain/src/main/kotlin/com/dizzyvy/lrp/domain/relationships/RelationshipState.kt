package com.dizzyvy.lrp.domain.relationships

import com.dizzyvy.lrp.domain.identity.FamilyMemberId
import com.dizzyvy.lrp.domain.identity.LifeId

data class RelationshipValue(val value: Int)

data class RelationshipState(
    val lifeId: LifeId,
    val actorId: FamilyMemberId,
    val targetId: FamilyMemberId,
    val values: Map<RelationshipDimension, RelationshipValue>,
) {
    init {
        require(actorId != targetId) { "A relationship cannot target the same family member." }
    }

    fun dimension(dimension: RelationshipDimension): RelationshipValue? =
        values[dimension]

    fun withDimension(
        dimension: RelationshipDimension,
        value: RelationshipValue,
    ): RelationshipState =
        copy(values = values + (dimension to value))
}
