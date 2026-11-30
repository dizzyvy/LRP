package com.dizzyvy.lrp.contracts.history

import com.dizzyvy.lrp.domain.identity.LifeHistoryId
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.time.GregorianDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LifeHistoryEntryTest {
    @Test
    fun retainsChronologicalFactIdentityAndPayload() {
        val entry = entry()

        assertEquals(LifeId("life-1"), entry.lifeId)
        assertEquals(LifeHistoryId("history-1"), entry.entryId)
        assertEquals(GregorianDate(2025, 1, 2), entry.date)
        assertEquals(3L, entry.sequence)
        assertEquals("life", entry.systemKey)
        assertEquals("birthday", entry.factKey)
        assertEquals(byteArrayOf(1, 2, 3).toList(), entry.payload.toList())
    }

    @Test
    fun rejectsInvalidHistoryOrderingOrKeys() {
        assertThrows(IllegalArgumentException::class.java) {
            entry(sequence = -1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            entry(systemKey = " ")
        }
        assertThrows(IllegalArgumentException::class.java) {
            entry(factKey = "")
        }
    }

    private fun entry(
        sequence: Long = 3,
        systemKey: String = "life",
        factKey: String = "birthday",
    ) = LifeHistoryEntry(
        lifeId = LifeId("life-1"),
        entryId = LifeHistoryId("history-1"),
        date = GregorianDate(2025, 1, 2),
        sequence = sequence,
        systemKey = systemKey,
        factKey = factKey,
        payload = byteArrayOf(1, 2, 3),
    )
}
