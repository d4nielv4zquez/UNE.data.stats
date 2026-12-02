package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AlertPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.alertDataStore by preferencesDataStore(name = "sen_alert_preferences")

class AlertPreferencesStore(private val context: Context) {

    private object Keys {
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val PREFERRED_PROVINCE = stringPreferencesKey("preferred_province")
        val SUBSCRIBED_PROVINCES = stringSetPreferencesKey("subscribed_provinces")
        val OFFICIAL_CHANNELS_ONLY = booleanPreferencesKey("official_channels_only")
        val NOTIFY_PLANT_OUTAGES = booleanPreferencesKey("notify_plant_outages")
        val DEFICIT_THRESHOLD_MW = intPreferencesKey("deficit_threshold_mw")
    }

    val preferencesFlow: Flow<AlertPreferences> = context.alertDataStore.data.map { prefs ->
        AlertPreferences(
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            preferredProvince = prefs[Keys.PREFERRED_PROVINCE] ?: "La Habana",
            subscribedProvinces = prefs[Keys.SUBSCRIBED_PROVINCES] ?: setOf("La Habana", "Matanzas"),
            officialChannelsOnly = prefs[Keys.OFFICIAL_CHANNELS_ONLY] ?: true,
            notifyPlantOutages = prefs[Keys.NOTIFY_PLANT_OUTAGES] ?: true,
            deficitThresholdMw = prefs[Keys.DEFICIT_THRESHOLD_MW] ?: 1000
        )
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.alertDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setPreferredProvince(province: String) {
        context.alertDataStore.edit { prefs ->
            prefs[Keys.PREFERRED_PROVINCE] = province
            val current = prefs[Keys.SUBSCRIBED_PROVINCES] ?: setOf("La Habana", "Matanzas")
            prefs[Keys.SUBSCRIBED_PROVINCES] = current + province
        }
    }

    suspend fun toggleSubscribedProvince(province: String) {
        context.alertDataStore.edit { prefs ->
            val current = prefs[Keys.SUBSCRIBED_PROVINCES] ?: setOf("La Habana", "Matanzas")
            prefs[Keys.SUBSCRIBED_PROVINCES] = if (current.contains(province)) {
                current - province
            } else {
                current + province
            }
        }
    }

    suspend fun setOfficialChannelsOnly(onlyOfficial: Boolean) {
        context.alertDataStore.edit { it[Keys.OFFICIAL_CHANNELS_ONLY] = onlyOfficial }
    }

    suspend fun setNotifyPlantOutages(notify: Boolean) {
        context.alertDataStore.edit { it[Keys.NOTIFY_PLANT_OUTAGES] = notify }
    }

    suspend fun setDeficitThresholdMw(thresholdMw: Int) {
        context.alertDataStore.edit { it[Keys.DEFICIT_THRESHOLD_MW] = thresholdMw }
    }
}
