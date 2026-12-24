package com.omnilink.app.domain.model

enum class ThemeMode(val storageValue: String, val displayName: String) {
    DARK("DARK", "Dark"),
    LIGHT("LIGHT", "Light"),
    SYSTEM("SYSTEM", "System Default");

    companion object {
        fun fromStorage(value: String?): ThemeMode =
            entries.firstOrNull { it.storageValue.equals(value, ignoreCase = true) } ?: DARK
    }
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val onboardingCompleted: Boolean = false,
    val autoReconnect: Boolean = true,
    val strictEncryptionOnly: Boolean = true,
    val scanIntervalSeconds: Int = 15,
    val lowBatteryThrottle: Boolean = true,
    val demoCatalogEnabled: Boolean = true,
    val clipboardSyncDefault: Boolean = true,
    val userDisplayName: String = "OmniLink Operator",
    val userEmail: String = "local@omnilink.app"
)
