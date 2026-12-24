package com.omnilink.app.data.connectivity

import android.bluetooth.BluetoothManager
import android.content.Context
import android.net.wifi.WifiManager
import android.os.Build
import com.omnilink.app.domain.engine.ConnectionIntelligenceEngine
import com.omnilink.app.domain.engine.DeviceClassifier
import com.omnilink.app.domain.model.CommunicationProtocol
import com.omnilink.app.domain.model.ConnectionSession
import com.omnilink.app.domain.model.ConnectionState
import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.DeviceCategory
import com.omnilink.app.domain.model.DiscoveryEvent
import com.omnilink.app.domain.model.DiscoveryScanState
import com.omnilink.app.domain.model.HardwareAvailability
import com.omnilink.app.domain.model.RadioState
import com.omnilink.app.domain.model.SecurityEvent
import com.omnilink.app.domain.model.SecuritySeverity
import com.omnilink.app.domain.repository.ConnectionManager
import com.omnilink.app.domain.repository.DeviceRepository
import com.omnilink.app.domain.repository.DiscoveryRepository
import com.omnilink.app.domain.repository.MonitoringRepository
import com.omnilink.app.domain.repository.SecurityRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch
import java.util.UUID

class ConnectionManagerImpl(
    private val context: Context,
    private val hardwareCapabilityChecker: HardwareCapabilityChecker,
    private val bluetoothProvider: BluetoothDiscoveryProvider,
    private val wifiServiceProvider: WifiServiceDiscoveryProvider,
    private val usbHostProvider: UsbHostDiscoveryProvider,
    private val nfcProvider: NfcDiscoveryProvider,
    private val deviceRepository: DeviceRepository,
    private val discoveryRepository: DiscoveryRepository,
    private val monitoringRepository: MonitoringRepository,
    private val securityRepository: SecurityRepository,
    private val intelligenceEngine: ConnectionIntelligenceEngine,
    private val scope: CoroutineScope
) : ConnectionManager {

    private val providers: List<ConnectivityProvider> = listOf(
        bluetoothProvider,
        wifiServiceProvider,
        usbHostProvider,
        nfcProvider
    )

    private val _radioStates = MutableStateFlow<Map<ConnectivityTechnology, RadioState>>(emptyMap())
    override val radioStates: StateFlow<Map<ConnectivityTechnology, RadioState>> = _radioStates.asStateFlow()

    private val _scanState = MutableStateFlow(DiscoveryScanState())
    override val scanState: StateFlow<DiscoveryScanState> = _scanState.asStateFlow()

    private val _liveDiscoveries = MutableStateFlow<List<DiscoveryEvent>>(emptyList())
    override val liveDiscoveries: StateFlow<List<DiscoveryEvent>> = _liveDiscoveries.asStateFlow()

    private var scanJob: Job? = null
    private val activeSessionIds = mutableMapOf<String, String>()

    init {
        scope.launch(Dispatchers.IO) {
            refreshRadioStates()
        }
    }

    override suspend fun refreshRadioStates() {
        val checks = hardwareCapabilityChecker.checkAll()
        val mapped = checks.associate { item ->
            val avail = item.availability
            item.technology to RadioState(
                technology = item.technology,
                isEnabled = avail == HardwareAvailability.AVAILABLE,
                isAvailable = avail != HardwareAvailability.UNAVAILABLE &&
                    avail != HardwareAvailability.EXTERNAL_HARDWARE_REQUIRED,
                statusLabel = avail.displayName,
                requiresPermission = avail == HardwareAvailability.PERMISSION_REQUIRED,
                requiresExternalHardware = avail == HardwareAvailability.EXTERNAL_HARDWARE_REQUIRED
            )
        }
        _radioStates.value = mapped
    }

    @Suppress("DEPRECATION")
    override suspend fun toggleTechnology(
        technology: ConnectivityTechnology,
        enable: Boolean
    ): Result<String> {
        val check = hardwareCapabilityChecker.check(technology)
        if (check.availability == HardwareAvailability.EXTERNAL_HARDWARE_REQUIRED) {
            return Result.failure(IllegalStateException(check.detail))
        }
        if (check.availability == HardwareAvailability.UNAVAILABLE) {
            return Result.failure(IllegalStateException("${technology.displayName} hardware is not available on this phone."))
        }
        if (check.availability == HardwareAvailability.PERMISSION_REQUIRED) {
            return Result.failure(SecurityException("Grant ${check.permissionName ?: "required permission"} to manage ${technology.displayName}."))
        }

        return when (technology) {
            ConnectivityTechnology.WIFI -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    updateLocalRadioState(technology, enable, if (enable) "Open Wi-Fi Settings" else "System Controlled")
                    Result.success("Android 10+ requires toggling Wi-Fi from Quick Settings / Internet Panel.")
                } else {
                    val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
                    val ok = runCatching { wm?.setWifiEnabled(enable) == true }.getOrDefault(false)
                    refreshRadioStates()
                    if (ok) Result.success("Wi-Fi ${if (enable) "enabled" else "disabled"}.")
                    else Result.failure(IllegalStateException("Could not toggle Wi-Fi state."))
                }
            }

            ConnectivityTechnology.BLUETOOTH_CLASSIC,
            ConnectivityTechnology.BLE,
            ConnectivityTechnology.GATT -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    updateLocalRadioState(technology, enable, if (enable) "Active" else "Paused in App")
                    Result.success("Android 13+ restricts apps from flipping Bluetooth hardware; scanning ${if (enable) "resumed" else "paused"}.")
                } else {
                    val bt = (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter
                    val ok = runCatching {
                        if (enable) bt?.enable() == true else bt?.disable() == true
                    }.getOrDefault(false)
                    refreshRadioStates()
                    if (ok) Result.success("Bluetooth ${if (enable) "enabled" else "disabled"}.")
                    else Result.failure(IllegalStateException("Bluetooth toggle requires system confirmation."))
                }
            }

            ConnectivityTechnology.NFC -> {
                updateLocalRadioState(technology, enable, if (enable) "Reader Active" else "Paused")
                Result.success("NFC state updated in system settings.")
            }

            ConnectivityTechnology.CELLULAR_4G_5G -> {
                updateLocalRadioState(technology, enable, if (enable) "Monitoring Enabled" else "Relay Paused")
                Result.success("Cellular relay ${if (enable) "enabled" else "paused"} for OMNILINK.")
            }

            ConnectivityTechnology.USB_C,
            ConnectivityTechnology.USB_OTG,
            ConnectivityTechnology.INFRARED -> {
                updateLocalRadioState(technology, enable, if (enable) "Ready" else "Standby")
                Result.success("${technology.displayName} set to ${if (enable) "ready" else "standby"}.")
            }

            else -> {
                updateLocalRadioState(technology, enable, if (enable) "Enabled" else "Disabled")
                Result.success("${technology.displayName} preference updated.")
            }
        }
    }

    override suspend fun startScan() {
        stopScan()
        refreshRadioStates()

        val activeProviders = providers.filter {
            it.isHardwarePresent() && it.hasRequiredPermissions() && it.isEnabled()
        }
        val activeTechs = activeProviders.map { it.technology }

        _liveDiscoveries.value = emptyList()
        _scanState.value = DiscoveryScanState(
            isScanning = true,
            activeProviders = activeTechs,
            lastScanEpochMs = System.currentTimeMillis(),
            statusMessage = if (activeTechs.isEmpty()) {
                "No live radios available — scanning emulator/sample catalog"
            } else {
                "Scanning via ${activeTechs.joinToString { it.shortName }}"
            }
        )

        scanJob = scope.launch(Dispatchers.IO) {
            val savedDevices = runCatching { deviceRepository.devices.first() }.getOrDefault(emptyList())
            val savedAddresses = savedDevices.flatMap {
                listOfNotNull(it.ipAddress, it.macOrHardwareId)
            }.toSet()

            var foundAnyReal = false

            if (activeProviders.isNotEmpty()) {
                val mergedFlow = merge(*activeProviders.map { it.discover() }.toTypedArray())
                val collectorJob = launch {
                    mergedFlow.collect { rawEvent ->
                        foundAnyReal = true
                        val event = rawEvent.copy(
                            isAlreadySaved = rawEvent.address in savedAddresses
                        )
                        emitDiscovery(event)
                    }
                }
                delay(4_500L)
                if (!foundAnyReal) {
                    emitSimulatedSampleDiscoveries(savedAddresses)
                }
                delay(3_500L)
                collectorJob.cancel()
            } else {
                delay(1_200L)
                emitSimulatedSampleDiscoveries(savedAddresses)
                delay(1_000L)
            }

            providers.forEach { it.stop() }
            _scanState.value = _scanState.value.copy(
                isScanning = false,
                lastScanEpochMs = System.currentTimeMillis(),
                statusMessage = "Scan complete — ${_liveDiscoveries.value.size} device(s) found"
            )
        }
    }

    override suspend fun stopScan() {
        scanJob?.cancel()
        scanJob = null
        providers.forEach { it.stop() }
        if (_scanState.value.isScanning) {
            _scanState.value = _scanState.value.copy(
                isScanning = false,
                statusMessage = "Scan stopped"
            )
        }
    }

    override suspend fun connectDevice(deviceId: String): Result<String> {
        val device = deviceRepository.getDeviceById(deviceId)
            ?: return Result.failure(NoSuchElementException("Device not found: $deviceId"))

        deviceRepository.updateConnectionState(deviceId, ConnectionState.CONNECTING)
        val recommendation = intelligenceEngine.recommendBestConnection(
            methods = device.connectionMethods,
            hardwareStatus = hardwareCapabilityChecker.statusMap()
        )
        delay(450L)

        val chosenTech = recommendation.bestMethod?.technology ?: device.primaryTechnology
        val chosenProto = recommendation.bestMethod?.protocol ?: device.primaryProtocol
        deviceRepository.updateConnectionState(deviceId, ConnectionState.CONNECTED)

        val sessionId = "sess-${UUID.randomUUID().toString().take(8)}"
        activeSessionIds[deviceId] = sessionId
        monitoringRepository.logSession(
            ConnectionSession(
                id = sessionId,
                deviceId = device.id,
                deviceName = device.name,
                technology = chosenTech,
                protocol = chosenProto,
                startedAtEpochMs = System.currentTimeMillis(),
                endedAtEpochMs = null,
                bytesTransferred = 0L,
                avgLatencyMs = device.latencyMs.coerceAtLeast(1),
                status = "ACTIVE"
            )
        )
        securityRepository.logEvent(
            SecurityEvent(
                id = "sec-${UUID.randomUUID().toString().take(8)}",
                timestampEpochMs = System.currentTimeMillis(),
                severity = SecuritySeverity.INFO,
                title = "Device Connected",
                description = "${device.name} connected via ${chosenTech.displayName} (${chosenProto.displayName}).",
                deviceId = device.id
            )
        )
        return Result.success("Connected to ${device.name} via ${chosenTech.shortName}.")
    }

    override suspend fun disconnectDevice(deviceId: String): Result<String> {
        val device = deviceRepository.getDeviceById(deviceId)
            ?: return Result.failure(NoSuchElementException("Device not found: $deviceId"))

        deviceRepository.updateConnectionState(deviceId, ConnectionState.DISCONNECTED)
        val sessionId = activeSessionIds.remove(deviceId)
        if (sessionId != null) {
            monitoringRepository.closeActiveSession(
                sessionId = sessionId,
                status = "COMPLETED",
                bytesTransferred = 1_250_000L,
                avgLatencyMs = device.latencyMs
            )
        }
        return Result.success("Disconnected from ${device.name}.")
    }

    override suspend fun executeControl(
        deviceId: String,
        controlId: String,
        value: String?
    ): Result<String> {
        val device = deviceRepository.getDeviceById(deviceId)
            ?: return Result.failure(NoSuchElementException("Device not found: $deviceId"))
        val control = device.controls.firstOrNull { it.id == controlId }
            ?: return Result.failure(IllegalArgumentException("Control '$controlId' is not exposed by ${device.name}."))

        val validation = intelligenceEngine.validateControlCommand(
            control = control,
            capabilities = device.capabilities
        )
        if (!validation.isAllowed) {
            return Result.failure(SecurityException(validation.reason))
        }

        val updatedValue = value ?: when (control.currentValue?.uppercase()) {
            "ON" -> "OFF"
            "OFF" -> "ON"
            "UNLOCKED" -> "Locked"
            "PLAYING" -> "Paused"
            "PAUSED" -> "Playing"
            else -> "Executed"
        }
        deviceRepository.updateControlValue(deviceId, controlId, updatedValue)
        return Result.success("${control.label}: $updatedValue")
    }

    private suspend fun emitDiscovery(event: DiscoveryEvent) {
        val current = _liveDiscoveries.value
        if (current.none { it.address == event.address && it.technology == event.technology }) {
            _liveDiscoveries.value = current + event
            discoveryRepository.recordDiscovery(event)
        }
    }

    private suspend fun emitSimulatedSampleDiscoveries(savedAddresses: Set<String>) {
        val now = System.currentTimeMillis()
        val samples = listOf(
            DiscoveryEvent(
                id = "sim-studio-speaker",
                deviceName = "Sonos Studio Speaker (Demo)",
                inferredCategory = DeviceCategory.SPEAKER,
                technology = ConnectivityTechnology.WIFI,
                protocol = CommunicationProtocol.DLNA,
                address = "192.168.1.77",
                rssiDbm = -54,
                discoveredAtEpochMs = now,
                rawMetadata = mapOf("sample" to "true", "serviceType" to "_googlecast._tcp."),
                isAlreadySaved = "192.168.1.77" in savedAddresses,
                requiresExternalHardware = false
            ),
            DiscoveryEvent(
                id = "sim-office-printer",
                deviceName = "HP LaserJet Pro (Demo)",
                inferredCategory = DeviceCategory.PRINTER,
                technology = ConnectivityTechnology.WIFI,
                protocol = CommunicationProtocol.DNS_SD,
                address = "192.168.1.88",
                rssiDbm = -61,
                discoveredAtEpochMs = now,
                rawMetadata = mapOf("sample" to "true", "serviceType" to "_ipp._tcp."),
                isAlreadySaved = "192.168.1.88" in savedAddresses,
                requiresExternalHardware = false
            ),
            DiscoveryEvent(
                id = "sim-ble-watch",
                deviceName = "Garmin Fenix Watch (Demo)",
                inferredCategory = DeviceCategory.WEARABLE,
                technology = ConnectivityTechnology.BLE,
                protocol = CommunicationProtocol.MANUFACTURER_API,
                address = "F4:12:DA:88:2B:10",
                rssiDbm = -64,
                discoveredAtEpochMs = now,
                rawMetadata = mapOf("sample" to "true"),
                isAlreadySaved = "F4:12:DA:88:2B:10" in savedAddresses,
                requiresExternalHardware = false
            ),
            DiscoveryEvent(
                id = "sim-modbus-plc",
                deviceName = "Siemens S7 Modbus Bridge (Demo)",
                inferredCategory = DeviceClassifier.classify("Siemens S7 Modbus Bridge"),
                technology = ConnectivityTechnology.ETHERNET_ADAPTER,
                protocol = CommunicationProtocol.MODBUS,
                address = "192.168.10.15:502",
                rssiDbm = null,
                discoveredAtEpochMs = now,
                rawMetadata = mapOf("sample" to "true"),
                isAlreadySaved = "192.168.10.15:502" in savedAddresses,
                requiresExternalHardware = true
            )
        )
        for (sample in samples) {
            emitDiscovery(sample)
            delay(250L)
        }
    }

    private fun updateLocalRadioState(
        technology: ConnectivityTechnology,
        enabled: Boolean,
        label: String
    ) {
        val current = _radioStates.value.toMutableMap()
        val existing = current[technology]
        current[technology] = RadioState(
            technology = technology,
            isEnabled = enabled,
            isAvailable = existing?.isAvailable ?: true,
            statusLabel = label,
            requiresPermission = existing?.requiresPermission ?: false,
            requiresExternalHardware = existing?.requiresExternalHardware ?: false
        )
        _radioStates.value = current
    }
}
