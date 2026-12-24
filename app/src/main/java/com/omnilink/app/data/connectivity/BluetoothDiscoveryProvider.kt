package com.omnilink.app.data.connectivity

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.omnilink.app.domain.engine.DeviceClassifier
import com.omnilink.app.domain.model.CommunicationProtocol
import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.DiscoveryEvent
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.concurrent.ConcurrentHashMap

class BluetoothDiscoveryProvider(
    private val context: Context
) : ConnectivityProvider {

    override val technology: ConnectivityTechnology = ConnectivityTechnology.BLE

    private var activeCallback: ScanCallback? = null

    private val bluetoothAdapter get() =
        (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter

    override fun isHardwarePresent(): Boolean =
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE) ||
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH)

    override fun hasRequiredPermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            granted(Manifest.permission.BLUETOOTH_SCAN) &&
                granted(Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            granted(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    override fun isEnabled(): Boolean = runCatching { bluetoothAdapter?.isEnabled == true }.getOrDefault(false)

    @SuppressLint("MissingPermission")
    override fun discover(): Flow<DiscoveryEvent> = callbackFlow {
        if (!isHardwarePresent() || !hasRequiredPermissions() || !isEnabled()) {
            close()
            return@callbackFlow
        }

        val adapter = bluetoothAdapter
        val seen = ConcurrentHashMap.newKeySet<String>()

        // 1. Emit bonded devices immediately (safe behind BLUETOOTH_CONNECT check)
        runCatching {
            adapter?.bondedDevices?.forEach { device ->
                val address = device.address ?: return@forEach
                val name = runCatching { device.name }.getOrNull()?.takeIf { it.isNotBlank() } ?: "Bluetooth Device ($address)"
                if (seen.add(address)) {
                    trySend(
                        DiscoveryEvent(
                            id = "bt-$address",
                            deviceName = name,
                            inferredCategory = DeviceClassifier.classify(name = name, deviceClassHint = "bluetooth"),
                            technology = ConnectivityTechnology.BLUETOOTH_CLASSIC,
                            protocol = CommunicationProtocol.MANUFACTURER_API,
                            address = address,
                            rssiDbm = null,
                            discoveredAtEpochMs = System.currentTimeMillis(),
                            rawMetadata = mapOf("bonded" to "true"),
                            requiresExternalHardware = false
                        )
                    )
                }
            }
        }

        // 2. Start BLE low-latency scan
        val scanner = runCatching { adapter?.bluetoothLeScanner }.getOrNull()
        val callback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                val device = result.device ?: return
                val address = device.address ?: return
                if (!seen.add(address)) return
                val name = runCatching { device.name ?: result.scanRecord?.deviceName }.getOrNull()
                    ?.takeIf { it.isNotBlank() }
                    ?: "BLE Peripheral ($address)"
                trySend(
                    DiscoveryEvent(
                        id = "ble-$address",
                        deviceName = name,
                        inferredCategory = DeviceClassifier.classify(name = name, deviceClassHint = "ble"),
                        technology = ConnectivityTechnology.BLE,
                        protocol = CommunicationProtocol.MANUFACTURER_API,
                        address = address,
                        rssiDbm = result.rssi,
                        discoveredAtEpochMs = System.currentTimeMillis(),
                        rawMetadata = mapOf("txPower" to (result.scanRecord?.txPowerLevel?.toString() ?: "n/a")),
                        requiresExternalHardware = false
                    )
                )
            }

            override fun onScanFailed(errorCode: Int) {
                // Swallow cleanly without crashing the scan flow
            }
        }

        activeCallback = callback
        try {
            val settings = ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .build()
            scanner?.startScan(null, settings, callback)
        } catch (_: SecurityException) {
            // Permission revoked mid-scan
        } catch (_: Throwable) {
            // Hardware unavailable
        }

        awaitClose {
            stop()
        }
    }

    @SuppressLint("MissingPermission")
    override fun stop() {
        val cb = activeCallback ?: return
        activeCallback = null
        try {
            if (hasRequiredPermissions()) {
                bluetoothAdapter?.bluetoothLeScanner?.stopScan(cb)
            }
        } catch (_: Throwable) {
            // Ignore cleanup exceptions
        }
    }

    private fun granted(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}
