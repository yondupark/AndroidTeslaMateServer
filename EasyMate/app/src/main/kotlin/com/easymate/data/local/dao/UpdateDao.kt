package com.easymate.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.easymate.data.local.entity.UpdateEntity

@Dao
interface UpdateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(update: UpdateEntity): Long

    @Update
    suspend fun update(update: UpdateEntity): Int

    @Query("SELECT * FROM updates WHERE carId = :carId ORDER BY startDate DESC LIMIT 1")
    suspend fun getLatestUpdate(carId: Long): UpdateEntity?

    @Query("SELECT * FROM updates ORDER BY startDate DESC LIMIT :limit")
    suspend fun getRecentUpdates(limit: Int): List<UpdateEntity>

    @Query("SELECT version FROM updates ORDER BY startDate DESC LIMIT 1")
    suspend fun getLatestVersion(): String?

    @Query("DELETE FROM updates WHERE id = :id")
    suspend fun deleteById(id: Long)
}
