package com.omnilink.app.domain.model

enum class ProtocolLayer(val displayName: String) {
    TRANSPORT("Transport"),
    APPLICATION("Application"),
    DISCOVERY("Discovery"),
    MEDIA("Media"),
    INDUSTRIAL("Industrial")
}

enum class CommunicationProtocol(
    val displayName: String,
    val defaultPort: Int?,
    val uriScheme: String?,
    val isEncryptedByDefault: Boolean,
    val compatibleTransports: List<ConnectivityTechnology>,
    val purpose: String,
    val layer: ProtocolLayer
) {
    TCP_IP(
        displayName = "TCP/IP",
        defaultPort = null,
        uriScheme = "tcp",
        isEncryptedByDefault = false,
        compatibleTransports = listOf(
            ConnectivityTechnology.WIFI,
            ConnectivityTechnology.WIFI_DIRECT,
            ConnectivityTechnology.CELLULAR_4G_5G,
            ConnectivityTechnology.ETHERNET_ADAPTER,
            ConnectivityTechnology.USB_C
        ),
        purpose = "Reliable ordered byte-stream transport for device sockets and bridges.",
        layer = ProtocolLayer.TRANSPORT
    ),
    UDP(
        displayName = "UDP",
        defaultPort = null,
        uriScheme = "udp",
        isEncryptedByDefault = false,
        compatibleTransports = listOf(
            ConnectivityTechnology.WIFI,
            ConnectivityTechnology.WIFI_DIRECT,
            ConnectivityTechnology.WIFI_AWARE,
            ConnectivityTechnology.CELLULAR_4G_5G,
            ConnectivityTechnology.ETHERNET_ADAPTER,
            ConnectivityTechnology.THREAD
        ),
        purpose = "Low-latency datagram transport for discovery, telemetry, and streaming.",
        layer = ProtocolLayer.TRANSPORT
    ),
    HTTP(
        displayName = "HTTP",
        defaultPort = 80,
        uriScheme = "http",
        isEncryptedByDefault = false,
        compatibleTransports = listOf(
            ConnectivityTechnology.WIFI,
            ConnectivityTechnology.WIFI_DIRECT,
            ConnectivityTechnology.ETHERNET_ADAPTER,
            ConnectivityTechnology.USB_C
        ),
        purpose = "Legacy LAN device REST interfaces (blocked unless explicitly allowlisted).",
        layer = ProtocolLayer.APPLICATION
    ),
    HTTPS(
        displayName = "HTTPS",
        defaultPort = 443,
        uriScheme = "https",
        isEncryptedByDefault = true,
        compatibleTransports = listOf(
            ConnectivityTechnology.WIFI,
            ConnectivityTechnology.WIFI_DIRECT,
            ConnectivityTechnology.CELLULAR_4G_5G,
            ConnectivityTechnology.ETHERNET_ADAPTER,
            ConnectivityTechnology.USB_C
        ),
        purpose = "TLS-encrypted REST API communication for cloud and local controllers.",
        layer = ProtocolLayer.APPLICATION
    ),
    MQTT(
        displayName = "MQTT",
        defaultPort = 8883,
        uriScheme = "mqtts",
        isEncryptedByDefault = true,
        compatibleTransports = listOf(
            ConnectivityTechnology.WIFI,
            ConnectivityTechnology.CELLULAR_4G_5G,
            ConnectivityTechnology.ETHERNET_ADAPTER,
            ConnectivityTechnology.LORAWAN
        ),
        purpose = "Lightweight publish/subscribe messaging for IoT telemetry and automation.",
        layer = ProtocolLayer.APPLICATION
    ),
    WEBSOCKET(
        displayName = "WebSocket (WSS)",
        defaultPort = 8443,
        uriScheme = "wss",
        isEncryptedByDefault = true,
        compatibleTransports = listOf(
            ConnectivityTechnology.WIFI,
            ConnectivityTechnology.WIFI_DIRECT,
            ConnectivityTechnology.CELLULAR_4G_5G,
            ConnectivityTechnology.ETHERNET_ADAPTER,
            ConnectivityTechnology.USB_C
        ),
        purpose = "Full-duplex real-time channel for desktop companion sync and live metrics.",
        layer = ProtocolLayer.APPLICATION
    ),
    COAP(
        displayName = "CoAP",
        defaultPort = 5684,
        uriScheme = "coaps",
        isEncryptedByDefault = true,
        compatibleTransports = listOf(
            ConnectivityTechnology.WIFI,
            ConnectivityTechnology.THREAD,
            ConnectivityTechnology.MATTER,
            ConnectivityTechnology.LORAWAN
        ),
        purpose = "Constrained Application Protocol with DTLS for battery-powered IoT nodes.",
        layer = ProtocolLayer.APPLICATION
    ),
    MDNS(
        displayName = "mDNS",
        defaultPort = 5353,
        uriScheme = null,
        isEncryptedByDefault = false,
        compatibleTransports = listOf(
            ConnectivityTechnology.WIFI,
            ConnectivityTechnology.ETHERNET_ADAPTER,
            ConnectivityTechnology.THREAD
        ),
        purpose = "Zero-configuration multicast hostname resolution (.local) on local networks.",
        layer = ProtocolLayer.DISCOVERY
    ),
    DNS_SD(
        displayName = "DNS-SD",
        defaultPort = 5353,
        uriScheme = null,
        isEncryptedByDefault = false,
        compatibleTransports = listOf(
            ConnectivityTechnology.WIFI,
            ConnectivityTechnology.WIFI_AWARE,
            ConnectivityTechnology.ETHERNET_ADAPTER,
            ConnectivityTechnology.MATTER
        ),
        purpose = "Service browsing and TXT metadata discovery via Android NsdManager.",
        layer = ProtocolLayer.DISCOVERY
    ),
    UPNP(
        displayName = "UPnP",
        defaultPort = 1900,
        uriScheme = "http",
        isEncryptedByDefault = false,
        compatibleTransports = listOf(
            ConnectivityTechnology.WIFI,
            ConnectivityTechnology.ETHERNET_ADAPTER
        ),
        purpose = "Universal Plug and Play discovery for routers, TVs, and LAN peripherals.",
        layer = ProtocolLayer.DISCOVERY
    ),
    DLNA(
        displayName = "DLNA",
        defaultPort = 8200,
        uriScheme = "http",
        isEncryptedByDefault = false,
        compatibleTransports = listOf(
            ConnectivityTechnology.WIFI,
            ConnectivityTechnology.ETHERNET_ADAPTER
        ),
        purpose = "Media renderer and casting discovery for smart TVs and speakers.",
        layer = ProtocolLayer.MEDIA
    ),
    ONVIF(
        displayName = "ONVIF",
        defaultPort = 554,
        uriScheme = "rtsp",
        isEncryptedByDefault = false,
        compatibleTransports = listOf(
            ConnectivityTechnology.WIFI,
            ConnectivityTechnology.ETHERNET_ADAPTER
        ),
        purpose = "Standardized IP camera control, PTZ, and stream endpoint discovery.",
        layer = ProtocolLayer.MEDIA
    ),
    MODBUS(
        displayName = "Modbus TCP / RTU",
        defaultPort = 502,
        uriScheme = "modbus",
        isEncryptedByDefault = false,
        compatibleTransports = listOf(
            ConnectivityTechnology.ETHERNET_ADAPTER,
            ConnectivityTechnology.USB_OTG,
            ConnectivityTechnology.WIFI
        ),
        purpose = "Industrial register read/write for PLCs, meters, and RS-485 gateways.",
        layer = ProtocolLayer.INDUSTRIAL
    ),
    MANUFACTURER_API(
        displayName = "Manufacturer API",
        defaultPort = 443,
        uriScheme = "https",
        isEncryptedByDefault = true,
        compatibleTransports = listOf(
            ConnectivityTechnology.WIFI,
            ConnectivityTechnology.BLE,
            ConnectivityTechnology.GATT,
            ConnectivityTechnology.BLUETOOTH_CLASSIC,
            ConnectivityTechnology.CELLULAR_4G_5G,
            ConnectivityTechnology.USB_C,
            ConnectivityTechnology.USB_OTG,
            ConnectivityTechnology.NFC,
            ConnectivityTechnology.UWB,
            ConnectivityTechnology.INFRARED,
            ConnectivityTechnology.MATTER,
            ConnectivityTechnology.ZIGBEE,
            ConnectivityTechnology.Z_WAVE,
            ConnectivityTechnology.RFID
        ),
        purpose = "Vendor-specific authenticated SDK, GATT profile, or REST control interface.",
        layer = ProtocolLayer.APPLICATION
    )
}
