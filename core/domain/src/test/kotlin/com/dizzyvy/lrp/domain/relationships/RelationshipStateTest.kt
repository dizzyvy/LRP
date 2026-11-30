package com.dizzyvy.lrp.domain.relationships

import com.dizzyvy.lrp.domain.identity.FamilyMemberId
import com.dizzyvy.lrp.domain.identity.LifeId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class RelationshipStateTest {
    @Test
    fun tracksFiveDimensionsIndependently() {
        val state = RelationshipState(
            lifeId = LifeId("life-1"),
            actorId = FamilyMemberId("actor"),
            targetId = FamilyMemberId("target"),
            values = mapOf(
                RelationshipDimension.AFFECTION to RelationshipValue(10),
                RelationshipDimension.TRUST to RelationshipValue(20),
            ),
        )
        val changed = state
            .withDimension(RelationshipDimension.AFFECTION, RelationshipValue(11))
            .withDimension(RelationshipDimension.RESENTMENT, RelationshipValue(30))

        assertEquals(11, changed.dimension(RelationshipDimension.AFFECTION)?.value)
        assertEquals(20, changed.dimension(RelationshipDimension.TRUST)?.value)
        assertEquals(30, changed.dimension(RelationshipDimension.RESENTMENT)?.value)
        assertNull(changed.dimension(RelationshipDimension.LOYALTY))
        assertNull(changed.dimension(RelationshipDimension.ATTRACTION))
    }

    @Test
    fun rejectsSelfRelationships() {
        assertThrows(IllegalArgumentException::class.java) {
            RelationshipState(
                lifeId = LifeId("life-1"),
                actorId = FamilyMemberId("same"),
                targetId = FamilyMemberId("same"),
                values = emptyMap(),
            )
        }
    }
}
