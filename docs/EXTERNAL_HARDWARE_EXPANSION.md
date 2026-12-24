# External Hardware Expansion Guide

Consumer Android smartphones do **not** contain physical radios for every home-automation, long-range, or industrial connectivity standard. OMNILINK strictly refuses to fake native radio support; instead, it classifies every non-native technology as `ADAPTER_REQUIRED`, `GATEWAY_REQUIRED`, or `FUTURE_ECOSYSTEM` and provides clean expansion paths.

---

## 1. Native Smartphone Radios vs External Hardware Required

| Technology | Status on Typical Android Phone | Required External Hardware | Connection Path to Phone |
| :--- | :--- | :--- | :--- |
| **Wi-Fi / Direct / Aware** | Native (Aware model-dependent) | None | Built-in WLAN |
| **Bluetooth Classic / BLE / GATT** | Native | None | Built-in BT radio |
| **NFC** | Native (most mid/high-end) | None (13.56 MHz tags only) | Built-in NFC coil |
| **UWB** | Flagships only (API 31+) | None if equipped; unavailable otherwise | Built-in UWB chipset |
| **Infrared (IR)** | Rare (select OEMs) | USB-C IR blaster dongle if no built-in LED | USB OTG (optional) |
| **Cellular 4G/5G** | Native (phones) | None (Wi-Fi tablets need hotspot/modem) | Built-in modem |
| **USB-C / USB OTG** | Native (most phones) | Passive OTG cable/hub for host peripherals | Physical port |
| **Ethernet Adapters** | **Adapter Required** | USB-C / OTG to RJ45 Ethernet adapter (ASIX/Realtek) | USB OTG → `TRANSPORT_ETHERNET` |
| **Matter** | **Ecosystem / Multi-Transport** | Wi-Fi works directly via controller SDK; Thread devices require a **Thread Border Router** | LAN (`_matter._tcp.`) |
| **Thread** | **Gateway Required** | **Thread Border Router** (e.g., OTBR / HomePod / Echo / Nest Hub / USB RCP) | Wi-Fi/Ethernet bridge |
| **Zigbee** | **Gateway Required** | Zigbee 3.0 USB coordinator (e.g., CC2652 / EFR32) or LAN Zigbee hub | USB OTG serial or LAN API/MQTT |
| **Z-Wave** | **Gateway Required** | Region-matched Z-Wave USB stick (700/800 series) or LAN hub | USB OTG serial or LAN API/MQTT |
| **LoRaWAN** | **Gateway Required** | Region-matched LoRaWAN gateway or USB concentrator/serial dongle | LAN/MQTT bridge or USB OTG |
| **Modbus (RTU / TCP)** | **Adapter Required** (RTU) / LAN (TCP) | USB-to-RS485 converter (Modbus RTU) or Ethernet/Wi-Fi gateway (Modbus TCP) | USB OTG serial or LAN port 502 |
| **RFID (UHF / Industrial HF)** | **Adapter Required** | External UHF EPC Gen2 reader or industrial HF reader | USB OTG / BLE / LAN |

---

## 2. Expansion Topologies

```mermaid
flowchart LR
    Phone["OMNILINK Phone"]

    subgraph DirectUSB["Topology A: Direct USB OTG Attachment"]
        ETH["USB-C RJ45 Adapter\n(Ethernet / Modbus TCP)"]
        RS485["USB-to-RS485 Adapter\n(Modbus RTU)"]
        ZSTICK["USB Coordinator Stick\n(Zigbee / Z-Wave / Thread RCP)"]
        URFID["USB UHF RFID Reader"]
        UIR["USB-C IR Blaster"]
    end

    subgraph BridgeLAN["Topology B: Local Bridge / Gateway (Recommended for Home & Fleet)"]
        HUB["Smart Home Hub / Matter Bridge\n(Zigbee / Z-Wave / Thread Border Router)"]
        LGW["LoRaWAN Gateway\n(ChirpStack / Private Broker)"]
        MGW["Ethernet-to-RS485 Gateway\n(Modbus TCP)"]
    end

    Phone -->|"USB OTG Host\n(UsbHostDiscoveryProvider)"| DirectUSB
    Phone -->|"Encrypted Wi-Fi / LAN\n(HTTPS / MQTTS / WSS / mDNS)"| BridgeLAN
```

> **Engineering Recommendation:** For permanent deployments (homes, labs, factories), **Topology B (LAN Bridge / Gateway)** is strongly preferred over USB OTG because it preserves phone mobility, avoids draining the smartphone battery via USB bus power, and keeps mesh coordinators online 24/7.

---

## 3. USB OTG Class Filtering (`usb_device_filter.xml`)

OMNILINK registers `android.hardware.usb.action.USB_DEVICE_ATTACHED` in `AndroidManifest.xml` referencing `app/src/main/res/xml/usb_device_filter.xml`, which matches common USB device classes:

| USB Class Code | Name | Typical OMNILINK Expansion Device |
| :-: | :--- | :--- |
| `1` | Audio | USB microphones, DACs, conferencing audio |
| `2` | Communications / CDC | Serial adapters, Zigbee/Z-Wave coordinators, LoRa dongles, RS-485 bridges |
| `3` | HID | Keyboard-wedge RFID/barcode scanners, hardware remotes |
| `8` | Mass Storage | Flash drives, cameras in storage mode |
| `255` | Vendor Specific | Proprietary Ethernet/serial chips (e.g., FTDI, CP210x, CH340), SDRs, custom lab tools |

When attached, `UsbHostDiscoveryProvider` inspects `UsbManager.deviceList` safely (no crashes if USB host is unsupported or user declines the USB permission dialog).

---

## 4. Software Architecture (`ExpansionProviders.kt`)

In v1.0.0, `ExpansionProviders` supplies truthful descriptor entries for every adapter/gateway-dependent technology, including:
- `expansionTier` (`ADAPTER_REQUIRED`, `GATEWAY_REQUIRED`, `FUTURE_ECOSYSTEM`)
- `hardwareRequirement` (exact accessory needed)
- Compatible bridging protocols (e.g., MQTT over TLS, HTTPS REST, mDNS `_matter._tcp.`)
- `HardwareAvailability.EXTERNAL_HARDWARE_REQUIRED` status on the **Hardware Capability Checker** screen

### Future Driver Roadmap (Phase 4)
1. **USB Serial Layer:** Optional module wrapping CDC-ACM / FTDI / CP210x / CH340 drivers with signed protocol profiles for Modbus RTU, Zigbee EZSP/ZNP, and Z-Wave Serial API.
2. **Thread & Matter Commissioning:** Integration with Google Play Services Home/Matter APIs or OpenThread Border Router REST/mDNS endpoints.
3. **MQTT-over-TLS Bridge Client:** Connects directly to user-owned Zigbee2MQTT, Z-Wave JS UI, or ChirpStack LoRaWAN brokers using pinned TLS certificates.

---

## 5. Hardware Selection & Regulatory Safety Notes

- **Regional Sub-GHz Compliance:** **Z-Wave** and **LoRaWAN** operate in region-specific ISM bands (e.g., IN865–867 MHz in India, EU868 in Europe, US915 in North America). Always purchase FCC/CE/WPC-certified hardware matched to your regulatory region.
- **Power Draw & Thermal Safety:** Passive USB OTG hubs powering Ethernet adapters, UHF RFID readers, or radio sticks can drain phone batteries rapidly. Use a **powered USB-C PD hub** for prolonged bench or field sessions.
- **Industrial Isolation (Modbus RS-485):** Always use **galvanically isolated** USB-to-RS485 converters when attaching a consumer smartphone to industrial PLCs or electrical panels to avoid ground loops and hardware damage.
- **No Unlicensed Jamming or Unauthorized Access:** OMNILINK is designed strictly for devices and networks owned or explicitly authorised by the user.
