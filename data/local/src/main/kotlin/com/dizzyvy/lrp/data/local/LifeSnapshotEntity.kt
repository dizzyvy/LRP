package com.dizzyvy.lrp.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "life_snapshots")
data class LifeSnapshotEntity(
    @PrimaryKey
    @ColumnInfo(name = "life_id")
    val lifeId: String,

    @ColumnInfo(name = "revision")
    val revision: Long,

    @ColumnInfo(name = "snapshot_schema_version")
    val snapshotSchemaVersion: Int,

    @ColumnInfo(name = "ruleset_version")
    val rulesetVersion: String,

    @ColumnInfo(name = "content_set_version")
    val contentSetVersion: String,

    @ColumnInfo(name = "payload")
    val payload: ByteArray,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is LifeSnapshotEntity) return false
        return lifeId == other.lifeId &&
            revision == other.revision &&
            snapshotSchemaVersion == other.snapshotSchemaVersion &&
            rulesetVersion == other.rulesetVersion &&
            contentSetVersion == other.contentSetVersion &&
            payload.contentEquals(other.payload)
    }

    override fun hashCode(): Int {
        var result = lifeId.hashCode()
        result = 31 * result + revision.hashCode()
        result = 31 * result + snapshotSchemaVersion
        result = 31 * result + rulesetVersion.hashCode()
        result = 31 * result + contentSetVersion.hashCode()
        result = 31 * result + payload.contentHashCode()
        return result
    }
}
