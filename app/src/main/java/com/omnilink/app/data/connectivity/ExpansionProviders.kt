package com.omnilink.app.data.connectivity

import com.omnilink.app.domain.model.CommunicationProtocol
import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.ExpansionProviderDescriptor
import com.omnilink.app.domain.model.HardwareAvailability

/**
 * Provides honest metadata and expansion descriptors for technologies requiring
 * external adapters, gateways, border routers, or specialized smartphone hardware.
 */
object ExpansionProviders {

    fun allDescriptors(
        hardwareStatus: Map<ConnectivityTechnology, HardwareAvailability> = emptyMap()
    ): List<ExpansionProviderDescriptor> = listOf(
        ExpansionProviderDescriptor(
            technology = ConnectivityTechnology.ETHERNET_ADAPTER,
            protocolStack = listOf(CommunicationProtocol.TCP_IP, CommunicationProtocol.HTTPS, CommunicationProtocol.MODBUS, CommunicationProtocol.ONVIF),
            integrationPattern = "USB-C to RJ45 network interface managed natively by Android ConnectivityManager.",
            hardwareExamples = listOf("Anker PowerExpand USB-C Ethernet", "TP-Link UE300C Gigabit Adapter"),
            setupSteps = listOf(
                "Plug a USB-C to RJ45 Gigabit adapter into your phone.",
                "Connect an Ethernet patch cable to your LAN switch or industrial PLC.",
                "Re-run Hardware Capability Check to confirm active Ethernet transport."
            ),
            isAdapterDetected = hardwareStatus[ConnectivityTechnology.ETHERNET_ADAPTER] == HardwareAvailability.AVAILABLE
        ),
        ExpansionProviderDescriptor(
            technology = ConnectivityTechnology.MATTER,
            protocolStack = listOf(CommunicationProtocol.DNS_SD, CommunicationProtocol.COAP, CommunicationProtocol.MANUFACTURER_API),
            integrationPattern = "Commissioned via local LAN/Wi-Fi or Thread Border Router using CASE/PASE PKI.",
            hardwareExamples = listOf("Google Nest Hub (2nd Gen)", "Apple HomePod mini", "Home Assistant Yellow"),
            setupSteps = listOf(
                "Ensure your Matter controller or bridge is on the same Wi-Fi network.",
                "Enable DNS-SD scanning (_matter._tcp.) in Device Discovery.",
                "Import verified Matter nodes into My Devices."
            ),
            isAdapterDetected = false
        ),
        ExpansionProviderDescriptor(
            technology = ConnectivityTechnology.THREAD,
            protocolStack = listOf(CommunicationProtocol.UDP, CommunicationProtocol.COAP, CommunicationProtocol.MDNS),
            integrationPattern = "IPv6 802.15.4 mesh accessed through a Thread Border Router over Wi-Fi/Ethernet.",
            hardwareExamples = listOf("OpenThread Border Router (OTBR)", "Nordic nRF52840 Dongle"),
            setupSteps = listOf(
                "Power on a Thread Border Router connected to your local subnet.",
                "Pair Thread end-devices via Matter commissioning.",
                "Monitor reachability from OMNILINK over local IPv6."
            ),
            isAdapterDetected = false
        ),
        ExpansionProviderDescriptor(
            technology = ConnectivityTechnology.ZIGBEE,
            protocolStack = listOf(CommunicationProtocol.MQTT, CommunicationProtocol.HTTPS, CommunicationProtocol.MANUFACTURER_API),
            integrationPattern = "Bridge-assisted integration via USB coordinator or Zigbee2MQTT LAN gateway.",
            hardwareExamples = listOf("SONOFF Zigbee 3.0 USB Dongle Plus", "Philips Hue Bridge", "Aqara Hub M3"),
            setupSteps = listOf(
                "Connect a Zigbee USB coordinator (via OTG) or LAN bridge.",
                "Expose devices through local encrypted MQTT (TLS 8883) or HTTPS API.",
                "Link endpoints in OMNILINK Connections."
            ),
            isAdapterDetected = false
        ),
        ExpansionProviderDescriptor(
            technology = ConnectivityTechnology.Z_WAVE,
            protocolStack = listOf(CommunicationProtocol.MQTT, CommunicationProtocol.HTTPS, CommunicationProtocol.MANUFACTURER_API),
            integrationPattern = "Sub-GHz smart home mesh proxied through a Z-Wave JS hub or USB stick.",
            hardwareExamples = listOf("Aeotec Z-Stick 7", "Zooz 800 Series USB Stick"),
            setupSteps = listOf(
                "Connect your Z-Wave controller to a local hub or powered OTG hub.",
                "Authenticate via TLS MQTT or REST webhook.",
                "Authorize devices in Security Centre before enabling controls."
            ),
            isAdapterDetected = false
        ),
        ExpansionProviderDescriptor(
            technology = ConnectivityTechnology.LORAWAN,
            protocolStack = listOf(CommunicationProtocol.MQTT, CommunicationProtocol.COAP),
            integrationPattern = "Wide-area telemetry ingested from a LoRaWAN Network Server or USB transceiver.",
            hardwareExamples = listOf("RAKwireless WisGate Edge", "ChirpStack / TTN Gateway"),
            setupSteps = listOf(
                "Register LoRaWAN end-nodes with your gateway network server.",
                "Configure TLS MQTT subscription endpoint for sensor uplinks.",
                "Track live telemetry readings in Monitoring."
            ),
            isAdapterDetected = false
        ),
        ExpansionProviderDescriptor(
            technology = ConnectivityTechnology.RFID,
            protocolStack = listOf(CommunicationProtocol.MANUFACTURER_API, CommunicationProtocol.WEBSOCKET),
            integrationPattern = "External UHF/HF reader paired via BLE or USB-C serial bridge (beyond native NFC).",
            hardwareExamples = listOf("Zebra RFD40 UHF Sled", "Chainway R6 BLE RFID Reader"),
            setupSteps = listOf(
                "Pair the external RFID reader over Bluetooth or attach via USB OTG.",
                "Grant Bluetooth/USB permission when prompted.",
                "Stream EPC tag reads directly into OMNILINK inventory."
            ),
            isAdapterDetected = false
        ),
        ExpansionProviderDescriptor(
            technology = ConnectivityTechnology.UWB,
            protocolStack = listOf(CommunicationProtocol.MANUFACTURER_API),
            integrationPattern = "Android 12+ Jetpack UWB ranging API for supported flagship handsets.",
            hardwareExamples = listOf("Pixel Pro Series", "Galaxy S Ultra Series", "UWB Smart Tags"),
            setupSteps = listOf(
                "Verify UWB chipset support in Hardware Capability Checker.",
                "Grant UWB_RANGING permission.",
                "Initiate secure STS ranging sessions with compatible peers."
            ),
            isAdapterDetected = hardwareStatus[ConnectivityTechnology.UWB] == HardwareAvailability.AVAILABLE
        ),
        ExpansionProviderDescriptor(
            technology = ConnectivityTechnology.INFRARED,
            protocolStack = listOf(CommunicationProtocol.MANUFACTURER_API),
            integrationPattern = "Built-in ConsumerIrManager emitter or external USB-C/Wi-Fi IR blaster.",
            hardwareExamples = listOf("Built-in phone IR blaster", "BroadLink RM4 mini"),
            setupSteps = listOf(
                "Check built-in IR blaster availability in Hardware Capability Checker.",
                "For phones without IR, configure a Wi-Fi IR bridge.",
                "Assign verified appliance codes before transmitting."
            ),
            isAdapterDetected = hardwareStatus[ConnectivityTechnology.INFRARED] == HardwareAvailability.AVAILABLE
        )
    )
}
