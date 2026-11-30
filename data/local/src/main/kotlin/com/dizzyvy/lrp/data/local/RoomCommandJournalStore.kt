package com.dizzyvy.lrp.data.local

import com.dizzyvy.lrp.contracts.persistence.CommandJournalStore
import com.dizzyvy.lrp.contracts.persistence.PersistedCommandJournalEntry
import com.dizzyvy.lrp.contracts.persistence.PersistedCommandStatus
import com.dizzyvy.lrp.contracts.persistence.RecoveryCheckpoint
import com.dizzyvy.lrp.domain.identity.CommandId
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.simulation.SimulationRevision

class RoomCommandJournalStore(
    private val dao: CommandJournalDao,
) : CommandJournalStore {
    override suspend fun load(lifeId: LifeId): List<PersistedCommandJournalEntry> =
        dao.loadByLifeId(lifeId.value).map(::toContract)

    override suspend fun find(
        lifeId: LifeId,
        commandId: CommandId,
    ): PersistedCommandJournalEntry? =
        dao.find(lifeId.value, commandId.value)?.let(::toContract)

    override suspend fun save(entry: PersistedCommandJournalEntry) {
        dao.save(
            CommandJournalEntity(
                lifeId = entry.lifeId.value,
                commandId = entry.commandId.value,
                baseRevision = entry.baseRevision.value,
                status = entry.status.name,
                payload = entry.payload.copyOf(),
                receiptRevision = entry.receiptRevision?.value,
                outcome = entry.outcome?.copyOf(),
            ),
        )
    }

    override suspend fun saveCheckpoint(checkpoint: RecoveryCheckpoint) {
        dao.saveCheckpoint(
            RecoveryCheckpointEntity(
                lifeId = checkpoint.lifeId.value,
                commandId = checkpoint.commandId.value,
                baseRevision = checkpoint.baseRevision.value,
                progress = checkpoint.progress.copyOf(),
            ),
        )
    }

    override suspend fun loadCheckpoint(
        lifeId: LifeId,
        commandId: CommandId,
    ): RecoveryCheckpoint? =
        dao.loadCheckpoint(lifeId.value, commandId.value)?.let { entity ->
            RecoveryCheckpoint(
                lifeId = LifeId(entity.lifeId),
                commandId = CommandId(entity.commandId),
                baseRevision = SimulationRevision(entity.baseRevision),
                progress = entity.progress.copyOf(),
            )
        }

    override suspend fun deleteCheckpoint(lifeId: LifeId, commandId: CommandId) {
        dao.deleteCheckpoint(lifeId.value, commandId.value)
    }

    private fun toContract(entity: CommandJournalEntity): PersistedCommandJournalEntry =
        PersistedCommandJournalEntry(
            lifeId = LifeId(entity.lifeId),
            commandId = CommandId(entity.commandId),
            baseRevision = SimulationRevision(entity.baseRevision),
            status = PersistedCommandStatus.valueOf(entity.status),
            payload = entity.payload.copyOf(),
            receiptRevision = entity.receiptRevision?.let(::SimulationRevision),
            outcome = entity.outcome?.copyOf(),
        )
}
