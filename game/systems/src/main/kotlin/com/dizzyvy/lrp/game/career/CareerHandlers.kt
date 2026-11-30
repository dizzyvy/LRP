package com.dizzyvy.lrp.game.career

import com.dizzyvy.lrp.contracts.career.UpdateEducationOutcome
import com.dizzyvy.lrp.contracts.career.UpdateEducationPayload
import com.dizzyvy.lrp.contracts.career.UpdateEmploymentOutcome
import com.dizzyvy.lrp.contracts.career.UpdateEmploymentPayload
import com.dizzyvy.lrp.contracts.commands.CommandRequest
import com.dizzyvy.lrp.contracts.simulation.CommandDisposition
import com.dizzyvy.lrp.contracts.simulation.CommandHandlerResult
import com.dizzyvy.lrp.contracts.simulation.SystemCommandHandler
import com.dizzyvy.lrp.domain.life.PlayableLifeState
import com.dizzyvy.lrp.domain.simulation.SimulationRevision

class EducationHandler :
    SystemCommandHandler<PlayableLifeState, UpdateEducationPayload, UpdateEducationOutcome> {
    override fun handle(
        state: PlayableLifeState,
        baseRevision: SimulationRevision,
        request: CommandRequest<UpdateEducationPayload>,
    ): CommandHandlerResult<PlayableLifeState, UpdateEducationOutcome> {
        if (request.lifeId != state.lifeId ||
            request.baseRevision != baseRevision ||
            request.baseRevision != state.revision
        ) {
            return CommandHandlerResult(CommandDisposition.REJECTED, state)
        }
        val education = request.payload.education
        return CommandHandlerResult(
            CommandDisposition.COMPLETED,
            state.copy(education = education, revision = baseRevision.next()),
            UpdateEducationOutcome(education),
        )
    }
}

class EmploymentHandler :
    SystemCommandHandler<PlayableLifeState, UpdateEmploymentPayload, UpdateEmploymentOutcome> {
    override fun handle(
        state: PlayableLifeState,
        baseRevision: SimulationRevision,
        request: CommandRequest<UpdateEmploymentPayload>,
    ): CommandHandlerResult<PlayableLifeState, UpdateEmploymentOutcome> {
        if (request.lifeId != state.lifeId ||
            request.baseRevision != baseRevision ||
            request.baseRevision != state.revision
        ) {
            return CommandHandlerResult(CommandDisposition.REJECTED, state)
        }
        val employment = request.payload.employment
        return CommandHandlerResult(
            CommandDisposition.COMPLETED,
            state.copy(employment = employment, revision = baseRevision.next()),
            UpdateEmploymentOutcome(employment),
        )
    }
}
