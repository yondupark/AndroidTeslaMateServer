package com.easymate.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.easymate.data.local.dao.*
import com.easymate.data.local.entity.*

@Database(
    entities = [
        CarEntity::class,
        DriveEntity::class,
        ChargeEntity::class,
        PositionEntity::class,
        StateEntity::class,
        ChargingProcessEntity::class,
        UpdateEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun carDao(): CarDao
    abstract fun driveDao(): DriveDao
    abstract fun chargeDao(): ChargeDao
    abstract fun positionDao(): PositionDao
    abstract fun stateDao(): StateDao
    abstract fun chargingProcessDao(): ChargingProcessDao
    abstract fun updateDao(): UpdateDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "easymate_database"
                )
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

