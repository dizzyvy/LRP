package com.dizzyvy.lrp.contracts.persistence

import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.simulation.SimulationRevision

data class LifeSnapshot(
    val lifeId: LifeId,
    val revision: SimulationRevision,
    val snapshotSchemaVersion: Int,
    val rulesetVersion: String,
    val contentSetVersion: String,
    val payload: ByteArray,
) {
    init {
        require(snapshotSchemaVersion > 0) { "Snapshot schema version must be positive." }
        require(rulesetVersion.isNotBlank()) { "Ruleset version cannot be blank." }
        require(contentSetVersion.isNotBlank()) { "Content set version cannot be blank." }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is LifeSnapshot) return false
        return lifeId == other.lifeId &&
            revision == other.revision &&
            snapshotSchemaVersion == other.snapshotSchemaVersion &&
            rulesetVersion == other.rulesetVersion &&
            contentSetVersion == other.contentSetVersion &&
            payload.contentEquals(other.payload)
    }

    override fun hashCode(): Int {
        var result = lifeId.hashCode()
        result = 31 * result + revision.hashCode()
        result = 31 * result + snapshotSchemaVersion
        result = 31 * result + rulesetVersion.hashCode()
        result = 31 * result + contentSetVersion.hashCode()
        result = 31 * result + payload.contentHashCode()
        return result
    }
}

interface LifeSnapshotStore {
    suspend fun lifeIds(): List<LifeId>

    suspend fun load(lifeId: LifeId): LifeSnapshot?

    suspend fun save(snapshot: LifeSnapshot)

    suspend fun delete(lifeId: LifeId)
}
