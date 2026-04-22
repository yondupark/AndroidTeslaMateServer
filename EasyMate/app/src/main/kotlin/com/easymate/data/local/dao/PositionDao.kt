package com.easymate.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.easymate.data.local.entity.PositionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PositionDao {
    @Query("SELECT * FROM positions WHERE driveId = :driveId ORDER BY date ASC")
    fun getPositionsForDrive(driveId: Long): Flow<List<PositionEntity>>

    @Query("SELECT * FROM positions GROUP BY latitude, longitude ORDER BY MAX(date) DESC LIMIT :limit")
    suspend fun getUniqueLocations(limit: Int): List<PositionEntity>

    @Query("SELECT * FROM positions ORDER BY date DESC LIMIT :limit")
    suspend fun getRecentPositions(limit: Int): List<PositionEntity>

    @Query("SELECT * FROM positions ORDER BY date DESC LIMIT 1")
    suspend fun getLatestPosition(): PositionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(position: PositionEntity): Long
}
