package com.dizzyvy.lrp.simulation.scheduler

import com.dizzyvy.lrp.simulation.time.SimulationInstant
import java.util.PriorityQueue

data class ScheduledEvent<Payload : Any>(
    val scheduleId: String,
    val ownerId: String,
    val dueInstant: SimulationInstant,
    val priorityClass: Int,
    val systemPhase: Int,
    val sequenceId: String,
    val payload: Payload,
) {
    init {
        require(scheduleId.isNotBlank()) { "Schedule ID cannot be blank." }
        require(ownerId.isNotBlank()) { "Schedule owner ID cannot be blank." }
        require(sequenceId.isNotBlank()) { "Schedule sequence ID cannot be blank." }
    }
}

class SimulationScheduler<Payload : Any>(
    initialEvents: Iterable<ScheduledEvent<Payload>> = emptyList(),
) {
    private val validityTokens = mutableMapOf<String, Long>()
    private val activeTokens = mutableMapOf<String, Long>()
    private val eventOrder = compareBy<ScheduledEvent<Payload>>(
        { it.dueInstant },
        { it.priorityClass },
        { it.systemPhase },
        { it.sequenceId },
        { it.scheduleId },
    )
    private val queueOrder = compareBy<QueuedEvent<Payload>>(
        { it.event.dueInstant },
        { it.event.priorityClass },
        { it.event.systemPhase },
        { it.event.sequenceId },
        { it.event.scheduleId },
    )
    private val queue = PriorityQueue(queueOrder)

    init {
        initialEvents.forEach(::schedule)
    }

    fun schedule(event: ScheduledEvent<Payload>) {
        require(event.scheduleId !in activeTokens) {
            "An active event already uses schedule ID ${event.scheduleId}."
        }
        val token = validityTokens[event.scheduleId] ?: 0L
        activeTokens[event.scheduleId] = token
        queue.add(QueuedEvent(event, token))
    }

    fun replace(event: ScheduledEvent<Payload>) {
        val previousToken = activeTokens.remove(event.scheduleId)
            ?: validityTokens[event.scheduleId]
            ?: 0L
        val nextToken = Math.addExact(previousToken, 1L)
        validityTokens[event.scheduleId] = nextToken
        activeTokens[event.scheduleId] = nextToken
        queue.add(QueuedEvent(event, nextToken))
    }

    fun cancel(scheduleId: String): Boolean {
        val activeToken = activeTokens.remove(scheduleId) ?: return false
        validityTokens[scheduleId] = Math.addExact(activeToken, 1L)
        return true
    }

    fun takeNextDue(through: SimulationInstant): ScheduledEvent<Payload>? {
        while (queue.isNotEmpty() && queue.peek().event.dueInstant <= through) {
            val queued = queue.remove()
            if (activeTokens[queued.event.scheduleId] != queued.validityToken) continue

            activeTokens.remove(queued.event.scheduleId)
            validityTokens[queued.event.scheduleId] =
                Math.addExact(queued.validityToken, 1L)
            return queued.event
        }
        return null
    }

    fun snapshot(): List<ScheduledEvent<Payload>> =
        queue.asSequence()
            .filter { activeTokens[it.event.scheduleId] == it.validityToken }
            .map { it.event }
            .sortedWith(eventOrder)
            .toList()

    private data class QueuedEvent<Payload : Any>(
        val event: ScheduledEvent<Payload>,
        val validityToken: Long,
    )
}
