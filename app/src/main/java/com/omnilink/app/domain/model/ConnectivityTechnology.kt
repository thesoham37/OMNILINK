package com.omnilink.app.domain.model

enum class ExpansionTier(val displayName: String) {
    MOBILE_NATIVE("Native Mobile"),
    ADAPTER_REQUIRED("Adapter Required"),
    GATEWAY_REQUIRED("Gateway / Bridge Required"),
    FUTURE_ECOSYSTEM("Ecosystem / Future Expansion")
}

enum class ConnectivityCategory(val displayName: String) {
    WIRELESS_LAN("Wireless LAN"),
    SHORT_RANGE("Short-Range Wireless"),
    CELLULAR("Cellular"),
    WIRED("Wired & Adapter"),
    SMART_HOME_MESH("Smart Home Mesh"),
    LPWAN_IDENTIFICATION("LPWAN & Identification")
}

enum class ConnectivityTechnology(
    val displayName: String,
    val shortName: String,
    val category: ConnectivityCategory,
    val requiresExternalHardware: Boolean,
    val hardwareRequirement: String?,
    val expansionTier: ExpansionTier,
    val description: String,
    val typicalRange: String,
    val typicalSpeed: String,
    val powerProfile: String,
    val securityLevel: String
) {
    WIFI(
        displayName = "Wi-Fi",
        shortName = "Wi-Fi",
        category = ConnectivityCategory.WIRELESS_LAN,
        requiresExternalHardware = false,
        hardwareRequirement = null,
        expansionTier = ExpansionTier.MOBILE_NATIVE,
        description = "High-bandwidth local area wireless networking (802.11ax/ac/n).",
        typicalRange = "30–100 m",
        typicalSpeed = "Up to 2.4 Gbps",
        powerProfile = "Medium",
        securityLevel = "WPA3 / WPA2-AES"
    ),
    WIFI_DIRECT(
        displayName = "Wi-Fi Direct",
        shortName = "Wi-Fi P2P",
        category = ConnectivityCategory.WIRELESS_LAN,
        requiresExternalHardware = false,
        hardwareRequirement = null,
        expansionTier = ExpansionTier.MOBILE_NATIVE,
        description = "Peer-to-peer Wi-Fi links without an intermediary router.",
        typicalRange = "30–100 m",
        typicalSpeed = "Up to 250 Mbps",
        powerProfile = "Medium-High",
        securityLevel = "WPA2/WPA3 P2P"
    ),
    WIFI_AWARE(
        displayName = "Wi-Fi Aware (NAN)",
        shortName = "Aware",
        category = ConnectivityCategory.WIRELESS_LAN,
        requiresExternalHardware = false,
        hardwareRequirement = null,
        expansionTier = ExpansionTier.MOBILE_NATIVE,
        description = "Neighbor Awareness Networking for proximity discovery and ranging.",
        typicalRange = "10–50 m",
        typicalSpeed = "Up to 100 Mbps",
        powerProfile = "Low-Medium",
        securityLevel = "Encrypted NAN Data Path"
    ),
    BLUETOOTH_CLASSIC(
        displayName = "Bluetooth Classic",
        shortName = "BT Classic",
        category = ConnectivityCategory.SHORT_RANGE,
        requiresExternalHardware = false,
        hardwareRequirement = null,
        expansionTier = ExpansionTier.MOBILE_NATIVE,
        description = "Continuous audio streaming (A2DP) and serial profile (SPP/RFCOMM).",
        typicalRange = "10–30 m",
        typicalSpeed = "1–3 Mbps",
        powerProfile = "Medium",
        securityLevel = "Secure Simple Pairing"
    ),
    BLE(
        displayName = "Bluetooth Low Energy",
        shortName = "BLE",
        category = ConnectivityCategory.SHORT_RANGE,
        requiresExternalHardware = false,
        hardwareRequirement = null,
        expansionTier = ExpansionTier.MOBILE_NATIVE,
        description = "Ultra-low-power advertising and sensor connectivity (BLE 5.x).",
        typicalRange = "10–100 m",
        typicalSpeed = "1–2 Mbps",
        powerProfile = "Very Low",
        securityLevel = "LE Secure Connections"
    ),
    GATT(
        displayName = "Bluetooth GATT",
        shortName = "GATT",
        category = ConnectivityCategory.SHORT_RANGE,
        requiresExternalHardware = false,
        hardwareRequirement = null,
        expansionTier = ExpansionTier.MOBILE_NATIVE,
        description = "Generic Attribute Profile for structured BLE service/characteristic I/O.",
        typicalRange = "10–50 m",
        typicalSpeed = "Up to 1.4 Mbps",
        powerProfile = "Very Low",
        securityLevel = "AES-CCM Bonded"
    ),
    NFC(
        displayName = "Near Field Communication",
        shortName = "NFC",
        category = ConnectivityCategory.SHORT_RANGE,
        requiresExternalHardware = false,
        hardwareRequirement = null,
        expansionTier = ExpansionTier.MOBILE_NATIVE,
        description = "Tap-to-pair, NDEF tag reading, and secure provisioning.",
        typicalRange = "< 4 cm",
        typicalSpeed = "424 kbps",
        powerProfile = "Ultra Low",
        securityLevel = "Physical Proximity"
    ),
    UWB(
        displayName = "Ultra-Wideband",
        shortName = "UWB",
        category = ConnectivityCategory.SHORT_RANGE,
        requiresExternalHardware = false,
        hardwareRequirement = null,
        expansionTier = ExpansionTier.MOBILE_NATIVE,
        description = "Centimeter-accurate spatial ranging and directional handoff.",
        typicalRange = "10–30 m",
        typicalSpeed = "Up to 27 Mbps",
        powerProfile = "Low",
        securityLevel = "IEEE 802.15.4z STS"
    ),
    INFRARED(
        displayName = "Infrared (IR Blaster)",
        shortName = "IR",
        category = ConnectivityCategory.SHORT_RANGE,
        requiresExternalHardware = false,
        hardwareRequirement = null,
        expansionTier = ExpansionTier.MOBILE_NATIVE,
        description = "Line-of-sight optical remote control for TVs and appliances.",
        typicalRange = "5–10 m",
        typicalSpeed = "38 kHz Carrier",
        powerProfile = "Low (Burst)",
        securityLevel = "Unencrypted Line-of-Sight"
    ),
    CELLULAR_4G_5G(
        displayName = "Cellular 4G / 5G",
        shortName = "4G/5G",
        category = ConnectivityCategory.CELLULAR,
        requiresExternalHardware = false,
        hardwareRequirement = null,
        expansionTier = ExpansionTier.MOBILE_NATIVE,
        description = "Wide-area mobile broadband for remote cloud relay and monitoring.",
        typicalRange = "Global (Carrier)",
        typicalSpeed = "100 Mbps–2 Gbps",
        powerProfile = "High",
        securityLevel = "TLS 1.3 + Carrier Encryption"
    ),
    USB_C(
        displayName = "USB-C Wired",
        shortName = "USB-C",
        category = ConnectivityCategory.WIRED,
        requiresExternalHardware = false,
        hardwareRequirement = null,
        expansionTier = ExpansionTier.MOBILE_NATIVE,
        description = "Direct high-speed wired transport, tethering, and accessory link.",
        typicalRange = "1–3 m (Cable)",
        typicalSpeed = "480 Mbps–10 Gbps",
        powerProfile = "Powered / Low",
        securityLevel = "Physical Link + Auth"
    ),
    USB_OTG(
        displayName = "USB On-The-Go (Host)",
        shortName = "USB OTG",
        category = ConnectivityCategory.WIRED,
        requiresExternalHardware = false,
        hardwareRequirement = null,
        expansionTier = ExpansionTier.MOBILE_NATIVE,
        description = "Android USB Host mode for serial bridges, adapters, and peripherals.",
        typicalRange = "1–3 m (Cable)",
        typicalSpeed = "Up to 5 Gbps",
        powerProfile = "Host-Powered",
        securityLevel = "Physical Permission Prompt"
    ),
    ETHERNET_ADAPTER(
        displayName = "Ethernet (USB-C Adapter)",
        shortName = "Ethernet",
        category = ConnectivityCategory.WIRED,
        requiresExternalHardware = true,
        hardwareRequirement = "USB-C to RJ45 Gigabit Ethernet Adapter",
        expansionTier = ExpansionTier.ADAPTER_REQUIRED,
        description = "Deterministic wired LAN for industrial controllers and diagnostics.",
        typicalRange = "100 m (Cat6)",
        typicalSpeed = "1–2.5 Gbps",
        powerProfile = "Medium (Host-Powered)",
        securityLevel = "Physical + 802.1X / TLS"
    ),
    MATTER(
        displayName = "Matter Ecosystem",
        shortName = "Matter",
        category = ConnectivityCategory.SMART_HOME_MESH,
        requiresExternalHardware = true,
        hardwareRequirement = "Matter Controller or Border Router (Wi-Fi/Thread)",
        expansionTier = ExpansionTier.FUTURE_ECOSYSTEM,
        description = "Unified IP-based smart home interoperability standard over Wi-Fi/Thread.",
        typicalRange = "LAN / Mesh",
        typicalSpeed = "250 kbps–100+ Mbps",
        powerProfile = "Low",
        securityLevel = "CASE / PASE PKI"
    ),
    THREAD(
        displayName = "Thread Mesh",
        shortName = "Thread",
        category = ConnectivityCategory.SMART_HOME_MESH,
        requiresExternalHardware = true,
        hardwareRequirement = "Thread Border Router (e.g., Home Hub / OTBR)",
        expansionTier = ExpansionTier.GATEWAY_REQUIRED,
        description = "Low-power IPv6 IEEE 802.15.4 mesh networking for smart home devices.",
        typicalRange = "30–100 m (Mesh)",
        typicalSpeed = "250 kbps",
        powerProfile = "Very Low",
        securityLevel = "AES-128 DTLS"
    ),
    ZIGBEE(
        displayName = "Zigbee Mesh",
        shortName = "Zigbee",
        category = ConnectivityCategory.SMART_HOME_MESH,
        requiresExternalHardware = true,
        hardwareRequirement = "Zigbee USB Coordinator or LAN Bridge",
        expansionTier = ExpansionTier.GATEWAY_REQUIRED,
        description = "Low-power 2.4 GHz mesh for lighting, locks, and environmental sensors.",
        typicalRange = "10–100 m (Mesh)",
        typicalSpeed = "250 kbps",
        powerProfile = "Very Low",
        securityLevel = "AES-128 CCM"
    ),
    Z_WAVE(
        displayName = "Z-Wave Mesh",
        shortName = "Z-Wave",
        category = ConnectivityCategory.SMART_HOME_MESH,
        requiresExternalHardware = true,
        hardwareRequirement = "Z-Wave USB Stick or Smart Home Hub",
        expansionTier = ExpansionTier.GATEWAY_REQUIRED,
        description = "Sub-GHz smart home mesh offering interference-free wall penetration.",
        typicalRange = "30–100 m (Mesh)",
        typicalSpeed = "100 kbps",
        powerProfile = "Very Low",
        securityLevel = "S2 AES-128"
    ),
    LORAWAN(
        displayName = "LoRaWAN",
        shortName = "LoRaWAN",
        category = ConnectivityCategory.LPWAN_IDENTIFICATION,
        requiresExternalHardware = true,
        hardwareRequirement = "USB LoRa Transceiver or Network Gateway",
        expansionTier = ExpansionTier.GATEWAY_REQUIRED,
        description = "Long-range, ultra-low-power telemetry for agricultural & industrial nodes.",
        typicalRange = "2–15 km",
        typicalSpeed = "0.3–50 kbps",
        powerProfile = "Ultra Low",
        securityLevel = "AES-128 App/Net Keys"
    ),
    RFID(
        displayName = "RFID (UHF / HF)",
        shortName = "RFID",
        category = ConnectivityCategory.LPWAN_IDENTIFICATION,
        requiresExternalHardware = true,
        hardwareRequirement = "External USB/BLE UHF RFID Reader (for non-NFC tags)",
        expansionTier = ExpansionTier.ADAPTER_REQUIRED,
        description = "Asset tagging and inventory scanning beyond standard smartphone NFC.",
        typicalRange = "0.1–12 m",
        typicalSpeed = "40–640 kbps",
        powerProfile = "Reader-Powered",
        securityLevel = "Tag-Dependent"
    )
}

enum class HardwareAvailability(val displayName: String, val isOperational: Boolean) {
    AVAILABLE("Available", true),
    UNAVAILABLE("Unavailable", false),
    PERMISSION_REQUIRED("Permission Required", false),
    DISABLED("Disabled", false),
    EXTERNAL_HARDWARE_REQUIRED("Adapter Required", false),
    UNKNOWN("Unknown", false)
}

data class HardwareCheckItem(
    val technology: ConnectivityTechnology,
    val availability: HardwareAvailability,
    val detail: String,
    val permissionName: String? = null,
    val canToggleInApp: Boolean = false
)
