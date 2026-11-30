package com.dizzyvy.lrp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        LifeSnapshotEntity::class,
        LifeHistoryEntryEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class LrpDatabase : RoomDatabase() {
    abstract fun lifeSnapshotDao(): LifeSnapshotDao

    abstract fun lifeHistoryDao(): LifeHistoryDao
}
