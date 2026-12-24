package com.omnilink.app

import com.omnilink.app.domain.engine.ConnectionIntelligenceEngine
import com.omnilink.app.domain.model.CommunicationProtocol
import com.omnilink.app.domain.model.ConnectionMethod
import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.ControlActionType
import com.omnilink.app.domain.model.DeviceCapability
import com.omnilink.app.domain.model.DeviceControlAction
import com.omnilink.app.domain.model.HardwareAvailability
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ConnectionIntelligenceEngineTest {

    private lateinit var engine: ConnectionIntelligenceEngine

    @Before
    fun setUp() {
        engine = ConnectionIntelligenceEngine()
    }

    @Test
    fun scoreMethod_prefersAvailableEncryptedFastLowLatencyMethod() {
        val strongEncrypted = ConnectionMethod(
            technology = ConnectivityTechnology.WIFI,
            protocol = CommunicationProtocol.WEBSOCKET,
            address = "wss://192.168.1.42:8443",
            signalStrengthDbm = -42,
            bandwidthMbps = 600f,
            latencyMs = 5
        )
        val weakCleartext = ConnectionMethod(
            technology = ConnectivityTechnology.WIFI,
            protocol = CommunicationProtocol.HTTP,
            address = "http://192.168.1.42:80",
            signalStrengthDbm = -85,
            bandwidthMbps = 1.5f,
            latencyMs = 220
        )

        val strongScore = engine.scoreMethod(strongEncrypted, HardwareAvailability.AVAILABLE)
        val weakScore = engine.scoreMethod(weakCleartext, HardwareAvailability.AVAILABLE)

        assertTrue("Expected strong encrypted score ($strongScore) > weak cleartext ($weakScore)", strongScore > weakScore)
        assertTrue("Expected strong encrypted method score >= 80, was $strongScore", strongScore >= 80)
        assertTrue("Expected weak cleartext score <= 45, was $weakScore", weakScore <= 45)
    }

    @Test
    fun scoreMethod_rejectsUnavailableDisabledPermissionRequiredAndIncompatible() {
        val validWifi = ConnectionMethod(
            technology = ConnectivityTechnology.WIFI,
            protocol = CommunicationProtocol.HTTPS,
            address = "https://192.168.1.10:443",
            signalStrengthDbm = -45,
            bandwidthMbps = 250f,
            latencyMs = 10
        )
        val incompatible = ConnectionMethod(
            technology = ConnectivityTechnology.BLE,
            protocol = CommunicationProtocol.MODBUS,
            address = "00:11:22:33:44:55"
        )

        assertEquals(0, engine.scoreMethod(validWifi, HardwareAvailability.UNAVAILABLE))
        assertEquals(0, engine.scoreMethod(validWifi, HardwareAvailability.DISABLED))
        assertEquals(0, engine.scoreMethod(validWifi, HardwareAvailability.PERMISSION_REQUIRED))
        assertEquals(0, engine.scoreMethod(validWifi, HardwareAvailability.UNKNOWN))
        assertEquals(0, engine.scoreMethod(incompatible, HardwareAvailability.AVAILABLE))
    }

    @Test
    fun scoreMethod_externalHardwareRequiredReceivesMinimalNonOperationalScore() {
        val zigbeeMethod = ConnectionMethod(
            technology = ConnectivityTechnology.ZIGBEE,
            protocol = CommunicationProtocol.MANUFACTURER_API,
            address = "zigbee://001788aa1903",
            signalStrengthDbm = -50,
            bandwidthMbps = 0.25f,
            latencyMs = 20
        )

        val score = engine.scoreMethod(zigbeeMethod, HardwareAvailability.EXTERNAL_HARDWARE_REQUIRED)
        assertEquals(5, score)
    }

    @Test
    fun scoreMethod_strictEncryptionOnlyPenalizesCleartextProtocols() {
        val httpMethod = ConnectionMethod(
            technology = ConnectivityTechnology.WIFI,
            protocol = CommunicationProtocol.HTTP,
            address = "http://192.168.1.20",
            signalStrengthDbm = -50,
            bandwidthMbps = 120f,
            latencyMs = 15
        )
        val httpsMethod = httpMethod.copy(
            protocol = CommunicationProtocol.HTTPS,
            address = "https://192.168.1.20"
        )

        val httpNormal = engine.scoreMethod(httpMethod, strictEncryptionOnly = false)
        val httpStrict = engine.scoreMethod(httpMethod, strictEncryptionOnly = true)
        val httpsStrict = engine.scoreMethod(httpsMethod, strictEncryptionOnly = true)

        assertTrue("Strict mode must penalize HTTP ($httpStrict < $httpNormal)", httpStrict < httpNormal)
        assertTrue("HTTPS must stay unaffected and well above HTTP in strict mode", httpsStrict > httpStrict + 30)
    }

    @Test
    fun scoreMethod_lowBatteryModeFavorsBleOverWifi() {
        val bleMethod = ConnectionMethod(
            technology = ConnectivityTechnology.BLE,
            protocol = CommunicationProtocol.MANUFACTURER_API,
            address = "AA:BB:CC:DD:EE:01",
            signalStrengthDbm = -58,
            bandwidthMbps = 1.0f,
            latencyMs = 30
        )
        val wifiMethod = ConnectionMethod(
            technology = ConnectivityTechnology.WIFI,
            protocol = CommunicationProtocol.MANUFACTURER_API,
            address = "192.168.1.50",
            signalStrengthDbm = -58,
            bandwidthMbps = 1.0f,
            latencyMs = 30
        )

        val bleNormal = engine.scoreMethod(bleMethod, lowBatteryMode = false)
        val bleLowBat = engine.scoreMethod(bleMethod, lowBatteryMode = true)
        val wifiNormal = engine.scoreMethod(wifiMethod, lowBatteryMode = false)
        val wifiLowBat = engine.scoreMethod(wifiMethod, lowBatteryMode = true)

        assertTrue("BLE score should increase in low battery mode", bleLowBat > bleNormal)
        assertTrue("Wi-Fi score should decrease in low battery mode", wifiLowBat < wifiNormal)
        assertTrue("BLE should outscore Wi-Fi with equal link metrics under low battery mode", bleLowBat > wifiLowBat)
    }

    @Test
    fun recommendBestConnection_handlesEmptyAndSelectsTopCandidate() {
        val emptyRec = engine.recommendBestConnection(emptyList())
        assertNull(emptyRec.bestMethod)
        assertTrue(emptyRec.alternatives.isEmpty())
        assertTrue(emptyRec.rationale.isNotBlank())

        val wifiWss = ConnectionMethod(
            technology = ConnectivityTechnology.WIFI,
            protocol = CommunicationProtocol.WEBSOCKET,
            address = "wss://192.168.1.42:8443",
            signalStrengthDbm = -44,
            bandwidthMbps = 480f,
            latencyMs = 6
        )
        val wifiHttp = ConnectionMethod(
            technology = ConnectivityTechnology.WIFI,
            protocol = CommunicationProtocol.HTTP,
            address = "http://192.168.1.42:80",
            signalStrengthDbm = -60,
            bandwidthMbps = 80f,
            latencyMs = 25
        )
        val zigbee = ConnectionMethod(
            technology = ConnectivityTechnology.ZIGBEE,
            protocol = CommunicationProtocol.MANUFACTURER_API,
            address = "zigbee://01"
        )

        val rec = engine.recommendBestConnection(
            methods = listOf(wifiHttp, zigbee, wifiWss),
            hardwareStatus = mapOf(
                ConnectivityTechnology.WIFI to HardwareAvailability.AVAILABLE,
                ConnectivityTechnology.ZIGBEE to HardwareAvailability.EXTERNAL_HARDWARE_REQUIRED
            ),
            strictEncryptionOnly = true
        )

        assertNotNull(rec.bestMethod)
        assertEquals(ConnectivityTechnology.WIFI, rec.bestMethod?.technology)
        assertEquals(CommunicationProtocol.WEBSOCKET, rec.bestMethod?.protocol)
        assertTrue(rec.bestMethod!!.isRecommended)
        assertEquals(2, rec.alternatives.size)
        assertFalse(rec.alternatives.any { it.isRecommended })
        assertTrue(rec.rationale.contains("encrypted", ignoreCase = true))
        assertTrue(rec.recoveryPolicy.contains("Wi-Fi", ignoreCase = true))
    }

    @Test
    fun recommendBestConnection_returnsNullWhenStrictEncryptionBlocksOnlyWeakCleartext() {
        val weakHttp = ConnectionMethod(
            technology = ConnectivityTechnology.WIFI,
            protocol = CommunicationProtocol.HTTP,
            address = "http://192.168.1.99",
            signalStrengthDbm = -95,
            bandwidthMbps = 0.1f,
            latencyMs = 400
        )

        val rec = engine.recommendBestConnection(
            methods = listOf(weakHttp),
            hardwareStatus = mapOf(ConnectivityTechnology.WIFI to HardwareAvailability.AVAILABLE),
            strictEncryptionOnly = true,
            lowBatteryMode = true
        )

        assertNull(rec.bestMethod)
        assertTrue(rec.rationale.contains("Strict Encryption Only", ignoreCase = true))
    }

    @Test
    fun computeBackoffMs_growsExponentiallyAndCapsAtMax() {
        assertEquals(0L, engine.computeBackoffMs(0))
        assertEquals(0L, engine.computeBackoffMs(-3))
        assertEquals(1_000L, engine.computeBackoffMs(1))
        assertEquals(2_000L, engine.computeBackoffMs(2))
        assertEquals(4_000L, engine.computeBackoffMs(3))
        assertEquals(8_000L, engine.computeBackoffMs(4))
        assertEquals(16_000L, engine.computeBackoffMs(5))
        assertEquals(30_000L, engine.computeBackoffMs(6))
        assertEquals(30_000L, engine.computeBackoffMs(10))
        assertEquals(30_000L, engine.computeBackoffMs(100))

        assertEquals(500L, engine.computeBackoffMs(1, baseMs = 500L, maxBackoffMs = 5_000L))
        assertEquals(5_000L, engine.computeBackoffMs(8, baseMs = 500L, maxBackoffMs = 5_000L))
    }

    @Test
    fun validateControlCommand_enforcesEnabledCapabilityAndPermissionRules() {
        val btPerm = "android.permission.BLUETOOTH_CONNECT"
        val supportedCaps = listOf(
            DeviceCapability("volume", "Volume", isSupported = true, requiresPermission = btPerm),
            DeviceCapability("power", "Power", isSupported = true),
            DeviceCapability("brightness", "Brightness", isSupported = false)
        )

        val validPower = DeviceControlAction("power", "Power", "power", ControlActionType.TOGGLE, isEnabled = true)
        val disabledPower = validPower.copy(isEnabled = false)
        val unsupportedBrightness = DeviceControlAction("brightness", "Brightness", "brightness", ControlActionType.SLIDER, isEnabled = true, minValue = 0f, maxValue = 100f)
        val missingCap = DeviceControlAction("ptz_pan", "Pan Camera", "camera", ControlActionType.BUTTON, isEnabled = true)
        val volumeControl = DeviceControlAction("volume", "Volume", "volume", ControlActionType.SLIDER, isEnabled = true, minValue = 0f, maxValue = 100f)

        assertTrue(engine.validateControlCommand(validPower, supportedCaps).isAllowed)
        assertFalse(engine.validateControlCommand(disabledPower, supportedCaps).isAllowed)
        assertFalse(engine.validateControlCommand(unsupportedBrightness, supportedCaps).isAllowed)
        assertFalse(engine.validateControlCommand(missingCap, supportedCaps).isAllowed)

        assertFalse(
            engine.validateControlCommand(
                control = volumeControl,
                capabilities = supportedCaps,
                grantedPermissions = emptySet(),
                checkPermissions = true
            ).isAllowed
        )
        assertTrue(
            engine.validateControlCommand(
                control = volumeControl,
                capabilities = supportedCaps,
                grantedPermissions = setOf(btPerm),
                checkPermissions = true
            ).isAllowed
        )
        assertTrue(
            engine.validateControlCommand(
                control = volumeControl,
                capabilities = supportedCaps,
                grantedPermissions = emptySet(),
                checkPermissions = false
            ).isAllowed
        )
    }
}
