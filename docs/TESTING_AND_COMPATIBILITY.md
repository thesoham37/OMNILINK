# Testing & Compatibility Guide

OMNILINK uses a **three-tier verification strategy** and is explicitly transparent about what automated JVM tests can verify versus what genuinely requires physical Android hardware and external radios.

> **Verification Notice:** Build artifacts and exact test execution counts are recorded by the build pipeline after running Gradle commands in the target environment. This document defines *what* each test tier validates and *how* to run it.

---

## 1. Three-Tier Verification Matrix

### Tier 1 — JVM Unit Tests (`src/test/`)
Fast, deterministic, zero-emulator tests executed with `./gradlew testDebugUnitTest` (JUnit `4.13.2`, `kotlinx-coroutines-test` `1.9.0`, `testOptions.unitTests.isReturnDefaultValues = true`).

**What JVM Unit Tests Honestly Verify:**
- **Taxonomy Completeness:** All 19 `ConnectivityTechnology` entries, 14 `CommunicationProtocol` entries, and 13 `DeviceCategory` entries exist with valid metadata and strict transport/protocol separation.
- **`ProtocolRegistry`:** Valid transport mappings, lookups by technology/layer, and accurate cleartext risk classification (`HTTP`, unencrypted `WS`, `MQTT` on 1883, `UPnP`, `DLNA`, `Modbus`, etc.).
- **`ConnectionIntelligenceEngine`:** Deterministic scoring order (encryption bonus, reliability/bandwidth/latency/power weighting, `strictEncryptionOnly` filtering), bounded exponential backoff (`computeBackoffMs(attempt)`), and rejection of control commands not backed by `DeviceCapability`.
- **`DeviceClassifier`:** Classification of sample Bluetooth, mDNS, USB, and NFC descriptors into correct `DeviceCategory` values without inventing unsupported controls.
- **`DesktopQrProtocol`:** Encoding and decoding `omnilink://pair?...` round-trips, rejecting malformed/wrong-version payloads, enforcing TTL expiry, and rejecting invalid fields.
- **`SessionSecurityManager`:** SHA-256 fingerprint determinism and uniqueness, CSPRNG pairing code format, TTL checks, and revocation enforcement.

**What JVM Unit Tests CANNOT Verify:**
- Actual radio discovery, pairing, latency, packet loss, or signal RSSI.
- Android Keystore hardware-backed TEE/StrongBox behaviour.
- Real runtime permission grant/denial dialogs across Android 8–15.
- Compose visual layout, animations, touch targets, or QR camera scannability.

### Tier 2 — Instrumented & Migration Tests (`src/androidTest/`)
Executed on a physical device or Android emulator via `./gradlew connectedDebugAndroidTest` (AndroidX JUnit `1.2.1`, Espresso `3.6.1`, Compose UI Test, Room Testing `2.6.1`).

**What Instrumented Tests Verify:**
- **Room Database & DAOs:** Real SQLite CRUD, foreign-key cascade deletes (`device_capabilities`, `connection_methods`), reactive `Flow` updates, and `SeedData` insertion.
- **Schema Migrations:** Validating `MIGRATION_1_2` (and future migrations) against exported schema JSON files under `app/schemas/` using `MigrationTestHelper`.
- **Android Keystore (`KeystoreCryptoManager`):** Real AES-256-GCM key generation, encryption/decryption round-trips, and tamper detection (`AEADBadTagException`).
- **UI Flows & Navigation:** Launching `MainActivity`, Splash → Onboarding → Home navigation, bottom-bar tab switching, theme toggling (`DARK`/`LIGHT`/`SYSTEM`), and Compose semantics checks.

### Tier 3 — Physical Hardware & Radio Validation (Manual Field Checklist)
**Must be executed on real physical Android phones with real target peripherals.** Emulators do **not** simulate Bluetooth LE peripherals, UWB ranging, Consumer IR LEDs, NFC coils, USB OTG host power, or external hubs.

| Capability | Physical Test Setup | Expected Truthful Result |
| :--- | :--- | :--- |
| **Wi-Fi & mDNS (`NsdManager`)** | Real phone + LAN with printer (`_ipp._tcp.`), Cast device (`_googlecast._tcp.`), HTTP server, or `_omnilink._tcp.` | Real LAN services discovered; saved without `DEMO` badge. |
| **Bluetooth Classic / BLE / GATT** | Real phone + headphones, smartwatch, or BLE beacon (test both Android 11 and Android 12+/13+ for `neverForLocation`) | Permissions requested cleanly; discovered devices classified accurately; no crash when BT off or denied. |
| **NFC Tap** | NFC-capable phone + NDEF tag (`application/vnd.omnilink.pair`) or `NfcA`/`IsoDep` tag | Intent routed via `singleTop` `MainActivity`; tag metadata parsed; phones without NFC report `UNAVAILABLE`. |
| **UWB Ranging** | Flagship phone with `FEATURE_UWB` (Android 12+) vs phone without UWB | Equipped phone reports `AVAILABLE`/`PERMISSION_REQUIRED`; non-UWB phone honestly reports `UNAVAILABLE`. |
| **Consumer IR** | Phone with built-in IR blaster vs modern phone without IR | IR-equipped phone reports `AVAILABLE`; phone without IR reports `UNAVAILABLE`. |
| **USB OTG Host** | Phone + OTG cable + USB flash drive / HID scanner / USB-to-Ethernet dongle | `USB_DEVICE_ATTACHED` triggers filter; `UsbHostDiscoveryProvider` lists device; Ethernet reports via `ConnectivityManager`. |
| **Matter / Thread / Zigbee / Z-Wave / LoRaWAN / Modbus / RFID** | Phone alone **and** with external gateway/adapter | Without external hardware, checker **must** report `EXTERNAL_HARDWARE_REQUIRED` (never `AVAILABLE`). |
| **QR Pairing Scannability** | Second phone camera scanning `OmniQrCodeView` on screen (both Dark & Light themes) | White rounded quiet zone ensures instant camera decode of `omnilink://pair?...`. |

---

## 2. Android API Compatibility Matrix (`minSdk 26` – `targetSdk 35`)

| Android Version | API Level | Key Platform Differences Handled by OMNILINK |
| :--- | :-: | :--- |
| Android 8.0–8.1 | 26–27 | Baseline (`minSdk = 26`). Legacy `BLUETOOTH`/`BLUETOOTH_ADMIN` + location permissions used for BT/Wi-Fi scans; `Wi-Fi Aware` available where hardware supports it. |
| Android 9–10 | 28–29 | Background/foreground location restrictions for scans; `usesCleartextTraffic="false"` enforced by default. |
| Android 11 | 30 | Package visibility & legacy Bluetooth maxSdk cap (`maxSdkVersion="30"`). |
| Android 12–12L | 31–32 | `BLUETOOTH_SCAN` (`neverForLocation`), `BLUETOOTH_CONNECT`, `BLUETOOTH_ADVERTISE`, `UWB_RANGING`; `data_extraction_rules.xml` introduced alongside `backup_rules.xml`. |
| Android 13 | 33 | `NEARBY_WIFI_DEVICES` (`neverForLocation`), `POST_NOTIFICATIONS`; legacy location permissions capped at `maxSdkVersion="32"`. |
| Android 14–15 | 34–35 | `compileSdk = 35` / `targetSdk = 35`, edge-to-edge display handling, updated system bar icon contrast in `OmniTheme`, hardened security defaults. |

---

## 3. OEM & Device Fragmentation Nuances

- **Aggressive Background Killing (Xiaomi, Samsung, Oppo, Vivo, OnePlus):** Foreground scan intervals and reconnect loops respect lifecycle state; users can trigger scans interactively from Device Discovery without relying on fragile permanent background services.
- **Missing Hardware Features:** All 10 `<uses-feature>` entries in `AndroidManifest.xml` specify `android:required="false"`, so Wi-Fi-only tablets, phones without NFC/IR/UWB, and Android TV/foldable form factors remain installable.
- **Foldables & Tablets:** Scrollable layouts (`LazyColumn`, `LazyRow`) and responsive `OmniCard` widths adapt across phone widths and larger screens without fixed pixel overflows.

---

## 4. Recommended Verification Commands

```bash
# 1. Pure Kotlin JVM unit tests
./gradlew testDebugUnitTest

# 2. Android Lint checks
./gradlew lintDebug

# 3. Debug APK build
./gradlew assembleDebug

# 4. Release APK build (with R8 shrinking & obfuscation; configure signing before distribution)
./gradlew assembleRelease

# 5. Instrumented tests (requires connected device or running emulator)
./gradlew connectedDebugAndroidTest
```
