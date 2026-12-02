package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DailySenStat
import com.example.data.model.MonthlySummary
import com.example.ui.components.DemandDeficitTrendChart
import com.example.ui.components.MonthlyDeficitBarChart
import com.example.ui.components.ScopePill
import com.example.ui.components.TelemetryKpiTile
import com.example.ui.components.formatMw
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.StatusDeficitRed
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.viewmodel.HistoryRange
import com.example.ui.viewmodel.SenUiState
import java.util.Locale

@Composable
fun HistorialScreen(
    state: SenUiState,
    onHistoryRangeChange: (HistoryRange) -> Unit,
    onOpenDayDetail: (DailySenStat) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeDays = state.last30DaysStats
    val avgDeficit = if (activeDays.isNotEmpty()) activeDays.map { it.maxDeficitMw }.average().toInt() else 0
    val peakDay = activeDays.maxByOrNull { it.maxDeficitMw }
    val avgHours = if (activeDays.isNotEmpty()) activeDays.map { it.outageHoursAvg }.average().toFloat() else 0f
    val criticalDays = activeDays.count { it.maxDeficitMw >= 1000 }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Estadísticas e Historial",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        HistoryRange.entries.forEachIndexed { idx, range ->
                            SegmentedButton(
                                selected = state.historyRange == range,
                                onClick = { onHistoryRangeChange(range) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = idx,
                                    count = HistoryRange.entries.size
                                ),
                                modifier = Modifier.testTag("history_range_${range.name.lowercase()}")
                            ) {
                                Text(range.label)
                            }
                        }
                    }
                }
            }

            // KPI Summary Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TelemetryKpiTile(
                            label = "Déficit Prom. (30d)",
                            value = formatMw(avgDeficit),
                            accentColor = MaterialTheme.colorScheme.primary,
                            subtitle = "$criticalDays días >= 1,000 MW",
                            modifier = Modifier.weight(1f)
                        )
                        TelemetryKpiTile(
                            label = "Pico Máximo (30d)",
                            value = formatMw(peakDay?.maxDeficitMw ?: 0),
                            accentColor = StatusDeficitRed,
                            subtitle = peakDay?.dayLabel ?: "—",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TelemetryKpiTile(
                            label = "Afectación Media",
                            value = "${String.format(Locale.US, "%.1f", avgHours)} h/día",
                            accentColor = StatusWarningAmber,
                            subtitle = "Promedio nacional",
                            modifier = Modifier.weight(1f)
                        )
                        TelemetryKpiTile(
                            label = "Meses Registrados",
                            value = "${state.monthlySummaries.size} meses",
                            accentColor = MaterialTheme.colorScheme.secondary,
                            subtitle = "Archivo histórico SEN",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Interactive Chart Card
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (state.historyRange == HistoryRange.DAYS_30) {
                                "Curva Demanda vs Disponibilidad (30 días)"
                            } else {
                                "Déficit Promedio y Pico por Mes"
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (state.historyRange == HistoryRange.DAYS_30) {
                            DemandDeficitTrendChart(stats = activeDays)
                        } else {
                            MonthlyDeficitBarChart(months = state.monthlySummaries)
                        }
                    }
                }
            }

            // Detailed Reports List
            item {
                Text(
                    text = if (state.historyRange == HistoryRange.DAYS_30) {
                        "Informes diarios detallados (toca para abrir)"
                    } else {
                        "Informes consolidados mensuales"
                    },
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (state.historyRange == HistoryRange.DAYS_30) {
                items(activeDays.reversed(), key = { it.dateKey }) { day ->
                    DailyReportRowCard(day = day, onClick = { onOpenDayDetail(day) })
                }
            } else {
                items(state.monthlySummaries.reversed(), key = { it.monthKey }) { month ->
                    MonthlySummaryCard(month = month)
                }
            }
        }
    }
}

@Composable
private fun DailyReportRowCard(
    day: DailySenStat,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("day_report_${day.dateKey}")
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = day.dayLabel, style = MaterialTheme.typography.titleMedium)
                ScopePill(
                    label = "Déficit ${formatMw(day.maxDeficitMw)}",
                    accentColor = if (day.maxDeficitMw >= 1200) StatusDeficitRed else StatusWarningAmber
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Demanda: ${formatMw(day.maxDemandMw)}",
                    style = MonoMetricSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Disp: ${formatMw(day.availabilityAtPeakMw)}",
                    style = MonoMetricSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "${String.format(Locale.US, "%.1f", day.outageHoursAvg)} h",
                    style = MonoMetricSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = day.mainPlantIssue,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MonthlySummaryCard(month: MonthlySummary) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
                Text(text = month.monthLabel, style = MaterialTheme.typography.titleMedium)
                ScopePill(
                    label = "${month.criticalDaysCount} días >= 1,000 MW",
                    accentColor = StatusDeficitRed
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Prom. Déficit", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatMw(month.avgDeficitMw), style = MonoMetricSmall, color = MaterialTheme.colorScheme.primary)
                }
                Column {
                    Text("Pico Máximo", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatMw(month.peakDeficitMw), style = MonoMetricSmall, color = StatusDeficitRed)
                }
                Column {
                    Text("Prom. Horas", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${String.format(Locale.US, "%.1f", month.avgOutageHours)} h/día", style = MonoMetricSmall, color = MaterialTheme.colorScheme.secondary)
                }
            }
            Text(
                text = "Demanda media: ${formatMw(month.avgDemandMw)} · ${month.totalReports} partes archivados",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
