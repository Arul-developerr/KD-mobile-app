package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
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
    val lastSyncLabel: String = "Today at 8:12 am",
    val hasCompletedIntro: Boolean = false,
    val signedOutOnce: Boolean = false
)

class AppPreferences(private val context: Context) {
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
        val SIGNED_OUT_ONCE = booleanPreferencesKey("signed_out_once")
    }

    val settingsFlow: Flow<LocalAppSettings> = context.thulirDataStore.data.map { prefs ->
        LocalAppSettings(
            language = prefs[Keys.LANGUAGE] ?: "en",
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            offlineSchemes = prefs[Keys.OFFLINE_SCHEMES] ?: true,
            offlineGuides = prefs[Keys.OFFLINE_GUIDES] ?: true,
            offlineDrafts = prefs[Keys.OFFLINE_DRAFTS] ?: true,
            wifiOnlySync = prefs[Keys.WIFI_ONLY] ?: true,
            lastSyncLabel = prefs[Keys.LAST_SYNC] ?: "Today at 8:12 am",
            hasCompletedIntro = prefs[Keys.INTRO_DONE] ?: false,
            signedOutOnce = prefs[Keys.SIGNED_OUT_ONCE] ?: false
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
        context.thulirDataStore.edit { it[Keys.INTRO_DONE] = done }
    }

    suspend fun setSignedOutOnce(flag: Boolean) {
        context.thulirDataStore.edit { it[Keys.SIGNED_OUT_ONCE] = flag }
    }
}
