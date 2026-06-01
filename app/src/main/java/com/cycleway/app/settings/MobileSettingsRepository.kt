package com.cycleway.app.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

object MobileSettingsKeys {
    val INTERMEDIATE_MARKER_DISTANCE_KM = intPreferencesKey("intermediate_marker_km")
    val BACK_ON_TRACK_SOUND = booleanPreferencesKey("back_on_track_sound")
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
    val ACTIVE_THEME = stringPreferencesKey("active_theme")
    val ACTIVE_FONT_FACE = stringPreferencesKey("active_font_face")
    val POWER_SAVING_THRESHOLD_PERCENT = intPreferencesKey("power_saving_threshold")
    val WATCH_DISPLAY_MODE = stringPreferencesKey("watch_display_mode")
    val WATCH_SOUND_ENABLED = booleanPreferencesKey("watch_sound_enabled")
    val WATCH_VIBRATION_ENABLED = booleanPreferencesKey("watch_vibration_enabled")
    val WATCH_POWER_SAVING_THRESHOLD_PERCENT = intPreferencesKey("watch_power_saving_threshold")
    val RECENT_ROUTES_JSON = stringPreferencesKey("recent_routes_json")
}

class MobileSettingsRepository(private val dataStore: DataStore<Preferences>) {

    val intermediateMarkerDistanceKm: Flow<Int> = dataStore.data.map {
        it[MobileSettingsKeys.INTERMEDIATE_MARKER_DISTANCE_KM] ?: 25
    }

    val backOnTrackSoundEnabled: Flow<Boolean> = dataStore.data.map {
        it[MobileSettingsKeys.BACK_ON_TRACK_SOUND] ?: true
    }

    val soundEnabled: Flow<Boolean> = dataStore.data.map {
        it[MobileSettingsKeys.SOUND_ENABLED] ?: true
    }

    val vibrationEnabled: Flow<Boolean> = dataStore.data.map {
        it[MobileSettingsKeys.VIBRATION_ENABLED] ?: true
    }

    val activeTheme: Flow<String> = dataStore.data.map {
        it[MobileSettingsKeys.ACTIVE_THEME] ?: "default_dark"
    }

    val activeFontFace: Flow<String> = dataStore.data.map {
        it[MobileSettingsKeys.ACTIVE_FONT_FACE] ?: "default"
    }

    val powerSavingThresholdPercent: Flow<Int> = dataStore.data.map {
        it[MobileSettingsKeys.POWER_SAVING_THRESHOLD_PERCENT] ?: 20
    }

    val watchDisplayMode: Flow<String> = dataStore.data.map {
        it[MobileSettingsKeys.WATCH_DISPLAY_MODE] ?: "watch"
    }

    val watchSoundEnabled: Flow<Boolean> = dataStore.data.map {
        it[MobileSettingsKeys.WATCH_SOUND_ENABLED] ?: true
    }

    val watchVibrationEnabled: Flow<Boolean> = dataStore.data.map {
        it[MobileSettingsKeys.WATCH_VIBRATION_ENABLED] ?: true
    }

    val watchPowerSavingThresholdPercent: Flow<Int> = dataStore.data.map {
        it[MobileSettingsKeys.WATCH_POWER_SAVING_THRESHOLD_PERCENT] ?: 20
    }

    val recentRoutesJson: Flow<String> = dataStore.data.map {
        it[MobileSettingsKeys.RECENT_ROUTES_JSON] ?: "[]"
    }

    suspend fun setIntermediateMarkerDistanceKm(km: Int) {
        dataStore.edit { it[MobileSettingsKeys.INTERMEDIATE_MARKER_DISTANCE_KM] = km }
    }

    suspend fun setBackOnTrackSoundEnabled(enabled: Boolean) {
        dataStore.edit { it[MobileSettingsKeys.BACK_ON_TRACK_SOUND] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { it[MobileSettingsKeys.SOUND_ENABLED] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        dataStore.edit { it[MobileSettingsKeys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setActiveTheme(theme: String) {
        dataStore.edit { it[MobileSettingsKeys.ACTIVE_THEME] = theme }
    }

    suspend fun setActiveFontFace(fontFace: String) {
        dataStore.edit { it[MobileSettingsKeys.ACTIVE_FONT_FACE] = fontFace }
    }

    suspend fun setPowerSavingThresholdPercent(percent: Int) {
        dataStore.edit { it[MobileSettingsKeys.POWER_SAVING_THRESHOLD_PERCENT] = percent }
    }

    suspend fun setRecentRoutesJson(json: String) {
        dataStore.edit { it[MobileSettingsKeys.RECENT_ROUTES_JSON] = json }
    }
}
