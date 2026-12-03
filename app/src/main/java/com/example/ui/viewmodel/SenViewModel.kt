package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SenPilotSeedData
import com.example.data.model.AlertPreferences
import com.example.data.model.CircuitInfo
import com.example.data.model.CubaProvinces
import com.example.data.model.DailySenStat
import com.example.data.model.LiveSourceStatus
import com.example.data.model.MonthlySummary
import com.example.data.model.ParteReport
import com.example.data.model.PlantStatus
import com.example.data.model.ProvinceGridSnapshot
import com.example.data.model.ThermalPlant
import com.example.data.model.TrackedTelegramChannel
import com.example.data.repository.SenRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class PartesFilter(val label: String) {
    ALL("Todos"),
    OFFICIAL_ONLY("Oficiales"),
    NON_OFFICIAL("No oficiales"),
    NATIONAL("Nacional"),
    PROVINCE_SELECTED("Por provincia")
}

enum class RedSubTab(val label: String) {
    CIRCUITS("Circuitos"),
    PLANTS("Termoeléctricas")
}

enum class HistoryRange(val label: String) {
    DAYS_30("Últimos 30 días"),
    MONTHLY("Historial mensual")
}

data class SenUiState(
    val isLoading: Boolean = true,
    val latestNationalParte: ParteReport? = null,
    val provinceSnapshots: List<ProvinceGridSnapshot> = emptyList(),
    val selectedMapProvince: String = "La Habana",
    val partes: List<ParteReport> = emptyList(),
    val filteredPartes: List<ParteReport> = emptyList(),
    val partesFilter: PartesFilter = PartesFilter.ALL,
    val partesProvinceFilter: String = "La Habana",
    val partesSearchQuery: String = "",
    val thermalPlants: List<ThermalPlant> = emptyList(),
    val criticalOutagePlants: List<ThermalPlant> = emptyList(),
    val circuits: List<CircuitInfo> = emptyList(),
    val selectedProvince: String = "La Habana",
    val circuitSearchQuery: String = "",
    val onlyAffectedCircuits: Boolean = false,
    val onlyStarredCircuits: Boolean = false,
    val redSubTab: RedSubTab = RedSubTab.CIRCUITS,
    val dailyStats: List<DailySenStat> = emptyList(),
    val last30DaysStats: List<DailySenStat> = emptyList(),
    val monthlySummaries: List<MonthlySummary> = emptyList(),
    val historyRange: HistoryRange = HistoryRange.DAYS_30,
    val alertPreferences: AlertPreferences = AlertPreferences(),
    val trackedChannels: List<TrackedTelegramChannel> = emptyList(),
    val isSyncingLive: Boolean = false,
    val sourceStatuses: List<LiveSourceStatus> = emptyList(),
    val hasLiveData: Boolean = false
)

class SenViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SenRepository(application.applicationContext)

    private val _partesFilter = MutableStateFlow(PartesFilter.ALL)
    private val _partesProvinceFilter = MutableStateFlow("La Habana")
    private val _partesSearchQuery = MutableStateFlow("")
    private val _selectedMapProvince = MutableStateFlow("La Habana")
    private val _selectedProvince = MutableStateFlow("La Habana")
    private val _circuitSearchQuery = MutableStateFlow("")
    private val _onlyAffectedCircuits = MutableStateFlow(false)
    private val _onlyStarredCircuits = MutableStateFlow(false)
    private val _redSubTab = MutableStateFlow(RedSubTab.CIRCUITS)
    private val _historyRange = MutableStateFlow(HistoryRange.DAYS_30)
    private val _isSyncingLive = MutableStateFlow(false)
    private val _sourceStatuses = MutableStateFlow<List<LiveSourceStatus>>(emptyList())
    private val _isSeeded = MutableStateFlow(false)

    private val _selectedParteDetail = MutableStateFlow<ParteReport?>(null)
    val selectedParteDetail: StateFlow<ParteReport?> = _selectedParteDetail.asStateFlow()

    private val _selectedDayDetail = MutableStateFlow<DailySenStat?>(null)
    val selectedDayDetail: StateFlow<DailySenStat?> = _selectedDayDetail.asStateFlow()

    private val _selectedPlantDetail = MutableStateFlow<ThermalPlant?>(null)
    val selectedPlantDetail: StateFlow<ThermalPlant?> = _selectedPlantDetail.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvents = _toastEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isSeeded.value = true
            syncAllLiveSources(notifyOnNew = false, showToast = false)
        }
    }

    private val filterControlsFlow = combine(
        _partesFilter,
        _partesProvinceFilter,
        _partesSearchQuery,
        _selectedProvince,
        _circuitSearchQuery
    ) { pFilter, pProvFilter, pSearch, selProv, cSearch ->
        FilterBundle(pFilter, pProvFilter, pSearch, selProv, cSearch)
    }

    private val toggleControlsFlow = combine(
        _onlyAffectedCircuits,
        _onlyStarredCircuits,
        _redSubTab,
        _historyRange,
        _selectedMapProvince
    ) { onlyAff, onlyStar, redTab, histRange, mapProv ->
        ToggleBundle(onlyAff, onlyStar, redTab, histRange, mapProv)
    }

    private val dataFlow = combine(
        repository.partesFlow,
        repository.thermalPlantsFlow,
        repository.circuitsFlow,
        repository.dailyStatsFlow,
        repository.monthlySummariesFlow
    ) { partes, plants, circuits, daily, monthly ->
        DataBundle(partes, plants, circuits, daily, monthly)
    }

    private val syncMetaFlow = combine(_sourceStatuses, _isSeeded, _isSyncingLive) { statuses, seeded, syncing ->
        SyncMeta(statuses, seeded, syncing)
    }

    val uiState: StateFlow<SenUiState> = combine(
        dataFlow,
        repository.alertPreferencesFlow,
        filterControlsFlow,
        toggleControlsFlow,
        syncMetaFlow
    ) { data, prefs, filter, toggles, syncMeta ->
        val filteredPartes = data.partes.filter { parte ->
            val matchesFilter = when (filter.partesFilter) {
                PartesFilter.ALL -> true
                PartesFilter.OFFICIAL_ONLY -> parte.isOfficialChannel
                PartesFilter.NON_OFFICIAL -> !parte.isOfficialChannel
                PartesFilter.NATIONAL -> parte.scope == "NACIONAL"
                PartesFilter.PROVINCE_SELECTED -> parte.province == filter.partesProvinceFilter
            }
            val q = filter.partesSearchQuery.trim()
            val matchesSearch = q.isEmpty() ||
                parte.title.contains(q, ignoreCase = true) ||
                parte.channelName.contains(q, ignoreCase = true) ||
                parte.channelHandle.contains(q, ignoreCase = true) ||
                parte.affectedCircuitsSummary.contains(q, ignoreCase = true) ||
                (parte.province?.contains(q, ignoreCase = true) == true) ||
                parte.fullText.contains(q, ignoreCase = true)
            matchesFilter && matchesSearch
        }

        val criticalPlants = data.plants.filter {
            it.status == PlantStatus.AVERIA.name || it.status == PlantStatus.MANTENIMIENTO.name
        }

        val last30 = data.dailyStats.takeLast(30)
        val latestNat = data.partes.firstOrNull {
            it.scope == "NACIONAL" && (it.deficitMw > 0 || it.demandMw > 0)
        } ?: data.partes.firstOrNull { it.scope == "NACIONAL" } ?: data.partes.firstOrNull()

        val provinceSnapshots = computeProvinceSnapshots(latestNat, data.partes)

        SenUiState(
            isLoading = !syncMeta.seeded && data.partes.isEmpty(),
            latestNationalParte = latestNat,
            provinceSnapshots = provinceSnapshots,
            selectedMapProvince = toggles.selectedMapProvince,
            partes = data.partes,
            filteredPartes = filteredPartes,
            partesFilter = filter.partesFilter,
            partesProvinceFilter = filter.partesProvinceFilter,
            partesSearchQuery = filter.partesSearchQuery,
            thermalPlants = data.plants,
            criticalOutagePlants = criticalPlants,
            circuits = data.circuits,
            selectedProvince = filter.selectedProvince,
            circuitSearchQuery = filter.circuitSearchQuery,
            onlyAffectedCircuits = toggles.onlyAffectedCircuits,
            onlyStarredCircuits = toggles.onlyStarredCircuits,
            redSubTab = toggles.redSubTab,
            dailyStats = data.dailyStats,
            last30DaysStats = last30,
            monthlySummaries = data.monthlySummaries,
            historyRange = toggles.historyRange,
            alertPreferences = prefs,
            trackedChannels = repository.trackedChannels,
            isSyncingLive = syncMeta.isSyncingLive,
            sourceStatuses = syncMeta.statuses,
            hasLiveData = data.partes.any { it.isLiveNetworkSource }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SenUiState()
    )

    private fun computeProvinceSnapshots(
        latestNational: ParteReport?,
        allPartes: List<ParteReport>
    ): List<ProvinceGridSnapshot> {
        val natDemand = (latestNational?.demandMw ?: 2950).coerceAtLeast(1800)
        val natDeficit = (latestNational?.deficitMw ?: 1750).coerceIn(0, natDemand)

        // Compute normalized raw deficit weights across mainland so weighted sum equals natDeficit
        val mainlandSpecs = SenPilotSeedData.provincialLoadSpecs.filterKeys { it != "Isla de la Juventud" }
        val totalRawDeficitWeight = mainlandSpecs.values.sumOf {
            (it.demandShare * it.deficitFactor).toDouble()
        }.toFloat().coerceAtLeast(0.01f)

        return CubaProvinces.ALL.map { province ->
            val spec = SenPilotSeedData.provincialLoadSpecs[province]
                ?: SenPilotSeedData.ProvincialLoadSpec(province.take(3).uppercase(), 0.04f, 1.0f)

            val provPartes = allPartes.filter { it.province == province }
            val latestProvParte = provPartes.firstOrNull()
            val directMwParte = provPartes.firstOrNull {
                it.scope == "PROVINCIAL" && (it.deficitMw > 0 || it.demandMw > 0)
            }

            if (province == "Isla de la Juventud") {
                val ijvDemand = directMwParte?.demandMw?.takeIf { it > 0 } ?: 32
                val ijvDeficit = directMwParte?.deficitMw ?: 2
                val ijvAvail = (ijvDemand - ijvDeficit).coerceAtLeast(0)
                ProvinceGridSnapshot(
                    province = province,
                    shortCode = spec.shortCode,
                    demandMw = ijvDemand,
                    deficitMw = ijvDeficit,
                    availabilityMw = ijvAvail,
                    isDirectReport = directMwParte != null,
                    sourceLabel = directMwParte?.channelName ?: "Sistema aislado local",
                    latestParte = latestProvParte,
                    reportsCount = provPartes.size
                )
            } else {
                val estDemand = (natDemand * spec.demandShare).roundToInt().coerceAtLeast(30)
                val estDeficit = (natDeficit * ((spec.demandShare * spec.deficitFactor) / totalRawDeficitWeight))
                    .roundToInt()
                    .coerceIn(0, estDemand)

                val finalDemand = directMwParte?.demandMw?.takeIf { it in 20..1200 } ?: estDemand
                val finalDeficit = directMwParte?.deficitMw?.takeIf { it in 1..finalDemand } ?: estDeficit
                val finalAvail = (finalDemand - finalDeficit).coerceAtLeast(0)

                ProvinceGridSnapshot(
                    province = province,
                    shortCode = spec.shortCode,
                    demandMw = finalDemand,
                    deficitMw = finalDeficit,
                    availabilityMw = finalAvail,
                    isDirectReport = directMwParte != null,
                    sourceLabel = if (directMwParte != null) {
                        directMwParte.channelName
                    } else {
                        "Estimación del SEN (${(spec.demandShare * 100).roundToInt()}% carga)"
                    },
                    latestParte = latestProvParte,
                    reportsCount = provPartes.size
                )
            }
        }
    }

    fun selectMapProvince(province: String) {
        if (CubaProvinces.ALL.contains(province)) {
            _selectedMapProvince.value = province
        }
    }

    fun filterPartesForProvince(province: String) {
        _partesProvinceFilter.value = province
        _partesFilter.value = PartesFilter.PROVINCE_SELECTED
    }

    fun syncAllLiveSources(notifyOnNew: Boolean = true, showToast: Boolean = true) {
        if (_isSyncingLive.value) return
        viewModelScope.launch {
            _isSyncingLive.value = true
            try {
                val summary = repository.syncAllRealSources(notifyOnNew = notifyOnNew)
                _sourceStatuses.value = summary.statuses
                if (showToast) {
                    val msg = when {
                        summary.newlyAdded > 0 && summary.notificationSent ->
                            "Actualizado: ${summary.newlyAdded} partes nuevos (${summary.activeSourcesCount}/${summary.totalSourcesCount} fuentes) · Alerta enviada"
                        summary.newlyAdded > 0 ->
                            "Actualizado: ${summary.newlyAdded} partes nuevos de ${summary.activeSourcesCount} fuentes activas"
                        summary.totalFetched > 0 ->
                            "Al día (${summary.activeSourcesCount}/${summary.totalSourcesCount} fuentes consultadas)"
                        else ->
                            "Sin conexión a fuentes externas; mostrando caché local"
                    }
                    _toastEvents.tryEmit(msg)
                }
            } catch (e: Exception) {
                if (showToast) {
                    _toastEvents.tryEmit(e.message ?: "Error de red al consultar fuentes")
                }
            } finally {
                _isSyncingLive.value = false
            }
        }
    }

    fun syncSingleTrackedSource(source: TrackedTelegramChannel) {
        if (_isSyncingLive.value) return
        viewModelScope.launch {
            _isSyncingLive.value = true
            try {
                val (status, added) = repository.syncSingleSource(source)
                val updated = _sourceStatuses.value
                    .filterNot { it.sourceName == status.sourceName } + status
                _sourceStatuses.value = updated
                val msg = if (status.isSuccess) {
                    "${source.displayName}: $added nuevos (${status.detailMessage})"
                } else {
                    status.detailMessage
                }
                _toastEvents.tryEmit(msg)
            } finally {
                _isSyncingLive.value = false
            }
        }
    }

    fun setPartesFilter(filter: PartesFilter) {
        _partesFilter.value = filter
    }

    fun setPartesProvinceFilter(province: String) {
        if (CubaProvinces.ALL.contains(province)) {
            _partesProvinceFilter.value = province
            _partesFilter.value = PartesFilter.PROVINCE_SELECTED
        }
    }

    fun setPartesSearchQuery(query: String) {
        _partesSearchQuery.value = query
    }

    fun setSelectedProvince(province: String) {
        if (CubaProvinces.ALL.contains(province)) {
            _selectedProvince.value = province
        }
    }

    fun setCircuitSearchQuery(query: String) {
        _circuitSearchQuery.value = query
    }

    fun toggleOnlyAffectedCircuits() {
        _onlyAffectedCircuits.value = !_onlyAffectedCircuits.value
    }

    fun toggleOnlyStarredCircuits() {
        _onlyStarredCircuits.value = !_onlyStarredCircuits.value
    }

    fun setRedSubTab(tab: RedSubTab) {
        _redSubTab.value = tab
    }

    fun setHistoryRange(range: HistoryRange) {
        _historyRange.value = range
    }

    fun openParteDetail(parte: ParteReport?) {
        _selectedParteDetail.value = parte
    }

    fun openDayDetail(day: DailySenStat?) {
        _selectedDayDetail.value = day
    }

    fun openPlantDetail(plant: ThermalPlant?) {
        _selectedPlantDetail.value = plant
    }

    fun toggleCircuitStar(circuit: CircuitInfo) {
        viewModelScope.launch {
            repository.toggleCircuitStar(circuit.id, circuit.isStarred)
        }
    }

    fun ingestManualParte(rawText: String, channelHandle: String, forceOfficial: Boolean?) {
        if (rawText.isBlank()) return
        viewModelScope.launch {
            val (report, notified) = repository.ingestManualParte(rawText, channelHandle, forceOfficial)
            val msg = if (notified) {
                "Parte procesado (${report.channelHandle}) y notificación enviada"
            } else {
                "Parte procesado y guardado en el historial"
            }
            _toastEvents.tryEmit(msg)
        }
    }

    fun syncPublicTelegramChannel(handle: String) {
        viewModelScope.launch {
            _isSyncingLive.value = true
            val result = repository.syncPublicTelegramChannel(handle)
            _isSyncingLive.value = false
            result.fold(
                onSuccess = { count ->
                    _toastEvents.tryEmit("Se sincronizaron $count partes desde $handle")
                },
                onFailure = { err ->
                    _toastEvents.tryEmit(err.message ?: "Canal restringido en vista web; usa fuentes alternativas o pega el mensaje.")
                }
            )
        }
    }

    fun addCustomSource(source: String) {
        if (source.isBlank()) return
        viewModelScope.launch {
            repository.addCustomSource(source)
            _toastEvents.tryEmit("Fuente añadida: ${source.trim()}")
            syncAllLiveSources(notifyOnNew = false, showToast = false)
        }
    }

    fun removeCustomSource(source: String) {
        viewModelScope.launch {
            repository.removeCustomSource(source)
            _toastEvents.tryEmit("Fuente eliminada: $source")
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setNotificationsEnabled(enabled) }
    }

    fun setPreferredProvince(province: String) {
        viewModelScope.launch {
            repository.setPreferredProvince(province)
            _selectedProvince.value = province
            _selectedMapProvince.value = province
            _partesProvinceFilter.value = province
            syncAllLiveSources(notifyOnNew = false, showToast = false)
        }
    }

    fun toggleSubscribedProvince(province: String) {
        viewModelScope.launch { repository.toggleSubscribedProvince(province) }
    }

    fun setOfficialChannelsOnly(onlyOfficial: Boolean) {
        viewModelScope.launch { repository.setOfficialChannelsOnly(onlyOfficial) }
    }

    fun setNotifyPlantOutages(notify: Boolean) {
        viewModelScope.launch { repository.setNotifyPlantOutages(notify) }
    }

    fun setDeficitThresholdMw(thresholdMw: Int) {
        viewModelScope.launch { repository.setDeficitThresholdMw(thresholdMw) }
    }

    fun setAutoBackgroundSync(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAutoBackgroundSync(enabled)
            _toastEvents.tryEmit(
                if (enabled) "Sincronización automática cada 30 min activada"
                else "Sincronización en segundo plano desactivada"
            )
        }
    }

    fun hasNotificationPermission(): Boolean = repository.notificationHelper.hasNotificationPermission()

    fun sendTestNotification() {
        viewModelScope.launch {
            val prefs = uiState.value.alertPreferences
            val targetProvince = prefs.subscribedProvinces.firstOrNull() ?: prefs.preferredProvince
            val sent = repository.triggerTestNotification(targetProvince, prefs.officialChannelsOnly)
            if (sent) {
                _toastEvents.tryEmit("Notificación de prueba enviada para $targetProvince")
            } else {
                _toastEvents.tryEmit("Activa el permiso de notificaciones en Android primero")
            }
        }
    }

    private data class FilterBundle(
        val partesFilter: PartesFilter,
        val partesProvinceFilter: String,
        val partesSearchQuery: String,
        val selectedProvince: String,
        val circuitSearchQuery: String
    )

    private data class ToggleBundle(
        val onlyAffectedCircuits: Boolean,
        val onlyStarredCircuits: Boolean,
        val redSubTab: RedSubTab,
        val historyRange: HistoryRange,
        val selectedMapProvince: String
    )

    private data class DataBundle(
        val partes: List<ParteReport>,
        val plants: List<ThermalPlant>,
        val circuits: List<CircuitInfo>,
        val dailyStats: List<DailySenStat>,
        val monthlySummaries: List<MonthlySummary>
    )

    private data class SyncMeta(
        val statuses: List<LiveSourceStatus>,
        val seeded: Boolean,
        val isSyncingLive: Boolean
    )
}
