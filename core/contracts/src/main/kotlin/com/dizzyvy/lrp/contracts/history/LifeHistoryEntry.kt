package com.dizzyvy.lrp.contracts.history

import com.dizzyvy.lrp.domain.identity.LifeHistoryId
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.time.GregorianDate

data class LifeHistoryEntry(
    val lifeId: LifeId,
    val entryId: LifeHistoryId,
    val date: GregorianDate,
    val sequence: Long,
    val systemKey: String,
    val factKey: String,
    val payload: ByteArray,
) {
    init {
        require(sequence >= 0) { "Within-date history sequence cannot be negative." }
        require(systemKey.isNotBlank()) { "History system key cannot be blank." }
        require(factKey.isNotBlank()) { "History fact key cannot be blank." }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is LifeHistoryEntry) return false
        return lifeId == other.lifeId &&
            entryId == other.entryId &&
            date == other.date &&
            sequence == other.sequence &&
            systemKey == other.systemKey &&
            factKey == other.factKey &&
            payload.contentEquals(other.payload)
    }

    override fun hashCode(): Int {
        var result = lifeId.hashCode()
        result = 31 * result + entryId.hashCode()
        result = 31 * result + date.hashCode()
        result = 31 * result + sequence.hashCode()
        result = 31 * result + systemKey.hashCode()
        result = 31 * result + factKey.hashCode()
        result = 31 * result + payload.contentHashCode()
        return result
    }
}

interface LifeHistoryStore {
    suspend fun append(entry: LifeHistoryEntry)

    suspend fun load(lifeId: LifeId): List<LifeHistoryEntry>

    suspend fun delete(lifeId: LifeId)
}
