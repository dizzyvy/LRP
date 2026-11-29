package com.dizzyvy.lrp.contracts.commands

import com.dizzyvy.lrp.domain.identity.CommandId
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.simulation.SimulationRevision

/** Payloads must be immutable and provide stable structural equality for journal replay checks. */
data class CommandRequest<Payload : Any>(
    val lifeId: LifeId,
    val commandId: CommandId,
    val baseRevision: SimulationRevision,
    val payload: Payload,
)
