package com.dizzyvy.lrp.data.local

import com.dizzyvy.lrp.contracts.history.LifeHistoryEntry
import com.dizzyvy.lrp.contracts.history.LifeHistoryStore
import com.dizzyvy.lrp.domain.identity.LifeHistoryId
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.time.GregorianDate

class RoomLifeHistoryStore(
    private val dao: LifeHistoryDao,
) : LifeHistoryStore {
    override suspend fun append(entry: LifeHistoryEntry) {
        dao.append(
            LifeHistoryEntryEntity(
                entryId = entry.entryId.value,
                lifeId = entry.lifeId.value,
                year = entry.date.year,
                month = entry.date.month,
                day = entry.date.day,
                sequence = entry.sequence,
                systemKey = entry.systemKey,
                factKey = entry.factKey,
                payload = entry.payload.copyOf(),
            ),
        )
    }

    override suspend fun load(lifeId: LifeId): List<LifeHistoryEntry> =
        dao.loadByLifeId(lifeId.value).map { entity ->
            LifeHistoryEntry(
                lifeId = LifeId(entity.lifeId),
                entryId = LifeHistoryId(entity.entryId),
                date = GregorianDate(entity.year, entity.month, entity.day),
                sequence = entity.sequence,
                systemKey = entity.systemKey,
                factKey = entity.factKey,
                payload = entity.payload.copyOf(),
            )
        }

    override suspend fun delete(lifeId: LifeId) {
        dao.deleteByLifeId(lifeId.value)
    }
}
