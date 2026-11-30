package com.dizzyvy.lrp.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity

@Entity(
    tableName = "command_journal",
    primaryKeys = ["life_id", "command_id"],
)
data class CommandJournalEntity(
    @ColumnInfo(name = "life_id")
    val lifeId: String,

    @ColumnInfo(name = "command_id")
    val commandId: String,

    @ColumnInfo(name = "base_revision")
    val baseRevision: Long,

    @ColumnInfo(name = "status")
    val status: String,

    @ColumnInfo(name = "payload")
    val payload: ByteArray,

    @ColumnInfo(name = "receipt_revision")
    val receiptRevision: Long?,

    @ColumnInfo(name = "outcome")
    val outcome: ByteArray?,
)
