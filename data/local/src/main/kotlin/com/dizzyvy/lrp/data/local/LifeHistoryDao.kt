package com.dizzyvy.lrp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface LifeHistoryDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun append(entity: LifeHistoryEntryEntity)

    @Query(
        """
        SELECT * FROM life_history
        WHERE life_id = :lifeId
        ORDER BY year ASC, month ASC, day ASC, sequence ASC, entry_id ASC
        """,
    )
    suspend fun loadByLifeId(lifeId: String): List<LifeHistoryEntryEntity>

    @Query("DELETE FROM life_history WHERE life_id = :lifeId")
    suspend fun deleteByLifeId(lifeId: String)
}
