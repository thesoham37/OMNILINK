package com.omnilink.app.data.local.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.omnilink.app.domain.model.ThemeMode
import com.omnilink.app.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.omniLinkDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "omnilink_user_preferences"
)

class UserPreferencesStore(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val AUTO_RECONNECT = booleanPreferencesKey("auto_reconnect")
        val STRICT_ENCRYPTION_ONLY = booleanPreferencesKey("strict_encryption_only")
        val SCAN_INTERVAL_SECONDS = intPreferencesKey("scan_interval_seconds")
        val LOW_BATTERY_THROTTLE = booleanPreferencesKey("low_battery_throttle")
        val DEMO_CATALOG_ENABLED = booleanPreferencesKey("demo_catalog_enabled")
        val CLIPBOARD_SYNC_DEFAULT = booleanPreferencesKey("clipboard_sync_default")
        val USER_DISPLAY_NAME = stringPreferencesKey("user_display_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
    }

    val preferences: Flow<UserPreferences> = context.omniLinkDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserPreferences(
                themeMode = ThemeMode.fromStorage(prefs[Keys.THEME_MODE]),
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                autoReconnect = prefs[Keys.AUTO_RECONNECT] ?: true,
                strictEncryptionOnly = prefs[Keys.STRICT_ENCRYPTION_ONLY] ?: true,
                scanIntervalSeconds = (prefs[Keys.SCAN_INTERVAL_SECONDS] ?: 15).coerceIn(5, 120),
                lowBatteryThrottle = prefs[Keys.LOW_BATTERY_THROTTLE] ?: true,
                demoCatalogEnabled = prefs[Keys.DEMO_CATALOG_ENABLED] ?: true,
                clipboardSyncDefault = prefs[Keys.CLIPBOARD_SYNC_DEFAULT] ?: true,
                userDisplayName = prefs[Keys.USER_DISPLAY_NAME] ?: "OmniLink Operator",
                userEmail = prefs[Keys.USER_EMAIL] ?: "local@omnilink.app"
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.omniLinkDataStore.edit { it[Keys.THEME_MODE] = mode.storageValue }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.omniLinkDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setAutoReconnect(enabled: Boolean) {
        context.omniLinkDataStore.edit { it[Keys.AUTO_RECONNECT] = enabled }
    }

    suspend fun setStrictEncryptionOnly(enabled: Boolean) {
        context.omniLinkDataStore.edit { it[Keys.STRICT_ENCRYPTION_ONLY] = enabled }
    }

    suspend fun setScanIntervalSeconds(seconds: Int) {
        context.omniLinkDataStore.edit { it[Keys.SCAN_INTERVAL_SECONDS] = seconds.coerceIn(5, 120) }
    }

    suspend fun setLowBatteryThrottle(enabled: Boolean) {
        context.omniLinkDataStore.edit { it[Keys.LOW_BATTERY_THROTTLE] = enabled }
    }

    suspend fun setDemoCatalogEnabled(enabled: Boolean) {
        context.omniLinkDataStore.edit { it[Keys.DEMO_CATALOG_ENABLED] = enabled }
    }

    suspend fun setClipboardSyncDefault(enabled: Boolean) {
        context.omniLinkDataStore.edit { it[Keys.CLIPBOARD_SYNC_DEFAULT] = enabled }
    }

    suspend fun updateProfile(displayName: String, email: String) {
        context.omniLinkDataStore.edit {
            it[Keys.USER_DISPLAY_NAME] = displayName.trim().ifBlank { "OmniLink Operator" }
            it[Keys.USER_EMAIL] = email.trim().ifBlank { "local@omnilink.app" }
        }
    }
}
