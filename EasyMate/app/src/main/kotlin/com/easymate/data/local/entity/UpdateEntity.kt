package com.easymate.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Mirrors TeslaMate's Log.Update schema.
 * Tracks software update events with version and timing.
 */
@Entity(
    tableName = "updates",
    foreignKeys = [
        ForeignKey(entity = CarEntity::class, parentColumns = ["id"], childColumns = ["carId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("carId")]
)
data class UpdateEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val carId: Long,
    val startDate: Long,
    val endDate: Long?,
    val version: String?
)
