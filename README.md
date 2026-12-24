# OMNILINK — Universal Connectivity Ecosystem

> **"One Phone. All Connections. One Universal Ecosystem."**

OMNILINK is an Android-first universal connectivity hub engineered to unify discovery, intelligent connection selection, monitoring, security auditing, and capability-gated control across consumer, mobile, smart-home, desktop, and industrial devices.

![OMNILINK Reference Board](docs/assets/omnilink_reference_board.png)

---

## Core Design Principles

1. **Strict Separation of Transports and Protocols** — OMNILINK explicitly models **19 physical connectivity technologies** separately from **14 communication protocols**, preventing the common architectural confusion between hardware radios (e.g., Wi-Fi, BLE, Zigbee) and software protocols (e.g., MQTT, WebSocket, ONVIF, Modbus).
2. **Hardware Honesty** — Every screen reflects real Android hardware queries (`PackageManager`, `WifiManager`, `BluetoothManager`, `NfcAdapter`, `UsbManager`, `ConsumerIrManager`, `TelephonyManager`, UWB feature checks). Technologies requiring external adapters, gateways, or border routers are explicitly labelled rather than fabricated as native phone radios.
3. **Capability-Gated Controls** — Device actions are generated strictly from exposed device capabilities (`DeviceCapability`). OMNILINK never presents unsupported or imaginary controls.
4. **Transparent Demo Mode** — On devices or emulators without active external radios, optional starter samples matching the reference board are clearly tagged with `isDemoSample = true` and a visible `DEMO` indicator, and can be disabled or cleared in Settings.
5. **Security & Privacy by Default** — Zero cleartext traffic (`usesCleartextTraffic="false"`), backups disabled (`allowBackup="false"`), least-privilege permissions with `neverForLocation` flags on Android 12+/13+, Android Keystore AES-256-GCM encryption, SHA-256 device fingerprints, and TTL-protected QR pairing codes.

---

## Ecosystem Scope

### 19 Physical Connectivity Technologies

| Tier | Technologies |
| :--- | :--- |
| **Mobile Native (OS/Hardware Dependent)** | Wi-Fi, Wi-Fi Direct, Wi-Fi Aware, Bluetooth Classic, BLE, GATT, NFC, UWB, Infrared (IR), Cellular (4G/5G), USB-C, USB OTG |
| **Adapter Required** | Ethernet Adapters (USB-C/OTG), RFID (external UHF/HF readers beyond built-in NFC) |
| **Gateway / Border Router Required** | Zigbee, Z-Wave, LoRaWAN, Thread (Border Router) |
| **Ecosystem / Multi-Transport** | Matter (operates over Wi-Fi, Thread, or Ethernet via controller/border router) |

See [CONNECTIVITY_MATRIX.md](docs/CONNECTIVITY_MATRIX.md) for the complete transport/protocol matrix and hardware capability table.

### 14 Communication Protocols

| Layer | Protocols |
| :--- | :--- |
| **Transport** | TCP/IP, UDP |
| **Application & Messaging** | HTTP, HTTPS, MQTT, WebSocket, CoAP, Manufacturer APIs |
| **Discovery & Service Resolution** | mDNS, DNS-SD, UPnP |
| **Media & Streaming** | DLNA, ONVIF |
| **Industrial Automation** | Modbus (TCP / RTU via adapter) |

### 13 Device Categories

`SMARTPHONE`, `LAPTOP`, `COMPUTER`, `TABLET`, `TELEVISION`, `CAMERA`, `SPEAKER`, `HEADPHONES`, `PRINTER`, `WEARABLE`, `SMART_HOME_APPLIANCE`, `SENSOR`, `INDUSTRIAL`

### 12 Application Screens

1. **Splash Screen** — Animated glowing infinity mark, launch transition, and initialisation gate.
2. **Onboarding** — Value proposition walkthrough, ecosystem pillars, and permission priming.
3. **Hardware Capability Checker** — Live diagnostics of smartphone radios, permissions, and external expansion needs.
4. **Home Dashboard** — System readiness ring, quick radio tiles, connected device strip, and 5-tab navigation.
5. **Device Discovery** — Radar scanner across BLE, Wi-Fi/NSD (mDNS), USB Host, and NFC with live categorised results.
6. **Connections** — Interactive radio & transport toggle hub (Wi-Fi, Bluetooth, NFC, Cellular, USB, Infrared, expansion info).
7. **My Devices** — Filterable inventory (`All`, `Computer`, `Audio`, `Home`, `Mobile`, `Industrial`) with status badges.
8. **Device Details** — Hardware metadata, recommended vs alternative connections, capability-gated control actions, trust state, and removal.
9. **Connection Monitoring** — Live waveform telemetry, latency/throughput/signal KPIs, session history, and connection alerts.
10. **Computer Integration** — Cross-platform desktop companion pairing via real ZXing-rendered `omnilink://pair` QR codes, fingerprint verification, and feature toggles.
11. **Settings** — Theme mode (`DARK`, `LIGHT`, `SYSTEM`), profile, auto-reconnect, strict encryption, demo catalog toggle, data management, and about.
12. **Security Centre** — Live security posture audit, Keystore encryption status, trusted devices, permissions review, and security event log.

---

## Technology Stack

| Component | Technology / Version |
| :--- | :--- |
| **Package** | `com.omnilink.app` (`versionName = "1.0.0"`, `versionCode = 1`) |
| **Language** | Kotlin `2.0.21` (JVM target `17`) |
| **Android SDK** | `minSdk = 26` (Android 8.0), `compileSdk = 35`, `targetSdk = 35` (Android 15) |
| **Build System** | Android Gradle Plugin `8.5.2`, Gradle Version Catalog (`gradle/libs.versions.toml`), KSP `2.0.21-1.0.27` |
| **UI Framework** | Jetpack Compose (BOM `2024.10.01`), Material 3, Material Icons Extended, Compose Animation |
| **Navigation** | Navigation Compose `2.8.3` |
| **Architecture** | Clean Architecture + MVVM + UDF (`StateFlow` + Coroutines `1.9.0`), manual DI via `AppContainer` |
| **Persistence** | Room `2.6.1` (`omnilink.db`, `exportSchema = true`, KSP Kotlin codegen), DataStore Preferences `1.1.1` |
| **QR Encoding** | ZXing Core `3.5.3` |
| **Security** | Android Keystore AES-256-GCM, SHA-256 fingerprints, CSPRNG pairing codes |
| **Testing** | JUnit `4.13.2`, `kotlinx-coroutines-test` `1.9.0`, AndroidX JUnit `1.2.1`, Espresso `3.6.1`, Compose UI Test, Room Testing |

---

## Repository Structure

```text
OMNILINK/
├── build.gradle.kts                  # Root Gradle plugins (AGP, Kotlin, Compose, KSP)
├── settings.gradle.kts               # Repository configuration & :app module include
├── gradle/libs.versions.toml         # Centralised dependency version catalog
├── README.md                         # Project overview (this document)
├── docs/                             # Engineering documentation suite
│   ├── assets/
│   │   └── omnilink_reference_board.png
│   ├── PRD.md
│   ├── SYSTEM_ARCHITECTURE.md
│   ├── SOFTWARE_ARCHITECTURE.md
│   ├── CONNECTIVITY_MATRIX.md
│   ├── UI_UX_DESIGN.md
│   ├── DATABASE_SCHEMA.md
│   ├── SECURITY_DOCUMENTATION.md
│   ├── DESKTOP_INTEGRATION_PLAN.md
│   ├── EXTERNAL_HARDWARE_EXPANSION.md
│   ├── TESTING_AND_COMPATIBILITY.md
│   └── INSTALLATION_GUIDE.md
└── app/
    ├── build.gradle.kts              # App module configuration, Room KSP schema export
    ├── proguard-rules.pro            # R8/ProGuard keep rules for Room, ZXing, domain models
    ├── schemas/                      # Exported Room database schemas (v1)
    └── src/
        └── main/
            ├── AndroidManifest.xml   # Permissions, optional features, USB/NFC intent filters
            ├── res/
            │   └── xml/              # backup_rules, data_extraction_rules, nfc_tech_filter, usb_device_filter
            └── java/com/omnilink/app/
                ├── OmniLinkApplication.kt
                ├── MainActivity.kt
                ├── di/AppContainer.kt
                ├── domain/
                │   ├── model/        # ConnectivityTechnology, CommunicationProtocol, DeviceModels, UserPreferences
                │   ├── engine/       # ProtocolRegistry, ConnectionIntelligenceEngine, DeviceClassifier
                │   └── repository/   # Repository interfaces
                ├── data/
                │   ├── local/db/     # Entities, Daos, OmniLinkDatabase, SeedData
                │   ├── local/prefs/  # UserPreferencesStore (DataStore)
                │   ├── security/     # KeystoreCryptoManager, SessionSecurityManager, SecurityAuditor
                │   ├── connectivity/ # HardwareChecker, BT/Wi-Fi/USB/NFC/Expansion providers, DesktopQrProtocol
                │   └── repository/   # Repository implementations
                └── ui/
                    ├── theme/        # Color, Typography, Theme (DARK / LIGHT / SYSTEM)
                    ├── components/   # OmniComponents (reusable Compose design system)
                    └── screens/      # 12 screen implementations & navigation graph
```

---

## Quick Start

Requires **JDK 17** and **Android SDK 35**.

```bash
# Build debug APK
./gradlew assembleDebug

# Run JVM unit tests (pure Kotlin domain, protocol, classifier, QR & security logic)
./gradlew testDebugUnitTest

# Install debug build onto a connected Android device or emulator
./gradlew installDebug
```

> **Note:** Build verification status and test execution results are tracked separately after Gradle runs in the target environment. See [INSTALLATION_GUIDE.md](docs/INSTALLATION_GUIDE.md) and [TESTING_AND_COMPATIBILITY.md](docs/TESTING_AND_COMPATIBILITY.md) for full setup and hardware-dependent testing guidance.

---

## Documentation Index

| Document | Description |
| :--- | :--- |
| [docs/PRD.md](docs/PRD.md) | Product Requirements Document, personas, feature specs, and acceptance criteria |
| [docs/SYSTEM_ARCHITECTURE.md](docs/SYSTEM_ARCHITECTURE.md) | Ecosystem architecture, radio/gateway planes, and end-to-end data flows |
| [docs/SOFTWARE_ARCHITECTURE.md](docs/SOFTWARE_ARCHITECTURE.md) | Android Clean Architecture, MVVM/UDF, `AppContainer` DI, engines, and navigation |
| [docs/CONNECTIVITY_MATRIX.md](docs/CONNECTIVITY_MATRIX.md) | Complete 19 physical technologies vs 14 communication protocols matrix |
| [docs/UI_UX_DESIGN.md](docs/UI_UX_DESIGN.md) | Design system tokens, dark/light palettes, reusable components, and 12-screen specs |
| [docs/DATABASE_SCHEMA.md](docs/DATABASE_SCHEMA.md) | Room v1 ER diagram, 8 tables, `SeedData`, DataStore keys, and `MIGRATION_1_2` |
| [docs/SECURITY_DOCUMENTATION.md](docs/SECURITY_DOCUMENTATION.md) | Keystore AES-256-GCM, permissions, cleartext/backup policy, QR pairing, threat model |
| [docs/DESKTOP_INTEGRATION_PLAN.md](docs/DESKTOP_INTEGRATION_PLAN.md) | Windows/macOS/Linux companion design, QR handshake, encrypted LAN sync & controls |
| [docs/EXTERNAL_HARDWARE_EXPANSION.md](docs/EXTERNAL_HARDWARE_EXPANSION.md) | External hardware guide for Zigbee, Z-Wave, LoRaWAN, Thread, Modbus, RFID, Ethernet |
| [docs/TESTING_AND_COMPATIBILITY.md](docs/TESTING_AND_COMPATIBILITY.md) | JVM vs instrumented vs physical-radio test matrix and Android API 26–35 compatibility |
| [docs/INSTALLATION_GUIDE.md](docs/INSTALLATION_GUIDE.md) | Toolchain prerequisites, build/install steps, permissions, and troubleshooting |
