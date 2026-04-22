package com.easymate.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "positions",
    foreignKeys = [
        ForeignKey(entity = CarEntity::class, parentColumns = ["id"], childColumns = ["carId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = DriveEntity::class, parentColumns = ["id"], childColumns = ["driveId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index("carId"), Index("driveId")]
)
data class PositionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val carId: Long,
    val driveId: Long?,
    val date: Long,
    val latitude: Double,
    val longitude: Double,
    val elevation: Int?,
    val speed: Int?,
    val power: Int?,
    val odometer: Double?,
    val idealBatteryRangeKm: Double?,
    val estBatteryRangeKm: Double?,
    val ratedBatteryRangeKm: Double?,
    val batteryLevel: Int?,
    val usableBatteryLevel: Int?,
    val batteryHeater: Boolean?,
    val batteryHeaterOn: Boolean?,
    val batteryHeaterNoPower: Boolean?,
    val outsideTemp: Double?,
    val insideTemp: Double?,
    val fanStatus: Int?,
    val driverTempSetting: Double?,
    val passengerTempSetting: Double?,
    val isClimateOn: Boolean?,
    val isRearDefrosterOn: Boolean?,
    val isFrontDefrosterOn: Boolean?,
    val tpmsPressureFl: Double?,
    val tpmsPressureFr: Double?,
    val tpmsPressureRl: Double?,
    val tpmsPressureRr: Double?
)
