package com.easymate.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.easymate.data.local.entity.ChargingProcessEntity

@Dao
interface ChargingProcessDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(chargingProcess: ChargingProcessEntity): Long

    @Update
    suspend fun update(chargingProcess: ChargingProcessEntity): Int

    @Query("SELECT * FROM charging_processes WHERE id = :id")
    suspend fun getById(id: Long): ChargingProcessEntity?

    @Query("SELECT * FROM charging_processes WHERE carId = :carId AND endDate IS NULL ORDER BY startDate DESC LIMIT 1")
    suspend fun getActiveProcess(carId: Long): ChargingProcessEntity?

    @Query("SELECT * FROM charging_processes WHERE endDate IS NULL LIMIT 1")
    suspend fun getActiveChargingProcess(): ChargingProcessEntity?

    @Query("SELECT * FROM charging_processes WHERE carId = :carId ORDER BY startDate DESC")
    suspend fun getProcessesForCar(carId: Long): List<ChargingProcessEntity>

    @Query("SELECT * FROM charging_processes ORDER BY startDate DESC LIMIT :limit")
    suspend fun getRecentSessions(limit: Int): List<ChargingProcessEntity>
}
