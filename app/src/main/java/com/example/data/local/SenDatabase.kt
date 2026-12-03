package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.CircuitInfo
import com.example.data.model.DailySenStat
import com.example.data.model.ParteReport
import com.example.data.model.ThermalPlant

@Database(
    entities = [
        ParteReport::class,
        ThermalPlant::class,
        CircuitInfo::class,
        DailySenStat::class
    ],
    version = 2,
    exportSchema = false
)
abstract class SenDatabase : RoomDatabase() {
    abstract fun senDao(): SenDao

    companion object {
        @Volatile
        private var INSTANCE: SenDatabase? = null

        fun getInstance(context: Context): SenDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SenDatabase::class.java,
                    "pulso_sen_pilot.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
