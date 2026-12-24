# Database Schema & Local Persistence

OMNILINK stores all structured ecosystem data locally on-device using **Room `2.6.1`** (with KSP Kotlin code generation) in database file `omnilink.db`, and lightweight user preferences in **Jetpack DataStore Preferences `1.1.1`**.

- **Database Class:** `com.omnilink.app.data.local.db.OmniLinkDatabase`
- **Schema Version:** `1` (`exportSchema = true`)
- **Schema Export Location:** `app/schemas/` (configured in `app/build.gradle.kts`)
- **Backup Policy:** Excluded from cloud backup & device transfer (`backup_rules.xml`, `data_extraction_rules.xml`, `allowBackup="false"`).

---

## 1. Entity-Relationship Diagram (Room v1)

```mermaid
erDiagram
    device_categories ||--o{ devices : "categorizes"
    devices ||--o{ device_capabilities : "exposes"
    devices ||--o{ connection_methods : "supports"
    devices ||--o{ connection_sessions : "logs"
    devices ||--o{ security_events : "triggers"

    device_categories {
        string id PK
        string displayName
        string filterGroup
        string iconKey
        int sortOrder
    }

    devices {
        string id PK
        string name
        string categoryId FK
        string manufacturer
        string model
        string ipAddress
        string macOrHardwareId
        string primaryTechnology
        string primaryProtocol
        string connectionState
        string trustLevel
        string signalQuality
        int batteryPercent
        string roomOrZone
        long lastSeenEpochMs
        boolean isDemoSample
        long uptimeSeconds
        float speedMbps
        int latencyMs
        string permissionsCsv
        string notes
    }

    device_capabilities {
        long rowId PK
        string deviceId FK
        string key
        string label
        boolean isSupported
        string requiresPermission
        string description
    }

    connection_methods {
        long rowId PK
        string deviceId FK
        string technology
        string protocol
        string address
        int signalStrengthDbm
        float bandwidthMbps
        int latencyMs
        int score
        boolean isRecommended
        boolean isActive
    }

    connection_sessions {
        string id PK
        string deviceId FK
        string deviceName
        string technology
        string protocol
        long startedAtEpochMs
        long endedAtEpochMs
        long bytesTransferred
        int avgLatencyMs
        string status
        string failureReason
    }

    discovery_history {
        string id PK
        string deviceName
        string inferredCategory
        string technology
        string protocol
        string address
        int rssiDbm
        long discoveredAtEpochMs
        string rawMetadata
        boolean isAlreadySaved
        boolean requiresExternalHardware
    }

    security_events {
        string id PK
        long timestampEpochMs
        string severity
        string title
        string description
        string deviceId FK
    }

    desktop_pairs {
        string sessionId PK
        string computerName
        string osType
        string qrPayload
        string pairingCode
        string fingerprintSha256
        string status
        long pairedAtEpochMs
        boolean clipboardSyncEnabled
        boolean fileShareEnabled
        boolean remoteControlEnabled
        long expiresAtEpochMs
    }
```

> **Note:** Exact column nullability and index names are generated authoritatively into `app/schemas/com.omnilink.app.data.local.db.OmniLinkDatabase/1.json` by KSP during compilation.

---

## 2. Table Specifications (8 Tables)

### 2.1 `device_categories`
Lookup table seeded with all **13 device categories**:
`SMARTPHONE`, `LAPTOP`, `COMPUTER`, `TABLET`, `TELEVISION`, `CAMERA`, `SPEAKER`, `HEADPHONES`, `PRINTER`, `WEARABLE`, `SMART_HOME_APPLIANCE`, `SENSOR`, `INDUSTRIAL`.
Each row groups categories into UI filter chips (`All`, `Computer`, `Audio`, `Home`, `Mobile`, `Industrial`).

### 2.2 `devices`
Primary inventory of saved and demo-seeded devices.
- Tracks identity (`id`, `name`, `manufacturer`, `model`, `ipAddress`, `macOrHardwareId`).
- Stores active/preferred transport (`primaryTechnology`) and protocol (`primaryProtocol`) as distinct enum strings.
- Stores runtime status (`connectionState`, `trustLevel`, `signalQuality`, `batteryPercent`, `uptimeSeconds`, `speedMbps`, `latencyMs`, `lastSeenEpochMs`).
- **`isDemoSample` flag:** Transparently distinguishes starter sample devices from real discovered/paired devices so users can filter, audit, or delete demo records in Settings.

### 2.3 `device_capabilities`
Child table linked to `devices.id` (`ON DELETE CASCADE`).
- Stores explicit capabilities (e.g., power toggle, media control, brightness slider, file transfer, clipboard sync, telemetry stream) with `isSupported` and `requiresPermission`.
- Enforces capability-gated UI controls: if a capability row is absent or `isSupported = false`, its control cannot be executed.

### 2.4 `connection_methods`
Child table linked to `devices.id` (`ON DELETE CASCADE`).
- Records every known `(technology, protocol, address)` tuple capable of reaching a device, alongside live quality metrics (`signalStrengthDbm`, `bandwidthMbps`, `latencyMs`), computed `score`, `isRecommended`, and `isActive`.
- Powers the Device Details recommendation breakdown produced by `ConnectionIntelligenceEngine`.

### 2.5 `connection_sessions`
Historical audit log of connection attempts and active sessions.
- Tracks start/end timestamps, `bytesTransferred`, `avgLatencyMs`, final `status`, and optional `failureReason`.
- Backs the **History** and **Alerts** tabs on the Connection Monitoring screen.

### 2.6 `discovery_history`
Chronological cache of events emitted by `BluetoothDiscoveryProvider`, `WifiServiceDiscoveryProvider`, `UsbHostDiscoveryProvider`, `NfcDiscoveryProvider`, or expansion/demo pulses.
- Stores `rawMetadata`, `rssiDbm`, `isAlreadySaved`, and `requiresExternalHardware` for accurate UX badges and deduplication.

### 2.7 `security_events`
Immutable-style local feed displayed in the **Security Centre**.
- Records events such as pairing code generation/expiration, QR replay rejections, device trust changes, cleartext protocol warnings, and permission changes.
- Optional reference to `deviceId` (nullable for app-wide events).

### 2.8 `desktop_pairs`
Stores desktop companion pairing sessions generated or scanned on the **Computer Integration** screen.
- Includes `sessionId`, `computerName`, `osType`, `qrPayload`, `pairingCode`, `fingerprintSha256`, `status`, `pairedAtEpochMs`, `expiresAtEpochMs`, and granular authorization flags (`clipboardSyncEnabled`, `fileShareEnabled`, `remoteControlEnabled`).

---

## 3. Initial Seed Data (`SeedData.kt`)

Triggered lazily on `Dispatchers.IO` from `OmniLinkApplication` only when the database is empty:

1. **13 Device Categories** — Always seeded so filter chips and classification work immediately.
2. **Transparent Demo Starter Devices (`isDemoSample = true`)** — Rich sample records matching the reference board (e.g., *ASUS Gaming Laptop*, *Wireless Headphones*, *Smart TV*, *Smart Bulb*, *Galaxy Tablet*, *Smart Sensor*) so first launch showcases every screen including Monitoring waveforms, Device Details controls, and category filtering.
3. **Removability:** Users can disable `demoCatalogEnabled` or purge all `isDemoSample = true` records cleanly from **Settings → Data Management**.

---

## 4. DataStore Preferences (`UserPreferencesStore`)

Stored in `datastore/omnilink_preferences.preferences_pb` (excluded from backups):

| Key / Field | Type | Default | Purpose |
| :--- | :--- | :--- | :--- |
| `themeMode` | `String` | `"DARK"` | `"DARK"`, `"LIGHT"`, or `"SYSTEM"` |
| `onboardingCompleted` | `Boolean` | `false` | Controls Splash → Onboarding vs Home route |
| `autoReconnect` | `Boolean` | `true` | Enables backoff-guided reconnects |
| `strictEncryptionOnly` | `Boolean` | `false` | Restricts recommendations to encrypted protocols |
| `scanIntervalSeconds` | `Int` | `15` | Cadence for foreground/periodic discovery sweeps |
| `lowBatteryThrottle` | `Boolean` | `true` | Reduces scan duty cycle when battery is low |
| `demoCatalogEnabled` | `Boolean` | `true` | Controls visibility/seeding of `isDemoSample` devices |
| `clipboardSyncDefault` | `Boolean` | `false` | Default opt-in state for new desktop pairings |
| `userDisplayName` | `String` | Local default | Shown in Settings header (never uploaded) |
| `userEmail` | `String` | Local placeholder | Optional local profile label (never uploaded) |

---

## 5. Schema Migration Strategy (`MIGRATION_1_2`)

OMNILINK strictly **prohibits destructive fallback migrations** (`fallbackToDestructiveMigration` is not relied upon for user data).

- `OmniLinkDatabase` ships an explicit `MIGRATION_1_2` scaffold registered with `.addMigrations(MIGRATION_1_2)` to establish a disciplined migration pattern from day one.
- **Rules for future schema changes:**
  1. Increment `@Database(version = N)`.
  2. Never modify an already-exported schema JSON (`app/schemas/.../1.json`).
  3. Write explicit idempotent SQL (`ALTER TABLE ...`, `CREATE TABLE IF NOT EXISTS ...`, `CREATE INDEX IF NOT EXISTS ...`) inside `Migration(from, to)`.
  4. Validate every migration path using `androidx.room.testing.MigrationTestHelper` with exported schemas in `androidTest`.
  5. Encrypt any newly introduced secret columns via `KeystoreCryptoManager` before persistence.
