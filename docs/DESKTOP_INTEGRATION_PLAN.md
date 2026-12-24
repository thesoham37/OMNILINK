# Desktop Integration Plan (Windows, macOS & Linux)

This document defines the architecture and protocol contract for the **OMNILINK Desktop Companion** connecting seamlessly to the Android hub (`com.omnilink.app`) via the **Computer Integration** screen.

> **Current Status (v1.0.0):** The Android app implements `DesktopQrProtocol` (`omnilink://pair?...`), ZXing QR rendering (`OmniQrCodeView`), SHA-256 fingerprint generation, TTL/replay checks (`SessionSecurityManager`), Room persistence (`desktop_pairs`), mDNS probe (`_omnilink._tcp.`), and granular capability toggles. Native Windows/macOS/Linux companion binaries are planned for Phase 2 against this specification.

---

## 1. Cross-Platform Companion Architecture

```mermaid
flowchart LR
    subgraph Android["OMNILINK Android Hub"]
        QR["DesktopQrProtocol\n(ZXing QR + TTL + SHA-256)"]
        NSD["NsdManager\n(_omnilink._tcp.)"]
        WSS["Encrypted LAN Client\n(WebSocket over TLS)"]
    end

    subgraph Desktop["OMNILINK Desktop Companion"]
        SVC["Background Daemon\n(Rust / Go / Kotlin Multiplatform)"]
        MDNS["mDNS Advertiser\n(_omnilink._tcp.local.)"]
        TLS["Mutual-TLS WebSocket Server"]
        MOD["OS Adapters"]
    end

    subgraph OS["Platform Capabilities"]
        WIN["Windows 10/11\n(Tray, Clipboard, Media, Power, Toast)"]
        MAC["macOS 13+\n(Menu Bar, Pasteboard, AppleScript/CGEvent, Lock)"]
        LIN["Linux (X11/Wayland)\n(DBus, wl-clipboard/xclip, MPRIS, systemd/logind)"]
    end

    QR -.->|"Out-of-Band Pair\nomnilink://pair?..."| SVC
    MDNS -->|"LAN Service Discovery"| NSD
    WSS <-->|"Pinned WSS / JSON + Binary Frames"| TLS
    TLS --> MOD
    MOD --> WIN & MAC & LIN
```

### Recommended Companion Stack Options
| Layer | Recommended Choice | Rationale |
| :--- | :--- | :--- |
| **Core Daemon** | Rust (`tokio`, `tokio-tungstenite`, `rustls`, `mdns-sd`) or Go | Single lightweight static binary, low idle RAM, strong memory/crypto safety |
| **Desktop Tray / UI** | Tauri (web UI matching OMNILINK tokens) or lightweight native tray | Displays QR code, paired devices, permission toggles, and live transfer progress |
| **Credential Storage** | OS Keychain (Windows DPAPI/Credential Manager, macOS Keychain, Linux Secret Service/libsecret) | Mirrors Android Keystore protection on the desktop |

---

## 2. Discovery via mDNS (`_omnilink._tcp.`)

The companion advertises a DNS-SD record on the local subnet:
- **Service Type:** `_omnilink._tcp.`
- **Default Port:** Dynamically bound TLS port (recommended ephemeral or `53844/tcp`)
- **TXT Records (non-sensitive metadata only):**
  - `v=1` — protocol version
  - `os=windows|macos|linux` — OS type
  - `fp=<first-12-hex-of-sha256>` — short fingerprint prefix for fast lookup (full SHA-256 verified during TLS handshake)
  - `caps=clip,file,mon,ctrl` — advertised capability bitset

On Android, `WifiServiceDiscoveryProvider` already registers discovery for `_omnilink._tcp.` via `NsdManager`.

---

## 3. QR Pairing Handshake (`omnilink://pair?...`)

1. Desktop generates an ephemeral TLS identity keypair, a CSPRNG `sessionId`, a 6-digit `pairingCode`, and computes the full `fingerprintSha256`.
2. Desktop encodes an expiring URI payload (`expiresAtEpochMs`, typically 120–180 seconds TTL):
   ```text
   omnilink://pair?v=1&sid=<uuid>&host=<ip:port>&name=<hostname>&os=<os>&fp=<sha256>&exp=<epochMs>&code=<6digits>&caps=<csv>
   ```
3. Smartphone scans (or receives the peer QR), validates schema version, checks `now < expiresAtEpochMs`, and rejects any previously consumed/revoked `sessionId`.
4. User visually verifies `computerName`, `osType`, and the **SHA-256 fingerprint** on both screens.
5. Both peers establish a **WebSocket over TLS (`wss://`)** session pinned to the exchanged certificate fingerprint, exchange signed confirmation, and persist the pair (`status = PAIRED`) in `desktop_pairs` (Android) and OS Keychain (Desktop).

```mermaid
sequenceDiagram
    participant Desk as Desktop Companion
    participant Phone as OMNILINK Android
    participant DB as Room (desktop_pairs)

    Desk->>Desk: Generate cert + sessionId + CSPRNG code + TTL
    Desk-->>Phone: Show QR (omnilink://pair?...)
    Phone->>Phone: Parse, validate TTL & replay cache
    Phone->>Desk: Connect wss://host:port (verify pinned SHA-256)
    Phone->>Desk: Send pair_confirm + device fingerprint + 6-digit code
    Desk-->>Phone: Send pair_ack + granted capabilities
    Phone->>DB: Persist DesktopPairSession (PAIRED)
```

---

## 4. Feature Protocols (Encrypted LAN WebSocket)

All application frames travel inside the mutually authenticated `wss://` channel as versioned JSON control envelopes or length-prefixed binary frames.

### 4.1 Clipboard Sync (`clipboardSyncEnabled` — Opt-In)
- **Disabled by default** (`clipboardSyncDefault = false`) to protect copied passwords/secrets.
- Respects OS sensitive-content hints (e.g., Android `ClipDescription.EXTRA_IS_SENSITIVE`, Windows `ExcludeClipboardContentFromMonitorProcessing`, macOS concealed pasteboard type) and **skips syncing sensitive items**.
- Enforces configurable max payload size (e.g., 256 KB text) and deduplicates via SHA-256 hash to prevent echo loops.

### 4.2 Chunked File Transfer (`fileShareEnabled`)
- Control message `file_offer` carries `transferId`, `filename` (sanitised against path traversal), `sizeBytes`, `mimeType`, `chunkSize` (e.g., 64 KB or 256 KB), and expected `sha256`.
- Receiver explicitly accepts (unless auto-accept is enabled for a `TRUSTED` device).
- Binary frames stream chunks with sequence index and resume offsets for flaky Wi-Fi recovery.
- Receiver writes to a temporary `.part` file, verifies final **SHA-256 integrity**, and atomically renames into the Downloads/OMNILINK folder.

### 4.3 Live System Monitoring
- Desktop publishes lightweight periodic telemetry frames (only while the user views Monitoring or keeps monitoring enabled):
  - CPU %, RAM usage, battery %/charging state, active network interface & link speed, LAN RTT latency.
- Feeds directly into OMNILINK's **Connection Monitoring** screen (`OmniWaveformChart`, KPI metrics, and `connection_sessions`).

### 4.4 Authorised Remote Controls (`remoteControlEnabled`)
Strictly capability-gated and requires explicit user opt-in plus confirmation for destructive/power actions:

| Control | Capability Key | Confirmation Required? | OS Mechanism |
| :--- | :--- | :---: | :--- |
| Media Play / Pause / Next / Prev | `media_control` | No | Win SMTC / macOS Media Keys / Linux MPRIS |
| System Volume / Mute | `volume_control` | No | Win CoreAudio / macOS AudioToolbox / PipeWire/Pulse |
| Lock Screen | `screen_lock` | Yes | Win `LockWorkStation` / macOS ScreenSaver / `loginctl lock-session` |
| Sleep / Restart / Shutdown | `power_control` | **Yes (always)** | OS power APIs (never silent) |
| Presentation Slide Next / Prev | `presentation_keys` | No | Authorised HID/hotkey injection |

---

## 5. Revocation & Session Lifecycle

- **Single-Tap Unpair:** Removes the row from `desktop_pairs`, deletes the pinned fingerprint/key from Android Keystore / OS Keychain, closes the WebSocket, and appends a `security_events` entry.
- **Per-Capability Revocation:** Users can toggle Clipboard Sync, File Share, or Remote Control independently at any time from **Computer Integration** or **Device Details**.
- **LAN Fallback & Reconnect:** Uses `ConnectionIntelligenceEngine.computeBackoffMs(attempt)` when the laptop sleeps or changes Wi-Fi networks, re-resolving its current IP via `_omnilink._tcp.` mDNS while enforcing the pinned certificate fingerprint.
