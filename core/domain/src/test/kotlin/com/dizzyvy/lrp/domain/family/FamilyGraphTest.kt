package com.dizzyvy.lrp.domain.family

import com.dizzyvy.lrp.domain.attributes.AttributeValue
import com.dizzyvy.lrp.domain.attributes.CharacterAttributes
import com.dizzyvy.lrp.domain.character.CharacterIdentity
import com.dizzyvy.lrp.domain.identity.FamilyMemberId
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.time.GregorianDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class FamilyGraphTest {
    @Test
    fun retainsComplexFamilyMembersAndDirectedEdges() {
        val parent = member("parent")
        val child = member("child")
        val halfSibling = member("half-sibling")
        val graph = FamilyGraph(
            lifeId = LifeId("life-1"),
            members = listOf(parent, child, halfSibling),
            edges = listOf(
                FamilyEdge(parent.memberId, child.memberId, FamilyEdgeKind.PARENT_OF),
                FamilyEdge(child.memberId, halfSibling.memberId, FamilyEdgeKind.HALF_SIBLING_OF),
            ),
        )

        assertEquals(3, graph.members.size)
        assertEquals(2, graph.edges.size)
    }

    @Test
    fun rejectsDuplicateMembersUnknownTargetsAndSelfEdges() {
        val member = member("member")
        assertThrows(IllegalArgumentException::class.java) {
            FamilyGraph(LifeId("life-1"), listOf(member, member), emptyList())
        }
        assertThrows(IllegalArgumentException::class.java) {
            FamilyGraph(
                LifeId("life-1"),
                listOf(member),
                listOf(
                    FamilyEdge(
                        member.memberId,
                        FamilyMemberId("unknown"),
                        FamilyEdgeKind.SIBLING_OF,
                    ),
                ),
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            FamilyEdge(member.memberId, member.memberId, FamilyEdgeKind.SIBLING_OF)
        }
    }

    @Test
    fun rejectsDuplicateDirectedEdges() {
        val first = member("first")
        val second = member("second")
        val edge = FamilyEdge(first.memberId, second.memberId, FamilyEdgeKind.SIBLING_OF)

        assertThrows(IllegalArgumentException::class.java) {
            FamilyGraph(
                LifeId("life-1"),
                listOf(first, second),
                listOf(edge, edge),
            )
        }
    }

    @Test
    fun addsMembersAndEdgesThroughCopySafeGraphOperations() {
        val parent = member("parent")
        val child = member("child")
        val graph = FamilyGraph(LifeId("life-1"), emptyList(), emptyList())
            .withMember(parent)
            .withMember(child)
            .withEdge(FamilyEdge(parent.memberId, child.memberId, FamilyEdgeKind.PARENT_OF))

        assertEquals(2, graph.members.size)
        assertEquals(1, graph.edges.size)
        assertThrows(IllegalArgumentException::class.java) {
            graph.withMember(child)
        }
    }

    private fun member(id: String) = FamilyMember(
        memberId = FamilyMemberId(id),
        identity = CharacterIdentity(
            fullName = "Member $id",
            dateOfBirth = GregorianDate(2000, 1, 1),
            birthplace = "Sample City",
            nationality = "Sample Nationality",
            citizenship = "Sample Citizenship",
            sex = "Sample sex value",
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
