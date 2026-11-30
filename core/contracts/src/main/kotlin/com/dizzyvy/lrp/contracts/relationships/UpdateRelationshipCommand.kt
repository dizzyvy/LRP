package com.dizzyvy.lrp.contracts.relationships

import com.dizzyvy.lrp.domain.identity.FamilyMemberId
import com.dizzyvy.lrp.domain.relationships.RelationshipDimension
import com.dizzyvy.lrp.domain.relationships.RelationshipValue

data class UpdateRelationshipPayload(
    val actorId: FamilyMemberId,
    val targetId: FamilyMemberId,
    val dimension: RelationshipDimension,
    val value: RelationshipValue,
)

data class UpdateRelationshipOutcome(
    val actorId: FamilyMemberId,
    val targetId: FamilyMemberId,
    val dimension: RelationshipDimension,
    val value: RelationshipValue,
)
