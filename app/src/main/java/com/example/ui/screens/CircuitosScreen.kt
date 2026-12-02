package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CircuitInfo
import com.example.data.model.CircuitStatus
import com.example.data.model.CubaProvinces
import com.example.data.model.PlantStatus
import com.example.data.model.ThermalPlant
import com.example.ui.components.OfficialSourceBadge
import com.example.ui.components.ScopePill
import com.example.ui.components.TelemetryKpiTile
import com.example.ui.components.formatMw
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.StatusDeficitRed
import com.example.ui.theme.StatusOnlineEmerald
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.viewmodel.RedSubTab
import com.example.ui.viewmodel.SenUiState

@Composable
fun CircuitosScreen(
    state: SenUiState,
    onSubTabChange: (RedSubTab) -> Unit,
    onSelectProvince: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleOnlyAffected: () -> Unit,
    onToggleOnlyStarred: () -> Unit,
    onToggleCircuitStar: (CircuitInfo) -> Unit,
    onOpenPlant: (ThermalPlant) -> Unit,
    modifier: Modifier = Modifier
) {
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
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Red Eléctrica Nacional",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        RedSubTab.entries.forEachIndexed { idx, tab ->
                            SegmentedButton(
                                selected = state.redSubTab == tab,
                                onClick = { onSubTabChange(tab) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = idx,
                                    count = RedSubTab.entries.size
                                ),
                                modifier = Modifier.testTag("red_subtab_${tab.name.lowercase()}")
                            ) {
                                Text(tab.label)
                            }
                        }
                    }
                }
            }

            if (state.redSubTab == RedSubTab.CIRCUITS) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CubaProvinces.ALL) { province ->
                            val activeCount = state.circuits.count {
                                it.province == province && it.status == CircuitStatus.AFECTADO.name
                            }
                            FilterChip(
                                selected = state.selectedProvince == province,
                                onClick = { onSelectProvince(province) },
                                label = {
                                    Text(if (activeCount > 0) "$province ($activeCount)" else province)
                                },
                                modifier = Modifier.testTag("province_chip_$province")
                            )
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = state.circuitSearchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Buscar circuito, municipio, bloque o reparto...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Buscar") },
                        trailingIcon = {
                            if (state.circuitSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Limpiar")
                                }
                            }
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("circuit_search_input")
                    )
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = state.onlyAffectedCircuits,
                            onClick = onToggleOnlyAffected,
                            label = { Text("Solo afectados") },
                            modifier = Modifier.testTag("only_affected_chip")
                        )
                        FilterChip(
                            selected = state.onlyStarredCircuits,
                            onClick = onToggleOnlyStarred,
                            label = { Text("Favoritos") },
                            leadingIcon = {
                                Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            modifier = Modifier.testTag("only_starred_chip")
                        )
                    }
                }

                val filteredCircuits = state.circuits.filter { c ->
                    val matchesProvince = if (state.circuitSearchQuery.isBlank() && !state.onlyStarredCircuits) {
                        c.province == state.selectedProvince
                    } else if (state.onlyStarredCircuits) {
                        true
                    } else {
                        c.province == state.selectedProvince || c.circuitCode.contains(state.circuitSearchQuery, ignoreCase = true)
                    }
                    val q = state.circuitSearchQuery.trim()
                    val matchesQuery = q.isEmpty() ||
                        c.circuitCode.contains(q, ignoreCase = true) ||
                        c.municipality.contains(q, ignoreCase = true) ||
                        c.sectors.contains(q, ignoreCase = true) ||
                        c.blockName.contains(q, ignoreCase = true) ||
                        c.province.contains(q, ignoreCase = true)
                    val matchesAffected = !state.onlyAffectedCircuits || c.status == CircuitStatus.AFECTADO.name
                    val matchesStar = !state.onlyStarredCircuits || c.isStarred
                    matchesProvince && matchesQuery && matchesAffected && matchesStar
                }

                if (filteredCircuits.isEmpty()) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("No hay circuitos para mostrar", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Ajusta la provincia o los filtros activos.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(filteredCircuits, key = { it.id }) { circuit ->
                        CircuitCard(
                            circuit = circuit,
                            onToggleStar = { onToggleCircuitStar(circuit) }
                        )
                    }
                }
            } else {
                // Termoeléctricas (CTEs) Tab
                item {
                    val totalAvail = state.thermalPlants.sumOf { it.availableMw }
                    val totalCap = state.thermalPlants.sumOf { it.capacityMw }
                    val inAveria = state.thermalPlants.count { it.status == PlantStatus.AVERIA.name }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TelemetryKpiTile(
                            label = "Aporte Térmico",
                            value = formatMw(totalAvail),
                            accentColor = MaterialTheme.colorScheme.secondary,
                            subtitle = "de ${formatMw(totalCap)} inst.",
                            modifier = Modifier.weight(1f)
                        )
                        TelemetryKpiTile(
                            label = "Unidades en Avería",
                            value = "$inAveria CTEs",
                            accentColor = StatusDeficitRed,
                            subtitle = "Impacto nacional",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                items(state.thermalPlants, key = { it.id }) { plant ->
                    ThermalPlantCard(
                        plant = plant,
                        onClick = { onOpenPlant(plant) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CircuitCard(
    circuit: CircuitInfo,
    onToggleStar: () -> Unit
) {
    val statusColor = when (circuit.status) {
        CircuitStatus.AFECTADO.name -> StatusDeficitRed
        CircuitStatus.PROXIMO.name -> StatusWarningAmber
        else -> StatusOnlineEmerald
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("circuit_card_${circuit.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ScopePill(label = circuit.blockName, accentColor = MaterialTheme.colorScheme.primary)
                    ScopePill(label = CircuitStatus.valueOf(circuit.status).label, accentColor = statusColor)
                }
                IconButton(
                    onClick = onToggleStar,
                    modifier = Modifier.testTag("star_circuit_${circuit.id}")
                ) {
                    Icon(
                        imageVector = if (circuit.isStarred) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = if (circuit.isStarred) "Quitar de favoritos" else "Marcar como favorito",
                        tint = if (circuit.isStarred) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "${circuit.circuitCode} · ${circuit.municipality} (${circuit.province})",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Sectores: ${circuit.sectors}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Inicio: ${circuit.affectedSince} · Est: ${circuit.estimatedRestore}",
                    style = MonoMetricSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                OfficialSourceBadge(isOfficial = circuit.isOfficialSource)
            }
        }
    }
}

@Composable
private fun ThermalPlantCard(
    plant: ThermalPlant,
    onClick: () -> Unit
) {
    val statusColor = when (plant.status) {
        PlantStatus.AVERIA.name -> StatusDeficitRed
        PlantStatus.MANTENIMIENTO.name -> StatusWarningAmber
        PlantStatus.LIMITADA.name -> MaterialTheme.colorScheme.primary
        else -> StatusOnlineEmerald
    }
    val ratio = (plant.availableMw.toFloat() / plant.capacityMw.coerceAtLeast(1)).coerceIn(0f, 1f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cte_card_${plant.id}")
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (plant.status == PlantStatus.AVERIA.name) StatusDeficitRed.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Factory,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = plant.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                ScopePill(
                    label = PlantStatus.valueOf(plant.status).label.uppercase(),
                    accentColor = statusColor
                )
            }

            Text(
                text = "${plant.province} · ${plant.unitStatusSummary}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            LinearProgressIndicator(
                progress = { ratio },
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Generando ${plant.availableMw} / ${plant.capacityMw} MW",
                    style = MonoMetricSmall,
                    color = statusColor
                )
                Text(
                    text = plant.lastUpdated,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = plant.incidentNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
