package com.dizzyvy.lrp.simulation.coordinator

import com.dizzyvy.lrp.contracts.commands.CommandJournalEntry
import com.dizzyvy.lrp.contracts.commands.CommandReceipt
import com.dizzyvy.lrp.contracts.commands.CommandRequest
import com.dizzyvy.lrp.contracts.commands.CommandStatus
import com.dizzyvy.lrp.contracts.simulation.CommandDisposition
import com.dizzyvy.lrp.contracts.simulation.SystemCommandHandler
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.simulation.SimulationRevision

sealed class CoordinatorResult<Outcome : Any> {
    data class Committed<Outcome : Any>(
        val receipt: CommandReceipt<Outcome>,
    ) : CoordinatorResult<Outcome>()

    data class Rejected<Outcome : Any>(
        val reason: String,
    ) : CoordinatorResult<Outcome>()

    data class Cancelled<Outcome : Any>(
        val reason: String,
    ) : CoordinatorResult<Outcome>()
}

data class CoordinatorState<State : Any, Outcome : Any>(
    val state: State,
    val revision: SimulationRevision,
    val journal: Map<String, CommandJournalEntry<*, Outcome>>,
)

class SimulationCoordinator<State : Any, Payload : Any, Outcome : Any>(
    val lifeId: LifeId,
    initialState: State,
    initialRevision: SimulationRevision,
    initialJournal: Iterable<CommandJournalEntry<Payload, Outcome>> = emptyList(),
) {
    private var state: State = initialState
    private var revision: SimulationRevision = initialRevision
    private val journal =
        initialJournal.associateBy { it.request.commandId.value }.toMutableMap()

    init {
        journal.values.forEach { entry ->
            require(entry.request.lifeId == lifeId) {
                "Coordinator received a command journal entry for a different life."
            }
        }
    }

    fun snapshot(): CoordinatorState<State, Outcome> =
        CoordinatorState(state, revision, journal.toMap())

    fun execute(
        request: CommandRequest<Payload>,
        handler: SystemCommandHandler<State, Payload, Outcome>,
    ): CoordinatorResult<Outcome> {
        require(request.lifeId == lifeId) { "Command belongs to a different life." }

        val existing = journal[request.commandId.value]
        if (existing != null) {
            existing.requireSameAction(request)
            return when (existing.status) {
                CommandStatus.COMMITTED -> CoordinatorResult.Committed(
                    existing.receipt as CommandReceipt<Outcome>,
                )
                CommandStatus.ATTEMPTED,
                CommandStatus.IN_PROGRESS ->
                    throw IllegalStateException(
                        "Command needs recovery before it can be executed again.",
                    )
                CommandStatus.REJECTED ->
                    CoordinatorResult.Rejected("The command was previously rejected.")
                CommandStatus.CANCELLED ->
                    CoordinatorResult.Cancelled("The command was previously cancelled.")
                CommandStatus.FAILED ->
                    throw IllegalStateException(
                        "The command previously failed and needs an explicit retry policy.",
                    )
            }
        }

        require(request.baseRevision == revision) {
            "Command revision ${request.baseRevision.value} does not match current revision ${revision.value}."
        }

        var entry: CommandJournalEntry<Payload, Outcome> =
            CommandJournalEntry.attempted(request)
        journal[request.commandId.value] = entry
        entry = entry.markInProgress()
        journal[request.commandId.value] = entry

        val handlerResult = handler.handle(state, revision, request)
        return when (handlerResult.disposition) {
            CommandDisposition.COMPLETED -> {
                val outcome = handlerResult.outcome
                    ?: throw IllegalStateException("Completed command has no outcome.")
                val committedRevision = revision.next()
                val receipt = CommandReceipt(committedRevision, outcome)
                entry = entry.commit(receipt)
                journal[request.commandId.value] = entry
                state = handlerResult.nextState
                revision = committedRevision
                CoordinatorResult.Committed(receipt)
            }
            CommandDisposition.REJECTED -> {
                entry = entry.reject()
                journal[request.commandId.value] = entry
                CoordinatorResult.Rejected("The command was rejected.")
            }
            CommandDisposition.CANCELLED -> {
                entry = entry.cancel()
                journal[request.commandId.value] = entry
                CoordinatorResult.Cancelled("The command was cancelled.")
            }
        }
    }
}
