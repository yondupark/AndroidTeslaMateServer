package com.easymate.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cars")
data class CarEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val eid: Long,
    val vid: Long,
    val vin: String,
    val name: String?,
    val model: String?,
    val efficiency: Float?,
    val trimBadging: String?,
    val marketingName: String?,
    val exteriorColor: String?,
    val wheelType: String?,
    val spoilerType: String?,
    val displayPriority: Int?
)
