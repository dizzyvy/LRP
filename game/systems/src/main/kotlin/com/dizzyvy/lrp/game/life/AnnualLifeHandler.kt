package com.dizzyvy.lrp.game.life

import com.dizzyvy.lrp.contracts.commands.CommandRequest
import com.dizzyvy.lrp.contracts.life.AdvanceLifeOutcome
import com.dizzyvy.lrp.contracts.life.AdvanceLifePayload
import com.dizzyvy.lrp.contracts.simulation.CommandDisposition
import com.dizzyvy.lrp.contracts.simulation.CommandHandlerResult
import com.dizzyvy.lrp.contracts.simulation.SystemCommandHandler
import com.dizzyvy.lrp.domain.life.PlayableLifeState
import com.dizzyvy.lrp.domain.simulation.SimulationRevision
import com.dizzyvy.lrp.domain.time.GregorianCalendarPolicy

class AnnualLifeHandler :
    SystemCommandHandler<PlayableLifeState, AdvanceLifePayload, AdvanceLifeOutcome> {
    override fun handle(
        state: PlayableLifeState,
        baseRevision: SimulationRevision,
        request: CommandRequest<AdvanceLifePayload>,
    ): CommandHandlerResult<PlayableLifeState, AdvanceLifeOutcome> {
        if (request.lifeId != state.lifeId) {
            return CommandHandlerResult(
                disposition = CommandDisposition.REJECTED,
                nextState = state,
            )
        }
        if (request.baseRevision != baseRevision || request.baseRevision != state.revision) {
            return CommandHandlerResult(
                disposition = CommandDisposition.REJECTED,
                nextState = state,
            )
        }

        val birthDate = state.character.identity.dateOfBirth
        val nextDate = request.payload.nextDate
        if (nextDate < birthDate) {
            return CommandHandlerResult(
                disposition = CommandDisposition.REJECTED,
                nextState = state,
            )
        }

        val age = GregorianCalendarPolicy.ageOn(birthDate, nextDate)
        if (age.years < 0) {
            return CommandHandlerResult(
                disposition = CommandDisposition.REJECTED,
                nextState = state,
            )
        }

        return CommandHandlerResult(
            disposition = CommandDisposition.COMPLETED,
            nextState = state.copy(revision = baseRevision.next()),
            outcome = AdvanceLifeOutcome(nextDate),
        )
    }
}
