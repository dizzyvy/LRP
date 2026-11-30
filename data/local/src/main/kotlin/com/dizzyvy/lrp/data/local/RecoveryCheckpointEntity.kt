package com.dizzyvy.lrp.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity

@Entity(
    tableName = "recovery_checkpoints",
    primaryKeys = ["life_id", "command_id"],
)
data class RecoveryCheckpointEntity(
    @ColumnInfo(name = "life_id")
    val lifeId: String,

    @ColumnInfo(name = "command_id")
    val commandId: String,

    @ColumnInfo(name = "base_revision")
    val baseRevision: Long,

    @ColumnInfo(name = "progress")
    val progress: ByteArray,
)
