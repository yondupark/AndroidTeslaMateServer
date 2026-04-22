package com.easymate.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Mirrors TeslaMate's Log.State schema.
 * Tracks car state transitions (online/asleep/offline) with start/end times.
 */
@Entity(
    tableName = "states",
    foreignKeys = [
        ForeignKey(entity = CarEntity::class, parentColumns = ["id"], childColumns = ["carId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("carId")]
)
data class StateEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val carId: Long,
    val state: String,  // "online", "asleep", "offline"
    val startDate: Long,
    val endDate: Long?
)
