package com.dizzyvy.lrp.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "life_history",
    indices = [
        androidx.room.Index(
            value = ["life_id", "year", "month", "day", "sequence"],
        ),
    ],
)
data class LifeHistoryEntryEntity(
    @PrimaryKey
    @ColumnInfo(name = "entry_id")
    val entryId: String,

    @ColumnInfo(name = "life_id")
    val lifeId: String,

    @ColumnInfo(name = "year")
    val year: Int,

    @ColumnInfo(name = "month")
    val month: Int,

    @ColumnInfo(name = "day")
    val day: Int,

    @ColumnInfo(name = "sequence")
    val sequence: Long,

    @ColumnInfo(name = "system_key")
    val systemKey: String,

    @ColumnInfo(name = "fact_key")
    val factKey: String,

    @ColumnInfo(name = "payload")
    val payload: ByteArray,
)
