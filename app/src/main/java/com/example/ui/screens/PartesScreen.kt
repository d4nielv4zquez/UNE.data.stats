package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CubaProvinces
import com.example.data.model.ParteReport
import com.example.data.model.TrackedTelegramChannel
import com.example.ui.components.OfficialSourceBadge
import com.example.ui.components.ParteCard
import com.example.ui.components.ScopePill
import com.example.ui.viewmodel.PartesFilter
import com.example.ui.viewmodel.SenUiState

@Composable
fun PartesScreen(
    state: SenUiState,
    onFilterChange: (PartesFilter) -> Unit,
    onProvinceFilterChange: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenParte: (ParteReport) -> Unit,
    onOpenIngestDialog: () -> Unit,
    onSyncAllLive: () -> Unit,
    onSyncSingleSource: (TrackedTelegramChannel) -> Unit,
    onAddCustomSource: (String) -> Unit,
    onRemoveCustomSource: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showChannelsList by remember { mutableStateOf(false) }
    var customSourceInput by remember { mutableStateOf("") }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Partes Unificados",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "Medios oficiales, prensa independiente, provincial y Telegram",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onSyncAllLive,
                        enabled = !state.isSyncingLive,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("partes_sync_live_button")
                    ) {
                        if (state.isSyncingLive) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(if (state.isSyncingLive) "Buscando..." else "Actualizar", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenIngestDialog,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("partes_ingest_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pegar parte", maxLines = 1)
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = state.partesSearchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Buscar por provincia, circuito, CTE o medio...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Buscar") },
                    trailingIcon = {
                        if (state.partesSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Limpiar búsqueda")
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("partes_search_input")
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PartesFilter.entries) { filter ->
                        FilterChip(
                            selected = state.partesFilter == filter,
                            onClick = { onFilterChange(filter) },
                            label = {
                                val txt = if (filter == PartesFilter.PROVINCE_SELECTED) {
                                    state.partesProvinceFilter
                                } else {
                                    filter.label
                                }
                                Text(txt)
                            },
                            modifier = Modifier.testTag("partes_filter_${filter.name.lowercase()}")
                        )
                    }
                }
            }

            if (state.partesFilter == PartesFilter.PROVINCE_SELECTED) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(CubaProvinces.ALL) { prov ->
                            FilterChip(
                                selected = state.partesProvinceFilter == prov,
                                onClick = { onProvinceFilterChange(prov) },
                                label = { Text(prov, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("partes_prov_chip_$prov")
                            )
                        }
                    }
                }
            }

            // Collapsible Real Sources & Custom Feed Manager
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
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
                                    Icons.Filled.Forum,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = "Fuentes rastreadas (${state.trackedChannels.size + state.alertPreferences.customSources.size})",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            OutlinedButton(
                                onClick = { showChannelsList = !showChannelsList },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(if (showChannelsList) "Ocultar" else "Gestionar")
                            }
                        }

                        if (showChannelsList) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = customSourceInput,
                                    onValueChange = { customSourceInput = it },
                                    placeholder = { Text("@canal o https://.../feed/") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        onAddCustomSource(customSourceInput)
                                        customSourceInput = ""
                                    },
                                    enabled = customSourceInput.isNotBlank()
                                ) {
                                    Text("Añadir")
                                }
                            }

                            state.alertPreferences.customSources.forEach { custom ->
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Personalizada: $custom",
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        IconButton(onClick = { onRemoveCustomSource(custom) }) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Eliminar fuente")
                                        }
                                    }
                                }
                            }

                            state.trackedChannels.forEach { ch ->
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${ch.displayName} (${ch.handle})",
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            OfficialSourceBadge(isOfficial = ch.isOfficial)
                                        }
                                        Text(
                                            text = ch.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            ScopePill(
                                                label = "${ch.kind.label} · ${ch.scopeLabel}",
                                                accentColor = MaterialTheme.colorScheme.primary
                                            )
                                            OutlinedButton(
                                                onClick = { onSyncSingleSource(ch) },
                                                enabled = !state.isSyncingLive,
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                            ) {
                                                Text("Consultar", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (state.filteredPartes.isEmpty()) {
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
                            Text(
                                text = "Sin partes que coincidan con el filtro",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Pulsa 'Actualizar' o cambia los filtros.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(state.filteredPartes, key = { it.id }) { parte ->
                    ParteCard(parte = parte, onClick = { onOpenParte(parte) })
                }
            }
        }
    }
}
