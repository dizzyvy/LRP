package com.dizzyvy.lrp.data.local

import com.dizzyvy.lrp.contracts.persistence.LifeSnapshot
import com.dizzyvy.lrp.contracts.persistence.LifeSnapshotStore
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.simulation.SimulationRevision

class RoomLifeSnapshotStore(
    private val dao: LifeSnapshotDao,
) : LifeSnapshotStore {
    override suspend fun lifeIds(): List<LifeId> =
        dao.lifeIds().map(::LifeId)

    override suspend fun load(lifeId: LifeId): LifeSnapshot? =
        dao.findByLifeId(lifeId.value)?.let { entity ->
            LifeSnapshot(
                lifeId = LifeId(entity.lifeId),
                revision = SimulationRevision(entity.revision),
                snapshotSchemaVersion = entity.snapshotSchemaVersion,
                rulesetVersion = entity.rulesetVersion,
                contentSetVersion = entity.contentSetVersion,
                payload = entity.payload.copyOf(),
            )
        }

    override suspend fun save(snapshot: LifeSnapshot) {
        dao.upsert(
            LifeSnapshotEntity(
                lifeId = snapshot.lifeId.value,
                revision = snapshot.revision.value,
                snapshotSchemaVersion = snapshot.snapshotSchemaVersion,
                rulesetVersion = snapshot.rulesetVersion,
                contentSetVersion = snapshot.contentSetVersion,
                payload = snapshot.payload.copyOf(),
            ),
        )
    }

    override suspend fun delete(lifeId: LifeId) {
        dao.deleteByLifeId(lifeId.value)
    }
}
