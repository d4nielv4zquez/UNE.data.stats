package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AlertPreferences
import com.example.data.model.CircuitInfo
import com.example.data.model.CubaProvinces
import com.example.data.model.DailySenStat
import com.example.data.model.MonthlySummary
import com.example.data.model.ParteReport
import com.example.data.model.PlantStatus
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

enum class PartesFilter(val label: String) {
    ALL("Todos"),
    OFFICIAL_ONLY("Oficiales"),
    NATIONAL("Nacional"),
    MY_PROVINCE("Mi Provincia")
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
    val partes: List<ParteReport> = emptyList(),
    val filteredPartes: List<ParteReport> = emptyList(),
    val partesFilter: PartesFilter = PartesFilter.ALL,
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
    val isSyncingTelegram: Boolean = false
)

class SenViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SenRepository(application.applicationContext)

    private val _partesFilter = MutableStateFlow(PartesFilter.ALL)
    private val _partesSearchQuery = MutableStateFlow("")
    private val _selectedProvince = MutableStateFlow("La Habana")
    private val _circuitSearchQuery = MutableStateFlow("")
    private val _onlyAffectedCircuits = MutableStateFlow(false)
    private val _onlyStarredCircuits = MutableStateFlow(false)
    private val _redSubTab = MutableStateFlow(RedSubTab.CIRCUITS)
    private val _historyRange = MutableStateFlow(HistoryRange.DAYS_30)
    private val _isSyncingTelegram = MutableStateFlow(false)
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
        }
    }

    private val filterControlsFlow = combine(
        _partesFilter,
        _partesSearchQuery,
        _selectedProvince,
        _circuitSearchQuery,
        _onlyAffectedCircuits
    ) { pFilter, pSearch, selProv, cSearch, onlyAff ->
        FilterBundle(pFilter, pSearch, selProv, cSearch, onlyAff)
    }

    private val uiControlsFlow = combine(
        filterControlsFlow,
        _onlyStarredCircuits,
        _redSubTab,
        _historyRange,
        _isSyncingTelegram
    ) { bundle, onlyStar, redTab, histRange, syncing ->
        UiControlBundle(bundle, onlyStar, redTab, histRange, syncing)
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

    val uiState: StateFlow<SenUiState> = combine(
        dataFlow,
        repository.alertPreferencesFlow,
        uiControlsFlow,
        _isSeeded
    ) { data, prefs, controls, seeded ->
        val filter = controls.filter
        val filteredPartes = data.partes.filter { parte ->
            val matchesFilter = when (filter.partesFilter) {
                PartesFilter.ALL -> true
                PartesFilter.OFFICIAL_ONLY -> parte.isOfficialChannel
                PartesFilter.NATIONAL -> parte.scope == "NACIONAL"
                PartesFilter.MY_PROVINCE -> parte.province == prefs.preferredProvince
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

        SenUiState(
            isLoading = !seeded && data.partes.isEmpty(),
            latestNationalParte = data.partes.firstOrNull { it.scope == "NACIONAL" } ?: data.partes.firstOrNull(),
            partes = data.partes,
            filteredPartes = filteredPartes,
            partesFilter = filter.partesFilter,
            partesSearchQuery = filter.partesSearchQuery,
            thermalPlants = data.plants,
            criticalOutagePlants = criticalPlants,
            circuits = data.circuits,
            selectedProvince = filter.selectedProvince,
            circuitSearchQuery = filter.circuitSearchQuery,
            onlyAffectedCircuits = filter.onlyAffectedCircuits,
            onlyStarredCircuits = controls.onlyStarredCircuits,
            redSubTab = controls.redSubTab,
            dailyStats = data.dailyStats,
            last30DaysStats = last30,
            monthlySummaries = data.monthlySummaries,
            historyRange = controls.historyRange,
            alertPreferences = prefs,
            trackedChannels = repository.trackedChannels,
            isSyncingTelegram = controls.isSyncingTelegram
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SenUiState()
    )

    fun setPartesFilter(filter: PartesFilter) {
        _partesFilter.value = filter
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

    fun simulateLiveTelegramUpdate() {
        viewModelScope.launch {
            val (report, notified) = repository.simulateIncomingTelegramParte()
            val msg = if (notified) {
                "Nuevo parte de ${report.channelHandle} · Notificación enviada"
            } else {
                "Parte agregado: ${report.title}"
            }
            _toastEvents.tryEmit(msg)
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
            _isSyncingTelegram.value = true
            val result = repository.syncPublicTelegramChannel(handle)
            _isSyncingTelegram.value = false
            result.fold(
                onSuccess = { count ->
                    _toastEvents.tryEmit("Se sincronizaron $count partes públicos desde $handle")
                },
                onFailure = { err ->
                    _toastEvents.tryEmit(err.message ?: "No se pudo conectar a t.me/s/; usa 'Pegar parte' o el feed piloto.")
                }
            )
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setNotificationsEnabled(enabled) }
    }

    fun setPreferredProvince(province: String) {
        viewModelScope.launch {
            repository.setPreferredProvince(province)
            _selectedProvince.value = province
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
        val partesSearchQuery: String,
        val selectedProvince: String,
        val circuitSearchQuery: String,
        val onlyAffectedCircuits: Boolean
    )

    private data class UiControlBundle(
        val filter: FilterBundle,
        val onlyStarredCircuits: Boolean,
        val redSubTab: RedSubTab,
        val historyRange: HistoryRange,
        val isSyncingTelegram: Boolean
    )

    private data class DataBundle(
        val partes: List<ParteReport>,
        val plants: List<ThermalPlant>,
        val circuits: List<CircuitInfo>,
        val dailyStats: List<DailySenStat>,
        val monthlySummaries: List<MonthlySummary>
    )
}
