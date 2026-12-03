package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ElectricMeter
import androidx.compose.material.icons.filled.Feed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ProvinceGridSnapshot
import com.example.ui.components.CubaSenMapCard
import com.example.ui.components.GridBalanceBar
import com.example.ui.components.OfficialSourceBadge
import com.example.ui.components.ScopePill
import com.example.ui.components.formatMw
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.StatusDeficitRed
import com.example.ui.theme.StatusOnlineEmerald
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.viewmodel.SenUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MonitorScreen(
    state: SenUiState,
    onSelectMapProvince: (String) -> Unit,
    onSyncLiveNow: () -> Unit,
    onOpenIngestDialog: () -> Unit,
    onOpenSourceHealth: () -> Unit,
    onNavigateToProvincePartes: (String) -> Unit,
    onNavigateToProvinceCircuits: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val latest = state.latestNationalParte
    val activeSources = state.sourceStatuses.count { it.isSuccess }
    val totalSources = state.sourceStatuses.size
    val lastSyncLabel = if (state.alertPreferences.lastSyncEpochMs > 0L) {
        val fmt = SimpleDateFormat("HH:mm", Locale.forLanguageTag("es"))
        fmt.format(Date(state.alertPreferences.lastSyncEpochMs))
    } else {
        "—"
    }

    val selectedSnap = state.provinceSnapshots.firstOrNull {
        it.province == state.selectedMapProvince
    } ?: state.provinceSnapshots.firstOrNull()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Minimalist National SEN Telemetry Header
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (state.hasLiveData) StatusOnlineEmerald else StatusWarningAmber)
                                )
                                Text(
                                    text = if (state.hasLiveData) "SEN NACIONAL · EN VIVO" else "SEN NACIONAL · CACHÉ",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (latest != null) {
                                OfficialSourceBadge(isOfficial = latest.isOfficialChannel)
                            }
                        }

                        // Compact 3-column National KPI row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Déficit",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatMw(latest?.deficitMw ?: 0),
                                    style = MonoMetricMedium,
                                    color = StatusDeficitRed
                                )
                            }
                            Column {
                                Text(
                                    text = "Demanda",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatMw(latest?.demandMw ?: 0),
                                    style = MonoMetricMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column {
                                Text(
                                    text = "Disponib.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatMw(latest?.availabilityMw ?: 0),
                                    style = MonoMetricMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        GridBalanceBar(
                            availabilityMw = latest?.availabilityMw ?: 0,
                            deficitMw = latest?.deficitMw ?: 0,
                            demandMw = latest?.demandMw ?: 0
                        )

                        // Compact action bar + Sources health pill
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = onSyncLiveNow,
                                enabled = !state.isSyncingLive,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sync_live_button")
                            ) {
                                if (state.isSyncingLive) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(15.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(if (state.isSyncingLive) "Buscando..." else "Actualizar", maxLines = 1)
                            }

                            FilledTonalButton(
                                onClick = onOpenIngestDialog,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("open_ingest_button")
                            ) {
                                Icon(Icons.Filled.AddCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Pegar", maxLines = 1)
                            }

                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onOpenSourceHealth)
                                    .testTag("source_health_strip"),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CloudDone,
                                        contentDescription = "Estado de fuentes",
                                        tint = if (activeSources > 0) StatusOnlineEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (totalSources > 0) "$activeSources/$totalSources · $lastSyncLabel" else "Fuentes",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Interactive General Map of Cuba (16 Provinces)
            item {
                CubaSenMapCard(
                    snapshots = state.provinceSnapshots,
                    selectedProvince = state.selectedMapProvince,
                    onSelectProvince = onSelectMapProvince
                )
            }

            // Single Selected Province Detail Card (zero duplication with Partes/Red tabs)
            if (selectedSnap != null) {
                item {
                    SelectedProvinceDetailCard(
                        snapshot = selectedSnap,
                        onViewProvincePartes = { onNavigateToProvincePartes(selectedSnap.province) },
                        onViewProvinceCircuits = { onNavigateToProvinceCircuits(selectedSnap.province) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectedProvinceDetailCard(
    snapshot: ProvinceGridSnapshot,
    onViewProvincePartes: () -> Unit,
    onViewProvinceCircuits: () -> Unit
) {
    val ratioColor = when {
        snapshot.deficitRatio < 0.30f -> StatusOnlineEmerald
        snapshot.deficitRatio < 0.50f -> StatusWarningAmber
        snapshot.deficitRatio < 0.65f -> Color(0xFFF97316)
        else -> StatusDeficitRed
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("selected_province_detail_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = ratioColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${snapshot.province} (${snapshot.shortCode})",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                ScopePill(
                    label = if (snapshot.isDirectReport) "Dato directo" else "Estimación SEN",
                    accentColor = if (snapshot.isDirectReport) StatusOnlineEmerald else MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Déficit actual",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatMw(snapshot.deficitMw),
                        style = MonoMetricSmall,
                        color = ratioColor
                    )
                }
                Column {
                    Text(
                        text = "Demanda",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatMw(snapshot.demandMw),
                        style = MonoMetricSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Column {
                    Text(
                        text = "Disponibilidad",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatMw(snapshot.availabilityMw),
                        style = MonoMetricSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Text(
                text = "Origen: ${snapshot.sourceLabel} · ${snapshot.reportsCount} partes registrados",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            snapshot.latestParte?.let { latestProv ->
                Text(
                    text = latestProv.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onViewProvincePartes,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("province_detail_partes_button")
                ) {
                    Icon(Icons.Filled.Feed, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ver partes", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onViewProvinceCircuits,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("province_detail_circuits_button")
                ) {
                    Icon(Icons.Filled.ElectricMeter, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Circuitos", maxLines = 1)
                    Spacer(Modifier.width(2.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}
