package com.dizzyvy.lrp.contracts.persistence

import com.dizzyvy.lrp.domain.identity.CommandId
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.simulation.SimulationRevision

enum class PersistedCommandStatus {
    ATTEMPTED,
    IN_PROGRESS,
    COMMITTED,
    REJECTED,
    FAILED,
    CANCELLED,
}

data class PersistedCommandJournalEntry(
    val lifeId: LifeId,
    val commandId: CommandId,
    val baseRevision: SimulationRevision,
    val status: PersistedCommandStatus,
    val payload: ByteArray,
    val receiptRevision: SimulationRevision? = null,
    val outcome: ByteArray? = null,
) {
    init {
        require((status == PersistedCommandStatus.COMMITTED) == (receiptRevision != null)) {
            "Only committed journal entries have a receipt revision."
        }
        receiptRevision?.let { revision ->
            require(revision > baseRevision) {
                "A committed command must advance the life revision."
            }
        }
        require((status == PersistedCommandStatus.COMMITTED) == (outcome != null)) {
            "Only committed journal entries have an outcome."
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PersistedCommandJournalEntry) return false
        return lifeId == other.lifeId &&
            commandId == other.commandId &&
            baseRevision == other.baseRevision &&
            status == other.status &&
            payload.contentEquals(other.payload) &&
            receiptRevision == other.receiptRevision &&
            outcome.contentEquals(other.outcome)
    }

    override fun hashCode(): Int {
        var result = lifeId.hashCode()
        result = 31 * result + commandId.hashCode()
        result = 31 * result + baseRevision.hashCode()
        result = 31 * result + status.hashCode()
        result = 31 * result + payload.contentHashCode()
        result = 31 * result + (receiptRevision?.hashCode() ?: 0)
        result = 31 * result + (outcome?.contentHashCode() ?: 0)
        return result
    }
}

data class RecoveryCheckpoint(
    val lifeId: LifeId,
    val commandId: CommandId,
    val baseRevision: SimulationRevision,
    val progress: ByteArray,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is RecoveryCheckpoint) return false
        return lifeId == other.lifeId &&
            commandId == other.commandId &&
            baseRevision == other.baseRevision &&
            progress.contentEquals(other.progress)
    }

    override fun hashCode(): Int {
        var result = lifeId.hashCode()
        result = 31 * result + commandId.hashCode()
        result = 31 * result + baseRevision.hashCode()
        result = 31 * result + progress.contentHashCode()
        return result
    }
}

interface CommandJournalStore {
    suspend fun load(lifeId: LifeId): List<PersistedCommandJournalEntry>

    suspend fun find(lifeId: LifeId, commandId: CommandId): PersistedCommandJournalEntry?

    suspend fun save(entry: PersistedCommandJournalEntry)

    suspend fun saveCheckpoint(checkpoint: RecoveryCheckpoint)

    suspend fun loadCheckpoint(
        lifeId: LifeId,
        commandId: CommandId,
    ): RecoveryCheckpoint?

    suspend fun deleteCheckpoint(lifeId: LifeId, commandId: CommandId)
}
