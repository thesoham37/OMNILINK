package com.omnilink.app.data.connectivity

import android.content.Context
import android.content.pm.PackageManager
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import com.omnilink.app.domain.engine.DeviceClassifier
import com.omnilink.app.domain.model.CommunicationProtocol
import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.DiscoveryEvent
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.concurrent.ConcurrentHashMap

class WifiServiceDiscoveryProvider(
    private val context: Context
) : ConnectivityProvider {

    override val technology: ConnectivityTechnology = ConnectivityTechnology.WIFI

    private val nsdManager: NsdManager? get() =
        context.getSystemService(Context.NSD_SERVICE) as? NsdManager

    private val activeListeners = mutableListOf<NsdManager.DiscoveryListener>()

    private val serviceTypes = listOf(
        "_http._tcp.",
        "_ipp._tcp.",
        "_googlecast._tcp.",
        "_omnilink._tcp.",
        "_matter._tcp."
    )

    override fun isHardwarePresent(): Boolean =
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_WIFI)

    override fun hasRequiredPermissions(): Boolean = true

    override fun isEnabled(): Boolean {
        val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        return runCatching { wm?.isWifiEnabled == true }.getOrDefault(false)
    }

    override fun discover(): Flow<DiscoveryEvent> = callbackFlow {
        val manager = nsdManager
        if (manager == null || !isHardwarePresent() || !isEnabled()) {
            close()
            return@callbackFlow
        }

        val seen = ConcurrentHashMap.newKeySet<String>()

        for (serviceType in serviceTypes) {
            val listener = object : NsdManager.DiscoveryListener {
                override fun onDiscoveryStarted(regType: String) = Unit
                override fun onDiscoveryStopped(serviceType: String) = Unit
                override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
                    runCatching { manager.stopServiceDiscovery(this) }
                }

                override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) = Unit

                override fun onServiceFound(serviceInfo: NsdServiceInfo) {
                    val key = "${serviceInfo.serviceType}:${serviceInfo.serviceName}"
                    if (!seen.add(key)) return
                    val proto = protocolForServiceType(serviceInfo.serviceType)
                    val tech = if (serviceInfo.serviceType.contains("_matter")) {
                        ConnectivityTechnology.MATTER
                    } else {
                        ConnectivityTechnology.WIFI
                    }
                    trySend(
                        DiscoveryEvent(
                            id = "nsd-${key.hashCode()}",
                            deviceName = serviceInfo.serviceName.ifBlank { "LAN Service" },
                            inferredCategory = DeviceClassifier.classify(
                                name = serviceInfo.serviceName,
                                serviceType = serviceInfo.serviceType
                            ),
                            technology = tech,
                            protocol = proto,
                            address = "${serviceInfo.serviceName}.${serviceInfo.serviceType}local",
                            rssiDbm = null,
                            discoveredAtEpochMs = System.currentTimeMillis(),
                            rawMetadata = mapOf("serviceType" to serviceInfo.serviceType),
                            requiresExternalHardware = false
                        )
                    )
                }

                override fun onServiceLost(serviceInfo: NsdServiceInfo) = Unit
            }

            try {
                manager.discoverServices(serviceType, NsdManager.PROTOCOL_DNS_SD, listener)
                synchronized(activeListeners) { activeListeners.add(listener) }
            } catch (_: SecurityException) {
                // Gracefully ignore missing multicast/nearby permission
            } catch (_: Throwable) {
                // Gracefully ignore NSD registration errors
            }
        }

        awaitClose {
            stop()
        }
    }

    override fun stop() {
        val manager = nsdManager ?: return
        val snapshot = synchronized(activeListeners) {
            activeListeners.toList().also { activeListeners.clear() }
        }
        snapshot.forEach { listener ->
            runCatching { manager.stopServiceDiscovery(listener) }
        }
    }

    private fun protocolForServiceType(type: String): CommunicationProtocol = when {
        type.contains("_matter") -> CommunicationProtocol.COAP
        type.contains("_googlecast") -> CommunicationProtocol.DLNA
        type.contains("_omnilink") -> CommunicationProtocol.WEBSOCKET
        type.contains("_ipp") -> CommunicationProtocol.DNS_SD
        else -> CommunicationProtocol.MDNS
    }
}
