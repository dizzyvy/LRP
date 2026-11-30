package com.dizzyvy.lrp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface LifeSnapshotDao {
    @Query("SELECT * FROM life_snapshots WHERE life_id = :lifeId")
    suspend fun findByLifeId(lifeId: String): LifeSnapshotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: LifeSnapshotEntity)

    @Query("DELETE FROM life_snapshots WHERE life_id = :lifeId")
    suspend fun deleteByLifeId(lifeId: String)
}
