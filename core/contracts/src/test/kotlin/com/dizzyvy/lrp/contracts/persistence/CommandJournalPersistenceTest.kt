package com.dizzyvy.lrp.contracts.persistence

import com.dizzyvy.lrp.domain.identity.CommandId
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.simulation.SimulationRevision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CommandJournalPersistenceTest {
    @Test
    fun committedPersistenceRequiresReceiptAndOutcome() {
        val entry = PersistedCommandJournalEntry(
            lifeId = LifeId("life-1"),
            commandId = CommandId("command-1"),
            baseRevision = SimulationRevision(3),
            status = PersistedCommandStatus.COMMITTED,
            payload = byteArrayOf(1),
            receiptRevision = SimulationRevision(4),
            outcome = byteArrayOf(2),
        )

        assertEquals(PersistedCommandStatus.COMMITTED, entry.status)
        assertEquals(SimulationRevision(4), entry.receiptRevision)
    }

    @Test
    fun nonCommittedPersistenceRejectsReceipts() {
        assertThrows(IllegalArgumentException::class.java) {
            PersistedCommandJournalEntry(
                lifeId = LifeId("life-1"),
                commandId = CommandId("command-1"),
                baseRevision = SimulationRevision(3),
                status = PersistedCommandStatus.ATTEMPTED,
                payload = byteArrayOf(1),
                receiptRevision = SimulationRevision(4),
                outcome = byteArrayOf(2),
            )
        }
    }

    @Test
    fun committedPersistenceRejectsNonAdvancingRevision() {
        assertThrows(IllegalArgumentException::class.java) {
            PersistedCommandJournalEntry(
                lifeId = LifeId("life-1"),
                commandId = CommandId("command-1"),
                baseRevision = SimulationRevision(3),
                status = PersistedCommandStatus.COMMITTED,
                payload = byteArrayOf(1),
                receiptRevision = SimulationRevision(3),
                outcome = byteArrayOf(2),
            )
        }
    }
}
