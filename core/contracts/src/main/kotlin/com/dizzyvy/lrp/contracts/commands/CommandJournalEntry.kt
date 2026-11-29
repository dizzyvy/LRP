package com.dizzyvy.lrp.contracts.commands

import com.dizzyvy.lrp.domain.identity.CommandId
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.simulation.SimulationRevision

enum class CommandStatus {
    ATTEMPTED,
    IN_PROGRESS,
    COMMITTED,
    REJECTED,
    FAILED,
    CANCELLED,
}

data class CommandReceipt<Outcome : Any>(
    val committedRevision: SimulationRevision,
    val outcome: Outcome,
)

data class CommandJournalEntry<Payload : Any, Outcome : Any>(
    val request: CommandRequest<Payload>,
    val status: CommandStatus,
    val receipt: CommandReceipt<Outcome>? = null,
) {
    init {
        require((status == CommandStatus.COMMITTED) == (receipt != null)) {
            "Only committed commands have a receipt."
        }
        receipt?.let {
            require(it.committedRevision > request.baseRevision) {
                "A committed command must advance the life revision."
            }
        }
    }

    fun requireSameAction(retry: CommandRequest<Payload>) {
        require(request.lifeId == retry.lifeId) { "Command retry belongs to a different life." }
        require(request.commandId == retry.commandId) { "Command retry has a different ID." }
        require(request.payload == retry.payload) { "Command ID cannot be reused with a different payload." }
    }

    fun markInProgress(): CommandJournalEntry<Payload, Outcome> {
        require(status == CommandStatus.ATTEMPTED) {
            "Only attempted commands can become in progress."
        }
        return copy(status = CommandStatus.IN_PROGRESS)
    }

    fun commit(receipt: CommandReceipt<Outcome>): CommandJournalEntry<Payload, Outcome> {
        require(status == CommandStatus.IN_PROGRESS) {
            "Only in-progress commands can be committed."
        }
        return copy(status = CommandStatus.COMMITTED, receipt = receipt)
    }

    fun reject(): CommandJournalEntry<Payload, Outcome> = terminate(CommandStatus.REJECTED)

    fun fail(): CommandJournalEntry<Payload, Outcome> = terminate(CommandStatus.FAILED)

    fun cancel(): CommandJournalEntry<Payload, Outcome> = terminate(CommandStatus.CANCELLED)

    private fun terminate(terminalStatus: CommandStatus): CommandJournalEntry<Payload, Outcome> {
        require(status == CommandStatus.ATTEMPTED || status == CommandStatus.IN_PROGRESS) {
            "Only active commands can be terminated without a commit."
        }
        return copy(status = terminalStatus)
    }

    companion object {
        fun <Payload : Any, Outcome : Any> attempted(
            request: CommandRequest<Payload>,
        ): CommandJournalEntry<Payload, Outcome> =
            CommandJournalEntry(request, CommandStatus.ATTEMPTED)
    }
}
