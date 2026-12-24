package com.omnilink.app

import com.omnilink.app.data.local.db.SeedData
import com.omnilink.app.domain.engine.ProtocolRegistry
import com.omnilink.app.domain.model.CommunicationProtocol
import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.DeviceCategory
import com.omnilink.app.domain.model.ExpansionTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectivityCatalogTest {

    @Test
    fun catalog_containsExactNineteenPhysicalTechnologies() {
        val expected = setOf(
            "WIFI", "WIFI_DIRECT", "WIFI_AWARE", "BLUETOOTH_CLASSIC", "BLE",
            "GATT", "NFC", "UWB", "INFRARED", "CELLULAR_4G_5G", "USB_C",
            "USB_OTG", "ETHERNET_ADAPTER", "MATTER", "THREAD", "ZIGBEE",
            "Z_WAVE", "LORAWAN", "RFID"
        )
        assertEquals(19, ConnectivityTechnology.entries.size)
        assertEquals(expected, ConnectivityTechnology.entries.map { it.name }.toSet())
    }

    @Test
    fun catalog_containsExactFourteenCommunicationProtocols() {
        val expected = setOf(
            "TCP_IP", "UDP", "HTTP", "HTTPS", "MQTT", "WEBSOCKET", "COAP",
            "MDNS", "DNS_SD", "UPNP", "DLNA", "ONVIF", "MODBUS", "MANUFACTURER_API"
        )
        assertEquals(14, CommunicationProtocol.entries.size)
        assertEquals(expected, CommunicationProtocol.entries.map { it.name }.toSet())
    }

    @Test
    fun catalog_containsExactThirteenDeviceCategoriesWithValidFilterGroups() {
        val expected = setOf(
            "SMARTPHONE", "LAPTOP", "COMPUTER", "TABLET", "TELEVISION",
            "CAMERA", "SPEAKER", "HEADPHONES", "PRINTER", "WEARABLE",
            "SMART_HOME_APPLIANCE", "SENSOR", "INDUSTRIAL"
        )
        assertEquals(13, DeviceCategory.entries.size)
        assertEquals(expected, DeviceCategory.entries.map { it.name }.toSet())

        val validGroups = DeviceCategory.filterGroups.toSet()
        DeviceCategory.entries.forEach { category ->
            assertTrue("${category.name} filterGroup '${category.filterGroup}' missing", category.filterGroup in validGroups)
        }
    }

    @Test
    fun expansionTiers_distinguishMobileNativeFromExternalHardware() {
        val mobileNative = listOf(
            ConnectivityTechnology.WIFI,
            ConnectivityTechnology.WIFI_DIRECT,
            ConnectivityTechnology.WIFI_AWARE,
            ConnectivityTechnology.BLUETOOTH_CLASSIC,
            ConnectivityTechnology.BLE,
            ConnectivityTechnology.GATT,
            ConnectivityTechnology.NFC,
            ConnectivityTechnology.UWB,
            ConnectivityTechnology.INFRARED,
            ConnectivityTechnology.CELLULAR_4G_5G,
            ConnectivityTechnology.USB_C,
            ConnectivityTechnology.USB_OTG
        )
        mobileNative.forEach { tech ->
            assertFalse("${tech.name} should not require external hardware", tech.requiresExternalHardware)
            assertEquals(ExpansionTier.MOBILE_NATIVE, tech.expansionTier)
        }

        val gatewayRequired = listOf(
            ConnectivityTechnology.ZIGBEE,
            ConnectivityTechnology.Z_WAVE,
            ConnectivityTechnology.LORAWAN,
            ConnectivityTechnology.THREAD
        )
        gatewayRequired.forEach { tech ->
            assertTrue("${tech.name} must require external hardware", tech.requiresExternalHardware)
            assertEquals(ExpansionTier.GATEWAY_REQUIRED, tech.expansionTier)
            assertTrue(!tech.hardwareRequirement.isNullOrBlank())
        }

        assertTrue(ConnectivityTechnology.ETHERNET_ADAPTER.requiresExternalHardware)
        assertEquals(ExpansionTier.ADAPTER_REQUIRED, ConnectivityTechnology.ETHERNET_ADAPTER.expansionTier)
        assertTrue(ConnectivityTechnology.RFID.requiresExternalHardware)
        assertEquals(ExpansionTier.ADAPTER_REQUIRED, ConnectivityTechnology.RFID.expansionTier)
        assertTrue(ConnectivityTechnology.MATTER.requiresExternalHardware)
        assertEquals(ExpansionTier.FUTURE_ECOSYSTEM, ConnectivityTechnology.MATTER.expansionTier)
    }

    @Test
    fun seedData_marksEveryDemoDeviceTransparentlyAndSeedsAllCategories() {
        val categories = SeedData.categoryEntities()
        assertEquals(13, categories.size)
        assertEquals(DeviceCategory.entries.map { it.name }.toSet(), categories.map { it.name }.toSet())

        val demoDevices = SeedData.demoDevices(nowMs = 1_700_000_000_000L)
        assertEquals(6, demoDevices.size)
        assertEquals(demoDevices.size, demoDevices.map { it.id }.toSet().size)

        demoDevices.forEach { device ->
            assertTrue("${device.name} must be flagged isDemoSample = true", device.isDemoSample)
            assertTrue(
                "${device.name} primary tech/protocol pair must be compatible",
                ProtocolRegistry.isCompatible(device.primaryTechnology, device.primaryProtocol)
            )
            assertTrue("${device.name} should have at least one connection method", device.connectionMethods.isNotEmpty())
        }
    }
}
