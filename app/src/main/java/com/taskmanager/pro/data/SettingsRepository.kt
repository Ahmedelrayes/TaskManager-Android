package com.taskmanager.pro.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "taskmanager_prefs")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val REFRESH_MS = longPreferencesKey("refresh_ms")
        val SHOW_SYSTEM = booleanPreferencesKey("show_system_apps")
        val OVERLAY_ENABLED = booleanPreferencesKey("overlay_enabled")
        val OVERLAY_CPU = booleanPreferencesKey("overlay_cpu")
        val OVERLAY_RAM = booleanPreferencesKey("overlay_ram")
        val OVERLAY_NET = booleanPreferencesKey("overlay_net")
        val OVERLAY_TEMP = booleanPreferencesKey("overlay_temp")
        val OVERLAY_OPACITY = floatPreferencesKey("overlay_opacity")
        val ALERTS_ENABLED = booleanPreferencesKey("alerts_enabled")
        val ALERT_CPU = intPreferencesKey("alert_cpu")
        val ALERT_RAM = intPreferencesKey("alert_ram")
        val ALERT_TEMP = floatPreferencesKey("alert_temp")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            language = AppLanguage.fromKey(prefs[Keys.LANGUAGE]),
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            accentPreset = AccentPreset.fromKey(prefs[Keys.ACCENT_PRESET]),
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
            refreshIntervalMs = prefs[Keys.REFRESH_MS] ?: 1000L,
            showSystemApps = prefs[Keys.SHOW_SYSTEM] ?: false,
            overlayEnabled = prefs[Keys.OVERLAY_ENABLED] ?: false,
            overlayShowCpu = prefs[Keys.OVERLAY_CPU] ?: true,
            overlayShowRam = prefs[Keys.OVERLAY_RAM] ?: true,
            overlayShowNet = prefs[Keys.OVERLAY_NET] ?: true,
            overlayShowTemp = prefs[Keys.OVERLAY_TEMP] ?: true,
            overlayOpacity = prefs[Keys.OVERLAY_OPACITY] ?: 0.88f,
            alertsEnabled = prefs[Keys.ALERTS_ENABLED] ?: true,
            alertCpuThreshold = prefs[Keys.ALERT_CPU] ?: 85,
            alertRamThreshold = prefs[Keys.ALERT_RAM] ?: 88,
            alertTempThreshold = prefs[Keys.ALERT_TEMP] ?: 42f
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.settingsDataStore.edit { it[Keys.LANGUAGE] = language.key }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setAccentPreset(accent: AccentPreset) {
        context.settingsDataStore.edit { it[Keys.ACCENT_PRESET] = accent.key }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setRefreshInterval(ms: Long) {
        context.settingsDataStore.edit { it[Keys.REFRESH_MS] = ms }
    }

    suspend fun setShowSystemApps(show: Boolean) {
        context.settingsDataStore.edit { it[Keys.SHOW_SYSTEM] = show }
    }

    suspend fun setOverlayEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.OVERLAY_ENABLED] = enabled }
    }

    suspend fun setOverlayMetric(
        cpu: Boolean? = null,
        ram: Boolean? = null,
        net: Boolean? = null,
        temp: Boolean? = null
    ) {
        context.settingsDataStore.edit { prefs ->
            cpu?.let { prefs[Keys.OVERLAY_CPU] = it }
            ram?.let { prefs[Keys.OVERLAY_RAM] = it }
            net?.let { prefs[Keys.OVERLAY_NET] = it }
            temp?.let { prefs[Keys.OVERLAY_TEMP] = it }
        }
    }

    suspend fun setOverlayOpacity(opacity: Float) {
        context.settingsDataStore.edit { it[Keys.OVERLAY_OPACITY] = opacity.coerceIn(0.4f, 1f) }
    }

    suspend fun setAlertsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.ALERTS_ENABLED] = enabled }
    }

    suspend fun setAlertThresholds(cpu: Int? = null, ram: Int? = null, temp: Float? = null) {
        context.settingsDataStore.edit { prefs ->
            cpu?.let { prefs[Keys.ALERT_CPU] = it }
            ram?.let { prefs[Keys.ALERT_RAM] = it }
            temp?.let { prefs[Keys.ALERT_TEMP] = it }
        }
    }
}
