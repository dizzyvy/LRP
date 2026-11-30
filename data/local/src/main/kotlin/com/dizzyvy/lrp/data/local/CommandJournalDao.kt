package com.dizzyvy.lrp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CommandJournalDao {
    @Query("SELECT * FROM command_journal WHERE life_id = :lifeId")
    suspend fun loadByLifeId(lifeId: String): List<CommandJournalEntity>

    @Query(
        "SELECT * FROM command_journal WHERE life_id = :lifeId AND command_id = :commandId",
    )
    suspend fun find(lifeId: String, commandId: String): CommandJournalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(entry: CommandJournalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCheckpoint(checkpoint: RecoveryCheckpointEntity)

    @Query(
        "SELECT * FROM recovery_checkpoints WHERE life_id = :lifeId AND command_id = :commandId",
    )
    suspend fun loadCheckpoint(lifeId: String, commandId: String): RecoveryCheckpointEntity?

    @Query(
        "DELETE FROM recovery_checkpoints WHERE life_id = :lifeId AND command_id = :commandId",
    )
    suspend fun deleteCheckpoint(lifeId: String, commandId: String)
}
