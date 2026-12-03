package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CubaProvinces
import com.example.ui.components.formatMw
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.StatusOfficialBlue
import com.example.ui.theme.StatusOnlineEmerald
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.viewmodel.SenUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlertasScreen(
    state: SenUiState,
    hasNotificationPermissionInitial: Boolean,
    onToggleNotificationsEnabled: (Boolean) -> Unit,
    onToggleAutoBackgroundSync: (Boolean) -> Unit,
    onSetPreferredProvince: (String) -> Unit,
    onToggleSubscribedProvince: (String) -> Unit,
    onToggleOfficialOnly: (Boolean) -> Unit,
    onTogglePlantOutages: (Boolean) -> Unit,
    onThresholdChange: (Int) -> Unit,
    onSendTestNotification: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = state.alertPreferences
    var hasPermission by remember { mutableStateOf(hasNotificationPermissionInitial) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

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
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Notificaciones y Provincias",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Configura sincronización en segundo plano y alertas según tu provincia, paradas de termoeléctricas y fuentes oficiales.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // System Notification Permission Card
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (hasPermission) StatusOnlineEmerald.copy(alpha = 0.12f) else StatusWarningAmber.copy(alpha = 0.12f),
                    border = BorderStroke(
                        1.dp,
                        if (hasPermission) StatusOnlineEmerald.copy(alpha = 0.4f) else StatusWarningAmber.copy(alpha = 0.4f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (hasPermission) Icons.Filled.CheckCircle else Icons.Filled.NotificationsOff,
                                contentDescription = null,
                                tint = if (hasPermission) StatusOnlineEmerald else StatusWarningAmber
                            )
                            Column {
                                Text(
                                    text = if (hasPermission) "Permiso de notificaciones activo" else "Permiso de notificaciones requerido",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = if (hasPermission) "Listo para avisos automáticos por provincia." else "Actívalo para recibir avisos por provincia.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                modifier = Modifier.testTag("grant_notifications_button")
                            ) {
                                Text("Activar")
                            }
                        }
                    }
                }
            }

            // Main Alert Rules Card
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Alertas activas en este dispositivo", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Recibe notificaciones cuando lleguen nuevos partes que cumplan tus reglas.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = prefs.notificationsEnabled,
                                onCheckedChange = onToggleNotificationsEnabled,
                                modifier = Modifier.testTag("switch_notifications_enabled")
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Sync, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Column {
                                    Text("Sincronización automática (30 min)", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Consulta en segundo plano Cubadebate, UNE, Granma y fuentes provinciales cuando hay internet.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = prefs.autoBackgroundSync,
                                onCheckedChange = onToggleAutoBackgroundSync,
                                modifier = Modifier.testTag("switch_auto_background_sync")
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Verified, contentDescription = null, tint = StatusOfficialBlue, modifier = Modifier.size(18.dp))
                                Column {
                                    Text("Solo fuentes oficiales", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Notificar únicamente si el parte proviene de un canal oficial verificado (UNE, Cubadebate, Empresas Eléctricas).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = prefs.officialChannelsOnly,
                                onCheckedChange = onToggleOfficialOnly,
                                modifier = Modifier.testTag("switch_official_only")
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Paradas de termoeléctricas (CTEs)", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Aviso inmediato ante avería o salida imprevista de unidades generadoras.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = prefs.notifyPlantOutages,
                                onCheckedChange = onTogglePlantOutages,
                                modifier = Modifier.testTag("switch_plant_outages")
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Umbral de déficit nacional", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = ">= ${formatMw(prefs.deficitThresholdMw)}",
                                    style = MonoMetricSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Slider(
                                value = prefs.deficitThresholdMw.toFloat(),
                                onValueChange = { onThresholdChange((it / 50f).roundToInt() * 50) },
                                valueRange = 500f..2200f,
                                steps = 33,
                                modifier = Modifier.testTag("slider_deficit_threshold")
                            )
                        }
                    }
                }
            }

            // Preferred Main Province + Subscribed Provinces Multi-Select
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
                            text = "Provincia principal en Monitor: ${prefs.preferredProvince}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Toca las provincias para suscribirte a sus notificaciones (también consulta noticias locales de esa provincia):",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CubaProvinces.ALL.forEach { province ->
                                val isSubscribed = prefs.subscribedProvinces.contains(province)
                                val isPrimary = prefs.preferredProvince == province
                                FilterChip(
                                    selected = isSubscribed,
                                    onClick = { onToggleSubscribedProvince(province) },
                                    label = {
                                        Text(if (isPrimary) "$province ★" else province)
                                    },
                                    modifier = Modifier.testTag("alert_province_chip_$province")
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Text(
                            text = "Cambiar provincia destacada en el inicio:",
                            style = MaterialTheme.typography.labelLarge
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            CubaProvinces.ALL.forEach { province ->
                                OutlinedButton(
                                    onClick = { onSetPreferredProvince(province) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(province, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }

            // Test Notification Button
            item {
                Button(
                    onClick = {
                        if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onSendTestNotification()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_notification_button")
                ) {
                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Probar notificación para ${prefs.subscribedProvinces.firstOrNull() ?: prefs.preferredProvince}")
                }
            }

            // Transparency Disclaimer
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "Información del proyecto",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(id = R.string.pilot_disclaimer),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
