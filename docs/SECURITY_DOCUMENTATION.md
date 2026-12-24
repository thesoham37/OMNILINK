# Security Documentation

Security and privacy are foundational architectural constraints of **OMNILINK**, not post-hoc bolt-ons. This document details the threat model, cryptographic controls, permission hygiene, network/backup policies, QR pairing security, capability gating, and hardening roadmap.

---

## 1. Threat Model

| Asset | Potential Threat | Primary Mitigation |
| :--- | :--- | :--- |
| **Pairing Tokens / Session Secrets** | Local extraction from app storage or device backup | Android Keystore AES-256-GCM encryption + backups disabled (`allowBackup="false"`) |
| **User Location Privacy** | Silent triangulation via BLE/Wi-Fi scan results | `android:usesPermissionFlags="neverForLocation"` on Android 12+/13+; legacy location capped at `maxSdkVersion="32"` |
| **LAN Traffic & Control Commands** | Eavesdropping, MITM, or cleartext credential exposure | `usesCleartextTraffic="false"`, `ProtocolRegistry.isCleartextRisk()`, `strictEncryptionOnly` toggle |
| **Desktop Pairing QR Codes** | Shoulder-surfing, stale screenshot reuse, MITM impersonation | Short TTL expiry, CSPRNG pairing codes, SHA-256 fingerprints, single-use/revocation enforcement |
| **Unauthorized Device Actions** | Accidental or spoofed commands sent to unsupported/untrusted devices | Capability-gated controls validated in domain layer + `TrustLevel` enforcement + confirmation prompts |
| **Malformed / Unauthorized Radio Access** | Crashes or privilege bypass when permissions are revoked | Pre-flight permission checks + `SecurityException` handling across all discovery providers |

---

## 2. Cryptographic Architecture

### 2.1 Android Keystore AES-256-GCM (`KeystoreCryptoManager`)
- Generates and stores a non-exportable **256-bit AES symmetric key** inside the hardware-backed `AndroidKeyStore` (where StrongBox/TEE is available).
- Uses authenticated encryption: **`AES/GCM/NoPadding`** with a fresh random IV per ciphertext and 128-bit authentication tag.
- Any tampering with ciphertext or IV fails decryption immediately via `AEADBadTagException`.
- Includes graceful environment awareness so pure JVM tests can instantiate security logic without crashing on missing Android Keystore providers.

### 2.2 Device Fingerprints & Session Tokens (`SessionSecurityManager`)
- **Fingerprints:** Deterministic **SHA-256** hex fingerprints derived from peer identity/public key material so users can visually confirm authenticity during pairing.
- **Pairing Codes:** Generated via **`SecureRandom` (CSPRNG)** — never `kotlin.random.Random` or timestamp-derived values.
- **Token Revocation:** Explicit revocation list/status transitions in `desktop_pairs` invalidate compromised or old sessions immediately.

---

## 3. QR Pairing Security (`DesktopQrProtocol`)

Pairing a smartphone with a desktop companion uses a structured, expiring URI payload (`omnilink://pair?...`) rendered locally via ZXing (`QRCodeWriter` — zero external API calls).

```mermaid
sequenceDiagram
    participant Phone as OMNILINK Phone
    participant Desk as Desktop Companion

    Desk->>Desk: Generate CSPRNG sessionId, ephemeral keypair & pairingCode
    Desk->>Desk: Compute SHA-256 fingerprint + expiresAt TTL
    Desk-->>Phone: Display QR code (omnilink://pair?v=1&sid=...&fp=...&exp=...)
    Phone->>Phone: Decode payload & validate schema version
    Phone->>Phone: Check currentTime < expiresAt (TTL)
    Phone->>Phone: Reject if sessionId already used/revoked (replay protection)
    Phone->>Phone: Display computerName, OS & SHA-256 fingerprint for user confirmation
    Phone->>Desk: Establish encrypted LAN session & verify fingerprint match
    Desk-->>Phone: Confirm handshake (status = PAIRED)
```

**Security Properties:**
- **Versioned Payload:** Strict parser rejects malformed or unsupported protocol versions.
- **TTL Expiration:** Expired QR codes are immediately rejected and logged to `security_events`.
- **Replay Protection:** Previously consumed or revoked `sessionId` values cannot be re-paired.
- **No Sensitive Plaintext Passwords:** The QR carries pairing coordinates, TTL, and fingerprint verification metadata—not long-lived account passwords.

---

## 4. Least-Privilege Permissions (`AndroidManifest.xml`)

Every permission in `app/src/main/AndroidManifest.xml` is scoped to the minimum API range and capability required:

| Permission | Scope / Flag | Rationale |
| :--- | :--- | :--- |
| `BLUETOOTH_SCAN` | `usesPermissionFlags="neverForLocation"` (`targetApi="31"`) | Discovers nearby BLE/Classic devices **without** deriving user location on Android 12+. |
| `NEARBY_WIFI_DEVICES` | `usesPermissionFlags="neverForLocation"` (`targetApi="33"`) | Discovers LAN/Wi-Fi Direct/Aware peers **without** requiring location on Android 13+. |
| `BLUETOOTH_CONNECT`, `BLUETOOTH_ADVERTISE` | API 31+ runtime | Connects to paired/discovered BT devices and supports local advertisement when requested. |
| `BLUETOOTH`, `BLUETOOTH_ADMIN` | `maxSdkVersion="30"` | Legacy Bluetooth support strictly capped at Android 11. |
| `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` | `maxSdkVersion="32"` | Only requested on older Android versions where the OS mandates it for BT/Wi-Fi scan APIs. |
| `INTERNET`, `ACCESS_NETWORK_STATE`, `CHANGE_NETWORK_STATE` | Normal | LAN communication and interface status inspection. |
| `ACCESS_WIFI_STATE`, `CHANGE_WIFI_STATE`, `CHANGE_WIFI_MULTICAST_STATE` | Normal | Wi-Fi status checks and `NsdManager` / mDNS multicast reception. |
| `NFC`, `TRANSMIT_IR`, `UWB_RANGING` | Normal / Runtime (UWB) | Used only when the phone includes those hardware features and the user triggers them. |
| `POST_NOTIFICATIONS` | API 33+ runtime | Optional alerts for connection drops and security events. |

**Optional Hardware Features:** All 10 `<uses-feature>` declarations (`wifi`, `wifi.direct`, `wifi.aware`, `bluetooth`, `bluetooth_le`, `nfc`, `usb.host`, `uwb`, `consumerir`, `telephony`) set `android:required="false"` so OMNILINK installs universally across Android devices without forcing unnecessary permissions.

---

## 5. Network & Data-at-Rest Policies

### 5.1 Cleartext Traffic Disabled
- `android:usesCleartextTraffic="false"` is enforced globally at the `<application>` level.
- Plaintext protocols (`HTTP`, `WS`, `MQTT` on 1883, `UPnP`, `DLNA`, `Modbus` TCP, `CoAP` on 5683) are explicitly flagged by `ProtocolRegistry.isCleartextRisk()`.
- Enabling **Strict Encryption Only** in Settings instructs `ConnectionIntelligenceEngine` to refuse recommending unencrypted methods.

### 5.2 Backup & Cloud Extraction Exclusion
- `android:allowBackup="false"` disables legacy Android Auto Backup.
- `app/src/main/res/xml/backup_rules.xml` excludes:
  - `database`: `omnilink.db`
  - `sharedpref`: `.` (all SharedPreferences)
  - `file`: `datastore/`
- `app/src/main/res/xml/data_extraction_rules.xml` excludes `omnilink.db` and `datastore/` from `<cloud-backup>`, and excludes `omnilink.db` from `<device-transfer>`.

### 5.3 Zero Tracking
- OMNILINK includes **no** advertising SDKs, **no** third-party analytics beacons, and **no** background telemetry uploads.

---

## 6. Capability-Gated Controls & Trust Levels

- **Trust Levels (`TrustLevel`):** Every device is classified as `TRUSTED`, `AUTHORISED`, `UNVERIFIED`, or `BLOCKED`.
  - `BLOCKED` devices cannot initiate connections or accept remote actions.
  - `UNVERIFIED` devices prompt confirmation before privileged operations.
- **Capability Validation:** Both the UI and `ConnectionIntelligenceEngine` verify that every requested `DeviceControlAction` maps to an explicit, supported `DeviceCapability` on that device. Sensitive actions (e.g., Remove Device, Power Off, Remote Lock/Shutdown) set `requiresConfirmation = true`.

---

## 7. Live Security Auditing (`SecurityAuditor`)

The **Security Centre** screen runs `SecurityAuditor` to present real, verifiable check statuses (`PASS`, `WARN`, `ACTION_REQUIRED`):
1. Keystore AES-256-GCM encryption readiness.
2. Cleartext traffic policy disabled (`usesCleartextTraffic="false"`).
3. Backup & cloud extraction exclusion active.
4. Runtime permission posture (least-privilege / `neverForLocation`).
5. Strict encryption preference status.
6. Trusted vs unverified/blocked device summary.
7. Zero third-party tracking verification.

All notable findings and user security actions are appended to the `security_events` table in Room.

---

## 8. Release Hardening & Responsible Disclosure

- **R8 / ProGuard:** Release builds enable `isMinifyEnabled = true` and `isShrinkResources = true` with scoped keep rules in `app/proguard-rules.pro`.
- **Debug Isolation:** Debug builds append `.debug` to `applicationId` and `-debug` to `versionName` to prevent accidental release overwrites.
- **Known Scope Boundaries (v1.0.0):** The Android app provides the full local cryptographic core, QR protocol, and audit engine. End-to-end TLS certificate pinning for live desktop LAN sockets and hardware-backed attestation will ship alongside the Phase 2 desktop companion binaries.
