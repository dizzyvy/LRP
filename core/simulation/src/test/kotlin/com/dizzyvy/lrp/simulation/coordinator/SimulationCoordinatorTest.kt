package com.dizzyvy.lrp.simulation.coordinator

import com.dizzyvy.lrp.contracts.commands.CommandRequest
import com.dizzyvy.lrp.contracts.commands.CommandJournalEntry
import com.dizzyvy.lrp.contracts.simulation.CommandDisposition
import com.dizzyvy.lrp.contracts.simulation.CommandHandlerResult
import com.dizzyvy.lrp.contracts.simulation.SystemCommandHandler
import com.dizzyvy.lrp.domain.identity.CommandId
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.simulation.SimulationRevision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class SimulationCoordinatorTest {
    data class State(val total: Int)

    data class Payload(val increment: Int)

    private val lifeId = LifeId("life-1")

    @Test
    fun commitsOnceAdvancesRevisionAndDeduplicatesRetry() {
        val coordinator = SimulationCoordinator<State, Payload, String>(
            lifeId,
            State(0),
            SimulationRevision(1),
        )
        val request = request(SimulationRevision(1), Payload(3))

        val first = coordinator.execute(request, incrementHandler())
        val retry = coordinator.execute(request, incrementHandler())

        assertTrue(first is CoordinatorResult.Committed)
        assertTrue(retry is CoordinatorResult.Committed)
        assertEquals(SimulationRevision(2), coordinator.snapshot().revision)
        assertEquals(State(3), coordinator.snapshot().state)
        assertEquals((first as CoordinatorResult.Committed).receipt,
            (retry as CoordinatorResult.Committed).receipt)
    }

    @Test
    fun rejectsPayloadReuseAndWrongLifeCommands() {
        val coordinator = SimulationCoordinator<State, Payload, String>(
            lifeId,
            State(0),
            SimulationRevision(1),
        )
        val request = request(SimulationRevision(1), Payload(2))
        coordinator.execute(request, incrementHandler())

        assertThrows(IllegalArgumentException::class.java) {
            coordinator.execute(request(SimulationRevision(2), Payload(9), commandId = request.commandId), incrementHandler())
        }
        assertThrows(IllegalArgumentException::class.java) {
            coordinator.execute(
                request(SimulationRevision(2), Payload(2), lifeId = LifeId("life-2")),
                incrementHandler(),
            )
        }
    }

    @Test
    fun rejectsStaleBaseRevisionWithoutApplyingStateOrJournal() {
        val coordinator = SimulationCoordinator<State, Payload, String>(
            lifeId,
            State(0),
            SimulationRevision(4),
        )

        assertThrows(IllegalArgumentException::class.java) {
            coordinator.execute(request(SimulationRevision(3), Payload(2)), incrementHandler())
        }
        assertEquals(State(0), coordinator.snapshot().state)
        assertEquals(SimulationRevision(4), coordinator.snapshot().revision)
        assertTrue(coordinator.snapshot().journal.isEmpty())
    }

    @Test
    fun terminalHandlerOutcomesAreJournaledAndDoNotAdvanceRevision() {
        val coordinator = SimulationCoordinator<State, Payload, String>(
            lifeId,
            State(0),
            SimulationRevision(1),
        )

        val rejected = coordinator.execute(
            request(SimulationRevision(1), Payload(2), commandId = CommandId("reject")),
            terminalHandler(CommandDisposition.REJECTED),
        )
        val cancelled = coordinator.execute(
            request(SimulationRevision(1), Payload(2), commandId = CommandId("cancel")),
            terminalHandler(CommandDisposition.CANCELLED),
        )

        assertTrue(rejected is CoordinatorResult.Rejected)
        assertTrue(cancelled is CoordinatorResult.Cancelled)
        assertEquals(State(0), coordinator.snapshot().state)
        assertEquals(SimulationRevision(1), coordinator.snapshot().revision)
        assertEquals(2, coordinator.snapshot().journal.size)
    }

    @Test
    fun activeJournalEntriesRequireExplicitRecoveryBeforeRetry() {
        val first = CommandJournalEntry.attempted<Payload, String>(
            request(SimulationRevision(1), Payload(1)),
        )
        val active = first.markInProgress()
        val coordinator = SimulationCoordinator<State, Payload, String>(
            lifeId,
            State(0),
            SimulationRevision(1),
            listOf(active),
        )

        assertThrows(IllegalStateException::class.java) {
            coordinator.execute(request(SimulationRevision(1), Payload(1)), incrementHandler())
        }
    }

    private fun incrementHandler() =
        object : SystemCommandHandler<State, Payload, String> {
            override fun handle(
                state: State,
                baseRevision: SimulationRevision,
                request: CommandRequest<Payload>,
            ) = CommandHandlerResult(
                CommandDisposition.COMPLETED,
                State(state.total + request.payload.increment),
                "incremented",
            )
        }

    private fun terminalHandler(disposition: CommandDisposition) =
        object : SystemCommandHandler<State, Payload, String> {
            override fun handle(
                state: State,
                baseRevision: SimulationRevision,
                request: CommandRequest<Payload>,
            ) = CommandHandlerResult<State, String>(
                disposition,
                state,
                null,
            )
        }

    private fun request(
        baseRevision: SimulationRevision,
        payload: Payload,
        lifeId: LifeId = this.lifeId,
        commandId: CommandId = CommandId("command-1"),
    ) = CommandRequest(lifeId, commandId, baseRevision, payload)
}
