package com.omnilink.app

import com.omnilink.app.domain.engine.ProtocolRegistry
import com.omnilink.app.domain.model.CommunicationProtocol
import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.ProtocolLayer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProtocolRegistryTest {

    @Test
    fun registry_strictlySeparatesFourteenProtocolsFromNineteenPhysicalTechnologies() {
        assertEquals(14, ProtocolRegistry.allProtocols.size)
        assertEquals(19, ProtocolRegistry.allTechnologies.size)

        val protocolNames = ProtocolRegistry.allProtocols.map { it.name }.toSet()
        val techNames = ProtocolRegistry.allTechnologies.map { it.name }.toSet()
        assertTrue("Protocols and physical technologies must not share enum names", protocolNames.intersect(techNames).isEmpty())
    }

    @Test
    fun everyProtocol_hasValidCompatibleTransportsAndConsistentInverseMappings() {
        val validTechs = ConnectivityTechnology.entries.toSet()

        ProtocolRegistry.allProtocols.forEach { protocol ->
            val transports = ProtocolRegistry.transportsForProtocol(protocol)
            assertTrue("${protocol.name} must declare at least one compatible transport", transports.isNotEmpty())
            assertTrue(transports.all { it in validTechs })
            transports.forEach { tech ->
                assertTrue(ProtocolRegistry.isCompatible(tech, protocol))
                assertTrue(protocol in ProtocolRegistry.protocolsForTransport(tech))
            }
        }

        val matrix = ProtocolRegistry.transportProtocolMatrix()
        assertEquals(19, matrix.size)
        ConnectivityTechnology.entries.forEach { tech ->
            assertEquals(ProtocolRegistry.protocolsForTransport(tech), matrix[tech])
        }
    }

    @Test
    fun isCompatible_distinguishesValidAndInvalidPairs() {
        assertTrue(ProtocolRegistry.isCompatible(ConnectivityTechnology.WIFI, CommunicationProtocol.HTTPS))
        assertTrue(ProtocolRegistry.isCompatible(ConnectivityTechnology.WIFI, CommunicationProtocol.WEBSOCKET))
        assertTrue(ProtocolRegistry.isCompatible(ConnectivityTechnology.ETHERNET_ADAPTER, CommunicationProtocol.MODBUS))
        assertTrue(ProtocolRegistry.isCompatible(ConnectivityTechnology.THREAD, CommunicationProtocol.COAP))
        assertTrue(ProtocolRegistry.isCompatible(ConnectivityTechnology.BLE, CommunicationProtocol.MANUFACTURER_API))

        assertFalse(ProtocolRegistry.isCompatible(ConnectivityTechnology.NFC, CommunicationProtocol.MODBUS))
        assertFalse(ProtocolRegistry.isCompatible(ConnectivityTechnology.INFRARED, CommunicationProtocol.HTTPS))
        assertFalse(ProtocolRegistry.isCompatible(ConnectivityTechnology.BLE, CommunicationProtocol.DLNA))
    }

    @Test
    fun protocolsByLayer_coversAllLayersAndSumsToFourteen() {
        val total = ProtocolLayer.entries.sumOf { layer ->
            val items = ProtocolRegistry.protocolsByLayer(layer)
            assertTrue("Expected protocols in layer $layer", items.isNotEmpty())
            items.size
        }
        assertEquals(14, total)
    }

    @Test
    fun findByUriScheme_normalizesCaseAndPunctuation() {
        assertEquals(listOf(CommunicationProtocol.HTTPS, CommunicationProtocol.MANUFACTURER_API), ProtocolRegistry.findByUriScheme("HTTPS://"))
        assertEquals(listOf(CommunicationProtocol.WEBSOCKET), ProtocolRegistry.findByUriScheme("wss:"))
        assertEquals(listOf(CommunicationProtocol.MQTT), ProtocolRegistry.findByUriScheme(" MQTTS "))
        assertEquals(listOf(CommunicationProtocol.COAP), ProtocolRegistry.findByUriScheme("coaps"))
        assertEquals(listOf(CommunicationProtocol.MODBUS), ProtocolRegistry.findByUriScheme("modbus"))
        assertEquals(listOf(CommunicationProtocol.ONVIF), ProtocolRegistry.findByUriScheme("rtsp://"))
        assertTrue(ProtocolRegistry.findByUriScheme("ftp").isEmpty())
    }

    @Test
    fun findByPort_returnsExpectedProtocols() {
        assertEquals(listOf(CommunicationProtocol.HTTPS, CommunicationProtocol.MANUFACTURER_API), ProtocolRegistry.findByPort(443))
        assertEquals(listOf(CommunicationProtocol.HTTP), ProtocolRegistry.findByPort(80))
        assertEquals(listOf(CommunicationProtocol.MQTT), ProtocolRegistry.findByPort(8883))
        assertEquals(listOf(CommunicationProtocol.WEBSOCKET), ProtocolRegistry.findByPort(8443))
        assertEquals(listOf(CommunicationProtocol.COAP), ProtocolRegistry.findByPort(5684))
        assertEquals(listOf(CommunicationProtocol.MDNS, CommunicationProtocol.DNS_SD), ProtocolRegistry.findByPort(5353))
        assertEquals(listOf(CommunicationProtocol.UPNP), ProtocolRegistry.findByPort(1900))
        assertEquals(listOf(CommunicationProtocol.DLNA), ProtocolRegistry.findByPort(8200))
        assertEquals(listOf(CommunicationProtocol.ONVIF), ProtocolRegistry.findByPort(554))
        assertEquals(listOf(CommunicationProtocol.MODBUS), ProtocolRegistry.findByPort(502))
        assertTrue(ProtocolRegistry.findByPort(12345).isEmpty())
    }

    @Test
    fun isCleartextRisk_andRecommendSecureUpgrade_behaveAccurately() {
        assertFalse(ProtocolRegistry.isCleartextRisk(CommunicationProtocol.HTTPS))
        assertFalse(ProtocolRegistry.isCleartextRisk(CommunicationProtocol.MQTT))
        assertFalse(ProtocolRegistry.isCleartextRisk(CommunicationProtocol.WEBSOCKET))
        assertFalse(ProtocolRegistry.isCleartextRisk(CommunicationProtocol.COAP))
        assertFalse(ProtocolRegistry.isCleartextRisk(CommunicationProtocol.MANUFACTURER_API))

        // Discovery protocols are exempt from cleartext risk
        assertFalse(ProtocolRegistry.isCleartextRisk(CommunicationProtocol.MDNS, strictEncryptionOnly = true))
        assertFalse(ProtocolRegistry.isCleartextRisk(CommunicationProtocol.DNS_SD, strictEncryptionOnly = true))
        assertFalse(ProtocolRegistry.isCleartextRisk(CommunicationProtocol.UPNP, strictEncryptionOnly = true))

        // HTTP is always flagged
        assertTrue(ProtocolRegistry.isCleartextRisk(CommunicationProtocol.HTTP, strictEncryptionOnly = true))
        assertTrue(ProtocolRegistry.isCleartextRisk(CommunicationProtocol.HTTP, strictEncryptionOnly = false))

        // Transport/Media/Industrial unencrypted protocols flagged in strict mode
        assertTrue(ProtocolRegistry.isCleartextRisk(CommunicationProtocol.TCP_IP, strictEncryptionOnly = true))
        assertFalse(ProtocolRegistry.isCleartextRisk(CommunicationProtocol.TCP_IP, strictEncryptionOnly = false))
        assertTrue(ProtocolRegistry.isCleartextRisk(CommunicationProtocol.MODBUS, strictEncryptionOnly = true))
        assertTrue(ProtocolRegistry.isCleartextRisk(CommunicationProtocol.ONVIF, strictEncryptionOnly = true))
        assertTrue(ProtocolRegistry.isCleartextRisk(CommunicationProtocol.DLNA, strictEncryptionOnly = true))

        assertEquals(CommunicationProtocol.HTTPS, ProtocolRegistry.recommendSecureUpgrade(CommunicationProtocol.HTTP))
        assertEquals(CommunicationProtocol.WEBSOCKET, ProtocolRegistry.recommendSecureUpgrade(CommunicationProtocol.TCP_IP))
        assertEquals(CommunicationProtocol.COAP, ProtocolRegistry.recommendSecureUpgrade(CommunicationProtocol.UDP))
        assertNull(ProtocolRegistry.recommendSecureUpgrade(CommunicationProtocol.HTTPS))
        assertNull(ProtocolRegistry.recommendSecureUpgrade(CommunicationProtocol.MQTT))
    }
}
