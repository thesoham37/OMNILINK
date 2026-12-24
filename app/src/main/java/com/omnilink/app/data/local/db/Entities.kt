package com.omnilink.app.data.local.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "device_categories")
data class DeviceCategoryEntity(
    @PrimaryKey val name: String,
    val displayName: String,
    val filterGroup: String,
    val sortOrder: Int
)

@Entity(
    tableName = "devices",
    indices = [
        Index(value = ["category"]),
        Index(value = ["connectionState"]),
        Index(value = ["isDemoSample"])
    ]
)
data class DeviceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val manufacturer: String,
    val model: String,
    val ipAddress: String?,
    val macOrHardwareId: String?,
    val primaryTechnology: String,
    val primaryProtocol: String,
    val connectionState: String,
    val trustLevel: String,
    val signalQuality: String,
    val batteryPercent: Int?,
    val roomOrZone: String?,
    val lastSeenEpochMs: Long,
    val isDemoSample: Boolean,
    val uptimeSeconds: Long,
    val speedMbps: Float,
    val latencyMs: Int,
    @ColumnInfo(defaultValue = "") val permissionsCsv: String = "",
    @ColumnInfo(defaultValue = "") val controlsEncoded: String = "",
    @ColumnInfo(defaultValue = "") val notes: String = ""
)

@Entity(
    tableName = "device_capabilities",
    foreignKeys = [
        ForeignKey(
            entity = DeviceEntity::class,
            parentColumns = ["id"],
            childColumns = ["deviceId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["deviceId"])]
)
data class DeviceCapabilityEntity(
    @PrimaryKey val id: String,
    val deviceId: String,
    val key: String,
    val label: String,
    val isSupported: Boolean,
    val requiresPermission: String?,
    val description: String
)

@Entity(
    tableName = "connection_methods",
    foreignKeys = [
        ForeignKey(
            entity = DeviceEntity::class,
            parentColumns = ["id"],
            childColumns = ["deviceId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["deviceId"])]
)
data class ConnectionMethodEntity(
    @PrimaryKey val id: String,
    val deviceId: String,
    val technology: String,
    val protocol: String,
    val address: String,
    val signalStrengthDbm: Int?,
    val bandwidthMbps: Float?,
    val latencyMs: Int?,
    val score: Int,
    val isRecommended: Boolean,
    val isActive: Boolean
)

@Entity(
    tableName = "connection_sessions",
    indices = [
        Index(value = ["deviceId"]),
        Index(value = ["startedAtEpochMs"])
    ]
)
data class ConnectionSessionEntity(
    @PrimaryKey val id: String,
    val deviceId: String,
    val deviceName: String,
    val technology: String,
    val protocol: String,
    val startedAtEpochMs: Long,
    val endedAtEpochMs: Long?,
    val bytesTransferred: Long,
    val avgLatencyMs: Int,
    val status: String,
    val failureReason: String?
)

@Entity(
    tableName = "discovery_history",
    indices = [Index(value = ["discoveredAtEpochMs"])]
)
data class DiscoveryHistoryEntity(
    @PrimaryKey val id: String,
    val deviceName: String,
    val inferredCategory: String,
    val technology: String,
    val protocol: String,
    val address: String,
    val rssiDbm: Int?,
    val discoveredAtEpochMs: Long,
    val metadataEncoded: String,
    val isAlreadySaved: Boolean,
    val requiresExternalHardware: Boolean
)

@Entity(
    tableName = "security_events",
    indices = [
        Index(value = ["timestampEpochMs"]),
        Index(value = ["severity"])
    ]
)
data class SecurityEventEntity(
    @PrimaryKey val id: String,
    val timestampEpochMs: Long,
    val severity: String,
    val title: String,
    val description: String,
    val deviceId: String?
)

@Entity(
    tableName = "desktop_pairs",
    indices = [Index(value = ["status"])]
)
data class DesktopPairEntity(
    @PrimaryKey val sessionId: String,
    val computerName: String,
    val osType: String,
    val qrPayload: String,
    val pairingCode: String,
    val fingerprintSha256: String,
    val status: String,
    val pairedAtEpochMs: Long?,
    val clipboardSyncEnabled: Boolean,
    val fileShareEnabled: Boolean,
    val remoteControlEnabled: Boolean,
    val expiresAtEpochMs: Long
)
