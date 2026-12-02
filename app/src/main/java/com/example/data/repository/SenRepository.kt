package com.example.data.repository

import android.content.Context
import com.example.data.local.AlertPreferencesStore
import com.example.data.local.SenDatabase
import com.example.data.local.SenPilotSeedData
import com.example.data.model.AlertPreferences
import com.example.data.model.CircuitInfo
import com.example.data.model.DailySenStat
import com.example.data.model.MonthlySummary
import com.example.data.model.ParteReport
import com.example.data.model.ThermalPlant
import com.example.data.model.TrackedTelegramChannel
import com.example.data.network.PublicTelegramFetcher
import com.example.data.parser.TelegramParteParser
import com.example.notifications.SenNotificationHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class SenRepository(context: Context) {

    private val dao = SenDatabase.getInstance(context).senDao()
    private val prefsStore = AlertPreferencesStore(context)
    private val telegramFetcher = PublicTelegramFetcher()
    val notificationHelper = SenNotificationHelper(context)

    private var simCounter = 0

    val partesFlow: Flow<List<ParteReport>> = dao.observeAllPartes()
    val thermalPlantsFlow: Flow<List<ThermalPlant>> = dao.observeThermalPlants()
    val circuitsFlow: Flow<List<CircuitInfo>> = dao.observeCircuits()
    val dailyStatsFlow: Flow<List<DailySenStat>> = dao.observeDailyStats()
    val alertPreferencesFlow: Flow<AlertPreferences> = prefsStore.preferencesFlow

    val monthlySummariesFlow: Flow<List<MonthlySummary>> = dailyStatsFlow.map { stats ->
        stats.groupBy { it.monthKey }
            .toSortedMap()
            .map { (monthKey, days) ->
                val avgDeficit = days.map { it.maxDeficitMw }.average().toInt()
                val peakDeficit = days.maxOf { it.maxDeficitMw }
                val avgDemand = days.map { it.maxDemandMw }.average().toInt()
                val avgHours = days.map { it.outageHoursAvg }.average().toFloat()
                val criticalDays = days.count { it.maxDeficitMw >= 1000 }
                val reports = days.sumOf { it.officialReportsCount + it.communityReportsCount }
                MonthlySummary(
                    monthKey = monthKey,
                    monthLabel = days.first().monthLabel,
                    avgDeficitMw = avgDeficit,
                    peakDeficitMw = peakDeficit,
                    avgDemandMw = avgDemand,
                    avgOutageHours = avgHours,
                    criticalDaysCount = criticalDays,
                    totalReports = reports
                )
            }
    }

    val trackedChannels: List<TrackedTelegramChannel> = SenPilotSeedData.trackedChannels

    suspend fun ensureSeeded() {
        notificationHelper.ensureChannel()
        if (dao.countPartes() == 0) {
            val now = System.currentTimeMillis()
            dao.insertPartes(SenPilotSeedData.initialPartes(now))
            dao.insertThermalPlants(SenPilotSeedData.thermalPlants)
            dao.insertCircuits(SenPilotSeedData.initialCircuits)
            dao.insertDailyStats(SenPilotSeedData.initialDailyStats())
        }
    }

    suspend fun toggleCircuitStar(circuitId: String, currentStarred: Boolean) {
        dao.updateCircuitStarred(circuitId, !currentStarred)
    }

    suspend fun simulateIncomingTelegramParte(): Pair<ParteReport, Boolean> {
        val report = SenPilotSeedData.buildSimulatedTelegramUpdate(
            step = simCounter++,
            nowMs = System.currentTimeMillis()
        )
        dao.insertParte(report)
        val prefs = alertPreferencesFlow.first()
        val notified = if (notificationHelper.shouldNotifyForReport(report, prefs)) {
            notificationHelper.postReportNotification(report)
        } else {
            false
        }
        return report to notified
    }

    suspend fun ingestManualParte(
        rawText: String,
        channelHandle: String,
        forceOfficial: Boolean?
    ): Pair<ParteReport, Boolean> {
        val parsed = TelegramParteParser.parseTextToParte(
            rawText = rawText,
            channelHandle = channelHandle,
            forceOfficial = forceOfficial
        )
        dao.insertParte(parsed)
        val prefs = alertPreferencesFlow.first()
        val notified = if (notificationHelper.shouldNotifyForReport(parsed, prefs)) {
            notificationHelper.postReportNotification(parsed)
        } else {
            false
        }
        return parsed to notified
    }

    suspend fun syncPublicTelegramChannel(channelHandle: String): Result<Int> {
        val result = telegramFetcher.fetchLatestFromPublicChannel(channelHandle)
        return result.map { fetchedPartes ->
            dao.insertPartes(fetchedPartes)
            val prefs = alertPreferencesFlow.first()
            fetchedPartes.firstOrNull()?.let { latest ->
                if (notificationHelper.shouldNotifyForReport(latest, prefs)) {
                    notificationHelper.postReportNotification(latest)
                }
            }
            fetchedPartes.size
        }
    }

    suspend fun triggerTestNotification(province: String, onlyOfficial: Boolean): Boolean {
        val sample = ParteReport(
            title = "Alerta SEN · $province",
            channelName = if (onlyOfficial) "Empresa Eléctrica $province" else "Monitor Eléctrico CU",
            channelHandle = if (onlyOfficial) "@ElectricaCuba" else "@MonitorElectricoCU",
            isOfficialChannel = onlyOfficial,
            scope = "PROVINCIAL",
            province = province,
            timestampEpochMs = System.currentTimeMillis(),
            timestampDisplay = "Prueba ahora",
            dateKey = "2026-12-02",
            demandMw = 3180,
            availabilityMw = 1940,
            deficitMw = 1240,
            affectedCircuitsSummary = "Afectación activa en circuitos de $province por déficit nacional de 1,240 MW.",
            plantIncidentSummary = "CTE Renté U5 fuera por avería.",
            fullText = "Notificación de prueba configurada para $province.",
            sourceNote = if (onlyOfficial) "Solo canales oficiales" else "Todos los canales"
        )
        return notificationHelper.postReportNotification(sample, forceTest = true)
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) = prefsStore.setNotificationsEnabled(enabled)
    suspend fun setPreferredProvince(province: String) = prefsStore.setPreferredProvince(province)
    suspend fun toggleSubscribedProvince(province: String) = prefsStore.toggleSubscribedProvince(province)
    suspend fun setOfficialChannelsOnly(onlyOfficial: Boolean) = prefsStore.setOfficialChannelsOnly(onlyOfficial)
    suspend fun setNotifyPlantOutages(notify: Boolean) = prefsStore.setNotifyPlantOutages(notify)
    suspend fun setDeficitThresholdMw(thresholdMw: Int) = prefsStore.setDeficitThresholdMw(thresholdMw)
}
