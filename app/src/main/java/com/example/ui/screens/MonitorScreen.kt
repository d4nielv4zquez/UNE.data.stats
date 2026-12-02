package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CircuitInfo
import com.example.data.model.CircuitStatus
import com.example.data.model.ParteReport
import com.example.data.model.PlantStatus
import com.example.data.model.ThermalPlant
import com.example.ui.components.GridBalanceBar
import com.example.ui.components.OfficialSourceBadge
import com.example.ui.components.ParteCard
import com.example.ui.components.ScopePill
import com.example.ui.components.TelemetryKpiTile
import com.example.ui.components.formatMw
import com.example.ui.theme.MonoMetricLarge
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.StatusDeficitRed
import com.example.ui.theme.StatusOnlineEmerald
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.viewmodel.SenUiState

@Composable
fun MonitorScreen(
    state: SenUiState,
    onSimulateUpdate: () -> Unit,
    onOpenIngestDialog: () -> Unit,
    onOpenParte: (ParteReport) -> Unit,
    onOpenPlant: (ThermalPlant) -> Unit,
    onNavigateToPartes: () -> Unit,
    onNavigateToCircuits: () -> Unit,
    onNavigateToPlants: () -> Unit,
    modifier: Modifier = Modifier
) {
    val latest = state.latestNationalParte
    val preferredProv = state.alertPreferences.preferredProvince
    val provinceCircuits = state.circuits.filter { it.province == preferredProv }
    val affectedInProvince = provinceCircuits.count { it.status == CircuitStatus.AFECTADO.name }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Banner Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0D1B2A)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_sen_grid_hero),
                            contentDescription = "Ilustración de red eléctrica nacional",
                            contentScale = ContentScale.Crop,
                            alpha = 0.45f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(226.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(226.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0xD90B111A),
                                            Color(0x990D1B2A),
                                            Color(0xF20B111A)
                                        )
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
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
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(StatusDeficitRed)
                                    )
                                    Text(
                                        text = "PULSO SEN · PILOTO",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFFFB300),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (latest != null) {
                                    OfficialSourceBadge(isOfficial = latest.isOfficialChannel)
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Déficit Nacional Estimado",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFCBD5E1)
                                )
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = formatMw(latest?.deficitMw ?: 1240),
                                        style = MonoMetricLarge,
                                        color = Color(0xFFF87171)
                                    )
                                    Text(
                                        text = latest?.timestampDisplay ?: "Hoy",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF94A3B8),
                                        modifier = Modifier.padding(bottom = 5.dp)
                                    )
                                }
                            }

                            Text(
                                text = latest?.affectedCircuitsSummary ?: "Monitoreo unificado de partes oficiales y Telegram.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE2E8F0),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onSimulateUpdate,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFFFB300),
                                        contentColor = Color(0xFF1E1400)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("sync_live_button")
                                ) {
                                    Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Simular parte", maxLines = 1)
                                }
                                FilledTonalButton(
                                    onClick = onOpenIngestDialog,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("open_ingest_button")
                                ) {
                                    Icon(Icons.Filled.AddCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Pegar Telegram", maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            // Telemetry KPI Row + Balance Bar
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TelemetryKpiTile(
                            label = "Demanda Máx",
                            value = formatMw(latest?.demandMw ?: 3180),
                            accentColor = MaterialTheme.colorScheme.primary,
                            subtitle = "Pico estimado",
                            modifier = Modifier.weight(1f)
                        )
                        TelemetryKpiTile(
                            label = "Disponibilidad",
                            value = formatMw(latest?.availabilityMw ?: 1940),
                            accentColor = MaterialTheme.colorScheme.secondary,
                            subtitle = "Generación activa",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        GridBalanceBar(
                            availabilityMw = latest?.availabilityMw ?: 1940,
                            deficitMw = latest?.deficitMw ?: 1240,
                            demandMw = latest?.demandMw ?: 3180,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            // Critical Thermoelectric Plants Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Factory,
                                contentDescription = null,
                                tint = StatusDeficitRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Termoeléctricas con incidencias",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        TextButton(
                            onClick = onNavigateToPlants,
                            modifier = Modifier.testTag("view_all_plants_button")
                        ) {
                            Text("Ver 8 CTEs")
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.criticalOutagePlants, key = { it.id }) { plant ->
                            PlantAlertMiniCard(plant = plant, onClick = { onOpenPlant(plant) })
                        }
                    }
                }
            }

            // Preferred Province Quick Snapshot
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("preferred_province_card")
                        .clickable(onClick = onNavigateToCircuits),
                    shape = MaterialTheme.shapes.medium,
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
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Mi provincia: $preferredProv",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            ScopePill(
                                label = "$affectedInProvince afectados",
                                accentColor = if (affectedInProvince > 0) StatusDeficitRed else StatusOnlineEmerald
                            )
                        }

                        provinceCircuits.take(3).forEach { circuit ->
                            MiniCircuitRow(circuit = circuit)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Explorar todas las provincias y circuitos",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Latest Unified Partes Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Últimos partes unificados",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    TextButton(
                        onClick = onNavigateToPartes,
                        modifier = Modifier.testTag("view_all_partes_button")
                    ) {
                        Text("Ver todos")
                    }
                }
            }

            items(state.partes.take(3), key = { it.id }) { parte ->
                ParteCard(parte = parte, onClick = { onOpenParte(parte) })
            }
        }
    }
}

@Composable
private fun PlantAlertMiniCard(
    plant: ThermalPlant,
    onClick: () -> Unit
) {
    val isAveria = plant.status == PlantStatus.AVERIA.name
    val accent = if (isAveria) StatusDeficitRed else StatusWarningAmber

    Surface(
        modifier = Modifier
            .width(232.dp)
            .testTag("plant_mini_${plant.id}")
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScopePill(label = PlantStatus.valueOf(plant.status).label.uppercase(), accentColor = accent)
                Text(
                    text = "${plant.availableMw}/${plant.capacityMw} MW",
                    style = MonoMetricSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = plant.shortName,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = plant.incidentNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MiniCircuitRow(circuit: CircuitInfo) {
    val statusColor = when (circuit.status) {
        CircuitStatus.AFECTADO.name -> StatusDeficitRed
        CircuitStatus.PROXIMO.name -> StatusWarningAmber
        else -> StatusOnlineEmerald
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${circuit.circuitCode} · ${circuit.municipality}",
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${circuit.blockName} · ${circuit.sectors}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        ScopePill(
            label = CircuitStatus.valueOf(circuit.status).label,
            accentColor = statusColor
        )
    }
}
