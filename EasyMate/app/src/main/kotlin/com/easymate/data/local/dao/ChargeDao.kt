package com.easymate.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.easymate.data.local.entity.ChargeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChargeDao {
    @Query("SELECT * FROM charges WHERE chargingProcessId = :chargingProcessId ORDER BY date ASC")
    fun getChargesForProcess(chargingProcessId: Long): Flow<List<ChargeEntity>>

    @Query("SELECT * FROM charges ORDER BY date DESC LIMIT :limit")
    suspend fun getRecentCharges(limit: Int): List<ChargeEntity>

    @Query("SELECT * FROM charges WHERE date BETWEEN :startTime AND :endTime ORDER BY date DESC")
    suspend fun getChargesBetween(startTime: Long, endTime: Long): List<ChargeEntity>

    @Query("SELECT COALESCE(SUM(chargeEnergyAdded), 0.0) FROM charges WHERE date >= :since")
    suspend fun getTotalEnergyAdded(since: Long): Double

    @Query("SELECT * FROM charges ORDER BY date DESC LIMIT 1")
    suspend fun getLatestCharge(): ChargeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(charge: ChargeEntity): Long
}
