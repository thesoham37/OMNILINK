package com.omnilink.app.domain.engine

import com.omnilink.app.domain.model.CommunicationProtocol
import com.omnilink.app.domain.model.ConnectionMethod
import com.omnilink.app.domain.model.ConnectionRecommendation
import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.DeviceCapability
import com.omnilink.app.domain.model.DeviceControlAction
import com.omnilink.app.domain.model.HardwareAvailability
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

data class ControlValidationResult(
    val isAllowed: Boolean,
    val reason: String
)

class ConnectionIntelligenceEngine {

    /**
     * Scores a single [ConnectionMethod] from 0..100 based on reliability, bandwidth,
     * latency, power efficiency, encryption posture, and hardware availability.
     */
    fun scoreMethod(
        method: ConnectionMethod,
        availability: HardwareAvailability = HardwareAvailability.AVAILABLE,
        strictEncryptionOnly: Boolean = false,
        lowBatteryMode: Boolean = false
    ): Int {
        if (!availability.isOperational) {
            return if (availability == HardwareAvailability.EXTERNAL_HARDWARE_REQUIRED) 5 else 0
        }

        if (!ProtocolRegistry.isCompatible(method.technology, method.protocol)) {
            return 0
        }

        val reliability = baseReliabilityScore(method.technology)
        val signalBonus = when (val rssi = method.signalStrengthDbm) {
            null -> 10
            in -50..0 -> 18
            in -65..-51 -> 14
            in -78..-66 -> 9
            in -88..-79 -> 4
            else -> 1
        }
        val bandwidthScore = when (val mbps = method.bandwidthMbps) {
            null -> 8
            else -> when {
                mbps >= 500f -> 18
                mbps >= 100f -> 15
                mbps >= 20f -> 11
                mbps >= 2f -> 7
                mbps >= 0.2f -> 4
                else -> 2
            }
        }
        val latencyScore = when (val lat = method.latencyMs) {
            null -> 8
            in 0..15 -> 16
            in 16..40 -> 13
            in 41..100 -> 9
            in 101..250 -> 5
            else -> 2
        }
        val powerScore = powerEfficiencyScore(method.technology, lowBatteryMode)
        val securityScore = when {
            method.protocol.isEncryptedByDefault -> 16
            !ProtocolRegistry.isCleartextRisk(method.protocol, strictEncryptionOnly = false) -> 10
            strictEncryptionOnly -> -25
            else -> 2
        }

        val total = reliability + signalBonus + bandwidthScore + latencyScore + powerScore + securityScore
        return total.coerceIn(0, 100)
    }

    /**
     * Ranks all candidate connection methods and returns the best operational recommendation,
     * alternatives, rationale, and deterministic recovery policy.
     */
    fun recommendBestConnection(
        methods: List<ConnectionMethod>,
        hardwareStatus: Map<ConnectivityTechnology, HardwareAvailability> = emptyMap(),
        strictEncryptionOnly: Boolean = false,
        lowBatteryMode: Boolean = false
    ): ConnectionRecommendation {
        if (methods.isEmpty()) {
            return ConnectionRecommendation(
                bestMethod = null,
                alternatives = emptyList(),
                rationale = "No connection methods are configured for this device.",
                recoveryPolicy = "Wait for device rediscovery or manually add an endpoint."
            )
        }

        val scored = methods.map { method ->
            val avail = hardwareStatus[method.technology]
                ?: if (method.technology.requiresExternalHardware) {
                    HardwareAvailability.EXTERNAL_HARDWARE_REQUIRED
                } else {
                    HardwareAvailability.AVAILABLE
                }
            val score = scoreMethod(method, avail, strictEncryptionOnly, lowBatteryMode)
            method.copy(score = score, isRecommended = false)
        }.sortedByDescending { it.score }

        val best = scored.firstOrNull { it.score > 0 }?.copy(isRecommended = true)
        val alternatives = if (best != null) {
            scored.filterNot { it.technology == best.technology && it.protocol == best.protocol && it.address == best.address }
        } else {
            scored
        }

        val rationale = if (best == null) {
            if (strictEncryptionOnly) {
                "No encrypted transport is currently available under Strict Encryption Only mode."
            } else {
                "No compatible native hardware transport is currently operational for this device."
            }
        } else {
            val encLabel = if (best.protocol.isEncryptedByDefault) "encrypted" else "local"
            val latLabel = best.latencyMs?.let { "${it} ms latency" } ?: "adaptive latency"
            "Selected ${best.technology.displayName} over ${best.protocol.displayName} " +
                "(score ${best.score}/100, $encLabel, $latLabel)."
        }

        val recoveryPolicy = when (best?.technology) {
            ConnectivityTechnology.USB_C,
            ConnectivityTechnology.USB_OTG,
            ConnectivityTechnology.ETHERNET_ADAPTER ->
                "Wired link: immediate check on cable re-attach, no radio backoff."
            ConnectivityTechnology.BLE,
            ConnectivityTechnology.GATT ->
                "BLE GATT: retry at 1s, 2s, 4s, 8s (capped at 30s) with scan window refresh."
            ConnectivityTechnology.WIFI,
            ConnectivityTechnology.WIFI_DIRECT ->
                "Wi-Fi: exponential backoff (1s → 30s) with automatic fallback to secondary transport."
            else ->
                "Standard exponential backoff from 1s up to 30s (max 5 consecutive attempts)."
        }

        return ConnectionRecommendation(
            bestMethod = best,
            alternatives = alternatives,
            rationale = rationale,
            recoveryPolicy = recoveryPolicy
        )
    }

    /**
     * Exponential backoff helper in milliseconds, deterministic and capped at [maxBackoffMs].
     */
    fun computeBackoffMs(
        attempt: Int,
        baseMs: Long = 1_000L,
        maxBackoffMs: Long = 30_000L
    ): Long {
        if (attempt <= 0) return 0L
        val clampedAttempt = attempt.coerceAtMost(10)
        val raw = baseMs * 2.0.pow((clampedAttempt - 1).toDouble())
        return min(raw.roundToInt().toLong(), maxBackoffMs).coerceAtLeast(baseMs)
    }

    /**
     * Strictly validates a requested control command against the device's declared capabilities.
     * Never permits invoking controls that are disabled or lack a matching supported capability.
     */
    fun validateControlCommand(
        control: DeviceControlAction,
        capabilities: List<DeviceCapability>,
        grantedPermissions: Set<String> = emptySet(),
        checkPermissions: Boolean = false
    ): ControlValidationResult {
        if (!control.isEnabled) {
            return ControlValidationResult(
                isAllowed = false,
                reason = "Control '${control.label}' is currently disabled on this device."
            )
        }

        val matchingCapability = capabilities.firstOrNull { cap ->
            cap.key.equals(control.id, ignoreCase = true) ||
                control.id.startsWith(cap.key, ignoreCase = true) ||
                cap.key.startsWith(control.id.substringBefore("_"), ignoreCase = true)
        }

        if (matchingCapability == null) {
            return ControlValidationResult(
                isAllowed = false,
                reason = "Control '${control.label}' is not backed by an exposed device capability."
            )
        }

        if (!matchingCapability.isSupported) {
            return ControlValidationResult(
                isAllowed = false,
                reason = "Capability '${matchingCapability.label}' is reported as unsupported."
            )
        }

        if (checkPermissions) {
            val reqPerm = matchingCapability.requiresPermission
            if (!reqPerm.isNullOrBlank() && reqPerm !in grantedPermissions) {
                return ControlValidationResult(
                    isAllowed = false,
                    reason = "Permission $reqPerm is required for '${control.label}'."
                )
            }
        }

        return ControlValidationResult(
            isAllowed = true,
            reason = "Authorized via capability '${matchingCapability.label}'."
        )
    }

    private fun baseReliabilityScore(tech: ConnectivityTechnology): Int = when (tech) {
        ConnectivityTechnology.ETHERNET_ADAPTER -> 20
        ConnectivityTechnology.USB_C -> 19
        ConnectivityTechnology.USB_OTG -> 17
        ConnectivityTechnology.WIFI -> 16
        ConnectivityTechnology.WIFI_DIRECT -> 14
        ConnectivityTechnology.BLE, ConnectivityTechnology.GATT -> 14
        ConnectivityTechnology.BLUETOOTH_CLASSIC -> 13
        ConnectivityTechnology.CELLULAR_4G_5G -> 12
        ConnectivityTechnology.UWB -> 15
        ConnectivityTechnology.NFC -> 13
        ConnectivityTechnology.WIFI_AWARE -> 12
        ConnectivityTechnology.THREAD, ConnectivityTechnology.ZIGBEE, ConnectivityTechnology.Z_WAVE -> 11
        ConnectivityTechnology.MATTER -> 13
        ConnectivityTechnology.INFRARED -> 8
        ConnectivityTechnology.LORAWAN -> 10
        ConnectivityTechnology.RFID -> 9
    }

    private fun powerEfficiencyScore(tech: ConnectivityTechnology, lowBatteryMode: Boolean): Int {
        val base = when (tech) {
            ConnectivityTechnology.BLE,
            ConnectivityTechnology.GATT,
            ConnectivityTechnology.NFC,
            ConnectivityTechnology.LORAWAN,
            ConnectivityTechnology.THREAD,
            ConnectivityTechnology.ZIGBEE,
            ConnectivityTechnology.Z_WAVE -> 14
            ConnectivityTechnology.UWB,
            ConnectivityTechnology.INFRARED,
            ConnectivityTechnology.RFID -> 11
            ConnectivityTechnology.USB_C,
            ConnectivityTechnology.USB_OTG,
            ConnectivityTechnology.ETHERNET_ADAPTER -> 10
            ConnectivityTechnology.BLUETOOTH_CLASSIC,
            ConnectivityTechnology.WIFI_AWARE -> 8
            ConnectivityTechnology.WIFI,
            ConnectivityTechnology.WIFI_DIRECT -> 6
            ConnectivityTechnology.CELLULAR_4G_5G -> 3
            ConnectivityTechnology.MATTER -> 10
        }
        return if (lowBatteryMode) {
            if (base >= 11) base + 4 else (base - 4).coerceAtLeast(0)
        } else {
            base
        }
    }
}
