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

    @Query("SELECT * FROM partes WHERE externalId = :externalId LIMIT 1")
    suspend fun getParteByExternalId(externalId: String): ParteReport?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertParteIgnore(parte: ParteReport): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParte(parte: ParteReport): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPartesIgnore(partes: List<ParteReport>): List<Long>

    @Query("DELETE FROM partes WHERE isLiveNetworkSource = 0")
    suspend fun clearPilotSeedPartes()

    @Query("SELECT * FROM thermal_plants ORDER BY isCriticalNationalImpact DESC, status ASC, name ASC")
    fun observeThermalPlants(): Flow<List<ThermalPlant>>

    @Query("SELECT * FROM thermal_plants")
    suspend fun getAllThermalPlants(): List<ThermalPlant>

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

    @Query("SELECT * FROM daily_stats WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyStatByDate(dateKey: String): DailySenStat?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyStat(stat: DailySenStat)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyStats(stats: List<DailySenStat>)
}
