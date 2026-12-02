package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DailySenStat
import com.example.data.model.MonthlySummary
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.StatusDeficitRed
import kotlin.math.roundToInt

@Composable
fun DemandDeficitTrendChart(
    stats: List<DailySenStat>,
    modifier: Modifier = Modifier
) {
    if (stats.isEmpty()) return

    var selectedIndex by remember(stats.size) { mutableIntStateOf(stats.lastIndex) }
    val selectedStat = stats.getOrElse(selectedIndex) { stats.last() }

    val demandColor = MaterialTheme.colorScheme.primary
    val availColor = MaterialTheme.colorScheme.secondary
    val deficitColor = StatusDeficitRed
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val markerLineColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Selected point readout strip
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = selectedStat.dayLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Toca la gráfica para inspeccionar",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Demanda", style = MaterialTheme.typography.labelSmall, color = demandColor)
                        Text("${selectedStat.maxDemandMw}", style = MonoMetricSmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Disp.", style = MaterialTheme.typography.labelSmall, color = availColor)
                        Text("${selectedStat.availabilityAtPeakMw}", style = MonoMetricSmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Déficit", style = MaterialTheme.typography.labelSmall, color = deficitColor)
                        Text("${selectedStat.maxDeficitMw}", style = MonoMetricSmall, color = deficitColor)
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(horizontal = 12.dp, vertical = 14.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(182.dp)
                    .pointerInput(stats) {
                        detectTapGestures { offset ->
                            if (stats.size > 1 && size.width > 0) {
                                val ratio = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                                selectedIndex = (ratio * (stats.size - 1)).roundToInt()
                                    .coerceIn(0, stats.lastIndex)
                            }
                        }
                    }
            ) {
                val maxVal = (stats.maxOf { it.maxDemandMw } + 300).toFloat()
                val minVal = 0f
                val span = (maxVal - minVal).coerceAtLeast(1f)
                val stepX = if (stats.size > 1) size.width / (stats.size - 1).toFloat() else size.width

                // Horizontal reference grid lines
                val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                for (i in 1..3) {
                    val y = size.height * (i / 4f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.5f,
                        pathEffect = dash
                    )
                }

                fun yFor(mw: Int): Float {
                    val norm = ((mw - minVal) / span).coerceIn(0f, 1f)
                    return size.height - norm * size.height
                }

                val demandPath = Path()
                val availPath = Path()
                val deficitAreaPath = Path()

                stats.forEachIndexed { idx, stat ->
                    val x = idx * stepX
                    val yDem = yFor(stat.maxDemandMw)
                    val yAv = yFor(stat.availabilityAtPeakMw)
                    if (idx == 0) {
                        demandPath.moveTo(x, yDem)
                        availPath.moveTo(x, yAv)
                        deficitAreaPath.moveTo(x, yDem)
                    } else {
                        demandPath.lineTo(x, yDem)
                        availPath.lineTo(x, yAv)
                        deficitAreaPath.lineTo(x, yDem)
                    }
                }
                // Close shaded gap back along availability
                for (idx in stats.indices.reversed()) {
                    val x = idx * stepX
                    val yAv = yFor(stats[idx].availabilityAtPeakMw)
                    deficitAreaPath.lineTo(x, yAv)
                }
                deficitAreaPath.close()

                drawPath(
                    path = deficitAreaPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            deficitColor.copy(alpha = 0.28f),
                            deficitColor.copy(alpha = 0.05f)
                        )
                    )
                )

                drawPath(
                    path = demandPath,
                    color = demandColor,
                    style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = availPath,
                    color = availColor,
                    style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Selected marker vertical line & dots
                val selX = selectedIndex * stepX
                val selDemY = yFor(selectedStat.maxDemandMw)
                val selAvY = yFor(selectedStat.availabilityAtPeakMw)
                drawLine(
                    color = markerLineColor,
                    start = Offset(selX, 0f),
                    end = Offset(selX, size.height),
                    strokeWidth = 2.5f
                )
                drawCircle(color = demandColor, radius = 9f, center = Offset(selX, selDemY))
                drawCircle(color = Color.White, radius = 4f, center = Offset(selX, selDemY))
                drawCircle(color = availColor, radius = 9f, center = Offset(selX, selAvY))
                drawCircle(color = Color.White, radius = 4f, center = Offset(selX, selAvY))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChartLegendItem(color = demandColor, label = "Demanda Máx (MW)")
            ChartLegendItem(color = availColor, label = "Disponibilidad (MW)")
            ChartLegendItem(color = deficitColor, label = "Brecha / Déficit")
        }
    }
}

@Composable
fun MonthlyDeficitBarChart(
    months: List<MonthlySummary>,
    modifier: Modifier = Modifier
) {
    if (months.isEmpty()) return

    var selectedIndex by remember(months.size) { mutableIntStateOf(months.lastIndex) }
    val selected = months.getOrElse(selectedIndex) { months.last() }

    val avgColor = MaterialTheme.colorScheme.primary
    val peakColor = StatusDeficitRed
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = selected.monthLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${selected.criticalDaysCount} días críticos · ${selected.totalReports} partes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Prom. Déficit", style = MaterialTheme.typography.labelSmall, color = avgColor)
                        Text("${selected.avgDeficitMw} MW", style = MonoMetricSmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Pico Máx", style = MaterialTheme.typography.labelSmall, color = peakColor)
                        Text("${selected.peakDeficitMw} MW", style = MonoMetricSmall, color = peakColor)
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(horizontal = 12.dp, vertical = 14.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(182.dp)
                    .pointerInput(months) {
                        detectTapGestures { offset ->
                            if (months.isNotEmpty() && size.width > 0) {
                                val slotW = size.width / months.size.toFloat()
                                selectedIndex = (offset.x / slotW).toInt().coerceIn(0, months.lastIndex)
                            }
                        }
                    }
            ) {
                val maxMw = (months.maxOf { it.peakDeficitMw } + 200).toFloat().coerceAtLeast(1f)
                val slotW = size.width / months.size.toFloat()
                val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))

                for (i in 1..3) {
                    val y = size.height * (i / 4f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.5f,
                        pathEffect = dash
                    )
                }

                months.forEachIndexed { index, month ->
                    val isSelected = index == selectedIndex
                    val barAreaW = slotW * 0.62f
                    val leftX = index * slotW + (slotW - barAreaW) / 2f
                    val singleW = (barAreaW - 6f) / 2f

                    val avgH = (month.avgDeficitMw / maxMw) * size.height
                    val peakH = (month.peakDeficitMw / maxMw) * size.height

                    if (isSelected) {
                        drawRoundRect(
                            color = avgColor.copy(alpha = 0.09f),
                            topLeft = Offset(index * slotW + 2f, 0f),
                            size = Size(slotW - 4f, size.height),
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                    }

                    // Average deficit bar
                    drawRoundRect(
                        color = if (isSelected) avgColor else avgColor.copy(alpha = 0.65f),
                        topLeft = Offset(leftX, size.height - avgH),
                        size = Size(singleW, avgH),
                        cornerRadius = CornerRadius(8f, 8f)
                    )

                    // Peak deficit bar
                    drawRoundRect(
                        color = if (isSelected) peakColor else peakColor.copy(alpha = 0.65f),
                        topLeft = Offset(leftX + singleW + 6f, size.height - peakH),
                        size = Size(singleW, peakH),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            months.forEachIndexed { idx, m ->
                Text(
                    text = m.monthLabel.take(3),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (idx == selectedIndex) FontWeight.Bold else FontWeight.Normal,
                    color = if (idx == selectedIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            ChartLegendItem(color = avgColor, label = "Déficit promedio mensual")
            ChartLegendItem(color = peakColor, label = "Pico máximo del mes")
        }
    }
}

@Composable
private fun ChartLegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
