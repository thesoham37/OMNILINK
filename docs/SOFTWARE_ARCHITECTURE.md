# Software Architecture

This document details the internal Android software architecture of **OMNILINK** (`com.omnilink.app`).

---

## 1. Architecture Style

OMNILINK follows **Clean Architecture + MVVM + Unidirectional Data Flow (UDF)**:

- **Domain Layer (`domain/`)** — Pure Kotlin models, repository interfaces, and deterministic engines (`ProtocolRegistry`, `ConnectionIntelligenceEngine`, `DeviceClassifier`). Has minimal/zero Android framework coupling so core business rules are fast to unit test on the JVM.
- **Data Layer (`data/`)** — Concrete implementations of persistence (Room 2.6.1 + DataStore 1.1.1), security (`KeystoreCryptoManager`, `SessionSecurityManager`, `SecurityAuditor`), connectivity providers (real Android system APIs + expansion descriptors), QR pairing codec (`DesktopQrProtocol`), and repository implementations.
- **DI Layer (`di/`)** — Lightweight, explicit manual dependency injection via `AppContainer` instantiated once in `OmniLinkApplication`. Avoids unnecessary annotation-processing overhead and keeps startup transparent and fast.
- **Presentation Layer (`ui/`)** — Single-activity (`MainActivity`) Jetpack Compose UI using Material 3, a custom `OmniTheme.colors` CompositionLocal, reusable components (`OmniComponents.kt`), and 12 screens driven by `StateFlow` / lifecycle-aware collection (`collectAsStateWithLifecycle`).

```mermaid
flowchart LR
    subgraph UI["ui/ (Jetpack Compose + Material 3)"]
        Screens["12 Screens + NavHost"]
        Components["OmniComponents + OmniTheme"]
    end

    subgraph DI["di/"]
        Container["AppContainer\n(Manual DI Graph)"]
    end

    subgraph Domain["domain/ (Pure Kotlin)"]
        Models["Models & Enums\n(19 Tech, 14 Proto, 13 Cat)"]
        Engines["ProtocolRegistry\nConnectionIntelligenceEngine\nDeviceClassifier"]
        RepoIf["Repository Interfaces"]
    end

    subgraph Data["data/ (Android Implementations)"]
        RepoImpl["RepositoryImpls"]
        Room["Room v1 (OmniLinkDatabase)\n+ DataStore"]
        Sec["KeystoreCryptoManager\nSessionSecurityManager\nSecurityAuditor"]
        Prov["HardwareChecker + BT/NSD/USB/NFC\n+ ExpansionProviders + DesktopQrProtocol"]
    end

    Screens --> Components
    Screens --> Container
    Container --> RepoImpl
    Container --> Engines
    Container --> Sec
    Container --> Prov
    RepoImpl -.implements.-> RepoIf
    RepoImpl --> Room
    RepoImpl --> Prov
    RepoImpl --> Sec
    Engines --> Models
    Prov --> Models
    Sec --> Models
```

---

## 2. Package & Module Layout

```text
com.omnilink.app/
├── OmniLinkApplication.kt          # Initializes AppContainer; seeds DB on Dispatchers.IO
├── MainActivity.kt                 # Single-activity host; handles edge-to-edge, USB/NFC intents
├── di/
│   └── AppContainer.kt             # Manual DI graph exposing repos, engines, managers, stores
├── domain/
│   ├── model/
│   │   ├── ConnectivityTechnology.kt   # 19 physical technologies, ExpansionTier, HardwareAvailability, HardwareCheckItem
│   │   ├── CommunicationProtocol.kt    # 14 protocols, ProtocolLayer
│   │   ├── DeviceModels.kt             # 13 DeviceCategory, DeviceRecord, capabilities, controls, sessions, security, desktop pair
│   │   └── UserPreferences.kt          # Immutable preferences model
│   ├── engine/
│   │   ├── ProtocolRegistry.kt             # Transport↔Protocol mapping & cleartext risk checks
│   │   ├── ConnectionIntelligenceEngine.kt # Method scoring, recommendation, backoff, capability gating
│   │   └── DeviceClassifier.kt             # Raw discovery → category, manufacturer & truthful controls
│   └── repository/
│       └── Repositories.kt                 # Interfaces for Device, Discovery, Monitoring, Security, DesktopPair
├── data/
│   ├── local/
│   │   ├── db/
│   │   │   ├── Entities.kt             # 8 Room @Entity classes
│   │   │   ├── Daos.kt                 # Reactive Flow DAOs + suspend write ops
│   │   │   ├── OmniLinkDatabase.kt     # RoomDatabase (v1, exportSchema = true) + MIGRATION_1_2
│   │   │   └── SeedData.kt             # 13 categories + clearly flagged isDemoSample = true starter devices
│   │   └── prefs/
│   │       └── UserPreferencesStore.kt # DataStore Preferences wrapper
│   ├── security/
│   │   ├── KeystoreCryptoManager.kt    # Android Keystore AES-256-GCM encryption/decryption
│   │   ├── SessionSecurityManager.kt   # SHA-256 fingerprints, CSPRNG pairing codes, TTL/revocation
│   │   └── SecurityAuditor.kt          # Live security posture evaluation
│   ├── connectivity/
│   │   ├── ConnectivityProvider.kt     # Common provider contract
│   │   ├── HardwareCapabilityChecker.kt# Real PackageManager + SystemService capability probe
│   │   ├── BluetoothDiscoveryProvider.kt
│   │   ├── WifiServiceDiscoveryProvider.kt
│   │   ├── UsbHostDiscoveryProvider.kt
│   │   ├── NfcDiscoveryProvider.kt
│   │   ├── ExpansionProviders.kt       # Adapter/gateway status descriptors
│   │   ├── DesktopQrProtocol.kt        # omnilink://pair?... encoder, decoder & validator
│   │   └── ConnectionManagerImpl.kt    # Orchestrates radio toggles & universal scan
│   └── repository/
│       └── RepositoryImpls.kt          # Concrete repository implementations bridging DAOs & services
└── ui/
    ├── theme/
    │   ├── Color.kt                    # Dark & light palette tokens
    │   ├── Typography.kt               # Material 3 typography scale
    │   └── Theme.kt                    # OmniTheme + LocalOmniColors CompositionLocal
    ├── components/
    │   └── OmniComponents.kt           # Pure Compose design-system primitives (+ ZXing QR)
    └── screens/                        # 12 screens + Compose Navigation host
```

> **Dependency Rule:** `ui/components/OmniComponents.kt` intentionally depends only on Compose, Material Icons Extended, and ZXing Core — **zero imports from `domain/` or `data/`** — keeping visual primitives strictly decoupled and previewable.

---

## 3. Manual Dependency Injection (`AppContainer`)

Instead of Hilt/Dagger reflection or extra KSP processors, `AppContainer` wires every singleton explicitly:

- **Database & Prefs:** `OmniLinkDatabase`, `UserPreferencesStore`
- **Security:** `KeystoreCryptoManager`, `SessionSecurityManager`, `SecurityAuditor`
- **Domain Engines:** `ProtocolRegistry`, `ConnectionIntelligenceEngine`, `DeviceClassifier`
- **Connectivity:** `HardwareCapabilityChecker`, `DesktopQrProtocol`, `ConnectionManagerImpl` (aggregating BT, Wi-Fi/NSD, USB, NFC, and Expansion providers)
- **Repositories:** Device, Discovery, Monitoring, Security, and Desktop Pairing repositories

`OmniLinkApplication.onCreate()` constructs `AppContainer(this)` and launches non-blocking initialization (such as `SeedData` insertion when the database is empty) on `CoroutineScope(SupervisorJob() + Dispatchers.IO)`.

---

## 4. Core Domain Engines

### 4.1 `ProtocolRegistry`
- Declares canonical metadata for all 14 `CommunicationProtocol` entries: default port, URI scheme, `isEncryptedByDefault`, `ProtocolLayer`, and `compatibleTransports: List<ConnectivityTechnology>`.
- Provides lookup helpers (e.g., valid protocols for a given physical technology, valid transports for a given protocol).
- Exposes `isCleartextRisk(protocol)` so the intelligence engine and `SecurityAuditor` agree on plaintext risks.

### 4.2 `ConnectionIntelligenceEngine`
- Pure Kotlin class with zero Android imports.
- Evaluates a device's `List<ConnectionMethod>` against context constraints (hardware availability, strict encryption mode, battery throttling).
- Scores each candidate method across weighted signals: **reliability**, **bandwidth**, **latency**, **power efficiency**, **encryption**, and **native availability**.
- Emits `ConnectionRecommendation(bestMethod, alternatives, rationale, recoveryPolicy)`.
- Computes bounded exponential backoff (`computeBackoffMs(attempt)`) for reconnect loops.
- Validates requested `DeviceControlAction` commands against the device's declared `DeviceCapability` list so unsupported actions are rejected at the domain boundary as well as hidden in the UI.

### 4.3 `DeviceClassifier`
- Classifies raw discovery payloads (mDNS service types, Bluetooth device class/name tokens, USB vendor/class IDs, NFC MIME/tech info) into the 13 `DeviceCategory` values.
- Extracts manufacturer hints when present without fabricating unknown identifiers.
- Generates strictly capability-backed `DeviceControlAction` items for each classified device.

---

## 5. Concurrency & Reactive State Model

- **Structured Concurrency:** All asynchronous work runs inside Coroutine scopes tied to `Application` (`SupervisorJob() + Dispatchers.IO`) or Compose/ViewModel lifecycles.
- **Cold-to-Hot Streams:** Room DAOs emit `Flow<List<...>>` on table changes; repositories transform entities to immutable domain models; `ConnectionManagerImpl` exposes live scan state and telemetry via `StateFlow`.
- **Thread Safety:** Hardware API calls and database operations never execute on `Dispatchers.Main`. Discovery callbacks marshall emissions safely through thread-safe flows.
- **Configuration & Lifecycle Safety:** Compose screens use lifecycle-aware collection and `SingleTop` activity launch mode (`android:launchMode="singleTop"`) so USB attachment and NFC discovery intents route cleanly to the active instance.

---

## 6. Navigation Architecture (12 Screens)

```mermaid
flowchart TD
    Splash["1. splash"] -->|first launch| Onboarding["2. onboarding"]
    Splash -->|onboardingCompleted| Home["4. home"]
    Onboarding -->|Get Started / Skip| Home

    subgraph Tabs["Bottom Navigation Bar (5 Tabs)"]
        Home["4. home\n(Home Dashboard)"]
        Discovery["5. discovery\n(Device Discovery)"]
        Devices["7. devices\n(My Devices)"]
        Monitor["9. monitoring\n(Connection Monitoring)"]
        Settings["11. settings\n(Settings)"]
    end

    Home --> Checker["3. hardware_checker"]
    Home --> Connections["6. connections"]
    Home --> Computer["10. computer"]
    Home --> DeviceDetails["8. device_details/{deviceId}"]

    Discovery --> DeviceDetails
    Devices --> DeviceDetails
    Connections --> Checker
    Settings --> Security["12. security"]
    Settings --> Computer
    Settings --> Checker
```

---

## 7. Build & Toolchain Configuration

- **Version Catalog:** All dependencies live in [libs.versions.toml](../gradle/libs.versions.toml).
- **Room Schema Export:** Configured via KSP in `app/build.gradle.kts` (`room.schemaLocation = $projectDir/schemas`, `room.incremental = true`, `room.generateKotlin = true`).
- **Release Optimization:** `isMinifyEnabled = true` and `isShrinkResources = true` with explicit keep rules in `app/proguard-rules.pro` for Room entities/DAOs, ZXing core, and domain models.
- **Debug Isolation:** Debug builds apply `applicationIdSuffix = ".debug"` and `versionNameSuffix = "-debug"` so debug and release builds can coexist on the same test device.
- **JVM Unit Testing:** `testOptions.unitTests.isReturnDefaultValues = true` allows clean unit test execution without mocking harmless Android stubs.
