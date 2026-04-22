package com.easymate.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.easymate.data.local.entity.DriveEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DriveDao {
    @Query("SELECT * FROM drives WHERE carId = :carId ORDER BY startDate DESC")
    fun getDrivesForCar(carId: Long): Flow<List<DriveEntity>>

    @Query("SELECT * FROM drives WHERE id = :id")
    suspend fun getById(id: Long): DriveEntity?

    @Query("SELECT * FROM drives ORDER BY startDate DESC LIMIT :limit")
    suspend fun getRecentDrives(limit: Int): List<DriveEntity>

    @Query("SELECT * FROM drives ORDER BY startDate DESC")
    suspend fun getAllDrives(): List<DriveEntity>

    @Query("SELECT * FROM drives WHERE startDate BETWEEN :startTime AND :endTime ORDER BY startDate DESC")
    suspend fun getDrivesBetween(startTime: Long, endTime: Long): List<DriveEntity>

    @Query("SELECT COALESCE(SUM(distance), 0.0) FROM drives WHERE startDate >= :since")
    suspend fun getTotalDistance(since: Long): Double

    @Query("SELECT * FROM drives WHERE endDate IS NULL LIMIT 1")
    suspend fun getActiveDrive(): DriveEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(drive: DriveEntity): Long

    @Update
    suspend fun update(drive: DriveEntity): Int
}

