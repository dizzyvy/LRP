package com.dizzyvy.lrp.simulation.commands

import com.dizzyvy.lrp.contracts.commands.CommandJournalEntry
import com.dizzyvy.lrp.contracts.commands.CommandReceipt
import com.dizzyvy.lrp.contracts.commands.CommandRequest
import com.dizzyvy.lrp.contracts.commands.CommandStatus
import com.dizzyvy.lrp.domain.identity.CommandId
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.simulation.SimulationRevision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CommandJournalEntryTest {
    @Test
    fun tracksAttemptedInProgressAndCommittedWithReceipt() {
        val attempted = CommandJournalEntry.attempted<String, String>(request())
        val inProgress = attempted.markInProgress()
        val receipt = CommandReceipt(SimulationRevision(5), "completed")
        val committed = inProgress.commit(receipt)

        assertEquals(CommandStatus.ATTEMPTED, attempted.status)
        assertEquals(CommandStatus.IN_PROGRESS, inProgress.status)
        assertEquals(CommandStatus.COMMITTED, committed.status)
        assertEquals(receipt, committed.receipt)
    }

    @Test
    fun rejectsReceiptsThatDoNotAdvanceTheBaseRevision() {
        val inProgress = CommandJournalEntry.attempted<String, String>(request()).markInProgress()

        assertThrows(IllegalArgumentException::class.java) {
            inProgress.commit(CommandReceipt(SimulationRevision(4), "completed"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            CommandJournalEntry(
                request = request(),
                status = CommandStatus.COMMITTED,
                receipt = CommandReceipt(SimulationRevision(4), "completed"),
            )
        }
    }

    @Test
    fun retryMustMatchLifeCommandIdAndPayloadButMayUseANewerBaseRevision() {
        val entry = CommandJournalEntry.attempted<String, String>(request())

        entry.requireSameAction(request(baseRevision = SimulationRevision(9)))
        assertThrows(IllegalArgumentException::class.java) {
            entry.requireSameAction(request(payload = "different-action"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            entry.requireSameAction(request(lifeId = LifeId("life-2")))
        }
        assertThrows(IllegalArgumentException::class.java) {
            entry.requireSameAction(request(commandId = CommandId("command-2")))
        }
    }

    @Test
    fun terminalNonCommittedOutcomesCannotBeResumedOrCommitted() {
        val attempted = CommandJournalEntry.attempted<String, String>(request())
        val inProgress = attempted.markInProgress()
        val terminated = listOf(
            attempted.reject(),
            attempted.fail(),
            attempted.cancel(),
            inProgress.reject(),
            inProgress.fail(),
            inProgress.cancel(),
        )

        terminated.forEach { entry ->
            assertThrows(IllegalArgumentException::class.java) {
                entry.markInProgress()
            }
            assertThrows(IllegalArgumentException::class.java) {
                entry.commit(CommandReceipt(SimulationRevision(5), "completed"))
            }
        }
    }

    @Test
    fun committedCommandsCannotBeAppliedOrTerminatedAgain() {
        val committed = CommandJournalEntry.attempted<String, String>(request())
            .markInProgress()
            .commit(CommandReceipt(SimulationRevision(5), "completed"))

        assertThrows(IllegalArgumentException::class.java) {
            committed.markInProgress()
        }
        assertThrows(IllegalArgumentException::class.java) {
            committed.reject()
        }
    }

    @Test
    fun revisionsAndIdsEnforceTheirBasicInvariants() {
        assertEquals(SimulationRevision(4), SimulationRevision(3).next())
        assertThrows(IllegalArgumentException::class.java) {
            CommandId(" ")
        }
        assertThrows(IllegalArgumentException::class.java) {
            SimulationRevision(-1)
        }
        assertThrows(ArithmeticException::class.java) {
            SimulationRevision(Long.MAX_VALUE).next()
        }
    }

    private fun request(
        lifeId: LifeId = LifeId("life-1"),
        commandId: CommandId = CommandId("command-1"),
        baseRevision: SimulationRevision = SimulationRevision(4),
        payload: String = "advance-life",
    ) = CommandRequest(lifeId, commandId, baseRevision, payload)
}
