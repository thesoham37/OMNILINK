# Product Requirements Document (PRD)

**Product:** OMNILINK — Universal Connectivity Ecosystem  
**Tagline:** *"One Phone. All Connections. One Universal Ecosystem."*  
**Platform (Phase 1):** Android (`com.omnilink.app`, API 26–35)  
**Version:** 1.0.0  

---

## 1. Vision & Problem Statement

Modern users interact with an increasingly fragmented landscape of devices: laptops, phones, tablets, TVs, audio gear, printers, wearables, smart-home bulbs, environmental sensors, and industrial equipment. Today, managing these devices requires installing a dozen incompatible vendor apps—each using its own transport assumptions, weak onboarding flows, inconsistent permission requests, and opaque security practices.

**OMNILINK** solves this fragmentation by delivering a single, hardware-honest, security-first universal connectivity hub on Android that:

- Accurately inspects what the user's phone hardware actually supports.
- Strictly distinguishes **physical connectivity technologies** from **communication protocols**.
- Recommends the optimal available transport per device using deterministic intelligence scoring.
- Presents only **capability-gated controls** that a device genuinely supports.
- Pairs cleanly with desktop computers and documents the exact external hardware required for non-native radios (Zigbee, Z-Wave, LoRaWAN, Thread Border Routers, Modbus adapters, UHF RFID readers).

---

## 2. Target Personas

| Persona | Profile | Primary Needs |
| :--- | :--- | :--- |
| **Power User / Engineer** | Developer or hardware tinkerer managing laptops, SBCs, NAS, USB OTG gear, and lab sensors | Accurate radio/protocol visibility, latency & throughput telemetry, mDNS/USB inspection, desktop integration, zero bloat |
| **Smart Home Owner** | Consumer running Wi-Fi, BLE, Matter, Zigbee, and Thread accessories across rooms | Unified discovery & inventory, honest guidance on hubs/border routers, room grouping, reliable reconnect |
| **Privacy-Conscious Mobile User** | User wary of location-tracking BLE apps, cleartext LAN traffic, and cloud lock-in | Local-first Room storage, `neverForLocation` permissions, AES-256-GCM Keystore protection, zero hidden tracking, easy audit |
| **Field / Industrial Technician** | Technician connecting tablets/phones to cameras (ONVIF), serial/Ethernet Modbus devices, or RFID scanners | USB OTG detection, adapter expansion guides, session logs, deterministic failure backoff, trust levels |

---

## 3. Goals & Non-Goals

### Goals (v1.0.0)
- Provide a unified Android application covering **12 polished screens** in dark (default signature) and light themes plus system-following mode.
- Model and catalogue **19 physical connectivity technologies**, **14 communication protocols**, and **13 device categories**.
- Implement real Android hardware capability checks and safe discovery providers (Bluetooth/BLE, Wi-Fi/NSD mDNS, USB Host OTG, NFC) with zero crashes when radios or permissions are unavailable.
- Persist devices, capabilities, connection methods, categories, sessions, discovery history, security events, and desktop pairings locally in Room v1 (`omnilink.db`).
- Implement real cryptographic foundations: Android Keystore AES-256-GCM, SHA-256 fingerprints, CSPRNG pairing codes, TTL/replay-protected QR pairing payloads rendered via ZXing.
- Ship transparent, removable demo seed data (`isDemoSample = true`) so users and reviewers can explore every screen meaningfully on devices/emulators without external radios.

### Non-Goals (v1.0.0)
- **No fabricated radio claims:** The app will never claim a phone has native Zigbee, Z-Wave, LoRaWAN, UHF RFID, or RS-485 hardware.
- **No cloud account lock-in or telemetry tracking:** All state stays on-device; cloud relay services are deferred to future roadmap phases.
- **No bundled desktop binary in the Android APK:** Windows/macOS/Linux companion apps are specified in [DESKTOP_INTEGRATION_PLAN.md](DESKTOP_INTEGRATION_PLAN.md) as a parallel deliverable.
- **No unsupported remote exploits or silent device control:** Every remote control requires explicit capability declaration and user authorisation.

---

## 4. Functional Requirements

### 4.1 Screen-by-Screen Requirements (12 Screens)

| # | Screen | Route | Core Requirements |
| :-: | :--- | :--- | :--- |
| 1 | **Splash Screen** | `splash` | Branded glowing infinity logo, launch initialisation status, routes to Onboarding if `!onboardingCompleted`, else Home Dashboard. |
| 2 | **Onboarding** | `onboarding` | Multi-step overview of Connect/Control/Manage/Explore pillars, privacy promise, Skip and Get Started actions; persists `onboardingCompleted`. |
| 3 | **Hardware Capability Checker** | `hardware_checker` | Live status check across all 19 physical technologies reporting `AVAILABLE`, `DISABLED`, `PERMISSION_REQUIRED`, `UNAVAILABLE`, `EXTERNAL_HARDWARE_REQUIRED`, or `UNKNOWN` with actionable detail notes. |
| 4 | **Home Dashboard** | `home` | System readiness badge, glowing connected-device ring, 4 quick-status tiles (Wi-Fi, Bluetooth, Internet/Cellular, NFC), horizontal My Devices preview, 5-tab bottom navigation bar. |
| 5 | **Device Discovery** | `discovery` | Animated radar scanner toggling Start/Stop universal scan across BT/BLE, Wi-Fi/mDNS (`NsdManager`), USB Host, and NFC; shows category counts and tap-to-save discovery events. |
| 6 | **Connections** | `connections` | Toggle and inspect core transports (Wi-Fi, Bluetooth, NFC, Cellular, USB, Infrared) plus expansion hardware tier cards explaining adapter/gateway needs. |
| 7 | **My Devices** | `devices` | Filterable list (`All`, `Computer`, `Audio`, `Home`, `Mobile`, `Industrial`), search/add trigger, status pills, IP/battery/room metadata, and clear `DEMO` badges for seeded samples. |
| 8 | **Device Details** | `device_details/{deviceId}` | Hero icon, manufacturer/model/IP/hardware ID/last seen, primary & alternative connection methods scored by `ConnectionIntelligenceEngine`, capability-gated controls (with confirmation for destructive/sensitive actions), trust level selector, notes, and removal. |
| 9 | **Connection Monitoring** | `monitoring` | Tabs for `Live`, `History`, and `Alerts`; animated ECG-style waveform chart, stability label, uptime, signal %, speed (Mbps), latency (ms), recent connection events, and session history. |
| 10 | **Computer Integration** | `computer` | Desktop companion overview, real scannable ZXing QR code (`omnilink://pair?...`), 6-digit pairing code, SHA-256 fingerprint, expiry timer, OS info, and toggles for clipboard sync, file sharing, and authorised remote control. |
| 11 | **Settings** | `settings` | User display profile (local), theme selector (`DARK`, `LIGHT`, `SYSTEM`), auto-reconnect, strict encryption toggle, scan interval, low-battery throttle, demo catalog toggle & clear action, permissions shortcut, data reset, and version info. |
| 12 | **Security Centre** | `security` | Shield summary ("Your Data is Secure" or actionable warning count), live checks from `SecurityAuditor` (Keystore AES-256-GCM, cleartext disabled, backup excluded, permissions, trusted devices, no tracking), and chronological security event feed. |

### 4.2 Device Taxonomy & Truthfulness
- Support all **13 device categories**: Smartphone, Laptop, Computer, Tablet, Television, Camera, Speaker, Headphones, Printer, Wearable, Smart Home Appliance, Sensor, Industrial.
- Every `DeviceRecord` carries: `isDemoSample: Boolean`, `trustLevel` (`TRUSTED`, `AUTHORISED`, `UNVERIFIED`, `BLOCKED`), `connectionState` (`CONNECTED`, `CONNECTING`, `AVAILABLE`, `DISCONNECTED`, `ERROR`, `PAIRING`), explicit `capabilities`, and strictly derived `controls`.
- `ConnectionIntelligenceEngine` must deterministically select and score the best supported `ConnectionMethod` using reliability, bandwidth, latency, power efficiency, encryption, and hardware availability, and compute bounded exponential backoff for reconnects.

### 4.3 Security & Permission Requirements
- Request runtime permissions just-in-time (never blocking app startup on denied optional radios).
- Apply `android:usesPermissionFlags="neverForLocation"` on `BLUETOOTH_SCAN` (API 31+) and `NEARBY_WIFI_DEVICES` (API 33+).
- Disable cleartext HTTP by default (`usesCleartextTraffic="false"`); flag any cleartext protocol (`HTTP`, `MQTT` on 1883, `UPnP`, `DLNA`, `Modbus` TCP, unencrypted `WS`) as a risk in `ProtocolRegistry` and `SecurityAuditor`.
- Exclude `omnilink.db`, SharedPreferences, and DataStore files from Android Auto Backup and cloud data extraction.

---

## 5. Non-Functional Requirements

| Category | Requirement |
| :--- | :--- |
| **Performance** | Cold start to first composed frame without main-thread I/O; DB seeding and radio queries executed strictly on `Dispatchers.IO`. |
| **Reliability** | All Android system-service calls guard against `SecurityException`, missing hardware features, and null adapters. Exponential backoff prevents scan/reconnect storms. |
| **Offline-First** | Core dashboard, inventory, device details, hardware checker, monitoring history, and security audit operate fully offline. |
| **Accessibility** | High-contrast dark and light themes (`OmniTheme.colors`), semantic labels on icon buttons/switches, minimum comfortable touch targets (≥ 48dp where interactive). |
| **Compatibility** | Single APK targeting Android 8.0 (API 26) through Android 15 (API 35); all hardware `<uses-feature>` entries marked `android:required="false"`. |
| **Testability** | Pure Kotlin domain engines, classifier, protocol registry, QR codec, and security hashing run cleanly on JVM without Robolectric or emulator overhead. |

---

## 6. Release Roadmap

| Phase | Scope |
| :--- | :--- |
| **Phase 1 — Foundation (v1.0.0)** | Complete Android app (12 screens), Room v1 schema, 19×14 taxonomy, real HW checks, BT/NSD/USB/NFC discovery, Keystore/QR security core, transparent demo mode, engineering docs. |
| **Phase 2 — Desktop Companion** | Cross-platform companion agent (Windows, macOS, Linux) implementing mDNS `_omnilink._tcp.`, mutual TLS WebSocket channel, clipboard sync, chunked file transfer, and authorised controls. |
| **Phase 3 — Protocol Adapters** | Live protocol clients behind opt-in permissions: HTTPS/WSS Manufacturer APIs, MQTT over TLS, ONVIF discovery/preview, Matter commissioning bridge, and BLE GATT custom profile explorer. |
| **Phase 4 — Hardware Expansion** | Validated USB OTG serial drivers for Zigbee coordinators, Z-Wave sticks, RS-485 Modbus adapters, LoRaWAN USB gateways, and UHF RFID readers with signed driver profiles. |

---

## 7. Acceptance Criteria

- [ ] All 12 screens are navigable via Navigation Compose with consistent dark/light theming.
- [ ] All 19 physical technologies and 14 communication protocols are represented without conflation.
- [ ] Hardware Capability Checker truthfully distinguishes native radios from `EXTERNAL_HARDWARE_REQUIRED` technologies.
- [ ] Demo sample records are clearly marked and can be toggled/removed from Settings.
- [ ] Room schema v1 exports cleanly (`app/schemas/`) with all 8 tables and a defined `MIGRATION_1_2` scaffold.
- [ ] QR pairing codes generated by ZXing encode valid, expiring `omnilink://pair?...` payloads with SHA-256 fingerprints.
- [ ] Zero cleartext network policy, disabled backups, and least-privilege manifest flags verified.
