package com.omnilink.app.data.connectivity

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import com.omnilink.app.domain.engine.DeviceClassifier
import com.omnilink.app.domain.model.CommunicationProtocol
import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.DiscoveryEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class UsbHostDiscoveryProvider(
    private val context: Context
) : ConnectivityProvider {

    override val technology: ConnectivityTechnology = ConnectivityTechnology.USB_OTG

    private val usbManager: UsbManager? get() =
        context.getSystemService(Context.USB_SERVICE) as? UsbManager

    override fun isHardwarePresent(): Boolean =
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_USB_HOST)

    override fun hasRequiredPermissions(): Boolean = true

    override fun isEnabled(): Boolean = isHardwarePresent()

    override fun discover(): Flow<DiscoveryEvent> = flow {
        val manager = usbManager ?: return@flow
        val devices: Collection<UsbDevice> = runCatching { manager.deviceList.values }.getOrDefault(emptyList())
        for (usb in devices) {
            val productName = runCatching { usb.productName }.getOrNull()?.takeIf { it.isNotBlank() }
                ?: "USB Device ${"%04X".format(usb.vendorId)}:${"%04X".format(usb.productId)}"
            val manufacturer = runCatching { usb.manufacturerName }.getOrNull().orEmpty()
            emit(
                DiscoveryEvent(
                    id = "usb-${usb.vendorId}-${usb.productId}-${usb.deviceId}",
                    deviceName = productName,
                    inferredCategory = DeviceClassifier.classify(
                        name = productName,
                        deviceClassHint = "usb class ${usb.deviceClass}",
                        manufacturerHint = manufacturer
                    ),
                    technology = ConnectivityTechnology.USB_OTG,
                    protocol = CommunicationProtocol.MANUFACTURER_API,
                    address = usb.deviceName,
                    rssiDbm = null,
                    discoveredAtEpochMs = System.currentTimeMillis(),
                    rawMetadata = mapOf(
                        "vendorId" to "%04X".format(usb.vendorId),
                        "productId" to "%04X".format(usb.productId),
                        "manufacturer" to manufacturer
                    ),
                    requiresExternalHardware = false
                )
            )
        }
    }

    override fun stop() = Unit
}
