package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object CubaProvinces {
    val ALL: List<String> = listOf(
        "Pinar del Río",
        "Artemisa",
        "La Habana",
        "Mayabeque",
        "Matanzas",
        "Cienfuegos",
        "Villa Clara",
        "Sancti Spíritus",
        "Ciego de Ávila",
        "Camagüey",
        "Las Tunas",
        "Holguín",
        "Granma",
        "Santiago de Cuba",
        "Guantánamo",
        "Isla de la Juventud"
    )
}

enum class ParteScope(val label: String) {
    NACIONAL("Nacional"),
    PROVINCIAL("Provincial")
}

enum class PlantStatus(val label: String) {
    OPERATIVA("En línea"),
    LIMITADA("Limitada"),
    AVERIA("Avería"),
    MANTENIMIENTO("Mantenimiento")
}

enum class CircuitStatus(val label: String) {
    AFECTADO("Con afectación"),
    PROXIMO("Próximo corte"),
    CON_SERVICIO("Con servicio")
}

@Entity(
    tableName = "partes",
    indices = [Index(value = ["externalId"], unique = true)]
)
data class ParteReport(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val externalId: String = "",
    val title: String,
    val channelName: String,
    val channelHandle: String,
    val isOfficialChannel: Boolean,
    val scope: String, // "NACIONAL" or "PROVINCIAL"
    val province: String?, // null if national
    val timestampEpochMs: Long,
    val timestampDisplay: String,
    val dateKey: String, // yyyy-MM-dd
    val demandMw: Int,
    val availabilityMw: Int,
    val deficitMw: Int,
    val affectedCircuitsSummary: String,
    val plantIncidentSummary: String?,
    val fullText: String,
    val sourceNote: String,
    val sourceUrl: String? = null,
    val isLiveNetworkSource: Boolean = false
)

@Entity(tableName = "thermal_plants")
data class ThermalPlant(
    @PrimaryKey val id: String,
    val name: String,
    val shortName: String,
    val province: String,
    val unitStatusSummary: String,
    val status: String, // PlantStatus.name
    val availableMw: Int,
    val capacityMw: Int,
    val incidentNote: String,
    val lastUpdated: String,
    val isCriticalNationalImpact: Boolean
)

@Entity(tableName = "circuits")
data class CircuitInfo(
    @PrimaryKey val id: String,
    val province: String,
    val circuitCode: String,
    val municipality: String,
    val sectors: String,
    val blockName: String,
    val status: String, // CircuitStatus.name
    val affectedSince: String,
    val estimatedRestore: String,
    val sourceChannel: String,
    val isOfficialSource: Boolean,
    val isStarred: Boolean = false
)

@Entity(tableName = "daily_stats")
data class DailySenStat(
    @PrimaryKey val dateKey: String, // yyyy-MM-dd
    val dayLabel: String, // e.g., "02 Dic"
    val monthKey: String, // yyyy-MM
    val monthLabel: String, // e.g., "Dic 2026"
    val maxDemandMw: Int,
    val availabilityAtPeakMw: Int,
    val maxDeficitMw: Int,
    val outageHoursAvg: Float,
    val mainPlantIssue: String,
    val officialReportsCount: Int,
    val communityReportsCount: Int
)

data class MonthlySummary(
    val monthKey: String,
    val monthLabel: String,
    val avgDeficitMw: Int,
    val peakDeficitMw: Int,
    val avgDemandMw: Int,
    val avgOutageHours: Float,
    val criticalDaysCount: Int,
    val totalReports: Int
)

data class AlertPreferences(
    val notificationsEnabled: Boolean = true,
    val preferredProvince: String = "La Habana",
    val subscribedProvinces: Set<String> = setOf("La Habana", "Matanzas"),
    val officialChannelsOnly: Boolean = true,
    val notifyPlantOutages: Boolean = true,
    val deficitThresholdMw: Int = 1000,
    val autoBackgroundSync: Boolean = true,
    val lastSyncEpochMs: Long = 0L,
    val customSources: Set<String> = emptySet()
)

enum class SourceKind(val label: String) {
    RSS_FEED("RSS / Web"),
    NEWS_AGGREGATOR("Noticias en vivo"),
    TELEGRAM_PUBLIC("Telegram público")
}

data class TrackedTelegramChannel(
    val handle: String,
    val displayName: String,
    val scopeLabel: String,
    val province: String?,
    val isOfficial: Boolean,
    val kind: SourceKind,
    val endpointUrl: String,
    val description: String
)

data class LiveSourceStatus(
    val sourceName: String,
    val handleOrDomain: String,
    val kind: SourceKind,
    val isSuccess: Boolean,
    val itemsFound: Int,
    val detailMessage: String
)

data class ProvinceGridSnapshot(
    val province: String,
    val shortCode: String,
    val demandMw: Int,
    val deficitMw: Int,
    val availabilityMw: Int,
    val isDirectReport: Boolean,
    val sourceLabel: String,
    val latestParte: ParteReport?,
    val reportsCount: Int
) {
    val deficitRatio: Float
        get() = if (demandMw > 0) (deficitMw.toFloat() / demandMw.toFloat()).coerceIn(0f, 1f) else 0f
}
