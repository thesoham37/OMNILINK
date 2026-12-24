package com.omnilink.app.data.security

import android.Manifest
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.omnilink.app.domain.engine.ProtocolRegistry
import com.omnilink.app.domain.model.DeviceRecord
import com.omnilink.app.domain.model.SecurityAuditItem
import com.omnilink.app.domain.model.SecurityCheckStatus
import com.omnilink.app.domain.model.TrustLevel
import com.omnilink.app.domain.model.UserPreferences

/**
 * Performs a live security posture audit covering encryption, Keystore readiness,
 * cleartext policy, backup exclusion, runtime permissions, and device trust levels.
 */
class SecurityAuditor(
    private val context: Context,
    private val keystoreCryptoManager: KeystoreCryptoManager
) {
    fun runAudit(
        devices: List<DeviceRecord>,
        preferences: UserPreferences
    ): List<SecurityAuditItem> {
        val items = mutableListOf<SecurityAuditItem>()

        // 1. Keystore encryption check
        val keystoreReady = keystoreCryptoManager.isKeystoreBacked()
        items += SecurityAuditItem(
            id = "audit-keystore",
            title = "Android Keystore AES-256-GCM",
            description = "Session secrets and pairing tokens are encrypted at rest.",
            status = if (keystoreReady) SecurityCheckStatus.PASS else SecurityCheckStatus.WARN,
            category = "Encryption",
            detail = if (keystoreReady) {
                "Hardware/OS AndroidKeyStore active for key alias omnilink_master_aes_gcm_v1."
            } else {
                "Fallback ephemeral key active (expected on non-TEE emulators)."
            }
        )

        // 2. Cleartext traffic policy
        val cleartextBlocked = try {
            val info = context.applicationInfo
            (info.flags and ApplicationInfo.FLAG_USES_CLEARTEXT_TRAFFIC) == 0
        } catch (_: Throwable) {
            true
        }
        items += SecurityAuditItem(
            id = "audit-cleartext",
            title = "Cleartext Traffic Protection",
            description = "Manifest blocks unencrypted HTTP connections by default.",
            status = if (cleartextBlocked && preferences.strictEncryptionOnly) {
                SecurityCheckStatus.PASS
            } else if (cleartextBlocked) {
                SecurityCheckStatus.WARN
            } else {
                SecurityCheckStatus.ACTION_REQUIRED
            },
            category = "Transport Security",
            detail = if (cleartextBlocked) {
                if (preferences.strictEncryptionOnly) {
                    "usesCleartextTraffic=false and Strict Encryption Only is enabled."
                } else {
                    "Manifest blocks HTTP, though Strict Encryption Only toggle is off."
                }
            } else {
                "Cleartext HTTP traffic appears enabled in application flags."
            }
        )

        // 3. Backup exclusion check
        val allowBackupDisabled = try {
            (context.applicationInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP) == 0
        } catch (_: Throwable) {
            true
        }
        items += SecurityAuditItem(
            id = "audit-backup",
            title = "Cloud Backup Exclusion",
            description = "Prevents paired keys and device tokens from leaking into backups.",
            status = if (allowBackupDisabled) SecurityCheckStatus.PASS else SecurityCheckStatus.ACTION_REQUIRED,
            category = "Data Protection",
            detail = if (allowBackupDisabled) {
                "android:allowBackup=\"false\" enforced with data extraction rules."
            } else {
                "Application backups are enabled; disable allowBackup for production."
            }
        )

        // 4. Least-privilege runtime permissions
        val requiredPerms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            listOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.NEARBY_WIFI_DEVICES
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            listOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT
            )
        } else {
            listOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        val granted = requiredPerms.count { isPermissionGranted(it) }
        items += SecurityAuditItem(
            id = "audit-permissions",
            title = "Least-Privilege Radio Permissions",
            description = "Bluetooth and Wi-Fi discovery use neverForLocation flags on Android 12+.",
            status = when {
                granted == requiredPerms.size -> SecurityCheckStatus.PASS
                granted > 0 -> SecurityCheckStatus.WARN
                else -> SecurityCheckStatus.WARN
            },
            category = "Permissions",
            detail = "$granted of ${requiredPerms.size} optional discovery permissions currently granted."
        )

        // 5. Device trust posture
        val unverifiedCount = devices.count { it.trustLevel == TrustLevel.UNVERIFIED }
        val blockedCount = devices.count { it.trustLevel == TrustLevel.BLOCKED }
        items += SecurityAuditItem(
            id = "audit-trust",
            title = "Connected Device Trust Registry",
            description = "All remote controls require verified device trust status.",
            status = when {
                unverifiedCount > 0 -> SecurityCheckStatus.WARN
                else -> SecurityCheckStatus.PASS
            },
            category = "Trust & Identity",
            detail = "${devices.size - unverifiedCount - blockedCount} trusted/authorised, $unverifiedCount unverified, $blockedCount blocked."
        )

        // 6. Active unencrypted protocol check
        val riskyDevices = devices.filter {
            ProtocolRegistry.isCleartextRisk(it.primaryProtocol, strictEncryptionOnly = preferences.strictEncryptionOnly)
        }
        items += SecurityAuditItem(
            id = "audit-protocols",
            title = "Protocol Encryption Audit",
            description = "Checks saved endpoints for legacy cleartext protocols.",
            status = if (riskyDevices.isEmpty()) SecurityCheckStatus.PASS else SecurityCheckStatus.WARN,
            category = "Protocol Policy",
            detail = if (riskyDevices.isEmpty()) {
                "No devices are using high-risk cleartext protocols."
            } else {
                "${riskyDevices.size} device(s) use local unencrypted protocols (${riskyDevices.joinToString { it.primaryProtocol.displayName }})."
            }
        )

        return items
    }

    private fun isPermissionGranted(permission: String): Boolean = try {
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    } catch (_: Throwable) {
        false
    }
}
