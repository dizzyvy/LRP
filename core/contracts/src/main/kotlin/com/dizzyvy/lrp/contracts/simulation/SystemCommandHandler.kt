package com.dizzyvy.lrp.contracts.simulation

import com.dizzyvy.lrp.contracts.commands.CommandRequest
import com.dizzyvy.lrp.domain.simulation.SimulationRevision

enum class CommandDisposition {
    COMPLETED,
    REJECTED,
    CANCELLED,
}

data class CommandHandlerResult<State : Any, Outcome : Any>(
    val disposition: CommandDisposition,
    val nextState: State,
    val outcome: Outcome? = null,
) {
    init {
        require((disposition == CommandDisposition.COMPLETED) == (outcome != null)) {
            "Only completed commands have an outcome."
        }
    }
}

interface SystemCommandHandler<State : Any, Payload : Any, Outcome : Any> {
    fun handle(
        state: State,
        baseRevision: SimulationRevision,
        request: CommandRequest<Payload>,
    ): CommandHandlerResult<State, Outcome>
}
