package com.easymate.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "drives",
    foreignKeys = [
        ForeignKey(entity = CarEntity::class, parentColumns = ["id"], childColumns = ["carId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("carId")]
)
data class DriveEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val carId: Long,
    val startDate: Long,
    val endDate: Long?,
    val outsideTempAvg: Double?,
    val insideTempAvg: Double?,
    val speedMax: Int?,
    val powerMax: Int?,
    val powerMin: Int?,
    val startIdealRangeKm: Double?,
    val endIdealRangeKm: Double?,
    val startRatedRangeKm: Double?,
    val endRatedRangeKm: Double?,
    val startKm: Double?,
    val endKm: Double?,
    val distance: Double?,
    val durationMin: Int?,
    val ascent: Int?,
    val descent: Int?
)
