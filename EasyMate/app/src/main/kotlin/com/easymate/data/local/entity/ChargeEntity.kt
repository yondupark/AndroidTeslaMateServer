package com.easymate.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Mirrors TeslaMate's Log.Charge schema.
 * Individual charge data points within a charging session.
 */
@Entity(
    tableName = "charges",
    foreignKeys = [
        ForeignKey(entity = ChargingProcessEntity::class, parentColumns = ["id"], childColumns = ["chargingProcessId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("chargingProcessId")]
)
data class ChargeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val chargingProcessId: Long,
    val date: Long,
    val batteryHeater: Boolean?,
    val batteryHeaterOn: Boolean?,
    val batteryHeaterNoPower: Boolean?,
    val batteryLevel: Int?,
    val usableBatteryLevel: Int?,
    val chargeEnergyAdded: Double?,
    val chargerActualCurrent: Int?,
    val chargerPhases: Int?,
    val chargerPilotCurrent: Int?,
    val chargerPower: Int?,
    val chargerVoltage: Int?,
    val connChargeCable: String?,
    val fastChargerPresent: Boolean?,
    val fastChargerBrand: String?,
    val fastChargerType: String?,
    val idealBatteryRangeKm: Double?,
    val ratedBatteryRangeKm: Double?,
    val notEnoughPowerToHeat: Boolean?,
    val outsideTemp: Double?
)

