package com.omnilink.app.data.local.db

import com.omnilink.app.domain.model.CommunicationProtocol
import com.omnilink.app.domain.model.ConnectionMethod
import com.omnilink.app.domain.model.ConnectionSession
import com.omnilink.app.domain.model.ConnectionState
import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.ControlActionType
import com.omnilink.app.domain.model.DeviceCapability
import com.omnilink.app.domain.model.DeviceCategory
import com.omnilink.app.domain.model.DeviceControlAction
import com.omnilink.app.domain.model.DeviceRecord
import com.omnilink.app.domain.model.SecurityEvent
import com.omnilink.app.domain.model.SecuritySeverity
import com.omnilink.app.domain.model.TrustLevel

/**
 * Provides the 13 canonical device categories and clearly-flagged (`isDemoSample = true`)
 * starter devices matching the OMNILINK reference board so first launch is rich while
 * keeping demo entries transparent and removable from Settings.
 */
object SeedData {

    fun categoryEntities(): List<DeviceCategoryEntity> =
        DeviceCategory.entries.mapIndexed { index, category ->
            DeviceCategoryEntity(
                name = category.name,
                displayName = category.displayName,
                filterGroup = category.filterGroup,
                sortOrder = index
            )
        }

    fun demoDevices(nowMs: Long = System.currentTimeMillis()): List<DeviceRecord> = listOf(
        DeviceRecord(
            id = "demo-asus-laptop",
            name = "ASUS Gaming Laptop",
            category = DeviceCategory.LAPTOP,
            manufacturer = "ASUS",
            model = "ROG Zephyrus G16",
            ipAddress = "192.168.1.42",
            macOrHardwareId = "A4:5E:60:1C:8B:42",
            primaryTechnology = ConnectivityTechnology.WIFI,
            primaryProtocol = CommunicationProtocol.WEBSOCKET,
            connectionState = ConnectionState.CONNECTED,
            trustLevel = TrustLevel.TRUSTED,
            signalQuality = "Excellent (-44 dBm)",
            batteryPercent = 84,
            roomOrZone = "Desk Studio",
            lastSeenEpochMs = nowMs - 8_000L,
            isDemoSample = true,
            uptimeSeconds = 18_420L,
            speedMbps = 482.6f,
            latencyMs = 6,
            capabilities = listOf(
                DeviceCapability("clipboard_sync", "Clipboard Sync", true, description = "Encrypted bidirectional clipboard relay."),
                DeviceCapability("file_share", "File Transfer", true, description = "Chunked LAN file transfer over WSS."),
                DeviceCapability("remote_lock", "Remote Lock", true, description = "Lock companion workstation session."),
                DeviceCapability("ping", "Ping Diagnostics", true, description = "Measure round-trip latency.")
            ),
            controls = listOf(
                DeviceControlAction("clipboard_sync", "Clipboard Sync", "clipboard", ControlActionType.TOGGLE, true, currentValue = "ON"),
                DeviceControlAction("file_share", "Send File", "upload", ControlActionType.BUTTON, true, currentValue = "Ready"),
                DeviceControlAction("remote_lock", "Lock Laptop", "lock", ControlActionType.BUTTON, true, requiresConfirmation = true, currentValue = "Unlocked"),
                DeviceControlAction("ping", "Ping Diagnostics", "ping", ControlActionType.BUTTON, true, currentValue = "6 ms")
            ),
            connectionMethods = listOf(
                ConnectionMethod(ConnectivityTechnology.WIFI, CommunicationProtocol.WEBSOCKET, "wss://192.168.1.42:8443", -44, 482.6f, 6, 94, true, true),
                ConnectionMethod(ConnectivityTechnology.WIFI_DIRECT, CommunicationProtocol.TCP_IP, "192.168.49.1:8443", -52, 180.0f, 11, 78, false, false),
                ConnectionMethod(ConnectivityTechnology.USB_C, CommunicationProtocol.WEBSOCKET, "usb://host-01", null, 950.0f, 2, 91, false, false)
            ),
            permissionsRequired = listOf("android.permission.NEARBY_WIFI_DEVICES"),
            notes = "Sample desktop companion profile (removable in Settings)."
        ),
        DeviceRecord(
            id = "demo-wireless-headphones",
            name = "Wireless Headphones",
            category = DeviceCategory.HEADPHONES,
            manufacturer = "Sony",
            model = "WH-1000XM5",
            ipAddress = null,
            macOrHardwareId = "04:5D:4B:91:3A:0F",
            primaryTechnology = ConnectivityTechnology.BLUETOOTH_CLASSIC,
            primaryProtocol = CommunicationProtocol.MANUFACTURER_API,
            connectionState = ConnectionState.CONNECTED,
            trustLevel = TrustLevel.TRUSTED,
            signalQuality = "Strong (-51 dBm)",
            batteryPercent = 76,
            roomOrZone = "Personal",
            lastSeenEpochMs = nowMs - 14_000L,
            isDemoSample = true,
            uptimeSeconds = 7_380L,
            speedMbps = 2.1f,
            latencyMs = 34,
            capabilities = listOf(
                DeviceCapability("volume", "Volume Control", true, "android.permission.BLUETOOTH_CONNECT", "Adjust A2DP output level."),
                DeviceCapability("anc", "Active Noise Cancellation", true, "android.permission.BLUETOOTH_CONNECT", "Toggle ANC mode via vendor profile."),
                DeviceCapability("mute", "Mute Audio", true, "android.permission.BLUETOOTH_CONNECT", "Mute active playback channel.")
            ),
            controls = listOf(
                DeviceControlAction("volume", "Volume", "volume", ControlActionType.SLIDER, true, currentValue = "65", minValue = 0f, maxValue = 100f),
                DeviceControlAction("anc", "Noise Cancellation", "anc", ControlActionType.TOGGLE, true, currentValue = "ON"),
                DeviceControlAction("mute", "Mute Audio", "mute", ControlActionType.TOGGLE, true, currentValue = "OFF")
            ),
            connectionMethods = listOf(
                ConnectionMethod(ConnectivityTechnology.BLUETOOTH_CLASSIC, CommunicationProtocol.MANUFACTURER_API, "04:5D:4B:91:3A:0F", -51, 2.1f, 34, 82, true, true),
                ConnectionMethod(ConnectivityTechnology.BLE, CommunicationProtocol.MANUFACTURER_API, "04:5D:4B:91:3A:0E", -53, 1.0f, 45, 72, false, false)
            ),
            permissionsRequired = listOf("android.permission.BLUETOOTH_CONNECT"),
            notes = "Sample Bluetooth audio profile (removable in Settings)."
        ),
        DeviceRecord(
            id = "demo-smart-tv",
            name = "Smart TV",
            category = DeviceCategory.TELEVISION,
            manufacturer = "LG",
            model = "OLED55C4",
            ipAddress = "192.168.1.24",
            macOrHardwareId = "78:5D:C8:44:22:91",
            primaryTechnology = ConnectivityTechnology.WIFI,
            primaryProtocol = CommunicationProtocol.DLNA,
            connectionState = ConnectionState.AVAILABLE,
            trustLevel = TrustLevel.AUTHORISED,
            signalQuality = "Good (-58 dBm)",
            batteryPercent = null,
            roomOrZone = "Living Room",
            lastSeenEpochMs = nowMs - 45_000L,
            isDemoSample = true,
            uptimeSeconds = 43_200L,
            speedMbps = 195.4f,
            latencyMs = 14,
            capabilities = listOf(
                DeviceCapability("power", "Power", true, description = "Wake-on-LAN / Standby control."),
                DeviceCapability("volume", "Volume", true, description = "DLNA RenderingControl volume."),
                DeviceCapability("mute", "Mute", true, description = "Audio mute toggle."),
                DeviceCapability("media_playback", "Media Playback", true, description = "Play/pause active cast stream.")
            ),
            controls = listOf(
                DeviceControlAction("power", "Power", "power", ControlActionType.TOGGLE, true, currentValue = "ON"),
                DeviceControlAction("volume", "Volume", "volume", ControlActionType.SLIDER, true, currentValue = "38", minValue = 0f, maxValue = 100f),
                DeviceControlAction("mute", "Mute", "mute", ControlActionType.TOGGLE, true, currentValue = "OFF"),
                DeviceControlAction("media_playback", "Play / Pause", "play", ControlActionType.BUTTON, true, currentValue = "Paused")
            ),
            connectionMethods = listOf(
                ConnectionMethod(ConnectivityTechnology.WIFI, CommunicationProtocol.DLNA, "http://192.168.1.24:8200", -58, 195.4f, 14, 79, true, false),
                ConnectionMethod(ConnectivityTechnology.WIFI, CommunicationProtocol.DNS_SD, "_googlecast._tcp.local", -58, 120.0f, 18, 74, false, false),
                ConnectionMethod(ConnectivityTechnology.INFRARED, CommunicationProtocol.MANUFACTURER_API, "ir://lg-nec-38khz", null, null, 25, 58, false, false)
            ),
            permissionsRequired = listOf("android.permission.NEARBY_WIFI_DEVICES"),
            notes = "Sample smart TV profile (removable in Settings)."
        ),
        DeviceRecord(
            id = "demo-smart-bulb",
            name = "Smart Bulb",
            category = DeviceCategory.SMART_HOME_APPLIANCE,
            manufacturer = "Philips Hue",
            model = "White & Color A19",
            ipAddress = "192.168.1.60",
            macOrHardwareId = "00:17:88:AA:19:03",
            primaryTechnology = ConnectivityTechnology.MATTER,
            primaryProtocol = CommunicationProtocol.COAP,
            connectionState = ConnectionState.CONNECTED,
            trustLevel = TrustLevel.TRUSTED,
            signalQuality = "Good (-62 dBm)",
            batteryPercent = null,
            roomOrZone = "Living Room",
            lastSeenEpochMs = nowMs - 22_000L,
            isDemoSample = true,
            uptimeSeconds = 86_400L,
            speedMbps = 0.25f,
            latencyMs = 28,
            capabilities = listOf(
                DeviceCapability("power", "Power", true, description = "Switch light output on or off."),
                DeviceCapability("brightness", "Brightness", true, description = "Dimming range 0–100%.")
            ),
            controls = listOf(
                DeviceControlAction("power", "Power", "power", ControlActionType.TOGGLE, true, currentValue = "ON"),
                DeviceControlAction("brightness", "Brightness", "brightness", ControlActionType.SLIDER, true, currentValue = "80", minValue = 0f, maxValue = 100f)
            ),
            connectionMethods = listOf(
                ConnectionMethod(ConnectivityTechnology.WIFI, CommunicationProtocol.HTTPS, "https://192.168.1.60/clip/v2", -62, 12.0f, 19, 86, true, true),
                ConnectionMethod(ConnectivityTechnology.MATTER, CommunicationProtocol.COAP, "coaps://[fe80::1788]:5684", -62, 0.25f, 28, 70, false, false),
                ConnectionMethod(ConnectivityTechnology.ZIGBEE, CommunicationProtocol.MANUFACTURER_API, "zigbee://001788aa1903", null, 0.25f, 40, 5, false, false)
            ),
            permissionsRequired = emptyList(),
            notes = "Sample smart lighting profile via bridge/Matter (removable in Settings)."
        ),
        DeviceRecord(
            id = "demo-galaxy-tablet",
            name = "Galaxy Tablet",
            category = DeviceCategory.TABLET,
            manufacturer = "Samsung",
            model = "Galaxy Tab S9",
            ipAddress = "192.168.1.57",
            macOrHardwareId = "C8:3C:85:2D:71:AA",
            primaryTechnology = ConnectivityTechnology.WIFI_DIRECT,
            primaryProtocol = CommunicationProtocol.HTTPS,
            connectionState = ConnectionState.AVAILABLE,
            trustLevel = TrustLevel.AUTHORISED,
            signalQuality = "Good (-56 dBm)",
            batteryPercent = 63,
            roomOrZone = "Desk Studio",
            lastSeenEpochMs = nowMs - 95_000L,
            isDemoSample = true,
            uptimeSeconds = 11_200L,
            speedMbps = 240.0f,
            latencyMs = 12,
            capabilities = listOf(
                DeviceCapability("file_share", "File Transfer", true, description = "Peer-to-peer document and media transfer."),
                DeviceCapability("clipboard_sync", "Clipboard Sync", true, description = "Shared encrypted clipboard."),
                DeviceCapability("ping", "Ping Diagnostics", true, description = "Measure peer latency.")
            ),
            controls = listOf(
                DeviceControlAction("file_share", "Send File", "upload", ControlActionType.BUTTON, true, currentValue = "Ready"),
                DeviceControlAction("clipboard_sync", "Clipboard Sync", "clipboard", ControlActionType.TOGGLE, true, currentValue = "OFF"),
                DeviceControlAction("ping", "Ping Diagnostics", "ping", ControlActionType.BUTTON, true, currentValue = "12 ms")
            ),
            connectionMethods = listOf(
                ConnectionMethod(ConnectivityTechnology.WIFI_DIRECT, CommunicationProtocol.HTTPS, "https://192.168.49.12:8443", -56, 240.0f, 12, 88, true, false),
                ConnectionMethod(ConnectivityTechnology.BLE, CommunicationProtocol.MANUFACTURER_API, "C8:3C:85:2D:71:AB", -60, 1.0f, 38, 70, false, false)
            ),
            permissionsRequired = listOf("android.permission.NEARBY_WIFI_DEVICES"),
            notes = "Sample companion tablet profile (removable in Settings)."
        ),
        DeviceRecord(
            id = "demo-smart-sensor",
            name = "Smart Sensor",
            category = DeviceCategory.SENSOR,
            manufacturer = "Bosch",
            model = "EnviroNode BLE-T2",
            ipAddress = null,
            macOrHardwareId = "E2:4A:19:77:0C:51",
            primaryTechnology = ConnectivityTechnology.GATT,
            primaryProtocol = CommunicationProtocol.MANUFACTURER_API,
            connectionState = ConnectionState.CONNECTED,
            trustLevel = TrustLevel.TRUSTED,
            signalQuality = "Fair (-68 dBm)",
            batteryPercent = 91,
            roomOrZone = "Workshop",
            lastSeenEpochMs = nowMs - 5_000L,
            isDemoSample = true,
            uptimeSeconds = 259_200L,
            speedMbps = 0.5f,
            latencyMs = 42,
            capabilities = listOf(
                DeviceCapability("telemetry_read", "Telemetry Read", true, "android.permission.BLUETOOTH_CONNECT", "Read temperature, humidity, and pressure characteristics.")
            ),
            controls = listOf(
                DeviceControlAction("telemetry_read", "Refresh Reading", "sensor", ControlActionType.BUTTON, true, currentValue = "22.4 °C · 48%")
            ),
            connectionMethods = listOf(
                ConnectionMethod(ConnectivityTechnology.GATT, CommunicationProtocol.MANUFACTURER_API, "gatt://E2:4A:19:77:0C:51", -68, 0.5f, 42, 81, true, true),
                ConnectionMethod(ConnectivityTechnology.BLE, CommunicationProtocol.MANUFACTURER_API, "E2:4A:19:77:0C:51", -68, 1.0f, 48, 79, false, false)
            ),
            permissionsRequired = listOf("android.permission.BLUETOOTH_CONNECT"),
            notes = "Sample BLE environmental sensor (removable in Settings)."
        )
    )

    fun demoSessions(nowMs: Long = System.currentTimeMillis()): List<ConnectionSession> = listOf(
        ConnectionSession(
            id = "sess-demo-1",
            deviceId = "demo-asus-laptop",
            deviceName = "ASUS Gaming Laptop",
            technology = ConnectivityTechnology.WIFI,
            protocol = CommunicationProtocol.WEBSOCKET,
            startedAtEpochMs = nowMs - 3_600_000L,
            endedAtEpochMs = null,
            bytesTransferred = 148_250_000L,
            avgLatencyMs = 6,
            status = "ACTIVE"
        ),
        ConnectionSession(
            id = "sess-demo-2",
            deviceId = "demo-wireless-headphones",
            deviceName = "Wireless Headphones",
            technology = ConnectivityTechnology.BLUETOOTH_CLASSIC,
            protocol = CommunicationProtocol.MANUFACTURER_API,
            startedAtEpochMs = nowMs - 7_200_000L,
            endedAtEpochMs = null,
            bytesTransferred = 42_100_000L,
            avgLatencyMs = 34,
            status = "ACTIVE"
        ),
        ConnectionSession(
            id = "sess-demo-3",
            deviceId = "demo-smart-bulb",
            deviceName = "Smart Bulb",
            technology = ConnectivityTechnology.MATTER,
            protocol = CommunicationProtocol.COAP,
            startedAtEpochMs = nowMs - 14_400_000L,
            endedAtEpochMs = nowMs - 14_100_000L,
            bytesTransferred = 128_400L,
            avgLatencyMs = 28,
            status = "COMPLETED"
        )
    )

    fun demoSecurityEvents(nowMs: Long = System.currentTimeMillis()): List<SecurityEvent> = listOf(
        SecurityEvent(
            id = "sec-init-1",
            timestampEpochMs = nowMs - 120_000L,
            severity = SecuritySeverity.INFO,
            title = "Keystore Encryption Ready",
            description = "AES-256-GCM hardware-backed key vault verified for local session tokens."
        ),
        SecurityEvent(
            id = "sec-init-2",
            timestampEpochMs = nowMs - 90_000L,
            severity = SecuritySeverity.INFO,
            title = "Cleartext Traffic Blocked",
            description = "Android network policy enforces encrypted transports (HTTPS/WSS/MQTT-TLS) by default."
        ),
        SecurityEvent(
            id = "sec-init-3",
            timestampEpochMs = nowMs - 60_000L,
            severity = SecuritySeverity.LOW,
            title = "Demo Catalog Loaded",
            description = "6 sample devices loaded with DEMO markers. You can clear them anytime in Settings."
        )
    )
}
