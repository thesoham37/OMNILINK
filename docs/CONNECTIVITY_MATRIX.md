# Connectivity Matrix: 19 Physical Technologies vs 14 Protocols

A foundational rule of OMNILINK is **strict architectural separation** between:

- **Physical Connectivity Technologies (19)** — The radio, optical, wired, or mesh link layer (`ConnectivityTechnology`) that physically carries bits between devices.
- **Communication Protocols (14)** — The transport, discovery, messaging, media, or industrial software protocols (`CommunicationProtocol`) that run *on top of* those physical links.

> **Why this matters:** Users and naive apps often list "MQTT", "Wi-Fi", "UPnP", and "Zigbee" in the same dropdown. Mixing layers breaks hardware capability checks, causes invalid recommendations, and obscures security risks (e.g., cleartext HTTP over encrypted WPA3 Wi-Fi).

---

## 1. Layered Relationship Diagram

```mermaid
flowchart TB
    subgraph APP["Application / Discovery / Media / Industrial Protocols (12)"]
        HTTP["HTTP"]
        HTTPS["HTTPS"]
        MQTT["MQTT"]
        WS["WebSocket"]
        COAP["CoAP"]
        MDNS["mDNS"]
        DNSSD["DNS-SD"]
        UPNP["UPnP"]
        DLNA["DLNA"]
        ONVIF["ONVIF"]
        MODBUS["Modbus"]
        MAPI["Manufacturer APIs"]
    end

    subgraph TR["Network / Transport Protocols (2)"]
        TCP["TCP/IP"]
        UDP["UDP"]
    end

    subgraph PHY_NATIVE["Physical Technologies — Native Smartphone (12)"]
        WIFI["Wi-Fi"]
        WFD["Wi-Fi Direct"]
        WFA["Wi-Fi Aware"]
        BTC["Bluetooth Classic"]
        BLE["BLE"]
        GATT["GATT"]
        NFC["NFC"]
        UWB["UWB"]
        IR["Infrared"]
        CELL["Cellular 4G/5G"]
        USBC["USB-C"]
        USBOTG["USB OTG"]
    end

    subgraph PHY_EXT["Physical Technologies — Adapter / Gateway / Ecosystem (7)"]
        ETH["Ethernet Adapters"]
        MATTER["Matter (multi-transport)"]
        THREAD["Thread (Border Router)"]
        ZIGBEE["Zigbee (Coordinator/Hub)"]
        ZWAVE["Z-Wave (Controller/Hub)"]
        LORA["LoRaWAN (Gateway)"]
        RFID["RFID (External Reader)"]
    end

    HTTPS & HTTP & MQTT & WS & ONVIF & MODBUS & MAPI --> TCP
    COAP & MDNS & DNSSD & UPNP & DLNA --> UDP
    TCP & UDP --> WIFI & WFD & CELL & ETH & THREAD & MATTER
    GATT --> BLE
    HTTP & HTTPS & MAPI -.->|"Bridged via hub/gateway"| ZIGBEE & ZWAVE & LORA & RFID & MODBUS
    USBC & USBOTG -.->|"Serial/CDC/Host driver"| ETH & ZIGBEE & ZWAVE & MODBUS & RFID
```

---

## 2. The 19 Physical Connectivity Technologies

| # | Enum / Name | Expansion Tier | Native on Android? | Android API / Feature Check | Hardware Requirement | Typical Range | Typical Speed | Power Profile | Baseline Security |
| :-: | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | `WIFI` — **Wi-Fi** | `MOBILE_NATIVE` | Yes | `FEATURE_WIFI`, `WifiManager` | Built-in WLAN radio | 30–100 m | 50–2,400 Mbps | Medium | WPA2 / WPA3 |
| 2 | `WIFI_DIRECT` — **Wi-Fi Direct** | `MOBILE_NATIVE` | Most devices | `FEATURE_WIFI_DIRECT`, `WifiP2pManager` | Built-in WLAN P2P support | 30–100 m | 100–500 Mbps | Medium–High | WPA2 P2P |
| 3 | `WIFI_AWARE` — **Wi-Fi Aware** | `MOBILE_NATIVE` | Select devices (API 26+) | `FEATURE_WIFI_AWARE`, `WifiAwareManager` | Hardware NAN support | 10–50 m | Low (discovery) / P2P handoff | Low–Medium | PMK / Passphrase |
| 4 | `BLUETOOTH_CLASSIC` — **Bluetooth Classic** | `MOBILE_NATIVE` | Yes | `FEATURE_BLUETOOTH`, `BluetoothManager` | Built-in BT radio | 10–30 m | 1–3 Mbps | Medium | SSP / Secure Connections |
| 5 | `BLE` — **Bluetooth Low Energy** | `MOBILE_NATIVE` | Yes | `FEATURE_BLUETOOTH_LE`, `BluetoothLeScanner` | Built-in BLE radio | 10–50 m | 0.1–2 Mbps | Very Low | LE Secure Connections |
| 6 | `GATT` — **GATT (BLE Profile)** | `MOBILE_NATIVE` | Yes (via BLE) | `BluetoothGatt`, `FEATURE_BLUETOOTH_LE` | Built-in BLE radio | 10–50 m | < 1 Mbps (attribute msgs) | Very Low | Bonded LE AES-CCM |
| 7 | `NFC` — **NFC** | `MOBILE_NATIVE` | Most mid/high-end | `FEATURE_NFC`, `NfcAdapter` | Built-in NFC coil | < 4 cm | 106–424 kbps | Negligible | Proximity / Optional Secure Element |
| 8 | `UWB` — **Ultra-Wideband** | `MOBILE_NATIVE` | Flagships only (API 31+) | `FEATURE_UWB` | Dedicated UWB chipset | 10–50 m (cm-accurate) | Short bursts / ranging | Low–Medium | IEEE 802.15.4z STS |
| 9 | `INFRARED` — **Infrared (IR)** | `MOBILE_NATIVE` | Rare (select OEMs) | `FEATURE_CONSUMER_IR`, `ConsumerIrManager` | Built-in IR LED (or USB blaster) | 3–10 m (LoS) | ~1–40 kbps | Low | None (one-way LoS) |
| 10 | `CELLULAR_4G_5G` — **Cellular 4G/5G** | `MOBILE_NATIVE` | Yes (non-tablet/Wi-Fi SKUs) | `FEATURE_TELEPHONY`, `TelephonyManager` | Modem + SIM/eSIM | km-scale | 10–1,000+ Mbps | Medium–High | Carrier AKA / AES |
| 11 | `USB_C` — **USB-C** | `MOBILE_NATIVE` | Modern phones | `UsbManager` | Physical USB-C port | 0.5–3 m (wired) | 480 Mbps–10 Gbps | Powered / Host | Physical access |
| 12 | `USB_OTG` — **USB OTG (Host Mode)** | `MOBILE_NATIVE` | Most phones | `FEATURE_USB_HOST`, `UsbManager` | OTG-capable controller + cable | 0.5–3 m (wired) | 12–480+ Mbps | Drains phone battery | Physical access |
| 13 | `ETHERNET_ADAPTER` — **Ethernet Adapters** | `ADAPTER_REQUIRED` | No (needs dongle) | `ConnectivityManager` (`TRANSPORT_ETHERNET`) | USB-C/OTG to RJ45 adapter | 100 m (Cat5e/6) | 100–2,500 Mbps | Low–Medium | Physical + 802.1X/TLS |
| 14 | `MATTER` — **Matter** | `FUTURE_ECOSYSTEM` | Bridged / OS SDK | `_matter._tcp.` mDNS probe | Wi-Fi/Ethernet + Thread Border Router for Thread devices | LAN / Mesh | Low–Medium | Low | Mandatory CASE/PASE AES-CCM |
| 15 | `THREAD` — **Thread** | `GATEWAY_REQUIRED` | Rare (native radio rare) | External border router required | Thread Border Router (802.15.4) | 10–30 m/hop (mesh) | 250 kbps | Very Low | Mandatory AES-128 |
| 16 | `ZIGBEE` — **Zigbee** | `GATEWAY_REQUIRED` | **No** | External USB coordinator/hub required | Zigbee 3.0 coordinator / bridge | 10–30 m/hop (mesh) | 250 kbps | Very Low | AES-128 (Trust Center) |
| 17 | `Z_WAVE` — **Z-Wave** | `GATEWAY_REQUIRED` | **No** | External USB stick/hub required | Z-Wave controller (region sub-GHz) | 30–100 m/hop (mesh) | 40–100 kbps | Very Low | S2 AES-128 |
| 18 | `LORAWAN` — **LoRaWAN** | `GATEWAY_REQUIRED` | **No** | External gateway / USB transceiver | Sub-GHz LoRaWAN gateway | 2–15 km | 0.3–50 kbps | Ultra Low | AES-128 (NwkSKey/AppSKey) |
| 19 | `RFID` — **RFID (UHF/HF)** | `ADAPTER_REQUIRED` | **No** (NFC covers 13.56 MHz tags only) | External USB/BLE reader | UHF EPC Gen2 or industrial HF reader | 1–12 m (UHF) | Low | Low (reader powered) | Variable / Often unencrypted |

> **Expansion Tier Definitions:**
> - `MOBILE_NATIVE`: May exist natively inside Android smartphones (still verified at runtime; never assumed).
> - `ADAPTER_REQUIRED`: Requires a plug-in peripheral (e.g., USB-C Ethernet dongle, external UHF RFID reader).
> - `GATEWAY_REQUIRED`: Requires a bridge, coordinator, or border router on the LAN or via USB OTG.
> - `FUTURE_ECOSYSTEM`: Multi-transport ecosystem standard (Matter) whose commissioning and device control span existing physical transports (Wi-Fi, Ethernet, Thread Border Router).

---

## 3. The 14 Communication Protocols

| # | Enum / Name | Layer | Default Port | URI Scheme | Encrypted by Default? | Primary Purpose | Compatible Physical Transports |
| :-: | :--- | :--- | :--- | :--- | :---: | :--- | :--- |
| 1 | `TCP_IP` — **TCP/IP** | `TRANSPORT` | — | `tcp://` | No (needs TLS) | Reliable ordered byte-stream transport | Wi-Fi, Wi-Fi Direct, Cellular, Ethernet Adapter, Matter, Thread |
| 2 | `UDP` — **UDP** | `TRANSPORT` | — | `udp://` | No (needs DTLS) | Low-overhead datagrams, multicast discovery, streaming | Wi-Fi, Wi-Fi Direct, Cellular, Ethernet Adapter, Thread |
| 3 | `HTTP` — **HTTP** | `APPLICATION` | `80` | `http://` | **No** (Cleartext risk) | Legacy LAN device APIs & web UIs | Wi-Fi, Wi-Fi Direct, Cellular, Ethernet Adapter |
| 4 | `HTTPS` — **HTTPS** | `APPLICATION` | `443` | `https://` | **Yes** (TLS 1.2/1.3) | Encrypted REST APIs, telemetry, secure web control | Wi-Fi, Wi-Fi Direct, Cellular, Ethernet Adapter, Matter |
| 5 | `MQTT` — **MQTT** | `APPLICATION` | `1883` (`8883` TLS) | `mqtt://` / `mqtts://` | **No** on 1883 | Lightweight pub/sub telemetry for IoT & bridges | Wi-Fi, Cellular, Ethernet Adapter, (bridged: Zigbee, Z-Wave, LoRaWAN) |
| 6 | `WEBSOCKET` — **WebSocket** | `APPLICATION` | `80` / `443` | `ws://` / `wss://` | **No** on `ws://` (`wss://` yes) | Full-duplex real-time events, desktop sync & control | Wi-Fi, Wi-Fi Direct, Cellular, Ethernet Adapter |
| 7 | `COAP` — **CoAP** | `APPLICATION` | `5683` (`5684` DTLS) | `coap://` / `coaps://` | **No** on 5683 | RESTful UDP protocol for constrained sensors & Thread/Matter | Wi-Fi, Thread, Matter, Ethernet Adapter |
| 8 | `MDNS` — **mDNS** | `DISCOVERY` | `5353` (UDP) | — | No | Zero-conf multicast hostname resolution (`.local`) | Wi-Fi, Ethernet Adapter, Thread, Matter |
| 9 | `DNS_SD` — **DNS-SD** | `DISCOVERY` | `5353` (UDP) | — | No | Service instance discovery (`_omnilink._tcp.`, `_ipp._tcp.`, `_matter._tcp.`) | Wi-Fi, Ethernet Adapter, Thread, Matter |
| 10 | `UPNP` — **UPnP** | `DISCOVERY` | `1900` (SSDP) | `http://` | **No** (Cleartext risk) | Legacy LAN device description & control (routers/TVs) | Wi-Fi, Ethernet Adapter |
| 11 | `DLNA` — **DLNA** | `MEDIA` | `1900` / dynamic | `http://` | **No** | Local media casting & server playback (TVs, speakers) | Wi-Fi, Ethernet Adapter |
| 12 | `ONVIF` — **ONVIF** | `MEDIA` | `80` / `443` / `554` | `rtsp://` / `https://` | **No** (depends on profile) | IP camera discovery, PTZ, and video stream negotiation | Wi-Fi, Ethernet Adapter |
| 13 | `MODBUS` — **Modbus** | `INDUSTRIAL` | `502` (TCP) / Serial | `modbus://` | **No** | Industrial PLC/sensor register read/write (TCP or RTU over RS-485) | Ethernet Adapter, Wi-Fi, USB OTG (RS-485 adapter) |
| 14 | `MANUFACTURER_API` — **Manufacturer APIs** | `APPLICATION` | Varies (typ. `443`) | `https://` | Depends on vendor | Vendor-specific SDK/REST interfaces (TVs, hubs, printers, lighting) | Wi-Fi, Cellular, Ethernet Adapter, BLE/GATT |

---

## 4. Compatibility Quick Matrix (Native Discovery Coverage in v1.0.0)

| Discovery Mechanism | Physical Technology | Protocols Probed | Android Provider Class |
| :--- | :--- | :--- | :--- |
| **mDNS / DNS-SD Scan** | `WIFI`, `ETHERNET_ADAPTER` | `MDNS`, `DNS_SD` (`_http._tcp.`, `_ipp._tcp.`, `_googlecast._tcp.`, `_omnilink._tcp.`, `_matter._tcp.`) | `WifiServiceDiscoveryProvider` (`NsdManager`) |
| **Bluetooth / BLE Scan** | `BLUETOOTH_CLASSIC`, `BLE`, `GATT` | Advertising / GATT service hints | `BluetoothDiscoveryProvider` |
| **USB Host Enumeration** | `USB_C`, `USB_OTG` | USB class codes (Mass Storage, CDC, HID, Audio, Vendor) | `UsbHostDiscoveryProvider` (`UsbManager`) |
| **NFC Tap Discovery** | `NFC` | NDEF MIME `application/vnd.omnilink.pair`, `NfcA`, `IsoDep`, `MifareClassic` | `NfcDiscoveryProvider` (`NfcAdapter`) |
| **Expansion Descriptors** | `ETHERNET_ADAPTER`, `MATTER`, `THREAD`, `ZIGBEE`, `Z_WAVE`, `LORAWAN`, `RFID`, `INFRARED`, `UWB` | Metadata, adapter prerequisites, bridge mapping | `ExpansionProviders` |

---

## 5. `ConnectionIntelligenceEngine` Scoring Factors

When multiple valid `ConnectionMethod` options exist for a device, `ConnectionIntelligenceEngine` computes a deterministic composite score using:

1. **Hardware Availability:** Unavailable or permission-blocked radios are penalised/excluded from primary recommendation.
2. **Encryption Posture:** Encrypted protocols (`HTTPS`, `WSS`, `MQTTS`, Matter) receive a positive bonus; cleartext protocols are flagged and deprioritised—or blocked entirely when `strictEncryptionOnly` is enabled.
3. **Reliability & Stability:** Wired (`ETHERNET_ADAPTER`, `USB_OTG`) and strong Wi-Fi score above marginal BLE/cellular links.
4. **Bandwidth & Latency:** High-throughput / low-latency links are preferred for desktop sync, cameras, and media casting.
5. **Power Profile:** Low-power links (`BLE`/`GATT`) receive preference for battery-constrained sensors and when `lowBatteryThrottle` is active.
6. **Recovery Policy:** Reconnect attempts use bounded exponential backoff via `computeBackoffMs(attempt)` to avoid saturating radios or draining battery.
