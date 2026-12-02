package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.AlertPreferences
import com.example.data.model.ParteReport

class SenNotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "sen_alerts_channel"
    }

    fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notif_channel_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.notif_channel_desc)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun shouldNotifyForReport(report: ParteReport, prefs: AlertPreferences): Boolean {
        if (!prefs.notificationsEnabled) return false
        if (prefs.officialChannelsOnly && !report.isOfficialChannel) return false

        val isPlantIncident = !report.plantIncidentSummary.isNullOrBlank()
        if (isPlantIncident && prefs.notifyPlantOutages) return true

        val matchesProvince = report.province != null && prefs.subscribedProvinces.contains(report.province)
        val matchesThreshold = report.scope == "NACIONAL" && report.deficitMw >= prefs.deficitThresholdMw

        return matchesProvince || matchesThreshold
    }

    fun postReportNotification(report: ParteReport, forceTest: Boolean = false): Boolean {
        ensureChannel()
        if (!hasNotificationPermission()) return false

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val originTag = if (report.isOfficialChannel) "Canal Oficial" else "Canal Telegram"
        val prefix = if (forceTest) "[Prueba Piloto] " else ""
        val contentTitle = "$prefix$originTag · ${report.title}"
        val contentBody = buildString {
            if (report.deficitMw > 0) append("Déficit: ${report.deficitMw} MW. ")
            append(report.affectedCircuitsSummary)
            if (!report.plantIncidentSummary.isNullOrBlank()) {
                append(" ${report.plantIncidentSummary}")
            }
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(contentTitle)
            .setContentText(contentBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(contentBody))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat.from(context)
                .notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
