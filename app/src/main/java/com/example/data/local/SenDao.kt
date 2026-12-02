package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.CircuitInfo
import com.example.data.model.DailySenStat
import com.example.data.model.ParteReport
import com.example.data.model.ThermalPlant
import kotlinx.coroutines.flow.Flow

@Dao
interface SenDao {
    @Query("SELECT * FROM partes ORDER BY timestampEpochMs DESC")
    fun observeAllPartes(): Flow<List<ParteReport>>

    @Query("SELECT COUNT(*) FROM partes")
    suspend fun countPartes(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParte(parte: ParteReport): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPartes(partes: List<ParteReport>)

    @Query("SELECT * FROM thermal_plants ORDER BY isCriticalNationalImpact DESC, status ASC, name ASC")
    fun observeThermalPlants(): Flow<List<ThermalPlant>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThermalPlants(plants: List<ThermalPlant>)

    @Query("SELECT * FROM circuits ORDER BY isStarred DESC, province ASC, circuitCode ASC")
    fun observeCircuits(): Flow<List<CircuitInfo>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCircuits(circuits: List<CircuitInfo>)

    @Query("UPDATE circuits SET isStarred = :starred WHERE id = :circuitId")
    suspend fun updateCircuitStarred(circuitId: String, starred: Boolean)

    @Query("SELECT * FROM daily_stats ORDER BY dateKey ASC")
    fun observeDailyStats(): Flow<List<DailySenStat>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyStats(stats: List<DailySenStat>)
}
