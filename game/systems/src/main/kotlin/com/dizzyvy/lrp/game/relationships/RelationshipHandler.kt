package com.dizzyvy.lrp.game.relationships

import com.dizzyvy.lrp.contracts.commands.CommandRequest
import com.dizzyvy.lrp.contracts.relationships.UpdateRelationshipOutcome
import com.dizzyvy.lrp.contracts.relationships.UpdateRelationshipPayload
import com.dizzyvy.lrp.contracts.simulation.CommandDisposition
import com.dizzyvy.lrp.contracts.simulation.CommandHandlerResult
import com.dizzyvy.lrp.contracts.simulation.SystemCommandHandler
import com.dizzyvy.lrp.domain.life.PlayableLifeState
import com.dizzyvy.lrp.domain.relationships.RelationshipState
import com.dizzyvy.lrp.domain.simulation.SimulationRevision

class RelationshipHandler :
    SystemCommandHandler<PlayableLifeState, UpdateRelationshipPayload, UpdateRelationshipOutcome> {
    override fun handle(
        state: PlayableLifeState,
        baseRevision: SimulationRevision,
        request: CommandRequest<UpdateRelationshipPayload>,
    ): CommandHandlerResult<PlayableLifeState, UpdateRelationshipOutcome> {
        if (request.lifeId != state.lifeId ||
            request.baseRevision != baseRevision ||
            request.baseRevision != state.revision
        ) {
            return CommandHandlerResult(CommandDisposition.REJECTED, state)
        }

        val payload = request.payload
        val memberIds = state.family.members.map { it.memberId }.toSet()
        if (payload.actorId == payload.targetId ||
            payload.actorId !in memberIds ||
            payload.targetId !in memberIds
        ) {
            return CommandHandlerResult(CommandDisposition.REJECTED, state)
        }

        val existing = state.relationships.find {
            it.actorId == payload.actorId && it.targetId == payload.targetId
        }
        val relationship = if (existing == null) {
            RelationshipState(
                lifeId = state.lifeId,
                actorId = payload.actorId,
                targetId = payload.targetId,
                values = mapOf(payload.dimension to payload.value),
            )
        } else {
            existing.withDimension(payload.dimension, payload.value)
        }
        val relationships = state.relationships
            .filterNot {
                it.actorId == payload.actorId && it.targetId == payload.targetId
            } + relationship

        val nextState = state.copy(
            relationships = relationships,
            revision = baseRevision.next(),
        )
        val outcome = UpdateRelationshipOutcome(
            actorId = payload.actorId,
            targetId = payload.targetId,
            dimension = payload.dimension,
            value = payload.value,
        )
        return CommandHandlerResult(
            CommandDisposition.COMPLETED,
            nextState,
            outcome,
        )
    }
}
