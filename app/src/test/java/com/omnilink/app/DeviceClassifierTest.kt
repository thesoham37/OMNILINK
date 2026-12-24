package com.omnilink.app

import com.omnilink.app.domain.engine.DeviceClassifier
import com.omnilink.app.domain.model.ControlActionType
import com.omnilink.app.domain.model.DeviceCapability
import com.omnilink.app.domain.model.DeviceCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceClassifierTest {

    @Test
    fun classify_identifiesAllThirteenDeviceCategories() {
        assertEquals(DeviceCategory.LAPTOP, DeviceClassifier.classify("ROG Zephyrus G16 Laptop"))
        assertEquals(DeviceCategory.COMPUTER, DeviceClassifier.classify("Studio Workstation", serviceType = "_omnilink._tcp"))
        assertEquals(DeviceCategory.TELEVISION, DeviceClassifier.classify("Sony Bravia OLED TV", serviceType = "_googlecast._tcp"))
        assertEquals(DeviceCategory.HEADPHONES, DeviceClassifier.classify("Sony WH-1000XM5 Headphones"))
        assertEquals(DeviceCategory.SPEAKER, DeviceClassifier.classify("Sonos Beam Soundbar"))
        assertEquals(DeviceCategory.SMART_HOME_APPLIANCE, DeviceClassifier.classify("Philips Hue Smart Bulb"))
        assertEquals(DeviceCategory.PRINTER, DeviceClassifier.classify("HP LaserJet Pro", serviceType = "_ipp._tcp"))
        assertEquals(DeviceCategory.CAMERA, DeviceClassifier.classify("Reolink Outdoor Camera", serviceType = "onvif"))
        assertEquals(DeviceCategory.WEARABLE, DeviceClassifier.classify("Garmin Fenix Watch"))
        assertEquals(DeviceCategory.SENSOR, DeviceClassifier.classify("Bosch Humidity Sensor"))
        assertEquals(DeviceCategory.INDUSTRIAL, DeviceClassifier.classify("Siemens S7 PLC", serviceType = "modbus"))
        assertEquals(DeviceCategory.SMARTPHONE, DeviceClassifier.classify("Pixel 9 Pro Smartphone"))
        assertEquals(DeviceCategory.TABLET, DeviceClassifier.classify("Galaxy Tab S9 Tablet"))
    }

    @Test
    fun classify_defaultsUnknownDeviceToSensor() {
        assertEquals(DeviceCategory.SENSOR, DeviceClassifier.classify("Mystery-Node-X99"))
    }

    @Test
    fun extractManufacturer_prefersExplicitMetadataThenKnownBrands() {
        assertEquals(
            "Nordic Semiconductor",
            DeviceClassifier.extractManufacturer(
                name = "ASUS Dev Kit",
                rawMetadata = mapOf("manufacturer" to "  Nordic Semiconductor  ")
            )
        )
        assertEquals(
            "Texas Instruments",
            DeviceClassifier.extractManufacturer("Beacon", mapOf("mfg" to "Texas Instruments"))
        )
        assertEquals(
            "Espressif",
            DeviceClassifier.extractManufacturer("ESP32", mapOf("vendor" to "Espressif"))
        )

        assertEquals("ASUS", DeviceClassifier.extractManufacturer("ASUS ROG Laptop"))
        assertEquals("Apple", DeviceClassifier.extractManufacturer("AirPods Pro"))
        assertEquals("Samsung", DeviceClassifier.extractManufacturer("Galaxy Tab S9"))
        assertEquals("Sony", DeviceClassifier.extractManufacturer("Bravia XR"))
        assertEquals("Philips Hue", DeviceClassifier.extractManufacturer("Philips Hue A19"))
        assertEquals("Bosch", DeviceClassifier.extractManufacturer("Bosch EnviroNode"))
        assertEquals("Siemens", DeviceClassifier.extractManufacturer("Siemens S7-1200"))
        assertEquals("Generic / Unknown", DeviceClassifier.extractManufacturer("Custom BLE Tag 04"))
    }

    @Test
    fun buildTruthfulControls_neverFabricatesControlsForUnsupportedCapabilities() {
        assertTrue(DeviceClassifier.buildTruthfulControls(emptyList()).isEmpty())

        val unsupportedCaps = listOf(
            DeviceCapability("power", "Power", isSupported = false),
            DeviceCapability("volume", "Volume", isSupported = false),
            DeviceCapability("brightness", "Brightness", isSupported = false),
            DeviceCapability("remote_lock", "Remote Lock", isSupported = false)
        )
        assertTrue(DeviceClassifier.buildTruthfulControls(unsupportedCaps).isEmpty())

        val mixedCaps = listOf(
            DeviceCapability("power", "Power", isSupported = true),
            DeviceCapability("volume", "Volume", isSupported = false),
            DeviceCapability("anc", "ANC", isSupported = true),
            DeviceCapability("unknown_vendor_cap", "Custom", isSupported = true)
        )
        val controls = DeviceClassifier.buildTruthfulControls(mixedCaps)
        assertEquals(listOf("power", "anc"), controls.map { it.id })
        assertTrue(controls.all { it.isEnabled })
    }

    @Test
    fun buildTruthfulControls_mapsAllSupportedKeysWithValidBoundsAndConfirmations() {
        val allKeys = listOf(
            "power", "volume", "brightness", "mute", "file_share",
            "clipboard_sync", "remote_lock", "media_playback", "anc",
            "print_test", "telemetry_read", "modbus_read", "ping"
        )
        val caps = allKeys.map { DeviceCapability(it, it, isSupported = true) }
        val controls = DeviceClassifier.buildTruthfulControls(caps)

        assertEquals(allKeys.toSet(), controls.map { it.id }.toSet())
        controls.forEach { action ->
            assertTrue("Control label must be non-blank for ${action.id}", action.label.isNotBlank())
            if (action.actionType == ControlActionType.SLIDER) {
                assertNotNull(action.minValue)
                assertNotNull(action.maxValue)
                assertTrue("Slider min < max required for ${action.id}", action.minValue!! < action.maxValue!!)
            }
        }

        val byId = controls.associateBy { it.id }
        assertTrue(byId.getValue("remote_lock").requiresConfirmation)
        assertTrue(byId.getValue("print_test").requiresConfirmation)
        assertFalse(byId.getValue("power").requiresConfirmation)
    }
}
