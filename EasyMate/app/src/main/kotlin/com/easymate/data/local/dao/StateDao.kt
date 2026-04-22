package com.easymate.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.easymate.data.local.entity.StateEntity

@Dao
interface StateDao {
    /**
     * Get the current (open) state for a car — the one with null endDate.
     * Mirrors TeslaMate's Log.get_current_state/1
     */
    @Query("SELECT * FROM states WHERE carId = :carId AND endDate IS NULL LIMIT 1")
    suspend fun getCurrentState(carId: Long): StateEntity?

    /**
     * Get all states
     */
    @Query("SELECT * FROM states ORDER BY startDate DESC")
    suspend fun getAllStates(): List<StateEntity>

    /**
     * Get recent states (latest N)
     */
    @Query("SELECT * FROM states ORDER BY startDate DESC LIMIT :limit")
    suspend fun getRecentStates(limit: Int): List<StateEntity>

    /**
     * Start a new state. If there's already an open state, close it first.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(state: StateEntity): Long

    @Update
    suspend fun update(state: StateEntity): Int

    @Query("SELECT * FROM states WHERE carId = :carId ORDER BY startDate DESC LIMIT 1")
    suspend fun getLatestState(carId: Long): StateEntity?
}
