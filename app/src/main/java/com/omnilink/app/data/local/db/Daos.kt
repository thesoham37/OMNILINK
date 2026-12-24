package com.omnilink.app.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {
    @Query("SELECT * FROM devices ORDER BY CASE connectionState WHEN 'CONNECTED' THEN 0 WHEN 'CONNECTING' THEN 1 WHEN 'PAIRING' THEN 2 WHEN 'AVAILABLE' THEN 3 ELSE 4 END, name ASC")
    fun observeAllDevices(): Flow<List<DeviceEntity>>

    @Query("SELECT * FROM devices WHERE id = :deviceId LIMIT 1")
    fun observeDeviceById(deviceId: String): Flow<DeviceEntity?>

    @Query("SELECT * FROM devices WHERE id = :deviceId LIMIT 1")
    suspend fun getDeviceById(deviceId: String): DeviceEntity?

    @Query("SELECT COUNT(*) FROM devices")
    suspend fun countDevices(): Int

    @Query("SELECT COUNT(*) FROM device_categories")
    suspend fun countCategories(): Int

    @Query("SELECT * FROM device_categories ORDER BY sortOrder ASC")
    fun observeCategories(): Flow<List<DeviceCategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategories(categories: List<DeviceCategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDevice(device: DeviceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDevices(devices: List<DeviceEntity>)

    @Query("SELECT * FROM device_capabilities WHERE deviceId = :deviceId")
    fun observeCapabilitiesForDevice(deviceId: String): Flow<List<DeviceCapabilityEntity>>

    @Query("SELECT * FROM device_capabilities")
    fun observeAllCapabilities(): Flow<List<DeviceCapabilityEntity>>

    @Query("SELECT * FROM device_capabilities WHERE deviceId = :deviceId")
    suspend fun getCapabilitiesForDevice(deviceId: String): List<DeviceCapabilityEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCapabilities(capabilities: List<DeviceCapabilityEntity>)

    @Query("DELETE FROM device_capabilities WHERE deviceId = :deviceId")
    suspend fun deleteCapabilitiesForDevice(deviceId: String)

    @Query("SELECT * FROM connection_methods WHERE deviceId = :deviceId ORDER BY score DESC")
    fun observeMethodsForDevice(deviceId: String): Flow<List<ConnectionMethodEntity>>

    @Query("SELECT * FROM connection_methods ORDER BY score DESC")
    fun observeAllMethods(): Flow<List<ConnectionMethodEntity>>

    @Query("SELECT * FROM connection_methods WHERE deviceId = :deviceId ORDER BY score DESC")
    suspend fun getMethodsForDevice(deviceId: String): List<ConnectionMethodEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMethods(methods: List<ConnectionMethodEntity>)

    @Query("DELETE FROM connection_methods WHERE deviceId = :deviceId")
    suspend fun deleteMethodsForDevice(deviceId: String)

    @Query("UPDATE devices SET connectionState = :state, lastSeenEpochMs = :lastSeenEpochMs WHERE id = :deviceId")
    suspend fun updateConnectionState(deviceId: String, state: String, lastSeenEpochMs: Long)

    @Query("UPDATE devices SET trustLevel = :trustLevel WHERE id = :deviceId")
    suspend fun updateTrustLevel(deviceId: String, trustLevel: String)

    @Query("UPDATE devices SET controlsEncoded = :controlsEncoded WHERE id = :deviceId")
    suspend fun updateControlsEncoded(deviceId: String, controlsEncoded: String)

    @Query("DELETE FROM devices WHERE id = :deviceId")
    suspend fun deleteDeviceById(deviceId: String)

    @Query("DELETE FROM devices WHERE isDemoSample = 1")
    suspend fun deleteAllDemoDevices()

    @Transaction
    suspend fun replaceDeviceGraph(
        device: DeviceEntity,
        capabilities: List<DeviceCapabilityEntity>,
        methods: List<ConnectionMethodEntity>
    ) {
        upsertDevice(device)
        deleteCapabilitiesForDevice(device.id)
        deleteMethodsForDevice(device.id)
        if (capabilities.isNotEmpty()) upsertCapabilities(capabilities)
        if (methods.isNotEmpty()) upsertMethods(methods)
    }
}

@Dao
interface DiscoveryDao {
    @Query("SELECT * FROM discovery_history ORDER BY discoveredAtEpochMs DESC LIMIT 200")
    fun observeHistory(): Flow<List<DiscoveryHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: DiscoveryHistoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entries: List<DiscoveryHistoryEntity>)

    @Query("DELETE FROM discovery_history")
    suspend fun clearAll()
}

@Dao
interface SessionDao {
    @Query("SELECT * FROM connection_sessions ORDER BY startedAtEpochMs DESC LIMIT 100")
    fun observeSessions(): Flow<List<ConnectionSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(session: ConnectionSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(sessions: List<ConnectionSessionEntity>)

    @Query(
        "UPDATE connection_sessions SET endedAtEpochMs = :endedAtEpochMs, status = :status, " +
            "bytesTransferred = :bytesTransferred, avgLatencyMs = :avgLatencyMs, failureReason = :failureReason " +
            "WHERE id = :sessionId"
    )
    suspend fun closeSession(
        sessionId: String,
        endedAtEpochMs: Long,
        status: String,
        bytesTransferred: Long,
        avgLatencyMs: Int,
        failureReason: String?
    )

    @Query("DELETE FROM connection_sessions")
    suspend fun clearAll()
}

@Dao
interface SecurityEventDao {
    @Query("SELECT * FROM security_events ORDER BY timestampEpochMs DESC LIMIT 150")
    fun observeEvents(): Flow<List<SecurityEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(event: SecurityEventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(events: List<SecurityEventEntity>)

    @Query("DELETE FROM security_events")
    suspend fun clearAll()
}

@Dao
interface DesktopPairDao {
    @Query("SELECT * FROM desktop_pairs ORDER BY COALESCE(pairedAtEpochMs, expiresAtEpochMs) DESC")
    fun observeAll(): Flow<List<DesktopPairEntity>>

    @Query("SELECT * FROM desktop_pairs WHERE sessionId = :sessionId LIMIT 1")
    suspend fun getById(sessionId: String): DesktopPairEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(pair: DesktopPairEntity)

    @Query("UPDATE desktop_pairs SET status = :status WHERE sessionId = :sessionId")
    suspend fun updateStatus(sessionId: String, status: String)

    @Query("DELETE FROM desktop_pairs WHERE sessionId = :sessionId")
    suspend fun deleteById(sessionId: String)
}
