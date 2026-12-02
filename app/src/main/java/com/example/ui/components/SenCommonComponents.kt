package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DailySenStat
import com.example.data.model.ParteReport
import com.example.data.model.PlantStatus
import com.example.data.model.ThermalPlant
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.StatusDeficitRed
import com.example.ui.theme.StatusOfficialBlue
import com.example.ui.theme.StatusOnlineEmerald
import com.example.ui.theme.StatusWarningAmber
import java.util.Locale

fun formatMw(value: Int): String = if (value > 0) "${String.format(Locale.US, "%,d", value)} MW" else "—"

@Composable
fun OfficialSourceBadge(
    isOfficial: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isOfficial) {
        StatusOfficialBlue.copy(alpha = 0.14f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val fgColor = if (isOfficial) {
        StatusOfficialBlue
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(
            width = 1.dp,
            color = if (isOfficial) StatusOfficialBlue.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isOfficial) Icons.Filled.Verified else Icons.Filled.Forum,
                contentDescription = if (isOfficial) "Canal oficial verificado" else "Canal comunitario de Telegram",
                tint = fgColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = if (isOfficial) "CANAL OFICIAL" else "TELEGRAM COMUNITARIO",
                style = MaterialTheme.typography.labelSmall,
                color = fgColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ScopePill(
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = accentColor.copy(alpha = 0.14f)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun TelemetryKpiTile(
    label: String,
    value: String,
    accentColor: Color,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MonoMetricMedium,
                color = accentColor,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GridBalanceBar(
    availabilityMw: Int,
    deficitMw: Int,
    demandMw: Int,
    modifier: Modifier = Modifier
) {
    val total = maxOf(demandMw, availabilityMw + deficitMw, 1)
    val availFraction = (availabilityMw.toFloat() / total).coerceIn(0f, 1f)
    val deficitFraction = (deficitMw.toFloat() / total).coerceIn(0f, 1f - availFraction)
    val coveragePct = ((availabilityMw.toFloat() / total) * 100f).toInt().coerceIn(0, 100)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Cobertura del SEN: $coveragePct%",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Brecha: ${formatMw(deficitMw)}",
                style = MonoMetricSmall,
                color = StatusDeficitRed
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                if (availFraction > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(availFraction)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.secondary)
                    )
                }
                if (deficitFraction > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(deficitFraction)
                            .fillMaxHeight()
                            .background(StatusDeficitRed)
                    )
                }
                val rem = (1f - availFraction - deficitFraction).coerceAtLeast(0f)
                if (rem > 0.005f) {
                    Spacer(modifier = Modifier.weight(rem))
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Disponible ${formatMw(availabilityMw)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = "Demanda ${formatMw(demandMw)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ParteCard(
    parte: ParteReport,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("parte_card_${parte.id}")
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (parte.isOfficialChannel) {
                StatusOfficialBlue.copy(alpha = 0.28f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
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
                OfficialSourceBadge(isOfficial = parte.isOfficialChannel)
                Text(
                    text = parte.timestampDisplay,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = parte.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScopePill(
                    label = parte.province ?: "NACIONAL",
                    accentColor = if (parte.scope == "NACIONAL") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "${parte.channelName} (${parte.channelHandle})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (parte.deficitMw > 0 || parte.demandMw > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Déficit", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatMw(parte.deficitMw), style = MonoMetricSmall, color = StatusDeficitRed)
                    }
                    Column {
                        Text("Demanda", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatMw(parte.demandMw), style = MonoMetricSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Column {
                        Text("Disponib.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatMw(parte.availabilityMw), style = MonoMetricSmall, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }

            Text(
                text = parte.affectedCircuitsSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (!parte.plantIncidentSummary.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = StatusWarningAmber.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, StatusWarningAmber.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = "Alerta de termoeléctrica",
                            tint = StatusWarningAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = parte.plantIncidentSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParteDetailSheet(
    parte: ParteReport,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OfficialSourceBadge(isOfficial = parte.isOfficialChannel)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Cerrar informe")
                }
            }

            Text(
                text = parte.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "${parte.channelName} · ${parte.channelHandle} · ${parte.timestampDisplay}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = parte.sourceNote,
                style = MaterialTheme.typography.labelMedium,
                color = if (parte.isOfficialChannel) StatusOfficialBlue else MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (parte.demandMw > 0 || parte.deficitMw > 0) {
                GridBalanceBar(
                    availabilityMw = parte.availabilityMw,
                    deficitMw = parte.deficitMw,
                    demandMw = parte.demandMw
                )
            }

            if (!parte.plantIncidentSummary.isNullOrBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = StatusDeficitRed.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, StatusDeficitRed.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Factory, contentDescription = null, tint = StatusDeficitRed, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Incidencia en Termoeléctricas (CTE)",
                                style = MaterialTheme.typography.titleSmall,
                                color = StatusDeficitRed
                            )
                        }
                        Text(
                            text = parte.plantIncidentSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Text(
                text = "Texto completo del parte",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Text(
                    text = parte.fullText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayStatDetailSheet(
    day: DailySenStat,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Informe Diario · ${day.dayLabel}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Registro consolidado del SEN (${day.dateKey})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Cerrar")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TelemetryKpiTile(
                    label = "Déficit Pico",
                    value = formatMw(day.maxDeficitMw),
                    accentColor = StatusDeficitRed,
                    subtitle = "${String.format(Locale.US, "%.1f", day.outageHoursAvg)} h prom. sin servicio",
                    modifier = Modifier.weight(1f)
                )
                TelemetryKpiTile(
                    label = "Demanda Máx",
                    value = formatMw(day.maxDemandMw),
                    accentColor = MaterialTheme.colorScheme.primary,
                    subtitle = "Disp. ${formatMw(day.availabilityAtPeakMw)}",
                    modifier = Modifier.weight(1f)
                )
            }

            GridBalanceBar(
                availabilityMw = day.availabilityAtPeakMw,
                deficitMw = day.maxDeficitMw,
                demandMw = day.maxDemandMw
            )

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Incidencia principal de generación",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = day.mainPlantIssue,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "Fuentes unificadas: ${day.officialReportsCount} partes oficiales · ${day.communityReportsCount} reportes comunitarios de Telegram",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun PlantDetailDialog(
    plant: ThermalPlant,
    onDismiss: () -> Unit
) {
    val statusColor = when (plant.status) {
        PlantStatus.AVERIA.name -> StatusDeficitRed
        PlantStatus.MANTENIMIENTO.name -> StatusWarningAmber
        PlantStatus.LIMITADA.name -> MaterialTheme.colorScheme.primary
        else -> StatusOnlineEmerald
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        },
        icon = {
            Icon(Icons.Filled.Factory, contentDescription = null, tint = statusColor)
        },
        title = {
            Text(text = plant.name, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ScopePill(label = "${plant.province} · ${PlantStatus.valueOf(plant.status).label}", accentColor = statusColor)
                Text(text = plant.unitStatusSummary, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "Aporte actual: ${plant.availableMw} MW de ${plant.capacityMw} MW nominales.",
                    style = MonoMetricSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(text = plant.incidentNote, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "Último reporte: ${plant.lastUpdated}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}

@Composable
fun IngestParteDialog(
    isSyncingTelegram: Boolean,
    onDismiss: () -> Unit,
    onSubmitText: (rawText: String, channelHandle: String, forceOfficial: Boolean?) -> Unit,
    onFetchPublicChannel: (handle: String) -> Unit
) {
    var handle by remember { mutableStateOf("@ElectricaCuba") }
    var rawText by remember { mutableStateOf("") }
    var officialMode by remember { mutableStateOf<Boolean?>(null) } // null = auto-detect

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Unificar parte de Telegram", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Pega un mensaje de Telegram (UNE, Empresa Eléctrica provincial o canal ciudadano) para extraer déficit, demanda, provincia, circuitos y CTEs, o intenta leer un canal público (t.me/s/).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = handle,
                    onValueChange = { handle = it },
                    label = { Text("Canal de Telegram") },
                    placeholder = { Text("@ElectricaCuba") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ingest_handle_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = officialMode == null,
                        onClick = { officialMode = null },
                        label = { Text("Auto") }
                    )
                    FilterChip(
                        selected = officialMode == true,
                        onClick = { officialMode = true },
                        label = { Text("Oficial") }
                    )
                    FilterChip(
                        selected = officialMode == false,
                        onClick = { officialMode = false },
                        label = { Text("Comunitario") }
                    )
                }

                OutlinedTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    label = { Text("Texto del parte informativo") },
                    placeholder = { Text("Ej: La Habana. Déficit de 1,310 MW, demanda 3,200 MW. Bloque 2 afectado y avería en CTE Guiteras.") },
                    minLines = 4,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ingest_text_input")
                )

                OutlinedButton(
                    onClick = { onFetchPublicChannel(handle) },
                    enabled = !isSyncingTelegram && handle.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isSyncingTelegram) "Conectando a t.me/s/..." else "Leer últimos mensajes públicos (t.me/s)")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmitText(rawText, handle, officialMode)
                    onDismiss()
                },
                enabled = rawText.isNotBlank(),
                modifier = Modifier.testTag("ingest_submit_button")
            ) {
                Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Procesar parte")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
