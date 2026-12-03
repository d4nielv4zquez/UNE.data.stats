package com.example.data.repository

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.data.local.AlertPreferencesStore
import com.example.data.local.SenDatabase
import com.example.data.local.SenPilotSeedData
import com.example.data.model.AlertPreferences
import com.example.data.model.CircuitInfo
import com.example.data.model.DailySenStat
import com.example.data.model.LiveSourceStatus
import com.example.data.model.MonthlySummary
import com.example.data.model.ParteReport
import com.example.data.model.ThermalPlant
import com.example.data.model.TrackedTelegramChannel
import com.example.data.network.SenLiveCollector
import com.example.data.parser.TelegramParteParser
import com.example.notifications.SenNotificationHelper
import com.example.workers.SenSyncWorker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class SyncSummary(
    val totalFetched: Int,
    val newlyAdded: Int,
    val activeSourcesCount: Int,
    val totalSourcesCount: Int,
    val statuses: List<LiveSourceStatus>,
    val notificationSent: Boolean
)

class SenRepository(context: Context) {

    private val appContext = context.applicationContext
    private val dao = SenDatabase.getInstance(appContext).senDao()
    private val prefsStore = AlertPreferencesStore(appContext)
    private val collector = SenLiveCollector()
    val notificationHelper = SenNotificationHelper(appContext)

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
            dao.insertPartesIgnore(SenPilotSeedData.initialPartes(now))
            dao.insertThermalPlants(SenPilotSeedData.thermalPlants)
            dao.insertCircuits(SenPilotSeedData.initialCircuits)
            dao.insertDailyStats(SenPilotSeedData.initialDailyStats(now))
        }
        val prefs = alertPreferencesFlow.first()
        configureBackgroundSync(prefs.autoBackgroundSync)
    }

    suspend fun toggleCircuitStar(circuitId: String, currentStarred: Boolean) {
        dao.updateCircuitStarred(circuitId, !currentStarred)
    }

    suspend fun syncAllRealSources(notifyOnNew: Boolean): SyncSummary {
        val prefs = alertPreferencesFlow.first()
        val provSlug = SenPilotSeedData.provincialTelegramHandles[prefs.preferredProvince]
        val liveResult = collector.syncAllSources(
            preferredProvince = prefs.preferredProvince,
            provincialTelegramSlug = provSlug,
            customSources = prefs.customSources
        )

        val newlyInserted = mutableListOf<ParteReport>()
        if (liveResult.fetchedPartes.isNotEmpty()) {
            dao.clearPilotSeedPartes()
            for (parte in liveResult.fetchedPartes) {
                val insertedId = dao.insertParteIgnore(parte)
                if (insertedId != -1L) {
                    newlyInserted.add(parte)
                }
            }
            updateDerivedPlantsAndStats(liveResult.fetchedPartes)
            prefsStore.setLastSyncEpochMs(System.currentTimeMillis())
        }

        var notificationSent = false
        if (notifyOnNew && newlyInserted.isNotEmpty()) {
            val candidate = newlyInserted.firstOrNull {
                notificationHelper.shouldNotifyForReport(it, prefs)
            }
            if (candidate != null) {
                notificationSent = notificationHelper.postReportNotification(candidate)
            }
        }

        return SyncSummary(
            totalFetched = liveResult.fetchedPartes.size,
            newlyAdded = newlyInserted.size,
            activeSourcesCount = liveResult.sourceStatuses.count { it.isSuccess },
            totalSourcesCount = liveResult.sourceStatuses.size,
            statuses = liveResult.sourceStatuses,
            notificationSent = notificationSent
        )
    }

    suspend fun syncSingleSource(source: TrackedTelegramChannel): Pair<LiveSourceStatus, Int> {
        val (status, items) = collector.syncSingleSource(source)
        var added = 0
        if (items.isNotEmpty()) {
            dao.clearPilotSeedPartes()
            for (item in items) {
                if (dao.insertParteIgnore(item) != -1L) {
                    added++
                }
            }
            updateDerivedPlantsAndStats(items)
            prefsStore.setLastSyncEpochMs(System.currentTimeMillis())
        }
        return status to added
    }

    suspend fun syncPublicTelegramChannel(channelHandle: String): Result<Int> {
        val result = collector.fetchLatestFromPublicChannel(channelHandle)
        return result.map { fetchedPartes ->
            var added = 0
            if (fetchedPartes.isNotEmpty()) {
                dao.clearPilotSeedPartes()
                for (p in fetchedPartes) {
                    if (dao.insertParteIgnore(p) != -1L) added++
                }
                updateDerivedPlantsAndStats(fetchedPartes)
            }
            val prefs = alertPreferencesFlow.first()
            fetchedPartes.firstOrNull()?.let { latest ->
                if (notificationHelper.shouldNotifyForReport(latest, prefs)) {
                    notificationHelper.postReportNotification(latest)
                }
            }
            added.takeIf { it > 0 } ?: fetchedPartes.size
        }
    }

    suspend fun ingestManualParte(
        rawText: String,
        channelHandle: String,
        forceOfficial: Boolean?
    ): Pair<ParteReport, Boolean> {
        val parsed = TelegramParteParser.parseTextToParte(
            rawText = rawText,
            channelHandle = channelHandle,
            forceOfficial = forceOfficial,
            isLiveNetworkSource = true
        )
        dao.insertParte(parsed)
        updateDerivedPlantsAndStats(listOf(parsed))
        val prefs = alertPreferencesFlow.first()
        val notified = if (notificationHelper.shouldNotifyForReport(parsed, prefs)) {
            notificationHelper.postReportNotification(parsed)
        } else {
            false
        }
        return parsed to notified
    }

    private suspend fun updateDerivedPlantsAndStats(reports: List<ParteReport>) {
        val nationalReportsWithMw = reports
            .filter { it.scope == "NACIONAL" && (it.deficitMw > 0 || it.demandMw > 0) }
            .sortedByDescending { it.timestampEpochMs }

        // Update CTE thermal plants from the most recent national report that mentions plant incidents
        val existingPlants = dao.getAllThermalPlants()
        for (report in nationalReportsWithMw.take(3)) {
            val updatedPlants = TelegramParteParser.deriveUpdatedPlants(existingPlants, report)
            if (updatedPlants.isNotEmpty()) {
                dao.insertThermalPlants(updatedPlants)
                break
            }
        }

        // Upsert daily stats for dates present in live national reports
        val dayLabelFmt = SimpleDateFormat("dd MMM", Locale.forLanguageTag("es"))
        val monthKeyFmt = SimpleDateFormat("yyyy-MM", Locale.US)
        val monthLabelFmt = SimpleDateFormat("MMM yyyy", Locale.forLanguageTag("es"))

        for (report in nationalReportsWithMw) {
            if (report.deficitMw <= 0 || report.demandMw <= 0) continue
            val existing = dao.getDailyStatByDate(report.dateKey)
            val dateObj = Date(report.timestampEpochMs)
            val updatedStat = if (existing != null) {
                existing.copy(
                    maxDemandMw = maxOf(existing.maxDemandMw, report.demandMw),
                    availabilityAtPeakMw = if (report.availabilityMw > 0) report.availabilityMw else existing.availabilityAtPeakMw,
                    maxDeficitMw = maxOf(existing.maxDeficitMw, report.deficitMw),
                    outageHoursAvg = (maxOf(existing.maxDeficitMw, report.deficitMw) / 115f).coerceIn(4f, 20f),
                    mainPlantIssue = report.plantIncidentSummary ?: existing.mainPlantIssue,
                    officialReportsCount = existing.officialReportsCount + if (report.isOfficialChannel) 1 else 0,
                    communityReportsCount = existing.communityReportsCount + if (!report.isOfficialChannel) 1 else 0
                )
            } else {
                DailySenStat(
                    dateKey = report.dateKey,
                    dayLabel = dayLabelFmt.format(dateObj),
                    monthKey = monthKeyFmt.format(dateObj),
                    monthLabel = monthLabelFmt.format(dateObj).replaceFirstChar { it.uppercase() },
                    maxDemandMw = report.demandMw,
                    availabilityAtPeakMw = report.availabilityMw,
                    maxDeficitMw = report.deficitMw,
                    outageHoursAvg = (report.deficitMw / 115f).coerceIn(4f, 20f),
                    mainPlantIssue = report.plantIncidentSummary ?: report.affectedCircuitsSummary,
                    officialReportsCount = if (report.isOfficialChannel) 1 else 0,
                    communityReportsCount = if (!report.isOfficialChannel) 1 else 0
                )
            }
            dao.insertDailyStat(updatedStat)
        }
    }

    suspend fun triggerTestNotification(province: String, onlyOfficial: Boolean): Boolean {
        val sample = ParteReport(
            externalId = "test_${System.currentTimeMillis()}",
            title = "Alerta SEN · $province",
            channelName = if (onlyOfficial) "Empresa Eléctrica $province" else "Monitor Eléctrico CU",
            channelHandle = SenPilotSeedData.provincialTelegramHandles[province] ?: "@OSDE_UNE",
            isOfficialChannel = onlyOfficial,
            scope = "PROVINCIAL",
            province = province,
            timestampEpochMs = System.currentTimeMillis(),
            timestampDisplay = "Prueba ahora",
            dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()),
            demandMw = 2950,
            availabilityMw = 1200,
            deficitMw = 1750,
            affectedCircuitsSummary = "Prueba de notificación activa para circuitos de $province.",
            plantIncidentSummary = null,
            fullText = "Notificación de prueba configurada para $province.",
            sourceNote = if (onlyOfficial) "Solo canales oficiales" else "Todas las fuentes",
            isLiveNetworkSource = false
        )
        return notificationHelper.postReportNotification(sample, forceTest = true)
    }

    fun configureBackgroundSync(enabled: Boolean) {
        val workManager = WorkManager.getInstance(appContext)
        if (enabled) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = PeriodicWorkRequestBuilder<SenSyncWorker>(30, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()
            workManager.enqueueUniquePeriodicWork(
                SenSyncWorker.WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        } else {
            workManager.cancelUniqueWork(SenSyncWorker.WORK_NAME)
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) = prefsStore.setNotificationsEnabled(enabled)
    suspend fun setPreferredProvince(province: String) = prefsStore.setPreferredProvince(province)
    suspend fun toggleSubscribedProvince(province: String) = prefsStore.toggleSubscribedProvince(province)
    suspend fun setOfficialChannelsOnly(onlyOfficial: Boolean) = prefsStore.setOfficialChannelsOnly(onlyOfficial)
    suspend fun setNotifyPlantOutages(notify: Boolean) = prefsStore.setNotifyPlantOutages(notify)
    suspend fun setDeficitThresholdMw(thresholdMw: Int) = prefsStore.setDeficitThresholdMw(thresholdMw)

    suspend fun setAutoBackgroundSync(enabled: Boolean) {
        prefsStore.setAutoBackgroundSync(enabled)
        configureBackgroundSync(enabled)
    }

    suspend fun addCustomSource(source: String) = prefsStore.addCustomSource(source)
    suspend fun removeCustomSource(source: String) = prefsStore.removeCustomSource(source)
}
