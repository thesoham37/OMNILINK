package com.omnilink.app

import com.omnilink.app.data.local.db.SeedData
import com.omnilink.app.domain.engine.ConnectionIntelligenceEngine
import com.omnilink.app.domain.engine.DeviceClassifier
import com.omnilink.app.domain.engine.ProtocolRegistry
import com.omnilink.app.domain.model.ControlActionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceDetailsControlsTest {

    private val engine = ConnectionIntelligenceEngine()

    @Test
    fun seedDemoDevices_allControlsMapToSupportedCapabilitiesWithValidBounds() {
        val devices = SeedData.demoDevices(nowMs = 1_700_000_000_000L)
        assertTrue(devices.isNotEmpty())

        devices.forEach { device ->
            val capIds = device.capabilities.filter { it.isSupported }.map { it.key }.toSet()
            val controlIds = device.controls.map { it.id }

            assertEquals(
                "Duplicate control IDs on ${device.name}",
                controlIds.size,
                controlIds.toSet().size
            )

            device.controls.forEach { control ->
                assertTrue("Blank control id on ${device.name}", control.id.isNotBlank())
                assertTrue("Blank control label on ${device.name}", control.label.isNotBlank())
                assertTrue("Blank control iconKey on ${device.name}", control.iconKey.isNotBlank())
                assertTrue(
                    "Control '${control.id}' on ${device.name} must map to a supported capability",
                    control.id in capIds
                )

                if (control.actionType == ControlActionType.SLIDER) {
                    assertNotNull("Slider '${control.id}' on ${device.name} missing minValue", control.minValue)
                    assertNotNull("Slider '${control.id}' on ${device.name} missing maxValue", control.maxValue)
                    assertTrue(
                        "Slider '${control.id}' on ${device.name} must satisfy min < max",
                        control.minValue!! < control.maxValue!!
                    )
                    val parsed = control.currentValue?.toFloatOrNull()
                    if (parsed != null) {
                        assertTrue(
                            "Slider '${control.id}' current value $parsed outside [${control.minValue}, ${control.maxValue}]",
                            parsed in control.minValue!!..control.maxValue!!
                        )
                    }
                }

                val validation = engine.validateControlCommand(
                    control = control,
                    capabilities = device.capabilities,
                    grantedPermissions = device.permissionsRequired.toSet(),
                    checkPermissions = true
                )
                assertTrue(
                    "Expected control '${control.id}' on ${device.name} to validate cleanly: ${validation.reason}",
                    validation.isAllowed
                )
            }
        }
    }

    @Test
    fun seedDemoDevices_classifierTruthfulControlsStayWithinDeclaredCapabilities() {
        SeedData.demoDevices(nowMs = 1_700_000_000_000L).forEach { device ->
            val supportedKeys = device.capabilities.filter { it.isSupported }.map { it.key }.toSet()
            val generated = DeviceClassifier.buildTruthfulControls(device.capabilities)
            generated.forEach { control ->
                assertTrue(
                    "Generated control '${control.id}' not in supported capabilities of ${device.name}",
                    control.id in supportedKeys
                )
            }
        }
    }

    @Test
    fun seedDemoDevices_allConnectionMethodsAreProtocolCompatibleAndAddressed() {
        SeedData.demoDevices(nowMs = 1_700_000_000_000L).forEach { device ->
            device.connectionMethods.forEach { method ->
                assertTrue("Address must be non-blank on ${device.name}", method.address.isNotBlank())
                assertTrue(
                    "Method ${method.technology}+${method.protocol} on ${device.name} must be compatible",
                    ProtocolRegistry.isCompatible(method.technology, method.protocol)
                )
            }
        }
    }
}
