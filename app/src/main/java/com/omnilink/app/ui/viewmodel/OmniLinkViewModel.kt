package com.omnilink.app.ui.viewmodel

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.omnilink.app.OmniLinkApplication
import com.omnilink.app.data.connectivity.ExpansionProviders
import com.omnilink.app.di.AppContainer
import com.omnilink.app.domain.engine.DeviceClassifier
import com.omnilink.app.domain.model.ConnectionMethod
import com.omnilink.app.domain.model.ConnectionRecommendation
import com.omnilink.app.domain.model.ConnectionSession
import com.omnilink.app.domain.model.ConnectionState
import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.DesktopPairSession
import com.omnilink.app.domain.model.DeviceCapability
import com.omnilink.app.domain.model.DeviceCategory
import com.omnilink.app.domain.model.DeviceRecord
import com.omnilink.app.domain.model.DiscoveryEvent
import com.omnilink.app.domain.model.DiscoveryScanState
import com.omnilink.app.domain.model.ExpansionProviderDescriptor
import com.omnilink.app.domain.model.HardwareAvailability
import com.omnilink.app.domain.model.HardwareCheckItem
import com.omnilink.app.domain.model.MonitoringSnapshot
import com.omnilink.app.domain.model.RadioState
import com.omnilink.app.domain.model.SecurityAuditItem
import com.omnilink.app.domain.model.SecurityCheckStatus
import com.omnilink.app.domain.model.SecurityEvent
import com.omnilink.app.domain.model.SecuritySeverity
import com.omnilink.app.domain.model.ThemeMode
import com.omnilink.app.domain.model.TrustLevel
import com.omnilink.app.domain.model.UserPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class OmniLinkViewModel(
    private val container: AppContainer
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = container.preferencesStore.preferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UserPreferences()
        )

    val devices: StateFlow<List<DeviceRecord>> = container.deviceRepository.devices
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val radioStates: StateFlow<Map<ConnectivityTechnology, RadioState>> =
        container.connectionManager.radioStates
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = emptyMap()
            )

    val scanState: StateFlow<DiscoveryScanState> = container.connectionManager.scanState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = DiscoveryScanState()
        )

    val discoveries: StateFlow<List<DiscoveryEvent>> = combine(
        container.connectionManager.liveDiscoveries,
        container.discoveryRepository.discoveryHistory,
        container.deviceRepository.devices
    ) { live, history, savedDevices ->
        val savedAddresses = savedDevices.flatMap { device ->
            listOfNotNull(device.ipAddress, device.macOrHardwareId)
        }.toSet()

        val seenKeys = LinkedHashSet<String>()
        val merged = mutableListOf<DiscoveryEvent>()

        for (event in live) {
            val key = "${event.technology.name}|${event.address}"
            if (seenKeys.add(key)) {
                merged += event.copy(isAlreadySaved = event.address in savedAddresses)
            }
        }
        for (event in history) {
            val key = "${event.technology.name}|${event.address}"
            if (seenKeys.add(key)) {
                merged += event.copy(isAlreadySaved = event.address in savedAddresses)
            }
        }
        merged
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList()
    )

    val monitoringSnapshot: StateFlow<MonitoringSnapshot> = container.monitoringRepository.liveSnapshot
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = MonitoringSnapshot(
                timestampEpochMs = 0L,
                activeDeviceCount = 0,
                avgLatencyMs = 0,
                speedMbps = 0f,
                signalPercent = 0,
                uptimeSeconds = 0L,
                stabilityLabel = "Standby",
                packetsPerSec = 0,
                batteryImpactLabel = "Low"
            )
        )

    val waveformSamples: StateFlow<List<Float>> = container.monitoringRepository.waveformSamples
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val sessions: StateFlow<List<ConnectionSession>> = container.monitoringRepository.sessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val securityEvents: StateFlow<List<SecurityEvent>> = container.securityRepository.securityEvents
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val pairSessions: StateFlow<List<DesktopPairSession>> = container.desktopPairRepository.pairSessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    private val _hardwareItems = MutableStateFlow<List<HardwareCheckItem>>(emptyList())
    val hardwareItems: StateFlow<List<HardwareCheckItem>> = _hardwareItems.asStateFlow()

    private val _expansionDescriptors = MutableStateFlow<List<ExpansionProviderDescriptor>>(
        ExpansionProviders.allDescriptors()
    )
    val expansionDescriptors: StateFlow<List<ExpansionProviderDescriptor>> = _expansionDescriptors.asStateFlow()

    private val _auditItems = MutableStateFlow<List<SecurityAuditItem>>(emptyList())
    val auditItems: StateFlow<List<SecurityAuditItem>> = _auditItems.asStateFlow()

    private val _currentQrSession = MutableStateFlow<DesktopPairSession?>(null)
    val currentQrSession: StateFlow<DesktopPairSession?> = _currentQrSession.asStateFlow()

    private val _selectedDeviceFilter = MutableStateFlow("All")
    val selectedDeviceFilter: StateFlow<String> = _selectedDeviceFilter.asStateFlow()

    private val _deviceSearchQuery = MutableStateFlow("")
    val deviceSearchQuery: StateFlow<String> = _deviceSearchQuery.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    val isKeystoreBacked: Boolean
        get() = runCatching { container.keystoreCryptoManager.isKeystoreBacked() }.getOrDefault(false)

    init {
        refreshHardwareAndRadios()
        observeSecurityPostureInputs()
    }

    private fun observeSecurityPostureInputs() {
        viewModelScope.launch {
            combine(devices, preferences) { currentDevices, currentPrefs ->
                currentDevices to currentPrefs
            }.collect { (currentDevices, currentPrefs) ->
                val computed = withContext(Dispatchers.IO) {
                    runCatching {
                        container.securityAuditor.runAudit(currentDevices, currentPrefs)
                    }.getOrDefault(emptyList())
                }
                _auditItems.value = computed
            }
        }
    }

    fun refreshHardwareAndRadios() {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                container.connectionManager.refreshRadioStates()
            }
            val checks = runCatching {
                container.hardwareCapabilityChecker.checkAll()
            }.getOrDefault(emptyList())
            val statusMap = checks.associate { it.technology to it.availability }
            val descriptors = runCatching {
                ExpansionProviders.allDescriptors(statusMap)
            }.getOrDefault(ExpansionProviders.allDescriptors())
            val audit = runCatching {
                container.securityAuditor.runAudit(devices.value, preferences.value)
            }.getOrDefault(emptyList())

            _hardwareItems.value = checks
            _expansionDescriptors.value = descriptors
            _auditItems.value = audit
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            container.preferencesStore.setOnboardingCompleted(true)
        }
    }

    fun setSelectedDeviceFilter(filter: String) {
        _selectedDeviceFilter.value = filter
    }

    fun setDeviceSearchQuery(query: String) {
        _deviceSearchQuery.value = query
    }

    fun notifyMessage(message: String) {
        if (message.isNotBlank()) {
            _snackbarMessage.tryEmit(message)
        }
    }

    fun toggleTechnology(tech: ConnectivityTechnology, enable: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = runCatching {
                container.connectionManager.toggleTechnology(tech, enable)
            }.getOrElse { Result.failure(it) }

            result.fold(
                onSuccess = { msg -> notifyMessage(msg) },
                onFailure = { err ->
                    notifyMessage(err.message ?: "Unable to change ${tech.displayName} state.")
                }
            )
            refreshHardwareAndRadios()
        }
    }

    fun startScan() {
        viewModelScope.launch {
            runCatching {
                container.connectionManager.startScan()
                notifyMessage("Scanning across available radios...")
            }.onFailure { err ->
                notifyMessage(err.message ?: "Unable to start device discovery.")
            }
        }
    }

    fun stopScan() {
        viewModelScope.launch {
            runCatching {
                container.connectionManager.stopScan()
                notifyMessage("Discovery scan stopped.")
            }.onFailure { err ->
                notifyMessage(err.message ?: "Unable to stop discovery scan.")
            }
        }
    }

    fun saveDiscovery(event: DiscoveryEvent) {
        viewModelScope.launch(Dispatchers.IO) {
            val alreadyExists = devices.value.any {
                (it.ipAddress != null && it.ipAddress == event.address) ||
                    (it.macOrHardwareId != null && it.macOrHardwareId == event.address)
            }
            if (alreadyExists) {
                notifyMessage("${event.deviceName} is already saved in My Devices.")
                return@launch
            }

            val isSample = event.rawMetadata["sample"] == "true" ||
                event.deviceName.contains("(Demo)", ignoreCase = true)
            val manufacturer = DeviceClassifier.extractManufacturer(event.deviceName, event.rawMetadata)
            val capabilities = buildDefaultCapabilities(event)
            val controls = DeviceClassifier.buildTruthfulControls(capabilities)
            val looksLikeIp = event.address.matches(Regex("^\\d+\\.\\d+\\.\\d+\\.\\d+(:\\d+)?$")) ||
                (event.address.contains(".") && !event.address.contains(":"))
            val method = ConnectionMethod(
                technology = event.technology,
                protocol = event.protocol,
                address = event.address,
                signalStrengthDbm = event.rssiDbm,
                bandwidthMbps = when (event.technology) {
                    ConnectivityTechnology.ETHERNET_ADAPTER -> 1000f
                    ConnectivityTechnology.WIFI, ConnectivityTechnology.WIFI_DIRECT -> 150f
                    ConnectivityTechnology.USB_C, ConnectivityTechnology.USB_OTG -> 480f
                    else -> 2f
                },
                latencyMs = when (event.technology) {
                    ConnectivityTechnology.ETHERNET_ADAPTER, ConnectivityTechnology.USB_C -> 3
                    ConnectivityTechnology.WIFI -> 12
                    ConnectivityTechnology.BLE, ConnectivityTechnology.GATT -> 35
                    else -> 45
                },
                score = 80,
                isRecommended = true,
                isActive = false
            )

            val record = DeviceRecord(
                id = "dev-${UUID.randomUUID().toString().take(8)}",
                name = event.deviceName,
                category = event.inferredCategory,
                manufacturer = manufacturer,
                model = event.rawMetadata["serviceType"] ?: event.inferredCategory.displayName,
                ipAddress = if (looksLikeIp) event.address else null,
                macOrHardwareId = if (!looksLikeIp) event.address else null,
                primaryTechnology = event.technology,
                primaryProtocol = event.protocol,
                connectionState = ConnectionState.AVAILABLE,
                trustLevel = TrustLevel.UNVERIFIED,
                signalQuality = when (val rssi = event.rssiDbm) {
                    null -> if (event.requiresExternalHardware) "External HW" else "Ready"
                    in -55..0 -> "Excellent ($rssi dBm)"
                    in -70..-56 -> "Good ($rssi dBm)"
                    in -82..-71 -> "Fair ($rssi dBm)"
                    else -> "Weak ($rssi dBm)"
                },
                batteryPercent = null,
                roomOrZone = if (isSample) "Discovery Lab" else "Unassigned",
                lastSeenEpochMs = System.currentTimeMillis(),
                isDemoSample = isSample,
                uptimeSeconds = 0L,
                speedMbps = method.bandwidthMbps ?: 0f,
                latencyMs = method.latencyMs ?: 0,
                capabilities = capabilities,
                controls = controls,
                connectionMethods = listOf(method),
                permissionsRequired = capabilities.mapNotNull { it.requiresPermission }.distinct(),
                notes = if (event.requiresExternalHardware) {
                    "Requires external adapter or gateway hardware for live communication."
                } else {
                    "Saved from ${event.technology.displayName} discovery (${event.protocol.displayName})."
                }
            )

            container.deviceRepository.saveDevice(record)
            container.securityRepository.logEvent(
                SecurityEvent(
                    id = "sec-${UUID.randomUUID().toString().take(8)}",
                    timestampEpochMs = System.currentTimeMillis(),
                    severity = SecuritySeverity.INFO,
                    title = "Device Added",
                    description = "${record.name} saved as Unverified. Review trust level in Security Centre.",
                    deviceId = record.id
                )
            )
            notifyMessage("Saved ${event.deviceName} to My Devices.")
        }
    }

    fun connectDevice(deviceId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = container.connectionManager.connectDevice(deviceId)
            result.fold(
                onSuccess = { msg -> notifyMessage(msg) },
                onFailure = { err -> notifyMessage(err.message ?: "Connection failed.") }
            )
        }
    }

    fun disconnectDevice(deviceId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = container.connectionManager.disconnectDevice(deviceId)
            result.fold(
                onSuccess = { msg -> notifyMessage(msg) },
                onFailure = { err -> notifyMessage(err.message ?: "Disconnect failed.") }
            )
        }
    }

    fun executeControl(deviceId: String, controlId: String, value: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = container.connectionManager.executeControl(deviceId, controlId, value)
            result.fold(
                onSuccess = { msg -> notifyMessage(msg) },
                onFailure = { err -> notifyMessage(err.message ?: "Control command rejected.") }
            )
        }
    }

    fun setTrustLevel(deviceId: String, trustLevel: TrustLevel) {
        viewModelScope.launch(Dispatchers.IO) {
            val deviceName = container.deviceRepository.getDeviceById(deviceId)?.name ?: deviceId
            container.deviceRepository.updateTrustLevel(deviceId, trustLevel)
            container.securityRepository.logEvent(
                SecurityEvent(
                    id = "sec-${UUID.randomUUID().toString().take(8)}",
                    timestampEpochMs = System.currentTimeMillis(),
                    severity = if (trustLevel == TrustLevel.BLOCKED) SecuritySeverity.MEDIUM else SecuritySeverity.INFO,
                    title = "Trust Level Updated",
                    description = "$deviceName marked as ${trustLevel.displayName}.",
                    deviceId = deviceId
                )
            )
            notifyMessage("$deviceName set to ${trustLevel.displayName}.")
        }
    }

    fun deleteDevice(deviceId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val deviceName = container.deviceRepository.getDeviceById(deviceId)?.name ?: "Device"
            container.deviceRepository.deleteDevice(deviceId)
            container.securityRepository.logEvent(
                SecurityEvent(
                    id = "sec-${UUID.randomUUID().toString().take(8)}",
                    timestampEpochMs = System.currentTimeMillis(),
                    severity = SecuritySeverity.INFO,
                    title = "Device Removed",
                    description = "$deviceName removed from local device registry.",
                    deviceId = null
                )
            )
            notifyMessage("Removed $deviceName from My Devices.")
        }
    }

    fun recommendationFor(device: DeviceRecord): ConnectionRecommendation {
        val statusMap: Map<ConnectivityTechnology, HardwareAvailability> =
            _hardwareItems.value.associate { it.technology to it.availability }
        val prefs = preferences.value
        return container.connectionIntelligenceEngine.recommendBestConnection(
            methods = device.connectionMethods,
            hardwareStatus = statusMap,
            strictEncryptionOnly = prefs.strictEncryptionOnly,
            lowBatteryMode = prefs.lowBatteryThrottle
        )
    }

    fun clearSessions() {
        viewModelScope.launch(Dispatchers.IO) {
            container.monitoringRepository.clearSessions()
            notifyMessage("Connection history cleared.")
        }
    }

    fun generateDesktopQr() {
        viewModelScope.launch {
            val payload = container.desktopQrProtocol.createPairingPayload(
                computerName = "Workstation-PC",
                osType = "Windows / macOS / Linux",
                host = "192.168.1.100",
                port = 8443
            )
            val encodedUri = container.desktopQrProtocol.encode(payload)
            val pairingCode = container.sessionSecurityManager.generatePairingCode(6)
            val session = DesktopPairSession(
                sessionId = payload.sessionId,
                computerName = payload.computerName,
                osType = payload.osType,
                qrPayload = encodedUri,
                pairingCode = pairingCode,
                fingerprintSha256 = payload.pubKeyFingerprint,
                status = "PENDING_SCAN",
                pairedAtEpochMs = null,
                clipboardSyncEnabled = preferences.value.clipboardSyncDefault,
                fileShareEnabled = true,
                remoteControlEnabled = false,
                expiresAtEpochMs = payload.expiresAtEpochMs
            )
            _currentQrSession.value = session
            notifyMessage("QR pairing code ready — expires in 5 minutes.")
        }
    }

    fun simulateDesktopPair() {
        val pending = _currentQrSession.value
        if (pending == null) {
            notifyMessage("Generate a QR pairing code first.")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val paired = pending.copy(
                computerName = "Dev-Laptop (Demo)",
                osType = "Windows 11",
                status = "PAIRED",
                pairedAtEpochMs = System.currentTimeMillis()
            )
            container.desktopPairRepository.saveSession(paired)
            container.securityRepository.logEvent(
                SecurityEvent(
                    id = "sec-${UUID.randomUUID().toString().take(8)}",
                    timestampEpochMs = System.currentTimeMillis(),
                    severity = SecuritySeverity.INFO,
                    title = "Desktop Companion Paired",
                    description = "${paired.computerName} paired (simulated preview). Fingerprint: ${paired.fingerprintSha256.take(14)}…"
                )
            )
            _currentQrSession.value = null
            notifyMessage("Paired with ${paired.computerName} (preview session).")
        }
    }

    fun updateDesktopPairToggles(
        sessionId: String,
        clipboard: Boolean,
        files: Boolean,
        remote: Boolean
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            container.desktopPairRepository.updateToggles(
                sessionId = sessionId,
                clipboardSyncEnabled = clipboard,
                fileShareEnabled = files,
                remoteControlEnabled = remote
            )
            notifyMessage("Desktop sharing permissions updated.")
        }
    }

    fun revokeDesktopPair(sessionId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            container.sessionSecurityManager.revokeToken(sessionId)
            container.desktopPairRepository.revokeSession(sessionId)
            container.securityRepository.logEvent(
                SecurityEvent(
                    id = "sec-${UUID.randomUUID().toString().take(8)}",
                    timestampEpochMs = System.currentTimeMillis(),
                    severity = SecuritySeverity.MEDIUM,
                    title = "Desktop Session Revoked",
                    description = "Revoked pairing session $sessionId and invalidated its token."
                )
            )
            notifyMessage("Desktop pairing session revoked.")
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            container.preferencesStore.setThemeMode(mode)
            notifyMessage("Theme set to ${mode.displayName}.")
        }
    }

    fun setAutoReconnect(enabled: Boolean) {
        viewModelScope.launch {
            container.preferencesStore.setAutoReconnect(enabled)
        }
    }

    fun setStrictEncryptionOnly(enabled: Boolean) {
        viewModelScope.launch {
            container.preferencesStore.setStrictEncryptionOnly(enabled)
            notifyMessage(
                if (enabled) "Strict Encryption Only enabled."
                else "Warning: unencrypted local protocols permitted."
            )
        }
    }

    fun setLowBatteryThrottle(enabled: Boolean) {
        viewModelScope.launch {
            container.preferencesStore.setLowBatteryThrottle(enabled)
        }
    }

    fun setDemoCatalogEnabled(enabled: Boolean) {
        viewModelScope.launch {
            container.preferencesStore.setDemoCatalogEnabled(enabled)
            notifyMessage(
                if (enabled) "Demo catalog enabled for new seeds."
                else "Demo catalog disabled."
            )
        }
    }

    fun setClipboardSyncDefault(enabled: Boolean) {
        viewModelScope.launch {
            container.preferencesStore.setClipboardSyncDefault(enabled)
        }
    }

    fun clearDemoDevices() {
        viewModelScope.launch(Dispatchers.IO) {
            container.deviceRepository.clearDemoDevices()
            notifyMessage("Demo sample devices removed.")
        }
    }

    fun restoreDemoDevices() {
        viewModelScope.launch(Dispatchers.IO) {
            container.deviceRepository.restoreDemoDevices()
            notifyMessage("Demo sample devices restored.")
        }
    }

    fun runSecurityAudit() {
        viewModelScope.launch(Dispatchers.IO) {
            val items = runCatching {
                container.securityAuditor.runAudit(devices.value, preferences.value)
            }.getOrDefault(emptyList())
            _auditItems.value = items

            val passCount = items.count { it.status == SecurityCheckStatus.PASS }
            val warnCount = items.count { it.status == SecurityCheckStatus.WARN }
            val actionCount = items.count { it.status == SecurityCheckStatus.ACTION_REQUIRED }

            container.securityRepository.logEvent(
                SecurityEvent(
                    id = "sec-${UUID.randomUUID().toString().take(8)}",
                    timestampEpochMs = System.currentTimeMillis(),
                    severity = if (actionCount > 0) SecuritySeverity.HIGH else SecuritySeverity.INFO,
                    title = "Security Audit Completed",
                    description = "$passCount passed, $warnCount warnings, $actionCount action required."
                )
            )
            notifyMessage("Security audit complete: $passCount/${items.size} checks passed.")
        }
    }

    fun clearSecurityEvents() {
        viewModelScope.launch(Dispatchers.IO) {
            container.securityRepository.clearEvents()
            notifyMessage("Security event log cleared.")
        }
    }

    fun handleNfcIntent(intent: Intent?) {
        if (intent == null) return
        viewModelScope.launch(Dispatchers.IO) {
            val event = runCatching {
                container.nfcDiscoveryProvider.handleNfcIntent(intent)
            }.getOrNull() ?: return@launch

            container.discoveryRepository.recordDiscovery(event)
            container.securityRepository.logEvent(
                SecurityEvent(
                    id = "sec-${UUID.randomUUID().toString().take(8)}",
                    timestampEpochMs = System.currentTimeMillis(),
                    severity = SecuritySeverity.INFO,
                    title = "NFC Tag Detected",
                    description = "Detected ${event.deviceName} (${event.address})."
                )
            )
            notifyMessage("NFC tag detected: ${event.deviceName}")
        }
    }

    private fun buildDefaultCapabilities(event: DiscoveryEvent): List<DeviceCapability> {
        val base = mutableListOf(
            DeviceCapability(
                key = "ping",
                label = "Ping Diagnostics",
                isSupported = !event.requiresExternalHardware,
                description = "Checks link reachability over ${event.technology.shortName}."
            )
        )
        when (event.inferredCategory) {
            DeviceCategory.SMART_HOME_APPLIANCE -> {
                base += DeviceCapability("power", "Power Toggle", !event.requiresExternalHardware)
                base += DeviceCapability("brightness", "Brightness Control", false, description = "Requires verified device profile.")
            }
            DeviceCategory.SPEAKER, DeviceCategory.TELEVISION, DeviceCategory.HEADPHONES -> {
                base += DeviceCapability("volume", "Volume Control", !event.requiresExternalHardware)
                base += DeviceCapability("media_playback", "Media Playback", !event.requiresExternalHardware)
            }
            DeviceCategory.PRINTER -> {
                base += DeviceCapability("print_test", "Status Print", !event.requiresExternalHardware)
            }
            DeviceCategory.SENSOR -> {
                base += DeviceCapability("telemetry_read", "Telemetry Read", !event.requiresExternalHardware)
            }
            DeviceCategory.INDUSTRIAL -> {
                base += DeviceCapability(
                    key = "modbus_read",
                    label = "Read Holding Registers",
                    isSupported = !event.requiresExternalHardware,
                    description = "Requires Ethernet/RS-485 gateway hardware."
                )
            }
            DeviceCategory.LAPTOP, DeviceCategory.COMPUTER -> {
                base += DeviceCapability("file_share", "Encrypted File Share", true)
                base += DeviceCapability("clipboard_sync", "Clipboard Sync", true)
            }
            else -> Unit
        }
        return base
    }

    class Factory(private val app: OmniLinkApplication) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(OmniLinkViewModel::class.java)) {
                return OmniLinkViewModel(app.container) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
