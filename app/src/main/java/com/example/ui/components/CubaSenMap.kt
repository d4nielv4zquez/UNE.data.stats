package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ProvinceGridSnapshot
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusDeficitRed
import com.example.ui.theme.StatusOnlineEmerald
import com.example.ui.theme.StatusWarningAmber
import kotlin.math.hypot

enum class MapMetricMode(val label: String) {
    DEFICIT("Déficit"),
    DEMAND("Demanda")
}

private data class ProvinceGeoPolygon(
    val province: String,
    val shortCode: String,
    val points: List<Pair<Float, Float>>,
    val labelOffset: Pair<Float, Float>,
    val hasCallout: Boolean = false
)

private val cubaPolygons = listOf(
    ProvinceGeoPolygon(
        province = "Pinar del Río",
        shortCode = "PRI",
        points = listOf(0.02f to 0.46f, 0.05f to 0.37f, 0.11f to 0.29f, 0.18f to 0.24f, 0.21f to 0.31f, 0.19f to 0.40f, 0.12f to 0.44f, 0.06f to 0.49f),
        labelOffset = 0.105f to 0.365f
    ),
    ProvinceGeoPolygon(
        province = "Artemisa",
        shortCode = "ART",
        points = listOf(0.18f to 0.24f, 0.24f to 0.21f, 0.26f to 0.27f, 0.26f to 0.37f, 0.19f to 0.40f, 0.21f to 0.31f),
        labelOffset = 0.22f to 0.12f,
        hasCallout = true
    ),
    ProvinceGeoPolygon(
        province = "La Habana",
        shortCode = "HAB",
        points = listOf(0.24f to 0.21f, 0.29f to 0.20f, 0.295f to 0.27f, 0.26f to 0.27f),
        labelOffset = 0.31f to 0.08f,
        hasCallout = true
    ),
    ProvinceGeoPolygon(
        province = "Mayabeque",
        shortCode = "MAY",
        points = listOf(0.26f to 0.27f, 0.295f to 0.27f, 0.32f to 0.22f, 0.35f to 0.25f, 0.34f to 0.38f, 0.26f to 0.37f),
        labelOffset = 0.31f to 0.47f,
        hasCallout = true
    ),
    ProvinceGeoPolygon(
        province = "Isla de la Juventud",
        shortCode = "IJV",
        points = listOf(0.19f to 0.60f, 0.24f to 0.56f, 0.27f to 0.64f, 0.24f to 0.73f, 0.185f to 0.68f),
        labelOffset = 0.225f to 0.81f,
        hasCallout = true
    ),
    ProvinceGeoPolygon(
        province = "Matanzas",
        shortCode = "MTZ",
        points = listOf(0.32f to 0.22f, 0.41f to 0.20f, 0.45f to 0.27f, 0.43f to 0.40f, 0.38f to 0.49f, 0.33f to 0.46f, 0.34f to 0.38f, 0.35f to 0.25f),
        labelOffset = 0.39f to 0.30f
    ),
    ProvinceGeoPolygon(
        province = "Villa Clara",
        shortCode = "VC",
        points = listOf(0.45f to 0.27f, 0.54f to 0.29f, 0.56f to 0.38f, 0.49f to 0.43f, 0.46f to 0.37f),
        labelOffset = 0.50f to 0.21f,
        hasCallout = true
    ),
    ProvinceGeoPolygon(
        province = "Cienfuegos",
        shortCode = "CFG",
        points = listOf(0.43f to 0.40f, 0.46f to 0.37f, 0.49f to 0.43f, 0.48f to 0.49f, 0.43f to 0.48f),
        labelOffset = 0.44f to 0.60f,
        hasCallout = true
    ),
    ProvinceGeoPolygon(
        province = "Sancti Spíritus",
        shortCode = "SS",
        points = listOf(0.49f to 0.43f, 0.56f to 0.38f, 0.60f to 0.43f, 0.57f to 0.55f, 0.50f to 0.52f, 0.48f to 0.49f),
        labelOffset = 0.535f to 0.64f,
        hasCallout = true
    ),
    ProvinceGeoPolygon(
        province = "Ciego de Ávila",
        shortCode = "CA",
        points = listOf(0.56f to 0.38f, 0.64f to 0.41f, 0.63f to 0.58f, 0.57f to 0.55f, 0.60f to 0.43f),
        labelOffset = 0.605f to 0.30f,
        hasCallout = true
    ),
    ProvinceGeoPolygon(
        province = "Camagüey",
        shortCode = "CMG",
        points = listOf(0.64f to 0.41f, 0.73f to 0.47f, 0.76f to 0.58f, 0.70f to 0.64f, 0.63f to 0.58f),
        labelOffset = 0.69f to 0.51f
    ),
    ProvinceGeoPolygon(
        province = "Las Tunas",
        shortCode = "LT",
        points = listOf(0.73f to 0.47f, 0.80f to 0.52f, 0.79f to 0.64f, 0.74f to 0.66f, 0.70f to 0.64f, 0.76f to 0.58f),
        labelOffset = 0.765f to 0.39f,
        hasCallout = true
    ),
    ProvinceGeoPolygon(
        province = "Holguín",
        shortCode = "HOL",
        points = listOf(0.80f to 0.52f, 0.91f to 0.57f, 0.93f to 0.65f, 0.84f to 0.67f, 0.79f to 0.64f),
        labelOffset = 0.875f to 0.48f,
        hasCallout = true
    ),
    ProvinceGeoPolygon(
        province = "Granma",
        shortCode = "GRA",
        points = listOf(0.74f to 0.66f, 0.79f to 0.64f, 0.84f to 0.67f, 0.83f to 0.78f, 0.74f to 0.82f, 0.72f to 0.74f),
        labelOffset = 0.74f to 0.89f,
        hasCallout = true
    ),
    ProvinceGeoPolygon(
        province = "Santiago de Cuba",
        shortCode = "SCU",
        points = listOf(0.83f to 0.78f, 0.84f to 0.67f, 0.91f to 0.68f, 0.91f to 0.79f, 0.84f to 0.80f),
        labelOffset = 0.86f to 0.89f,
        hasCallout = true
    ),
    ProvinceGeoPolygon(
        province = "Guantánamo",
        shortCode = "GTM",
        points = listOf(0.91f to 0.68f, 0.93f to 0.65f, 0.98f to 0.69f, 0.97f to 0.78f, 0.91f to 0.79f),
        labelOffset = 0.945f to 0.56f,
        hasCallout = true
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CubaSenMapCard(
    snapshots: List<ProvinceGridSnapshot>,
    selectedProvince: String,
    onSelectProvince: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var metricMode by remember { mutableStateOf(MapMetricMode.DEFICIT) }
    val snapByProv = remember(snapshots) { snapshots.associateBy { it.province } }
    val textMeasurer = rememberTextMeasurer()

    val surfaceBg = MaterialTheme.colorScheme.surfaceContainerLow
    val borderColor = MaterialTheme.colorScheme.outline
    val selectedGlow = MaterialTheme.colorScheme.primary
    val textColor = MaterialTheme.colorScheme.onSurface
    val calloutLineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
    val badgeBg = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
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
                Column {
                    Text(
                        text = "Mapa de Cuba · 16 Territorios",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Toca cualquier provincia para ver déficit y demanda",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MapMetricMode.entries.forEach { mode ->
                        val active = metricMode == mode
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { metricMode = mode }
                                .testTag("map_mode_${mode.name.lowercase()}"),
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Interactive Vector Map Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.92f)
                    .clip(MaterialTheme.shapes.medium)
                    .background(surfaceBg)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("cuba_map_canvas")
                        .pointerInput(snapshots) {
                            detectTapGestures { tap ->
                                val w = size.width.toFloat()
                                val h = size.height.toFloat()
                                if (w <= 0f || h <= 0f) return@detectTapGestures
                                val nx = tap.x / w
                                val ny = tap.y / h

                                val hit = cubaPolygons.firstOrNull { poly ->
                                    isPointInPolygon(nx, ny, poly.points)
                                } ?: cubaPolygons.minByOrNull { poly ->
                                    val c = polygonCentroid(poly.points)
                                    val dPoly = hypot((nx - c.first).toDouble(), (ny - c.second).toDouble())
                                    val dLbl = hypot((nx - poly.labelOffset.first).toDouble(), (ny - poly.labelOffset.second).toDouble())
                                    minOf(dPoly, dLbl)
                                }
                                hit?.let { onSelectProvince(it.province) }
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height

                    // Draw each province polygon
                    cubaPolygons.forEach { poly ->
                        val snap = snapByProv[poly.province]
                        val ratio = snap?.deficitRatio ?: 0.5f
                        val isSelected = poly.province == selectedProvince

                        val fillColor = severityColor(ratio).copy(alpha = if (isSelected) 0.92f else 0.64f)

                        val path = Path().apply {
                            poly.points.forEachIndexed { idx, (px, py) ->
                                val x = px * w
                                val y = py * h
                                if (idx == 0) moveTo(x, y) else lineTo(x, y)
                            }
                            close()
                        }

                        drawPath(path = path, color = fillColor)
                        drawPath(
                            path = path,
                            color = if (isSelected) selectedGlow else borderColor,
                            style = Stroke(
                                width = if (isSelected) 4.5f else 1.8f,
                                join = StrokeJoin.Round
                            )
                        )
                    }

                    // Draw callout lines & crisp MW badges on second pass so labels sit cleanly on top
                    val labelStyle = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.5.sp,
                        color = textColor
                    )

                    cubaPolygons.forEach { poly ->
                        val snap = snapByProv[poly.province]
                        val isSelected = poly.province == selectedProvince
                        val centroid = polygonCentroid(poly.points)
                        val cx = centroid.first * w
                        val cy = centroid.second * h
                        val lx = poly.labelOffset.first * w
                        val ly = poly.labelOffset.second * h

                        if (poly.hasCallout) {
                            drawLine(
                                color = if (isSelected) selectedGlow else calloutLineColor,
                                start = Offset(cx, cy),
                                end = Offset(lx, ly),
                                strokeWidth = if (isSelected) 2.2f else 1.2f
                            )
                        }

                        val mwVal = when (metricMode) {
                            MapMetricMode.DEFICIT -> snap?.deficitMw ?: 0
                            MapMetricMode.DEMAND -> snap?.demandMw ?: 0
                        }
                        val labelStr = "${poly.shortCode} $mwVal"
                        val measured = textMeasurer.measure(labelStr, style = labelStyle)
                        val padX = 5f
                        val padY = 2.5f
                        val pillW = measured.size.width + padX * 2
                        val pillH = measured.size.height + padY * 2
                        val topLeft = Offset(
                            x = (lx - pillW / 2f).coerceIn(2f, w - pillW - 2f),
                            y = (ly - pillH / 2f).coerceIn(2f, h - pillH - 2f)
                        )

                        drawRoundRect(
                            color = if (isSelected) selectedGlow else badgeBg,
                            topLeft = topLeft,
                            size = Size(pillW, pillH),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                        if (isSelected) {
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.6f),
                                topLeft = topLeft,
                                size = Size(pillW, pillH),
                                cornerRadius = CornerRadius(6f, 6f),
                                style = Stroke(width = 1.5f)
                            )
                        }

                        drawText(
                            textLayoutResult = measured,
                            color = if (isSelected) Color(0xFF1A1200) else textColor,
                            topLeft = Offset(topLeft.x + padX, topLeft.y + padY)
                        )
                    }
                }
            }

            // Legend Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MapLegendDot(color = StatusOnlineEmerald, text = "<30% déficit")
                MapLegendDot(color = StatusWarningAmber, text = "30–50%")
                MapLegendDot(color = Color(0xFFF97316), text = "50–65%")
                MapLegendDot(color = StatusDeficitRed, text = ">65% crítico")
            }

            // Compact Province Selector Chips (guaranteed accessible touch targets on small screens)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                snapshots.forEach { snap ->
                    val isSel = snap.province == selectedProvince
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectProvince(snap.province) }
                            .testTag("map_chip_${snap.shortCode}"),
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Text(
                            text = "${snap.shortCode} · ${snap.deficitMw}/${snap.demandMw}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MapLegendDot(color: Color, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun severityColor(ratio: Float): Color {
    return when {
        ratio < 0.30f -> StatusOnlineEmerald
        ratio < 0.50f -> StatusWarningAmber
        ratio < 0.65f -> Color(0xFFF97316)
        else -> StatusDeficitRed
    }
}

private fun polygonCentroid(points: List<Pair<Float, Float>>): Pair<Float, Float> {
    if (points.isEmpty()) return 0.5f to 0.5f
    var sx = 0f
    var sy = 0f
    points.forEach { (x, y) ->
        sx += x
        sy += y
    }
    return (sx / points.size) to (sy / points.size)
}

private fun isPointInPolygon(x: Float, y: Float, points: List<Pair<Float, Float>>): Boolean {
    var inside = false
    var j = points.lastIndex
    for (i in points.indices) {
        val xi = points[i].first
        val yi = points[i].second
        val xj = points[j].first
        val yj = points[j].second
        val intersect = ((yi > y) != (yj > y)) &&
            (x < (xj - xi) * (y - yi) / ((yj - yi).takeIf { it != 0f } ?: 0.0001f) + xi)
        if (intersect) inside = !inside
        j = i
    }
    return inside
}
