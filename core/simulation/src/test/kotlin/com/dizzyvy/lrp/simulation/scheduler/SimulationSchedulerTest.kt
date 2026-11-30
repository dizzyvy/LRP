package com.dizzyvy.lrp.simulation.scheduler

import com.dizzyvy.lrp.domain.time.GregorianDate
import com.dizzyvy.lrp.simulation.time.SimulationInstant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class SimulationSchedulerTest {
    @Test
    fun processesDueEventsInStableOrder() {
        val scheduler = SimulationScheduler(
            listOf(
                event("later-date", date = GregorianDate(2025, 1, 2)),
                event("later-phase", phase = 2),
                event("later-priority", priority = 2),
                event("later-sequence", sequence = "z"),
                event("first"),
            ),
        )

        assertEquals(
            listOf("first", "later-sequence", "later-phase", "later-priority", "later-date"),
            generateSequence { scheduler.takeNextDue(instant(GregorianDate(2025, 1, 2))) }
                .map { it.scheduleId }
                .toList(),
        )
    }

    @Test
    fun leavesFutureEventsQueued() {
        val scheduler = SimulationScheduler(listOf(event("today"), event("tomorrow", day = 2)))

        assertEquals("today", scheduler.takeNextDue(instant())?.scheduleId)
        assertNull(scheduler.takeNextDue(instant()))
        assertEquals(listOf("tomorrow"), scheduler.snapshot().map { it.scheduleId })
    }

    @Test
    fun cancellationAndReplacementInvalidateObsoleteQueueEntries() {
        val scheduler = SimulationScheduler<String>()
        scheduler.schedule(event("replaceable", day = 3))

        assertTrue(scheduler.cancel("replaceable"))
        assertFalse(scheduler.cancel("replaceable"))
        scheduler.schedule(event("replaceable", day = 2))
        scheduler.replace(event("replaceable", day = 1, payload = "replacement"))

        val replacement = scheduler.takeNextDue(instant(GregorianDate(2025, 1, 3)))
        assertEquals("replacement", replacement?.payload)
        assertNull(scheduler.takeNextDue(instant(GregorianDate(2025, 1, 3))))
        assertTrue(scheduler.snapshot().isEmpty())
    }

    @Test
    fun snapshotContainsOnlyActiveEventsAndCanRebuildTheQueue() {
        val original = SimulationScheduler(
            listOf(event("first"), event("cancelled", day = 2), event("third", day = 3)),
        )
        original.cancel("cancelled")
        val restored = SimulationScheduler(original.snapshot())

        assertEquals(
            listOf("first", "third"),
            generateSequence { restored.takeNextDue(instant(GregorianDate(2025, 1, 3))) }
                .map { it.scheduleId }
                .toList(),
        )
    }

    @Test
    fun rejectsDuplicateActiveScheduleIdsAndBlankIdentifiers() {
        val scheduler = SimulationScheduler<String>()
        scheduler.schedule(event("same"))

        assertThrows(IllegalArgumentException::class.java) {
            scheduler.schedule(event("same", day = 2))
        }
        assertThrows(IllegalArgumentException::class.java) {
            event(" ", payload = "invalid")
        }
        assertThrows(IllegalArgumentException::class.java) {
            event("missing-owner", ownerId = " ")
        }
    }

    private fun event(
        id: String,
        day: Int = 1,
        date: GregorianDate = GregorianDate(2025, 1, day),
        priority: Int = 1,
        phase: Int = 1,
        sequence: String = id,
        ownerId: String = "life-1",
        payload: String = id,
    ) = ScheduledEvent(
        scheduleId = id,
        ownerId = ownerId,
        dueInstant = instant(date),
        priorityClass = priority,
        systemPhase = phase,
        sequenceId = sequence,
        payload = payload,
    )

    private fun instant(date: GregorianDate = GregorianDate(2025, 1, 1)) =
        SimulationInstant(date)
}
