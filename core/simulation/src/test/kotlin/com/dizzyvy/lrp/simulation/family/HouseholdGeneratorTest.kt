package com.dizzyvy.lrp.simulation.family

import com.dizzyvy.lrp.domain.family.FamilyEdgeKind
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.time.GregorianDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class HouseholdGeneratorTest {
    @Test
    fun generatesExplicitTwoParentAndSiblingStructure() {
        val graph = HouseholdGenerator.generate(
            HouseholdGenerationRequest(
                lifeId = LifeId("life-1"),
                birthDate = GregorianDate(2025, 1, 1),
                parentCount = 2,
                siblingCount = 2,
            ),
        )

        assertEquals(5, graph.members.size)
        assertEquals(2, graph.edges.count {
            it.kind == FamilyEdgeKind.PARENT_OF
        })
        assertEquals(1, graph.edges.count {
            it.kind == FamilyEdgeKind.SIBLING_OF
        })
    }

    @Test
    fun rejectsUnsupportedHouseholdCounts() {
        assertThrows(IllegalArgumentException::class.java) {
            HouseholdGenerator.generate(
                HouseholdGenerationRequest(
                    lifeId = LifeId("life-1"),
                    birthDate = GregorianDate(2025, 1, 1),
                    parentCount = 0,
                ),
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            HouseholdGenerator.generate(
                HouseholdGenerationRequest(
                    lifeId = LifeId("life-1"),
                    birthDate = GregorianDate(2025, 1, 1),
                    parentCount = 1,
                    siblingCount = -1,
                ),
            )
        }
    }

    @Test
    fun generatesSiblingBirthDatesThatDoNotFollowThePlayableBirthDate() {
        val graph = HouseholdGenerator.generate(
            HouseholdGenerationRequest(
                lifeId = LifeId("life-sibling-age"),
                birthDate = GregorianDate(2025, 1, 1),
                parentCount = 2,
                siblingCount = 2,
            ),
        )
        val playable = graph.members.single { it.memberId.value == "playable" }
        val siblings = graph.members.filter { it.memberId.value.startsWith("sibling") }

        siblings.forEach { sibling ->
            assertEquals(true, sibling.identity.dateOfBirth < playable.identity.dateOfBirth)
        }
    }
}
