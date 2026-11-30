package com.dizzyvy.lrp.contracts.persistence

import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.simulation.SimulationRevision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LifeSnapshotTest {
    @Test
    fun snapshotRetainsLifeScopedVersionMetadataAndPayload() {
        val first = snapshot(byteArrayOf(1, 2, 3))
        val second = snapshot(byteArrayOf(1, 2, 3))

        assertEquals(first, second)
        assertEquals(LifeId("life-1"), first.lifeId)
        assertEquals(SimulationRevision(7), first.revision)
        assertEquals(1, first.snapshotSchemaVersion)
        assertEquals("rules-1", first.rulesetVersion)
        assertEquals("content-1", first.contentSetVersion)
    }

    @Test
    fun snapshotPayloadDifferencesAreVisible() {
        val first = snapshot(byteArrayOf(1, 2, 3))
        val second = snapshot(byteArrayOf(1, 2, 4))

        assertEquals(false, first == second)
    }

    @Test
    fun snapshotRejectsInvalidVersionMetadata() {
        assertThrows(IllegalArgumentException::class.java) {
            snapshot(
                byteArrayOf(1),
                snapshotSchemaVersion = 0,
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            snapshot(
                byteArrayOf(1),
                rulesetVersion = " ",
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            snapshot(
                byteArrayOf(1),
                contentSetVersion = "",
            )
        }
    }

    private fun snapshot(
        payload: ByteArray,
        snapshotSchemaVersion: Int = 1,
        rulesetVersion: String = "rules-1",
        contentSetVersion: String = "content-1",
    ) = LifeSnapshot(
        lifeId = LifeId("life-1"),
        revision = SimulationRevision(7),
        snapshotSchemaVersion = snapshotSchemaVersion,
        rulesetVersion = rulesetVersion,
        contentSetVersion = contentSetVersion,
        payload = payload,
    )
}
