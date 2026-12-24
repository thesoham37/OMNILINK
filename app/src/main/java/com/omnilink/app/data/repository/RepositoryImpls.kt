package com.omnilink.app.data.repository

import com.omnilink.app.data.local.db.ConnectionMethodEntity
import com.omnilink.app.data.local.db.ConnectionSessionEntity
import com.omnilink.app.data.local.db.DesktopPairDao
import com.omnilink.app.data.local.db.DesktopPairEntity
import com.omnilink.app.data.local.db.DeviceCapabilityEntity
import com.omnilink.app.data.local.db.DeviceDao
import com.omnilink.app.data.local.db.DeviceEntity
import com.omnilink.app.data.local.db.DiscoveryDao
import com.omnilink.app.data.local.db.DiscoveryHistoryEntity
import com.omnilink.app.data.local.db.SecurityEventDao
import com.omnilink.app.data.local.db.SecurityEventEntity
import com.omnilink.app.data.local.db.SeedData
import com.omnilink.app.data.local.db.SessionDao
import com.omnilink.app.domain.model.CommunicationProtocol
import com.omnilink.app.domain.model.ConnectionMethod
import com.omnilink.app.domain.model.ConnectionSession
import com.omnilink.app.domain.model.ConnectionState
import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.ControlActionType
import com.omnilink.app.domain.model.DesktopPairSession
import com.omnilink.app.domain.model.DeviceCapability
import com.omnilink.app.domain.model.DeviceCategory
import com.omnilink.app.domain.model.DeviceControlAction
import com.omnilink.app.domain.model.DeviceRecord
import com.omnilink.app.domain.model.DiscoveryEvent
import com.omnilink.app.domain.model.MonitoringSnapshot
import com.omnilink.app.domain.model.SecurityEvent
import com.omnilink.app.domain.model.SecuritySeverity
import com.omnilink.app.domain.model.TrustLevel
import com.omnilink.app.domain.repository.DesktopPairRepository
import com.omnilink.app.domain.repository.DeviceRepository
import com.omnilink.app.domain.repository.DiscoveryRepository
import com.omnilink.app.domain.repository.MonitoringRepository
import com.omnilink.app.domain.repository.SecurityRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import kotlin.math.roundToInt
import kotlin.math.sin

internal object EntityCodec {
    private fun enc(s: String?): String =
        if (s == null) "" else URLEncoder.encode(s, StandardCharsets.UTF_8.name())

    private fun dec(s: String): String =
        URLDecoder.decode(s, StandardCharsets.UTF_8.name())

    fun encodeControls(controls: List<DeviceControlAction>): String =
        controls.joinToString("\n") { c ->
            listOf(
                enc(c.id),
                enc(c.label),
                enc(c.iconKey),
                c.actionType.name,
                c.isEnabled.toString(),
                c.requiresConfirmation.toString(),
                enc(c.currentValue),
                c.minValue?.toString().orEmpty(),
                c.maxValue?.toString().orEmpty()
            ).joinToString("|")
        }

    fun decodeControls(raw: String): List<DeviceControlAction> {
        if (raw.isBlank()) return emptyList()
        return raw.lineSequence()
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                val p = line.split("|")
                if (p.size < 9) return@mapNotNull null
                runCatching {
                    DeviceControlAction(
                        id = dec(p[0]),
                        label = dec(p[1]),
                        iconKey = dec(p[2]),
                        actionType = enumValueOf<ControlActionType>(p[3]),
                        isEnabled = p[4].toBoolean(),
                        requiresConfirmation = p[5].toBoolean(),
                        currentValue = p[6].takeIf { it.isNotEmpty() }?.let { dec(it) },
                        minValue = p[7].toFloatOrNull(),
                        maxValue = p[8].toFloatOrNull()
                    )
                }.getOrNull()
            }.toList()
    }

    fun encodeMetadata(map: Map<String, String>): String =
        map.entries.joinToString("&") { (k, v) -> "${enc(k)}=${enc(v)}" }

    fun decodeMetadata(raw: String): Map<String, String> {
        if (raw.isBlank()) return emptyMap()
        return raw.split("&")
            .mapNotNull { pair ->
                val idx = pair.indexOf('=')
                if (idx <= 0) null else dec(pair.substring(0, idx)) to dec(pair.substring(idx + 1))
            }.toMap()
    }

    fun toDomain(
        entity: DeviceEntity,
        caps: List<DeviceCapabilityEntity>,
        methods: List<ConnectionMethodEntity>
    ): DeviceRecord = DeviceRecord(
        id = entity.id,
        name = entity.name,
        category = safeEnum(entity.category, DeviceCategory.SENSOR),
        manufacturer = entity.manufacturer,
        model = entity.model,
        ipAddress = entity.ipAddress,
        macOrHardwareId = entity.macOrHardwareId,
        primaryTechnology = safeEnum(entity.primaryTechnology, ConnectivityTechnology.WIFI),
        primaryProtocol = safeEnum(entity.primaryProtocol, CommunicationProtocol.MANUFACTURER_API),
        connectionState = safeEnum(entity.connectionState, ConnectionState.AVAILABLE),
        trustLevel = safeEnum(entity.trustLevel, TrustLevel.UNVERIFIED),
        signalQuality = entity.signalQuality,
        batteryPercent = entity.batteryPercent,
        roomOrZone = entity.roomOrZone,
        lastSeenEpochMs = entity.lastSeenEpochMs,
        isDemoSample = entity.isDemoSample,
        uptimeSeconds = entity.uptimeSeconds,
        speedMbps = entity.speedMbps,
        latencyMs = entity.latencyMs,
        capabilities = caps.map {
            DeviceCapability(
                key = it.key,
                label = it.label,
                isSupported = it.isSupported,
                requiresPermission = it.requiresPermission,
                description = it.description
            )
        },
        controls = decodeControls(entity.controlsEncoded),
        connectionMethods = methods.map {
            ConnectionMethod(
                technology = safeEnum(it.technology, ConnectivityTechnology.WIFI),
                protocol = safeEnum(it.protocol, CommunicationProtocol.MANUFACTURER_API),
                address = it.address,
                signalStrengthDbm = it.signalStrengthDbm,
                bandwidthMbps = it.bandwidthMbps,
                latencyMs = it.latencyMs,
                score = it.score,
                isRecommended = it.isRecommended,
                isActive = it.isActive
            )
        },
        permissionsRequired = entity.permissionsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
        notes = entity.notes
    )

    fun toEntity(device: DeviceRecord): Triple<DeviceEntity, List<DeviceCapabilityEntity>, List<ConnectionMethodEntity>> {
        val entity = DeviceEntity(
            id = device.id,
            name = device.name,
            category = device.category.name,
            manufacturer = device.manufacturer,
            model = device.model,
            ipAddress = device.ipAddress,
            macOrHardwareId = device.macOrHardwareId,
            primaryTechnology = device.primaryTechnology.name,
            primaryProtocol = device.primaryProtocol.name,
            connectionState = device.connectionState.name,
            trustLevel = device.trustLevel.name,
            signalQuality = device.signalQuality,
            batteryPercent = device.batteryPercent,
            roomOrZone = device.roomOrZone,
            lastSeenEpochMs = device.lastSeenEpochMs,
            isDemoSample = device.isDemoSample,
            uptimeSeconds = device.uptimeSeconds,
            speedMbps = device.speedMbps,
            latencyMs = device.latencyMs,
            permissionsCsv = device.permissionsRequired.joinToString(","),
            controlsEncoded = encodeControls(device.controls),
            notes = device.notes
        )
        val caps = device.capabilities.mapIndexed { idx, cap ->
            DeviceCapabilityEntity(
                id = "${device.id}-cap-$idx-${cap.key}",
                deviceId = device.id,
                key = cap.key,
                label = cap.label,
                isSupported = cap.isSupported,
                requiresPermission = cap.requiresPermission,
                description = cap.description
            )
        }
        val methods = device.connectionMethods.mapIndexed { idx, m ->
            ConnectionMethodEntity(
                id = "${device.id}-m-$idx-${m.technology.name}",
                deviceId = device.id,
                technology = m.technology.name,
                protocol = m.protocol.name,
                address = m.address,
                signalStrengthDbm = m.signalStrengthDbm,
                bandwidthMbps = m.bandwidthMbps,
                latencyMs = m.latencyMs,
                score = m.score,
                isRecommended = m.isRecommended,
                isActive = m.isActive
            )
        }
        return Triple(entity, caps, methods)
    }

    inline fun <reified T : Enum<T>> safeEnum(value: String, fallback: T): T =
        runCatching { enumValueOf<T>(value) }.getOrDefault(fallback)
}

class DeviceRepositoryImpl(
    private val deviceDao: DeviceDao
) : DeviceRepository {

    override val devices: Flow<List<DeviceRecord>> = combine(
        deviceDao.observeAllDevices(),
        deviceDao.observeAllCapabilities(),
        deviceDao.observeAllMethods()
    ) { allDevices, allCaps, allMethods ->
        val capsByDevice = allCaps.groupBy { it.deviceId }
        val methodsByDevice = allMethods.groupBy { it.deviceId }
        allDevices.map { entity ->
            EntityCodec.toDomain(
                entity = entity,
                caps = capsByDevice[entity.id].orEmpty(),
                methods = methodsByDevice[entity.id].orEmpty()
            )
        }
    }

    override val categories: Flow<List<DeviceCategory>> =
        deviceDao.observeCategories().map { list ->
            if (list.isEmpty()) DeviceCategory.entries
            else list.map { EntityCodec.safeEnum(it.name, DeviceCategory.SENSOR) }
        }

    override fun observeDevice(deviceId: String): Flow<DeviceRecord?> = combine(
        deviceDao.observeDeviceById(deviceId),
        deviceDao.observeCapabilitiesForDevice(deviceId),
        deviceDao.observeMethodsForDevice(deviceId)
    ) { entity, caps, methods ->
        entity?.let { EntityCodec.toDomain(it, caps, methods) }
    }

    override suspend fun getDeviceById(deviceId: String): DeviceRecord? {
        val entity = deviceDao.getDeviceById(deviceId) ?: return null
        val caps = deviceDao.getCapabilitiesForDevice(deviceId)
        val methods = deviceDao.getMethodsForDevice(deviceId)
        return EntityCodec.toDomain(entity, caps, methods)
    }

    override suspend fun saveDevice(device: DeviceRecord) {
        val (entity, caps, methods) = EntityCodec.toEntity(device)
        deviceDao.replaceDeviceGraph(entity, caps, methods)
    }

    override suspend fun updateConnectionState(deviceId: String, state: ConnectionState) {
        deviceDao.updateConnectionState(deviceId, state.name, System.currentTimeMillis())
    }

    override suspend fun updateTrustLevel(deviceId: String, trustLevel: TrustLevel) {
        deviceDao.updateTrustLevel(deviceId, trustLevel.name)
    }

    override suspend fun updateControlValue(deviceId: String, controlId: String, newValue: String) {
        val entity = deviceDao.getDeviceById(deviceId) ?: return
        val updated = EntityCodec.decodeControls(entity.controlsEncoded).map { control ->
            if (control.id == controlId) control.copy(currentValue = newValue) else control
        }
        deviceDao.updateControlsEncoded(deviceId, EntityCodec.encodeControls(updated))
    }

    override suspend fun deleteDevice(deviceId: String) {
        deviceDao.deleteDeviceById(deviceId)
    }

    override suspend fun clearDemoDevices() {
        deviceDao.deleteAllDemoDevices()
    }

    override suspend fun restoreDemoDevices() {
        for (demo in SeedData.demoDevices()) {
            saveDevice(demo)
        }
    }
}

class DiscoveryRepositoryImpl(
    private val discoveryDao: DiscoveryDao
) : DiscoveryRepository {

    override val discoveryHistory: Flow<List<DiscoveryEvent>> =
        discoveryDao.observeHistory().map { list ->
            list.map { e ->
                DiscoveryEvent(
                    id = e.id,
                    deviceName = e.deviceName,
                    inferredCategory = EntityCodec.safeEnum(e.inferredCategory, DeviceCategory.SENSOR),
                    technology = EntityCodec.safeEnum(e.technology, ConnectivityTechnology.BLE),
                    protocol = EntityCodec.safeEnum(e.protocol, CommunicationProtocol.MANUFACTURER_API),
                    address = e.address,
                    rssiDbm = e.rssiDbm,
                    discoveredAtEpochMs = e.discoveredAtEpochMs,
                    rawMetadata = EntityCodec.decodeMetadata(e.metadataEncoded),
                    isAlreadySaved = e.isAlreadySaved,
                    requiresExternalHardware = e.requiresExternalHardware
                )
            }
        }

    override suspend fun recordDiscovery(event: DiscoveryEvent) {
        discoveryDao.upsert(event.toEntity())
    }

    override suspend fun recordDiscoveries(events: List<DiscoveryEvent>) {
        if (events.isNotEmpty()) {
            discoveryDao.upsertAll(events.map { it.toEntity() })
        }
    }

    override suspend fun clearHistory() {
        discoveryDao.clearAll()
    }

    private fun DiscoveryEvent.toEntity() = DiscoveryHistoryEntity(
        id = id,
        deviceName = deviceName,
        inferredCategory = inferredCategory.name,
        technology = technology.name,
        protocol = protocol.name,
        address = address,
        rssiDbm = rssiDbm,
        discoveredAtEpochMs = discoveredAtEpochMs,
        metadataEncoded = EntityCodec.encodeMetadata(rawMetadata),
        isAlreadySaved = isAlreadySaved,
        requiresExternalHardware = requiresExternalHardware
    )
}

class MonitoringRepositoryImpl(
    private val sessionDao: SessionDao,
    private val deviceRepository: DeviceRepository
) : MonitoringRepository {

    private val ticker: Flow<Long> = flow {
        var tick = 0L
        while (true) {
            emit(tick++)
            delay(2_000L)
        }
    }

    override val sessions: Flow<List<ConnectionSession>> =
        sessionDao.observeSessions().map { list ->
            list.map { e ->
                ConnectionSession(
                    id = e.id,
                    deviceId = e.deviceId,
                    deviceName = e.deviceName,
                    technology = EntityCodec.safeEnum(e.technology, ConnectivityTechnology.WIFI),
                    protocol = EntityCodec.safeEnum(e.protocol, CommunicationProtocol.WEBSOCKET),
                    startedAtEpochMs = e.startedAtEpochMs,
                    endedAtEpochMs = e.endedAtEpochMs,
                    bytesTransferred = e.bytesTransferred,
                    avgLatencyMs = e.avgLatencyMs,
                    status = e.status,
                    failureReason = e.failureReason
                )
            }
        }

    override val liveSnapshot: Flow<MonitoringSnapshot> = combine(
        deviceRepository.devices,
        ticker
    ) { devices, tick ->
        val active = devices.filter { it.connectionState == ConnectionState.CONNECTED }
        val activeCount = active.size
        val baseLatency = if (active.isEmpty()) 0 else active.map { it.latencyMs }.average().roundToInt()
        val jitter = if (activeCount == 0) 0 else (sin(tick * 0.7) * 2.0).roundToInt()
        val avgLatency = (baseLatency + jitter).coerceAtLeast(if (activeCount == 0) 0 else 1)
        val totalSpeed = active.sumOf { it.speedMbps.toDouble() }.toFloat()
        val maxUptime = active.maxOfOrNull { it.uptimeSeconds } ?: 0L
        val signalPct = when {
            activeCount == 0 -> 0
            avgLatency <= 15 -> 96
            avgLatency <= 35 -> 88
            avgLatency <= 60 -> 76
            else -> 62
        }
        val stability = when {
            activeCount == 0 -> "Idle"
            avgLatency <= 25 -> "Stable"
            avgLatency <= 60 -> "Good"
            else -> "Fair"
        }
        val packetsPerSec = if (activeCount == 0) 0 else (activeCount * 145 + (sin(tick * 0.9) * 32).roundToInt()).coerceAtLeast(24)
        val batteryImpact = when {
            activeCount == 0 -> "Minimal"
            active.any { it.primaryTechnology == ConnectivityTechnology.CELLULAR_4G_5G } -> "High"
            activeCount >= 4 -> "Moderate"
            else -> "Low"
        }

        MonitoringSnapshot(
            timestampEpochMs = System.currentTimeMillis(),
            activeDeviceCount = activeCount,
            avgLatencyMs = avgLatency,
            speedMbps = (totalSpeed * 10f).roundToInt() / 10f,
            signalPercent = signalPct,
            uptimeSeconds = maxUptime + tick * 2L,
            stabilityLabel = stability,
            packetsPerSec = packetsPerSec,
            batteryImpactLabel = batteryImpact
        )
    }

    override val waveformSamples: Flow<List<Float>> = combine(
        deviceRepository.devices,
        ticker
    ) { devices, tick ->
        val activeCount = devices.count { it.connectionState == ConnectionState.CONNECTED }
        val amplitude = if (activeCount == 0) 0.12f else (0.35f + (activeCount.coerceAtMost(5) * 0.1f))
        List(32) { idx ->
            val phase = (idx + tick) * 0.45
            val pulse = if ((idx + tick.toInt()) % 11 == 0) 0.35f else 0f
            val base = 0.5f + (sin(phase).toFloat() * 0.25f * amplitude) + pulse * amplitude
            base.coerceIn(0.08f, 0.96f)
        }
    }

    override suspend fun logSession(session: ConnectionSession) {
        sessionDao.upsert(
            ConnectionSessionEntity(
                id = session.id,
                deviceId = session.deviceId,
                deviceName = session.deviceName,
                technology = session.technology.name,
                protocol = session.protocol.name,
                startedAtEpochMs = session.startedAtEpochMs,
                endedAtEpochMs = session.endedAtEpochMs,
                bytesTransferred = session.bytesTransferred,
                avgLatencyMs = session.avgLatencyMs,
                status = session.status,
                failureReason = session.failureReason
            )
        )
    }

    override suspend fun closeActiveSession(
        sessionId: String,
        status: String,
        bytesTransferred: Long,
        avgLatencyMs: Int,
        failureReason: String?
    ) {
        sessionDao.closeSession(
            sessionId = sessionId,
            endedAtEpochMs = System.currentTimeMillis(),
            status = status,
            bytesTransferred = bytesTransferred,
            avgLatencyMs = avgLatencyMs,
            failureReason = failureReason
        )
    }

    override suspend fun clearSessions() {
        sessionDao.clearAll()
    }
}

class SecurityRepositoryImpl(
    private val securityEventDao: SecurityEventDao
) : SecurityRepository {

    override val securityEvents: Flow<List<SecurityEvent>> =
        securityEventDao.observeEvents().map { list ->
            list.map { e ->
                SecurityEvent(
                    id = e.id,
                    timestampEpochMs = e.timestampEpochMs,
                    severity = EntityCodec.safeEnum(e.severity, SecuritySeverity.INFO),
                    title = e.title,
                    description = e.description,
                    deviceId = e.deviceId
                )
            }
        }

    override suspend fun logEvent(event: SecurityEvent) {
        securityEventDao.upsert(
            SecurityEventEntity(
                id = event.id,
                timestampEpochMs = event.timestampEpochMs,
                severity = event.severity.name,
                title = event.title,
                description = event.description,
                deviceId = event.deviceId
            )
        )
    }

    override suspend fun clearEvents() {
        securityEventDao.clearAll()
    }
}

class DesktopPairRepositoryImpl(
    private val desktopPairDao: DesktopPairDao
) : DesktopPairRepository {

    override val pairSessions: Flow<List<DesktopPairSession>> =
        desktopPairDao.observeAll().map { list ->
            list.map { e ->
                DesktopPairSession(
                    sessionId = e.sessionId,
                    computerName = e.computerName,
                    osType = e.osType,
                    qrPayload = e.qrPayload,
                    pairingCode = e.pairingCode,
                    fingerprintSha256 = e.fingerprintSha256,
                    status = e.status,
                    pairedAtEpochMs = e.pairedAtEpochMs,
                    clipboardSyncEnabled = e.clipboardSyncEnabled,
                    fileShareEnabled = e.fileShareEnabled,
                    remoteControlEnabled = e.remoteControlEnabled,
                    expiresAtEpochMs = e.expiresAtEpochMs
                )
            }
        }

    override suspend fun saveSession(session: DesktopPairSession) {
        desktopPairDao.upsert(
            DesktopPairEntity(
                sessionId = session.sessionId,
                computerName = session.computerName,
                osType = session.osType,
                qrPayload = session.qrPayload,
                pairingCode = session.pairingCode,
                fingerprintSha256 = session.fingerprintSha256,
                status = session.status,
                pairedAtEpochMs = session.pairedAtEpochMs,
                clipboardSyncEnabled = session.clipboardSyncEnabled,
                fileShareEnabled = session.fileShareEnabled,
                remoteControlEnabled = session.remoteControlEnabled,
                expiresAtEpochMs = session.expiresAtEpochMs
            )
        )
    }

    override suspend fun updateToggles(
        sessionId: String,
        clipboardSyncEnabled: Boolean?,
        fileShareEnabled: Boolean?,
        remoteControlEnabled: Boolean?
    ) {
        val existing = desktopPairDao.getById(sessionId) ?: return
        desktopPairDao.upsert(
            existing.copy(
                clipboardSyncEnabled = clipboardSyncEnabled ?: existing.clipboardSyncEnabled,
                fileShareEnabled = fileShareEnabled ?: existing.fileShareEnabled,
                remoteControlEnabled = remoteControlEnabled ?: existing.remoteControlEnabled
            )
        )
    }

    override suspend fun revokeSession(sessionId: String) {
        desktopPairDao.updateStatus(sessionId, "REVOKED")
    }

    override suspend fun deleteSession(sessionId: String) {
        desktopPairDao.deleteById(sessionId)
    }
}
