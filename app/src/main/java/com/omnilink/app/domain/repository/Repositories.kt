package com.omnilink.app.domain.repository

import com.omnilink.app.domain.model.ConnectionSession
import com.omnilink.app.domain.model.ConnectionState
import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.DesktopPairSession
import com.omnilink.app.domain.model.DeviceCategory
import com.omnilink.app.domain.model.DeviceRecord
import com.omnilink.app.domain.model.DiscoveryEvent
import com.omnilink.app.domain.model.DiscoveryScanState
import com.omnilink.app.domain.model.MonitoringSnapshot
import com.omnilink.app.domain.model.RadioState
import com.omnilink.app.domain.model.SecurityEvent
import com.omnilink.app.domain.model.TrustLevel
import kotlinx.coroutines.flow.Flow

interface DeviceRepository {
    val devices: Flow<List<DeviceRecord>>
    val categories: Flow<List<DeviceCategory>>
    fun observeDevice(deviceId: String): Flow<DeviceRecord?>
    suspend fun getDeviceById(deviceId: String): DeviceRecord?
    suspend fun saveDevice(device: DeviceRecord)
    suspend fun updateConnectionState(deviceId: String, state: ConnectionState)
    suspend fun updateTrustLevel(deviceId: String, trustLevel: TrustLevel)
    suspend fun updateControlValue(deviceId: String, controlId: String, newValue: String)
    suspend fun deleteDevice(deviceId: String)
    suspend fun clearDemoDevices()
    suspend fun restoreDemoDevices()
}

interface DiscoveryRepository {
    val discoveryHistory: Flow<List<DiscoveryEvent>>
    suspend fun recordDiscovery(event: DiscoveryEvent)
    suspend fun recordDiscoveries(events: List<DiscoveryEvent>)
    suspend fun clearHistory()
}

interface MonitoringRepository {
    val sessions: Flow<List<ConnectionSession>>
    val liveSnapshot: Flow<MonitoringSnapshot>
    val waveformSamples: Flow<List<Float>>
    suspend fun logSession(session: ConnectionSession)
    suspend fun closeActiveSession(sessionId: String, status: String, bytesTransferred: Long, avgLatencyMs: Int, failureReason: String? = null)
    suspend fun clearSessions()
}

interface SecurityRepository {
    val securityEvents: Flow<List<SecurityEvent>>
    suspend fun logEvent(event: SecurityEvent)
    suspend fun clearEvents()
}

interface DesktopPairRepository {
    val pairSessions: Flow<List<DesktopPairSession>>
    suspend fun saveSession(session: DesktopPairSession)
    suspend fun updateToggles(
        sessionId: String,
        clipboardSyncEnabled: Boolean? = null,
        fileShareEnabled: Boolean? = null,
        remoteControlEnabled: Boolean? = null
    )
    suspend fun revokeSession(sessionId: String)
    suspend fun deleteSession(sessionId: String)
}

interface ConnectionManager {
    val radioStates: Flow<Map<ConnectivityTechnology, RadioState>>
    val scanState: Flow<DiscoveryScanState>
    val liveDiscoveries: Flow<List<DiscoveryEvent>>
    suspend fun refreshRadioStates()
    suspend fun toggleTechnology(technology: ConnectivityTechnology, enable: Boolean): Result<String>
    suspend fun startScan()
    suspend fun stopScan()
    suspend fun connectDevice(deviceId: String): Result<String>
    suspend fun disconnectDevice(deviceId: String): Result<String>
    suspend fun executeControl(deviceId: String, controlId: String, value: String? = null): Result<String>
}
