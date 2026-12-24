# System Architecture

OMNILINK is designed as a **layered universal connectivity ecosystem** with the Android smartphone acting as the central control plane. Because no consumer smartphone contains radios for every consumer, smart-home, and industrial standard, the architecture cleanly isolates **native mobile radios**, **external adapters/gateways**, **network protocols**, and **companion platforms**.

---

## 1. High-Level Ecosystem Topology

```mermaid
flowchart TB
    subgraph PHONE["OMNILINK Android Hub (com.omnilink.app)"]
        UI["Jetpack Compose UI (12 Screens)"]
        ENG["Domain Engines\n(Intelligence, Registry, Classifier)"]
        SEC["Security Plane\n(Keystore AES-256-GCM, SHA-256, Auditor)"]
        DB["Local Persistence\n(Room v1 + DataStore)"]
        CONN["Connectivity Orchestrator\n(ConnectionManagerImpl)"]
    end

    subgraph NATIVE["Native Smartphone Hardware Layer"]
        WIFI["Wi-Fi / Wi-Fi Direct / Aware"]
        BT["Bluetooth Classic / BLE / GATT"]
        NFC["NFC Reader / Writer"]
        UWB["UWB Ranging (API 31+, HW dependent)"]
        IR["Consumer IR Blaster (HW dependent)"]
        CELL["Cellular 4G / 5G"]
        USB["USB-C / USB OTG Host"]
    end

    subgraph EXPANSION["External Hardware & Gateway Layer"]
        ETH["USB-C Ethernet Adapter"]
        TBR["Thread Border Router / Matter Bridge"]
        ZIG["Zigbee Coordinator (USB/Hub)"]
        ZW["Z-Wave Controller (USB/Hub)"]
        LORA["LoRaWAN Gateway"]
        MOD["RS-485 / Ethernet Modbus Adapter"]
        RFID["External UHF/HF RFID Reader"]
    end

    subgraph PEERS["Target Devices & Companions"]
        DESK["Desktop Companion\n(Windows / macOS / Linux)"]
        HOME["Smart Home & Media\n(TV, Bulb, Speaker, Matter/Thread)"]
        CAM["IP Cameras & Printers\n(ONVIF / IPP / DLNA)"]
        IND["Industrial & Field Gear\n(Sensors, PLCs, Tags)"]
    end

    UI --> ENG
    UI --> SEC
    ENG --> DB
    ENG --> CONN
    SEC --> DB
    CONN --> NATIVE
    CONN -.->|"Adapter / Bridge Required"| EXPANSION

    WIFI -->|"TCP/IP, UDP, HTTPS, WSS, mDNS, DNS-SD, UPnP, DLNA, ONVIF"| PEERS
    BT -->|"GATT / Audio / HID"| HOME
    NFC -->|"NDEF / Pairing Tap"| IND
    USB --> ETH
    USB --> ZIG
    USB --> ZW
    USB --> MOD
    USB --> RFID
    WIFI --> TBR
    WIFI --> LORA
    WIFI -->|"Encrypted LAN WebSocket + QR Pair"| DESK
    TBR --> HOME
    ZIG --> HOME
    ZW --> HOME
    LORA --> IND
    MOD --> IND
    RFID --> IND
```

---

## 2. Architectural Planes

### 2.1 User Experience & Control Plane
- Hosted in `MainActivity` with Jetpack Compose and Navigation Compose (`12` screens).
- Observes reactive `StateFlow` streams exposed by repositories and managers via `AppContainer`.
- Strictly renders hardware truth (real radio availability, permission states, `DEMO` indicators, and capability-gated controls).

### 2.2 Intelligence & Policy Plane
- **`ProtocolRegistry`**: Enforces valid mappings between the 14 communication protocols and the 19 physical connectivity technologies, plus cleartext risk classification.
- **`ConnectionIntelligenceEngine`**: Scores candidate `ConnectionMethod` options per device across reliability, bandwidth, latency, power profile, encryption status, and hardware readiness. Produces a deterministic `ConnectionRecommendation` and exponential backoff delays (`computeBackoffMs(attempt)`).
- **`DeviceClassifier`**: Maps raw Bluetooth, BLE, mDNS/NSD, USB Host, and NFC discovery metadata into one of the 13 `DeviceCategory` values and emits only truthful `DeviceControlAction` definitions.

### 2.3 Security & Trust Plane
- **`KeystoreCryptoManager`**: Generates and uses an `AES/GCM/NoPadding` 256-bit key inside `AndroidKeyStore` for protecting sensitive local material (pairing secrets/tokens).
- **`SessionSecurityManager`**: Produces SHA-256 device/session fingerprints, CSPRNG pairing codes, TTL validation, and replay/revocation enforcement.
- **`SecurityAuditor`**: Evaluates live manifest/runtime security posture (cleartext traffic policy, backup exclusion, permission scoping, encryption preference, unverified/blocked devices) and surfaces findings on the Security Centre screen.

### 2.4 Persistence Plane
- **Room v1 (`omnilink.db`)**: Structured local database with 8 relational tables, exported schema JSON, and explicit `MIGRATION_1_2` scaffold.
- **DataStore Preferences (`UserPreferencesStore`)**: Lightweight typed key-value storage for theme, onboarding flag, scan cadence, security toggles, and demo-catalog preference.
- Neither store is synced to cloud backups (`allowBackup="false"`, `backup_rules.xml`, `data_extraction_rules.xml`).

### 2.5 Connectivity Abstraction Plane
- **`ConnectivityProvider`** interface decouples discovery/monitoring implementations from orchestration.
- **Active Android Providers:**
  - `HardwareCapabilityChecker`: Real capability matrix across system services & `PackageManager` features.
  - `BluetoothDiscoveryProvider`: Bluetooth Classic/BLE discovery guarded by API-level permission checks.
  - `WifiServiceDiscoveryProvider`: `NsdManager` mDNS/DNS-SD discovery for `_http._tcp.`, `_ipp._tcp.`, `_googlecast._tcp.`, `_omnilink._tcp.`, and `_matter._tcp.`.
  - `UsbHostDiscoveryProvider`: Enumerates attached USB OTG peripherals via `UsbManager.deviceList`.
  - `NfcDiscoveryProvider`: Handles NDEF/tech-discovered NFC tags matching `nfc_tech_filter.xml`.
- **Expansion Descriptors (`ExpansionProviders`):** Explicitly documents adapter/gateway prerequisites for non-native protocols (Zigbee, Z-Wave, LoRaWAN, Thread, Matter bridge, Modbus, UHF RFID, Ethernet adapter) so the app never silently fakes hardware access.

### 2.6 Desktop Companion Plane
- Specified in detail in [DESKTOP_INTEGRATION_PLAN.md](DESKTOP_INTEGRATION_PLAN.md).
- Uses an out-of-band QR handshake (`omnilink://pair?...`) encoded with ZXing, verified by SHA-256 fingerprint and short TTL, before establishing an encrypted LAN session over mDNS (`_omnilink._tcp.`) and WebSocket/TLS.

---

## 3. End-to-End Discovery-to-Control Data Flow

```mermaid
sequenceDiagram
    actor User
    participant UI as DeviceDiscovery / DeviceDetails
    participant CM as ConnectionManagerImpl
    participant PR as Native Provider (BLE/NSD/USB/NFC)
    participant DC as DeviceClassifier
    participant IE as ConnectionIntelligenceEngine
    participant DB as Room Database

    User->>UI: Tap "Start Scan"
    UI->>CM: startUniversalScan()
    CM->>PR: Query active radios (permission-gated)
    PR-->>CM: Raw discovery event (name, addr, RSSI, serviceType)
    CM->>DC: classify(rawEvent)
    DC-->>CM: Category + manufacturer hint + capability list
    CM->>DB: Insert DiscoveryEvent into discovery_history
    DB-->>UI: Reactive Flow updates radar counts & list
    User->>UI: Save / Open Device Details
    UI->>IE: recommend(device.connectionMethods)
    IE-->>UI: Best method + alternatives + rationale + backoff policy
    UI-->>User: Render capability-gated controls only
```

---

## 4. Resilience & Failure-Handling Architecture

| Failure Mode | System Behaviour |
| :--- | :--- |
| **Missing Radio Hardware** (e.g., no IR blaster, no UWB, emulator) | `HardwareCapabilityChecker` reports `UNAVAILABLE` or `EXTERNAL_HARDWARE_REQUIRED`; provider skips cleanly without throwing. |
| **Denied Runtime Permission** | Providers catch `SecurityException` and verify permissions beforehand; checker surfaces `PERMISSION_REQUIRED` with clear remediation copy. |
| **Radio Disabled by User** | Reports `DISABLED`; Connections screen offers direct toggle/intent guidance rather than failing silently. |
| **Transient Connection Drop** | `ConnectionIntelligenceEngine.computeBackoffMs(attempt)` applies bounded exponential backoff; `connection_sessions` records `failureReason` and status. |
| **Cleartext / Unverified Peer** | `ProtocolRegistry.isCleartextRisk()` flags plaintext protocols; `SecurityAuditor` emits a warning; `strictEncryptionOnly` preference restricts selection to encrypted transports. |
| **Expired / Replayed QR Code** | `DesktopQrProtocol` + `SessionSecurityManager` reject expired TTLs or revoked session IDs and log an event to `security_events`. |

---

## 5. Why No Cloud Dependency in v1.0.0?

1. **Privacy:** Local-network and personal-area devices do not require sending MAC addresses, SSIDs, or device inventories to a third-party server.
2. **Latency & Reliability:** Direct LAN/BLE/USB communication remains functional during internet outages.
3. **Security Surface Reduction:** Removing cloud brokers eliminates remote account takeover, token leakage, and central breach blast radius.
4. **Future Extensibility:** Because repositories sit behind clean interfaces, an optional end-to-end encrypted relay or remote gateway module can be introduced in later releases without rewriting domain or UI layers.
