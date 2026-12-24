package com.omnilink.app.domain.model

enum class DeviceCategory(
    val displayName: String,
    val filterGroup: String
) {
    SMARTPHONE("Smartphone", "Mobile"),
    LAPTOP("Laptop", "Computer"),
    COMPUTER("Computer", "Computer"),
    TABLET("Tablet", "Mobile"),
    TELEVISION("Television", "Home"),
    CAMERA("Camera", "Home"),
    SPEAKER("Speaker", "Audio"),
    HEADPHONES("Headphones", "Audio"),
    PRINTER("Printer", "Computer"),
    WEARABLE("Wearable", "Mobile"),
    SMART_HOME_APPLIANCE("Smart Home Appliance", "Home"),
    SENSOR("Sensor", "Home"),
    INDUSTRIAL("Industrial Device", "Industrial");

    companion object {
        val filterGroups: List<String> = listOf("All", "Computer", "Audio", "Home", "Mobile", "Industrial")
    }
}

enum class ConnectionState(val displayName: String) {
    CONNECTED("Connected"),
    CONNECTING("Connecting"),
    AVAILABLE("Available"),
    DISCONNECTED("Disconnected"),
    ERROR("Error"),
    PAIRING("Pairing")
}

enum class TrustLevel(val displayName: String) {
    TRUSTED("Trusted"),
    AUTHORISED("Authorised"),
    UNVERIFIED("Unverified"),
    BLOCKED("Blocked")
}

enum class ControlActionType {
    TOGGLE,
    SLIDER,
    BUTTON,
    TEXT_INPUT,
    NAVIGATION
}

enum class SecurityCheckStatus(val displayName: String) {
    PASS("Pass"),
    WARN("Warning"),
    ACTION_REQUIRED("Action Required")
}

enum class SecuritySeverity(val displayName: String) {
    INFO("Info"),
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    CRITICAL("Critical")
}

data class DeviceCapability(
    val key: String,
    val label: String,
    val isSupported: Boolean,
    val requiresPermission: String? = null,
    val description: String = ""
)

data class DeviceControlAction(
    val id: String,
    val label: String,
    val iconKey: String,
    val actionType: ControlActionType,
    val isEnabled: Boolean,
    val requiresConfirmation: Boolean = false,
    val currentValue: String? = null,
    val minValue: Float? = null,
    val maxValue: Float? = null
)

data class ConnectionMethod(
    val technology: ConnectivityTechnology,
    val protocol: CommunicationProtocol,
    val address: String,
    val signalStrengthDbm: Int? = null,
    val bandwidthMbps: Float? = null,
    val latencyMs: Int? = null,
    val score: Int = 0,
    val isRecommended: Boolean = false,
    val isActive: Boolean = false
)

data class DeviceRecord(
    val id: String,
    val name: String,
    val category: DeviceCategory,
    val manufacturer: String,
    val model: String,
    val ipAddress: String? = null,
    val macOrHardwareId: String? = null,
    val primaryTechnology: ConnectivityTechnology,
    val primaryProtocol: CommunicationProtocol,
    val connectionState: ConnectionState,
    val trustLevel: TrustLevel,
    val signalQuality: String,
    val batteryPercent: Int? = null,
    val roomOrZone: String? = null,
    val lastSeenEpochMs: Long,
    val isDemoSample: Boolean = false,
    val uptimeSeconds: Long = 0L,
    val speedMbps: Float = 0f,
    val latencyMs: Int = 0,
    val capabilities: List<DeviceCapability> = emptyList(),
    val controls: List<DeviceControlAction> = emptyList(),
    val connectionMethods: List<ConnectionMethod> = emptyList(),
    val permissionsRequired: List<String> = emptyList(),
    val notes: String = ""
)

data class ConnectionSession(
    val id: String,
    val deviceId: String,
    val deviceName: String,
    val technology: ConnectivityTechnology,
    val protocol: CommunicationProtocol,
    val startedAtEpochMs: Long,
    val endedAtEpochMs: Long? = null,
    val bytesTransferred: Long = 0L,
    val avgLatencyMs: Int = 0,
    val status: String,
    val failureReason: String? = null
)

data class DiscoveryEvent(
    val id: String,
    val deviceName: String,
    val inferredCategory: DeviceCategory,
    val technology: ConnectivityTechnology,
    val protocol: CommunicationProtocol,
    val address: String,
    val rssiDbm: Int? = null,
    val discoveredAtEpochMs: Long,
    val rawMetadata: Map<String, String> = emptyMap(),
    val isAlreadySaved: Boolean = false,
    val requiresExternalHardware: Boolean = false
)

data class MonitoringSnapshot(
    val timestampEpochMs: Long,
    val activeDeviceCount: Int,
    val avgLatencyMs: Int,
    val speedMbps: Float,
    val signalPercent: Int,
    val uptimeSeconds: Long,
    val stabilityLabel: String,
    val packetsPerSec: Int,
    val batteryImpactLabel: String
)

data class SecurityAuditItem(
    val id: String,
    val title: String,
    val description: String,
    val status: SecurityCheckStatus,
    val category: String,
    val detail: String
)

data class SecurityEvent(
    val id: String,
    val timestampEpochMs: Long,
    val severity: SecuritySeverity,
    val title: String,
    val description: String,
    val deviceId: String? = null
)

data class DesktopPairSession(
    val sessionId: String,
    val computerName: String,
    val osType: String,
    val qrPayload: String,
    val pairingCode: String,
    val fingerprintSha256: String,
    val status: String,
    val pairedAtEpochMs: Long? = null,
    val clipboardSyncEnabled: Boolean = true,
    val fileShareEnabled: Boolean = true,
    val remoteControlEnabled: Boolean = false,
    val expiresAtEpochMs: Long
)

data class ConnectionRecommendation(
    val bestMethod: ConnectionMethod?,
    val alternatives: List<ConnectionMethod>,
    val rationale: String,
    val recoveryPolicy: String
)

data class RadioState(
    val technology: ConnectivityTechnology,
    val isEnabled: Boolean,
    val isAvailable: Boolean,
    val statusLabel: String,
    val requiresPermission: Boolean = false,
    val requiresExternalHardware: Boolean = false
)

data class DiscoveryScanState(
    val isScanning: Boolean = false,
    val activeProviders: List<ConnectivityTechnology> = emptyList(),
    val lastScanEpochMs: Long? = null,
    val statusMessage: String = "Ready to scan"
)

data class ExpansionProviderDescriptor(
    val technology: ConnectivityTechnology,
    val protocolStack: List<CommunicationProtocol>,
    val integrationPattern: String,
    val hardwareExamples: List<String>,
    val setupSteps: List<String>,
    val isAdapterDetected: Boolean = false
)
