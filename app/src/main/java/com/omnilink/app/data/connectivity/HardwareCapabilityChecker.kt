package com.omnilink.app.data.connectivity

import android.Manifest
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.ConsumerIrManager
import android.hardware.usb.UsbManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.nfc.NfcAdapter
import android.os.Build
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.HardwareAvailability
import com.omnilink.app.domain.model.HardwareCheckItem

/**
 * Inspects real Android hardware features, system managers, and runtime permissions
 * to honestly report capability status for all 19 physical connectivity technologies.
 */
class HardwareCapabilityChecker(private val context: Context) {

    private val packageManager: PackageManager get() = context.packageManager

    fun checkAll(): List<HardwareCheckItem> =
        ConnectivityTechnology.entries.map { check(it) }

    fun statusMap(): Map<ConnectivityTechnology, HardwareAvailability> =
        checkAll().associate { it.technology to it.availability }

    fun check(technology: ConnectivityTechnology): HardwareCheckItem = when (technology) {
        ConnectivityTechnology.WIFI -> checkWifi()
        ConnectivityTechnology.WIFI_DIRECT -> checkWifiDirect()
        ConnectivityTechnology.WIFI_AWARE -> checkWifiAware()
        ConnectivityTechnology.BLUETOOTH_CLASSIC -> checkBluetoothClassic()
        ConnectivityTechnology.BLE,
        ConnectivityTechnology.GATT -> checkBle(technology)
        ConnectivityTechnology.NFC -> checkNfc()
        ConnectivityTechnology.UWB -> checkUwb()
        ConnectivityTechnology.INFRARED -> checkInfrared()
        ConnectivityTechnology.CELLULAR_4G_5G -> checkCellular()
        ConnectivityTechnology.USB_C -> checkUsbC()
        ConnectivityTechnology.USB_OTG -> checkUsbOtg()
        ConnectivityTechnology.ETHERNET_ADAPTER -> checkEthernet()
        ConnectivityTechnology.MATTER,
        ConnectivityTechnology.THREAD,
        ConnectivityTechnology.ZIGBEE,
        ConnectivityTechnology.Z_WAVE,
        ConnectivityTechnology.LORAWAN,
        ConnectivityTechnology.RFID -> checkExternalEcosystem(technology)
    }

    private fun checkWifi(): HardwareCheckItem {
        val hasFeature = hasFeature(PackageManager.FEATURE_WIFI)
        if (!hasFeature) {
            return HardwareCheckItem(
                ConnectivityTechnology.WIFI,
                HardwareAvailability.UNAVAILABLE,
                "Wi-Fi radio not present on this device."
            )
        }
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        val enabled = runCatching { wifiManager?.isWifiEnabled == true }.getOrDefault(false)
        val hasPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            isPermissionGranted(Manifest.permission.NEARBY_WIFI_DEVICES)
        } else true

        return when {
            !enabled -> HardwareCheckItem(
                ConnectivityTechnology.WIFI,
                HardwareAvailability.DISABLED,
                "Wi-Fi hardware present but currently turned off.",
                canToggleInApp = true
            )
            !hasPerm -> HardwareCheckItem(
                ConnectivityTechnology.WIFI,
                HardwareAvailability.PERMISSION_REQUIRED,
                "Grant Nearby Wi-Fi Devices for DNS-SD & LAN discovery.",
                permissionName = Manifest.permission.NEARBY_WIFI_DEVICES,
                canToggleInApp = true
            )
            else -> HardwareCheckItem(
                ConnectivityTechnology.WIFI,
                HardwareAvailability.AVAILABLE,
                "Wi-Fi active and ready for LAN, mDNS, and WebSocket links.",
                canToggleInApp = true
            )
        }
    }

    private fun checkWifiDirect(): HardwareCheckItem {
        if (!hasFeature(PackageManager.FEATURE_WIFI_DIRECT)) {
            return HardwareCheckItem(
                ConnectivityTechnology.WIFI_DIRECT,
                HardwareAvailability.UNAVAILABLE,
                "Wi-Fi Direct (P2P) hardware feature not supported."
            )
        }
        val perm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.NEARBY_WIFI_DEVICES
        } else {
            Manifest.permission.ACCESS_FINE_LOCATION
        }
        return if (isPermissionGranted(perm)) {
            HardwareCheckItem(
                ConnectivityTechnology.WIFI_DIRECT,
                HardwareAvailability.AVAILABLE,
                "Wi-Fi Direct supported for peer-to-peer links."
            )
        } else {
            HardwareCheckItem(
                ConnectivityTechnology.WIFI_DIRECT,
                HardwareAvailability.PERMISSION_REQUIRED,
                "Nearby Wi-Fi / Location permission needed for P2P discovery.",
                permissionName = perm
            )
        }
    }

    private fun checkWifiAware(): HardwareCheckItem {
        val supported = hasFeature(PackageManager.FEATURE_WIFI_AWARE)
        if (!supported) {
            return HardwareCheckItem(
                ConnectivityTechnology.WIFI_AWARE,
                HardwareAvailability.UNAVAILABLE,
                "Wi-Fi Aware (NAN) chipset not advertised by this handset."
            )
        }
        val perm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.NEARBY_WIFI_DEVICES
        } else {
            Manifest.permission.ACCESS_FINE_LOCATION
        }
        return if (isPermissionGranted(perm)) {
            HardwareCheckItem(
                ConnectivityTechnology.WIFI_AWARE,
                HardwareAvailability.AVAILABLE,
                "Wi-Fi Aware (NAN) hardware available for proximity sessions."
            )
        } else {
            HardwareCheckItem(
                ConnectivityTechnology.WIFI_AWARE,
                HardwareAvailability.PERMISSION_REQUIRED,
                "Permission needed for Wi-Fi Aware sessions.",
                permissionName = perm
            )
        }
    }

    private fun checkBluetoothClassic(): HardwareCheckItem {
        if (!hasFeature(PackageManager.FEATURE_BLUETOOTH)) {
            return HardwareCheckItem(
                ConnectivityTechnology.BLUETOOTH_CLASSIC,
                HardwareAvailability.UNAVAILABLE,
                "Bluetooth radio not present."
            )
        }
        val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter = btManager?.adapter
        val enabled = runCatching { adapter?.isEnabled == true }.getOrDefault(false)
        val hasPerm = hasBluetoothPermission()

        return when {
            !hasPerm -> HardwareCheckItem(
                ConnectivityTechnology.BLUETOOTH_CLASSIC,
                HardwareAvailability.PERMISSION_REQUIRED,
                "Grant Bluetooth Connect/Scan permissions to inspect paired audio & serial devices.",
                permissionName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Manifest.permission.BLUETOOTH_CONNECT
                } else {
                    Manifest.permission.ACCESS_FINE_LOCATION
                },
                canToggleInApp = true
            )
            !enabled -> HardwareCheckItem(
                ConnectivityTechnology.BLUETOOTH_CLASSIC,
                HardwareAvailability.DISABLED,
                "Bluetooth radio is turned off.",
                canToggleInApp = true
            )
            else -> HardwareCheckItem(
                ConnectivityTechnology.BLUETOOTH_CLASSIC,
                HardwareAvailability.AVAILABLE,
                "Bluetooth Classic ready for A2DP audio and RFCOMM links.",
                canToggleInApp = true
            )
        }
    }

    private fun checkBle(tech: ConnectivityTechnology): HardwareCheckItem {
        if (!hasFeature(PackageManager.FEATURE_BLUETOOTH_LE)) {
            return HardwareCheckItem(
                tech,
                HardwareAvailability.UNAVAILABLE,
                "${tech.displayName} is not supported on this device."
            )
        }
        val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val enabled = runCatching { btManager?.adapter?.isEnabled == true }.getOrDefault(false)
        val hasPerm = hasBluetoothPermission()
        return when {
            !hasPerm -> HardwareCheckItem(
                tech,
                HardwareAvailability.PERMISSION_REQUIRED,
                "Grant Bluetooth Scan/Connect (neverForLocation) to discover ${tech.shortName} devices.",
                permissionName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Manifest.permission.BLUETOOTH_SCAN
                } else {
                    Manifest.permission.ACCESS_FINE_LOCATION
                },
                canToggleInApp = true
            )
            !enabled -> HardwareCheckItem(
                tech,
                HardwareAvailability.DISABLED,
                "Enable Bluetooth to scan for ${tech.shortName} peripherals.",
                canToggleInApp = true
            )
            else -> HardwareCheckItem(
                tech,
                HardwareAvailability.AVAILABLE,
                "${tech.displayName} ready for low-power scanning and characteristics.",
                canToggleInApp = true
            )
        }
    }

    private fun checkNfc(): HardwareCheckItem {
        if (!hasFeature(PackageManager.FEATURE_NFC)) {
            return HardwareCheckItem(
                ConnectivityTechnology.NFC,
                HardwareAvailability.UNAVAILABLE,
                "No NFC controller detected on this device."
            )
        }
        val adapter = runCatching { NfcAdapter.getDefaultAdapter(context) }.getOrNull()
        val enabled = adapter?.isEnabled == true
        return if (enabled) {
            HardwareCheckItem(
                ConnectivityTechnology.NFC,
                HardwareAvailability.AVAILABLE,
                "NFC active for tap-to-pair NDEF tags.",
                canToggleInApp = true
            )
        } else {
            HardwareCheckItem(
                ConnectivityTechnology.NFC,
                HardwareAvailability.DISABLED,
                "NFC hardware present but disabled in system settings.",
                canToggleInApp = true
            )
        }
    }

    private fun checkUwb(): HardwareCheckItem {
        val supported = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            hasFeature("android.hardware.uwb")
        } else {
            false
        }
        if (!supported) {
            return HardwareCheckItem(
                ConnectivityTechnology.UWB,
                HardwareAvailability.UNAVAILABLE,
                "Ultra-Wideband chipset not present (requires Android 12+ UWB hardware)."
            )
        }
        val hasPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            isPermissionGranted(Manifest.permission.UWB_RANGING)
        } else false
        return if (hasPerm) {
            HardwareCheckItem(
                ConnectivityTechnology.UWB,
                HardwareAvailability.AVAILABLE,
                "UWB ranging hardware ready."
            )
        } else {
            HardwareCheckItem(
                ConnectivityTechnology.UWB,
                HardwareAvailability.PERMISSION_REQUIRED,
                "Grant UWB Ranging permission for spatial handoff.",
                permissionName = Manifest.permission.UWB_RANGING
            )
        }
    }

    private fun checkInfrared(): HardwareCheckItem {
        val irManager = context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
        val hasIr = hasFeature(PackageManager.FEATURE_CONSUMER_IR) ||
            runCatching { irManager?.hasIrEmitter() == true }.getOrDefault(false)
        return if (hasIr) {
            HardwareCheckItem(
                ConnectivityTechnology.INFRARED,
                HardwareAvailability.AVAILABLE,
                "Built-in IR blaster detected for legacy appliances.",
                canToggleInApp = true
            )
        } else {
            HardwareCheckItem(
                ConnectivityTechnology.INFRARED,
                HardwareAvailability.EXTERNAL_HARDWARE_REQUIRED,
                "No built-in IR blaster; use a USB-C or Wi-Fi IR bridge adapter."
            )
        }
    }

    private fun checkCellular(): HardwareCheckItem {
        if (!hasFeature(PackageManager.FEATURE_TELEPHONY)) {
            return HardwareCheckItem(
                ConnectivityTechnology.CELLULAR_4G_5G,
                HardwareAvailability.UNAVAILABLE,
                "No cellular modem detected."
            )
        }
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeCaps = runCatching { cm?.getNetworkCapabilities(cm.activeNetwork) }.getOrNull()
        val cellularConnected = activeCaps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        val simReady = runCatching { tm?.simState == TelephonyManager.SIM_STATE_READY }.getOrDefault(false)

        return when {
            cellularConnected -> HardwareCheckItem(
                ConnectivityTechnology.CELLULAR_4G_5G,
                HardwareAvailability.AVAILABLE,
                "Cellular data active for remote encrypted relays.",
                canToggleInApp = true
            )
            simReady -> HardwareCheckItem(
                ConnectivityTechnology.CELLULAR_4G_5G,
                HardwareAvailability.AVAILABLE,
                "Cellular radio ready (currently using Wi-Fi or standby).",
                canToggleInApp = true
            )
            else -> HardwareCheckItem(
                ConnectivityTechnology.CELLULAR_4G_5G,
                HardwareAvailability.DISABLED,
                "SIM not ready or mobile data disabled.",
                canToggleInApp = true
            )
        }
    }

    private fun checkUsbC(): HardwareCheckItem {
        val hasUsbHost = hasFeature(PackageManager.FEATURE_USB_HOST)
        val hasUsbAccessory = hasFeature(PackageManager.FEATURE_USB_ACCESSORY)
        return if (hasUsbHost || hasUsbAccessory) {
            HardwareCheckItem(
                ConnectivityTechnology.USB_C,
                HardwareAvailability.AVAILABLE,
                "USB data/accessory controller present for wired companion links."
            )
        } else {
            HardwareCheckItem(
                ConnectivityTechnology.USB_C,
                HardwareAvailability.UNKNOWN,
                "USB host/accessory flags not declared; standard MTP/tethering may still work."
            )
        }
    }

    private fun checkUsbOtg(): HardwareCheckItem {
        if (!hasFeature(PackageManager.FEATURE_USB_HOST)) {
            return HardwareCheckItem(
                ConnectivityTechnology.USB_OTG,
                HardwareAvailability.UNAVAILABLE,
                "Android USB Host (OTG) feature is not reported by hardware."
            )
        }
        val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager
        val count = runCatching { usbManager?.deviceList?.size ?: 0 }.getOrDefault(0)
        return HardwareCheckItem(
            ConnectivityTechnology.USB_OTG,
            HardwareAvailability.AVAILABLE,
            if (count > 0) "USB OTG ready ($count device(s) attached)." else "USB OTG host mode ready (no peripheral attached)."
        )
    }

    private fun checkEthernet(): HardwareCheckItem {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val hasEth = runCatching {
            cm?.allNetworks?.any { network ->
                cm.getNetworkCapabilities(network)?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true
            } == true
        }.getOrDefault(false)
        return if (hasEth) {
            HardwareCheckItem(
                ConnectivityTechnology.ETHERNET_ADAPTER,
                HardwareAvailability.AVAILABLE,
                "Wired Ethernet adapter detected and active."
            )
        } else {
            HardwareCheckItem(
                ConnectivityTechnology.ETHERNET_ADAPTER,
                HardwareAvailability.EXTERNAL_HARDWARE_REQUIRED,
                "Attach a USB-C to RJ45 Ethernet adapter for deterministic wired LAN."
            )
        }
    }

    private fun checkExternalEcosystem(tech: ConnectivityTechnology): HardwareCheckItem {
        return HardwareCheckItem(
            technology = tech,
            availability = HardwareAvailability.EXTERNAL_HARDWARE_REQUIRED,
            detail = tech.hardwareRequirement ?: "Requires external gateway or USB/LAN bridge adapter."
        )
    }

    private fun hasBluetoothPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            isPermissionGranted(Manifest.permission.BLUETOOTH_SCAN) &&
                isPermissionGranted(Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            isPermissionGranted(Manifest.permission.ACCESS_FINE_LOCATION) ||
                isPermissionGranted(Manifest.permission.BLUETOOTH)
        }
    }

    private fun hasFeature(feature: String): Boolean = runCatching {
        packageManager.hasSystemFeature(feature)
    }.getOrDefault(false)

    private fun isPermissionGranted(permission: String): Boolean = runCatching {
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)
}
