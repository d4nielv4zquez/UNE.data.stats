package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ElectricMeter
import androidx.compose.material.icons.filled.Feed
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.ElectricMeter
import androidx.compose.material.icons.outlined.Feed
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.DayStatDetailSheet
import com.example.ui.components.IngestParteDialog
import com.example.ui.components.ParteDetailSheet
import com.example.ui.components.PlantDetailDialog
import com.example.ui.components.SourceHealthDialog
import com.example.ui.screens.AlertasScreen
import com.example.ui.screens.CircuitosScreen
import com.example.ui.screens.HistorialScreen
import com.example.ui.screens.MonitorScreen
import com.example.ui.screens.PartesScreen
import com.example.ui.theme.PulsoSenTheme
import com.example.ui.viewmodel.RedSubTab
import com.example.ui.viewmodel.SenViewModel

object SenRoutes {
    const val MONITOR = "monitor"
    const val PARTES = "partes"
    const val RED = "red"
    const val HISTORIAL = "historial"
    const val ALERTAS = "alertas"
}

private data class NavDestinationItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navDestinations = listOf(
    NavDestinationItem(
        route = SenRoutes.MONITOR,
        labelRes = R.string.nav_monitor,
        selectedIcon = Icons.Filled.Map,
        unselectedIcon = Icons.Outlined.Map
    ),
    NavDestinationItem(
        route = SenRoutes.PARTES,
        labelRes = R.string.nav_partes,
        selectedIcon = Icons.Filled.Feed,
        unselectedIcon = Icons.Outlined.Feed
    ),
    NavDestinationItem(
        route = SenRoutes.RED,
        labelRes = R.string.nav_circuitos,
        selectedIcon = Icons.Filled.ElectricMeter,
        unselectedIcon = Icons.Outlined.ElectricMeter
    ),
    NavDestinationItem(
        route = SenRoutes.HISTORIAL,
        labelRes = R.string.nav_historial,
        selectedIcon = Icons.Filled.BarChart,
        unselectedIcon = Icons.Outlined.BarChart
    ),
    NavDestinationItem(
        route = SenRoutes.ALERTAS,
        labelRes = R.string.nav_alertas,
        selectedIcon = Icons.Filled.Notifications,
        unselectedIcon = Icons.Outlined.Notifications
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PulsoSenTheme {
                PulsoSenApp()
            }
        }
    }
}

@Composable
fun PulsoSenApp(viewModel: SenViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedParte by viewModel.selectedParteDetail.collectAsStateWithLifecycle()
    val selectedDay by viewModel.selectedDayDetail.collectAsStateWithLifecycle()
    val selectedPlant by viewModel.selectedPlantDetail.collectAsStateWithLifecycle()

    var showIngestDialog by remember { mutableStateOf(false) }
    var showSourceHealthDialog by remember { mutableStateOf(false) }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: SenRoutes.MONITOR

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.statusBars,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(id = dest.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(id = dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = SenRoutes.MONITOR,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    composable(SenRoutes.MONITOR) {
                        MonitorScreen(
                            state = uiState,
                            onSelectMapProvince = viewModel::selectMapProvince,
                            onSyncLiveNow = { viewModel.syncAllLiveSources(notifyOnNew = true, showToast = true) },
                            onOpenIngestDialog = { showIngestDialog = true },
                            onOpenSourceHealth = { showSourceHealthDialog = true },
                            onNavigateToProvincePartes = { prov ->
                                viewModel.filterPartesForProvince(prov)
                                navigateToTab(SenRoutes.PARTES)
                            },
                            onNavigateToProvinceCircuits = { prov ->
                                viewModel.setRedSubTab(RedSubTab.CIRCUITS)
                                viewModel.setSelectedProvince(prov)
                                navigateToTab(SenRoutes.RED)
                            }
                        )
                    }
                    composable(SenRoutes.PARTES) {
                        PartesScreen(
                            state = uiState,
                            onFilterChange = viewModel::setPartesFilter,
                            onProvinceFilterChange = viewModel::setPartesProvinceFilter,
                            onSearchChange = viewModel::setPartesSearchQuery,
                            onOpenParte = viewModel::openParteDetail,
                            onOpenIngestDialog = { showIngestDialog = true },
                            onSyncAllLive = { viewModel.syncAllLiveSources(notifyOnNew = true, showToast = true) },
                            onSyncSingleSource = viewModel::syncSingleTrackedSource,
                            onAddCustomSource = viewModel::addCustomSource,
                            onRemoveCustomSource = viewModel::removeCustomSource
                        )
                    }
                    composable(SenRoutes.RED) {
                        CircuitosScreen(
                            state = uiState,
                            onSubTabChange = viewModel::setRedSubTab,
                            onSelectProvince = viewModel::setSelectedProvince,
                            onSearchChange = viewModel::setCircuitSearchQuery,
                            onToggleOnlyAffected = viewModel::toggleOnlyAffectedCircuits,
                            onToggleOnlyStarred = viewModel::toggleOnlyStarredCircuits,
                            onToggleCircuitStar = viewModel::toggleCircuitStar,
                            onOpenPlant = viewModel::openPlantDetail
                        )
                    }
                    composable(SenRoutes.HISTORIAL) {
                        HistorialScreen(
                            state = uiState,
                            onHistoryRangeChange = viewModel::setHistoryRange,
                            onOpenDayDetail = viewModel::openDayDetail
                        )
                    }
                    composable(SenRoutes.ALERTAS) {
                        AlertasScreen(
                            state = uiState,
                            hasNotificationPermissionInitial = viewModel.hasNotificationPermission(),
                            onToggleNotificationsEnabled = viewModel::setNotificationsEnabled,
                            onToggleAutoBackgroundSync = viewModel::setAutoBackgroundSync,
                            onSetPreferredProvince = viewModel::setPreferredProvince,
                            onToggleSubscribedProvince = viewModel::toggleSubscribedProvince,
                            onToggleOfficialOnly = viewModel::setOfficialChannelsOnly,
                            onTogglePlantOutages = viewModel::setNotifyPlantOutages,
                            onThresholdChange = viewModel::setDeficitThresholdMw,
                            onSendTestNotification = viewModel::sendTestNotification
                        )
                    }
                }
            }
        }
    }

    selectedParte?.let { parte ->
        ParteDetailSheet(
            parte = parte,
            onDismiss = { viewModel.openParteDetail(null) }
        )
    }

    selectedDay?.let { day ->
        DayStatDetailSheet(
            day = day,
            onDismiss = { viewModel.openDayDetail(null) }
        )
    }

    selectedPlant?.let { plant ->
        PlantDetailDialog(
            plant = plant,
            onDismiss = { viewModel.openPlantDetail(null) }
        )
    }

    if (showSourceHealthDialog) {
        SourceHealthDialog(
            statuses = uiState.sourceStatuses,
            onDismiss = { showSourceHealthDialog = false },
            onRefreshNow = { viewModel.syncAllLiveSources(notifyOnNew = true, showToast = true) }
        )
    }

    if (showIngestDialog) {
        IngestParteDialog(
            isSyncingLive = uiState.isSyncingLive,
            onDismiss = { showIngestDialog = false },
            onSubmitText = viewModel::ingestManualParte,
            onFetchPublicChannel = viewModel::syncPublicTelegramChannel
        )
    }
}
