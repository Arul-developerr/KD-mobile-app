package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.thulirDataStore: DataStore<Preferences> by preferencesDataStore(name = "thulir_prefs")

data class LocalAppSettings(
    val language: String = "en",
    val darkMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val offlineSchemes: Boolean = true,
    val offlineGuides: Boolean = true,
    val offlineDrafts: Boolean = true,
    val wifiOnlySync: Boolean = true,
    val lastSyncLabel: String = "Not synced yet",
    val hasCompletedIntro: Boolean = false,
    val signedOutOnce: Boolean = false,
    val cropSowingPlan: CropSowingPlan = CropSowingPlan()
)

class AppPreferences(private val context: Context) {
    companion object {
        const val CURRENT_INTRO_VERSION = 2
    }

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val OFFLINE_SCHEMES = booleanPreferencesKey("offline_schemes")
        val OFFLINE_GUIDES = booleanPreferencesKey("offline_guides")
        val OFFLINE_DRAFTS = booleanPreferencesKey("offline_drafts")
        val WIFI_ONLY = booleanPreferencesKey("wifi_only_sync")
        val LAST_SYNC = stringPreferencesKey("last_sync_label")
        val INTRO_DONE = booleanPreferencesKey("intro_done")
        val INTRO_VERSION = intPreferencesKey("intro_version")
        val SIGNED_OUT_ONCE = booleanPreferencesKey("signed_out_once")
        val CROP_FIELD_NAME = stringPreferencesKey("crop_field_name")
        val CROP_SEASON_ID = stringPreferencesKey("crop_season_id")
        val CROP_VARIETY = stringPreferencesKey("crop_variety")
        val CROP_SOWING_DATE_ISO = stringPreferencesKey("crop_sowing_date_iso")
        val CROP_DURATION_DAYS = intPreferencesKey("crop_duration_days")
    }

    val settingsFlow: Flow<LocalAppSettings> = context.thulirDataStore.data.map { prefs ->
        val rawDuration = prefs[Keys.CROP_DURATION_DAYS] ?: 0
        LocalAppSettings(
            language = prefs[Keys.LANGUAGE] ?: "en",
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            offlineSchemes = prefs[Keys.OFFLINE_SCHEMES] ?: true,
            offlineGuides = prefs[Keys.OFFLINE_GUIDES] ?: true,
            offlineDrafts = prefs[Keys.OFFLINE_DRAFTS] ?: true,
            wifiOnlySync = prefs[Keys.WIFI_ONLY] ?: true,
            lastSyncLabel = prefs[Keys.LAST_SYNC] ?: "Not synced yet",
            hasCompletedIntro = (prefs[Keys.INTRO_DONE] ?: false) &&
                ((prefs[Keys.INTRO_VERSION] ?: 0) >= CURRENT_INTRO_VERSION),
            signedOutOnce = prefs[Keys.SIGNED_OUT_ONCE] ?: false,
            cropSowingPlan = CropSowingPlan(
                fieldName = prefs[Keys.CROP_FIELD_NAME] ?: "",
                seasonId = prefs[Keys.CROP_SEASON_ID] ?: "",
                variety = prefs[Keys.CROP_VARIETY] ?: "",
                sowingDateIso = prefs[Keys.CROP_SOWING_DATE_ISO] ?: "",
                knownDurationDays = rawDuration.takeIf { it > 0 }
            )
        )
    }

    suspend fun setLanguage(lang: String) {
        context.thulirDataStore.edit { it[Keys.LANGUAGE] = lang }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.thulirDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setNotifications(enabled: Boolean) {
        context.thulirDataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }

    suspend fun setOfflineFlags(schemes: Boolean, guides: Boolean, drafts: Boolean, wifiOnly: Boolean) {
        context.thulirDataStore.edit {
            it[Keys.OFFLINE_SCHEMES] = schemes
            it[Keys.OFFLINE_GUIDES] = guides
            it[Keys.OFFLINE_DRAFTS] = drafts
            it[Keys.WIFI_ONLY] = wifiOnly
        }
    }

    suspend fun setLastSync(label: String) {
        context.thulirDataStore.edit { it[Keys.LAST_SYNC] = label }
    }

    suspend fun setIntroDone(done: Boolean) {
        context.thulirDataStore.edit {
            it[Keys.INTRO_DONE] = done
            it[Keys.INTRO_VERSION] = if (done) CURRENT_INTRO_VERSION else 0
        }
    }

    suspend fun setSignedOutOnce(flag: Boolean) {
        context.thulirDataStore.edit { it[Keys.SIGNED_OUT_ONCE] = flag }
    }

    suspend fun saveCropSowingPlan(plan: CropSowingPlan) {
        context.thulirDataStore.edit {
            it[Keys.CROP_FIELD_NAME] = plan.fieldName.trim()
            it[Keys.CROP_SEASON_ID] = plan.seasonId.trim()
            it[Keys.CROP_VARIETY] = plan.variety.trim()
            it[Keys.CROP_SOWING_DATE_ISO] = plan.sowingDateIso.trim()
            if (plan.knownDurationDays != null && plan.knownDurationDays > 0) {
                it[Keys.CROP_DURATION_DAYS] = plan.knownDurationDays
            } else {
                it.remove(Keys.CROP_DURATION_DAYS)
            }
        }
    }
}
