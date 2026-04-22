package com.easymate.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Mirrors TeslaMate's Log.ChargingProcess schema.
 * Represents a single charging session from start to end.
 */
@Entity(
    tableName = "charging_processes",
    foreignKeys = [
        ForeignKey(entity = CarEntity::class, parentColumns = ["id"], childColumns = ["carId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = PositionEntity::class, parentColumns = ["id"], childColumns = ["positionId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index("carId"), Index("positionId")]
)
data class ChargingProcessEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val carId: Long,
    val positionId: Long?,
    val startDate: Long,
    val endDate: Long?,
    val chargeEnergyAdded: Double?,
    val chargeEnergyUsed: Double?,
    val startIdealRangeKm: Double?,
    val endIdealRangeKm: Double?,
    val startRatedRangeKm: Double?,
    val endRatedRangeKm: Double?,
    val startBatteryLevel: Int?,
    val endBatteryLevel: Int?,
    val durationMin: Int?,
    val outsideTempAvg: Double?,
    val cost: Double?
)
