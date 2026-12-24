# UI / UX Design System

OMNILINK pairs a precision **midnight-navy cyber-ecosystem** dark theme (default) with an equally crisp **daylight slate** light theme. Visual hierarchy emphasises instant hardware truthfulness, calm telemetry legibility, and glowing status feedback.

![OMNILINK Reference Board](assets/omnilink_reference_board.png)

---

## 1. Brand Identity

- **Name:** OMNILINK
- **Subtitle:** Universal Connectivity Ecosystem
- **Tagline:** *"One Phone. All Connections. One Universal Ecosystem."*
- **Logo Mark (`OmniInfinityLogo`):** Canvas-drawn glowing infinity loop stroked with a linear gradient from **Cyan (`#00E5FF`) → Electric Blue (`#2563EB`) → Blue-Violet (`#7C3AED`)**, echoing infinite, seamless interoperability.
- **Ecosystem Pillars:** **Connect** · **Control** · **Manage** · **Explore**

---

## 2. Color Tokens (`OmniTheme.colors`)

Exposed through `LocalOmniColors` alongside Material 3 `MaterialTheme.colorScheme`. `OmniTheme(themeMode)` supports `"DARK"` (default), `"LIGHT"`, and `"SYSTEM"`.

### 2.1 Dark Theme (Signature Default)

| Token | Hex | Role |
| :--- | :--- | :--- |
| `OmniMidnightBg` | `#050B1A` | Root screen canvas background |
| `OmniDeepNavy` | `#091326` | Elevated atmosphere / navigation bar / top bar surface |
| `OmniGraphiteCard` | `#0E1B33` | Standard card container fill |
| `OmniGraphiteElevated` | `#142544` | Active/selected cards, tiles, bottom sheets |
| `OmniCardBorder` | `#1E3A5F` | Subtle 1 dp card outline |
| `OmniCardBorderGlow` | `#00C2FF` | Highlighted border accent for active/primary cards |
| `OmniCyan` | `#00E5FF` | Primary electric accent, active icons, switches, radar |
| `OmniElectricBlue` | `#2563EB` | Primary button gradient start, core actions |
| `OmniBrightBlue` | `#3B82F6` | Secondary interactive links & badges |
| `OmniBlueViolet` | `#7C3AED` | Logo & premium ecosystem gradient stop |
| `OmniEmerald` | `#22C55E` | Connected / Available / Pass status |
| `OmniEmeraldBright` | `#4ADE80` | Glowing ring highlights & positive indicators |
| `OmniAmber` | `#F59E0B` | Warning, permission required, adapter needed, `DEMO` pill |
| `OmniRed` | `#EF4444` | Error, disconnected alert, destructive action, blocked |
| `OmniTextPrimary` | `#F1F5F9` | High-contrast headings and body copy |
| `OmniTextSecondary` | `#94A3B8` | Supporting labels and metadata |
| `OmniTextMuted` | `#64748B` | Captions, timestamps, inactive icons |

### 2.2 Light Theme (Daylight Equivalent)

| Token | Hex | Role |
| :--- | :--- | :--- |
| `OmniLightBg` | `#F4F7FC` | Root canvas background |
| `OmniLightSurface` | `#FFFFFF` | Card container surface |
| `OmniLightElevated` | `#EAF0FA` | Subtle nested surface / active tile |
| `OmniLightBorder` | `#CBD8EE` | Crisp 1 dp hairline border |
| `OmniLightTextPrimary` | `#0B1528` | Primary headings and body text |
| `OmniLightTextSecondary` | `#475569` | Supporting labels and metadata |
| `OmniLightPrimary` | `#0284C7` | Primary sky-cyan accent |
| `OmniLightBlue` | `#1D4ED8` | Primary action button tone |
| `OmniLightViolet` | `#6D28D9` | Logo/accent gradient stop |
| `OmniLightEmerald` | `#16A34A` | Connected / Pass status |

---

## 3. Shape, Spacing & Elevation

- **Spacing Grid:** 4 dp base unit (`8 dp` tight, `12 dp` inner card spacing, `16 dp` screen horizontal padding, `24 dp` section separation).
- **Cards (`OmniCard`):** `18.dp` rounded corners, subtle gradient fill, `1.dp` hairline border (upgraded to glowing accent tint when active/featured).
- **Primary Buttons (`OmniPrimaryButton`):** Full pill shape (`RoundedCornerShape(50)`), electric-blue → cyan horizontal gradient (destructive variant shifts to red).
- **Status Pills (`OmniStatusPill`):** Compact translucent capsule with optional leading icon (e.g., `System Ready`, `DEMO`, `Available`, `Adapter Required`).
- **System Bars:** Appearance dynamically synced inside `OmniTheme` via `SideEffect` checking `LocalView.current.context as? Activity`.

---

## 4. Reusable Component Library (`ui/components/OmniComponents.kt`)

Pure Jetpack Compose + Material Icons Extended + ZXing Core (zero `domain`/`data` imports):

| Component | Purpose |
| :--- | :--- |
| `OmniInfinityLogo` | Animated/glowing Canvas infinity mark (`size = 88.dp`, `glowing = true`). |
| `OmniCard` | Signature 18 dp bordered gradient container with optional click & `glowAccent`. |
| `OmniPrimaryButton` | Pill-shaped gradient CTA button with optional icon, enabled state, and destructive style. |
| `OmniStatusPill` | Compact glowing status indicator chip. |
| `OmniCircularIconBadge` | 40 dp translucent tinted circle framing device/technology icons. |
| `OmniGlowingStatusRing` | Concentric animated ring used on Home Dashboard & Hardware Capability Checker. |
| `OmniRadarScanner` | Continuous rotating cyan radar sweep with concentric range rings and blip dots. |
| `OmniWaveformChart` | Canvas-drawn live ECG-style telemetry curve with grid lines and area gradient fill. |
| `OmniTopBar` | Consistent screen header supporting back arrow, menu icon, and trailing actions. |
| `OmniBottomNavBar` | 5-tab bar: **Home** (`home`), **Discover** (`discovery`), **Devices** (`devices`), **Monitor** (`monitoring`), **Settings** (`settings`). |
| `OmniQrCodeView` | Real scannable QR code rendered via `com.google.zxing.qrcode.QRCodeWriter` inside a rounded white card for camera reliability. |
| `OmniScreenBackground` | Midnight-navy radial atmosphere gradient (dark) or soft sky-slate gradient (light). |
| `OmniSwitch` | Refined cyan toggle switch for radio controls and settings. |
| `OmniDeviceIcon` / `OmniTechIcon` | String-based Material icon mappers keeping the UI kit domain-independent. |

---

## 5. Specifications for All 12 Screens

| # | Screen | Visual Highlights & Key Content |
| :-: | :--- | :--- |
| 1 | **Splash Screen** | Centred glowing `OmniInfinityLogo`, wordmark, horizon atmosphere, loading progress line ("Connecting Your World…"). |
| 2 | **Onboarding** | Hero ecosystem graphic, value copy (*Connect · Control · Manage All Your Devices*), step indicator dots, pill `Get Started →` CTA, `Skip` link. |
| 3 | **Hardware Capability Checker** | Glowing checkmark ring, *"Your Phone Supports"* list covering all 19 physical technologies with colour-coded `Available` / `Disabled` / `Permission Required` / `Unavailable` / `External Hardware Required` badges and detail sheet/button. |
| 4 | **Home Dashboard** | Top bar with brand & Security shortcut, `System Ready` emerald pill, large `OmniGlowingStatusRing` ("All Connected · N Devices"), 2×2 quick-status grid (Wi-Fi, Bluetooth, Internet/Cellular, NFC), `My Devices` horizontal preview strip with `View All >`, 5-tab bottom nav. |
| 5 | **Device Discovery** | `OmniRadarScanner` animation, live status caption, category summary rows (Bluetooth Devices, Wi-Fi Devices, Nearby Services, USB Devices), live discovery list with `DEMO` / expansion tags, pill `Start Scan` / `Stop Scan` button. |
| 6 | **Connections** | Stack of `OmniCard` rows for Wi-Fi, Bluetooth, NFC, Cellular, USB, and Infrared with `OmniCircularIconBadge`, live status subtitle, and `OmniSwitch` toggle, plus an External Hardware Expansion section explaining adapters & gateways. |
| 7 | **My Devices** | Top bar with `+` (add/discover), filter chip row (`All`, `Computer`, `Audio`, `Home`, `Mobile`, `Industrial`), device rows displaying icon badge, connection status, IP/battery/room metadata, `DEMO` pill when applicable, and chevron to Device Details. |
| 8 | **Device Details** | Hero device artwork/badge, live connection status, metadata grid (Manufacturer, Model, Connection, Protocol, IP/Hardware ID, Last Seen), `ConnectionIntelligenceEngine` recommended vs alternative methods, **Available Actions** icon bar (strictly capability-gated; confirmation dialog for sensitive actions), trust selector, notes, and Remove action. |
| 9 | **Connection Monitoring** | Segmented tabs (`Live`, `History`, `Alerts`), live `OmniWaveformChart`, status headline (`Connection Stable` + uptime), 3 KPI columns (`Signal`, `Speed`, `Latency`), `Recent Activity` timeline, and historical `connection_sessions` log. |
| 10 | **Computer Integration** | Paired/unpaired desktop illustration, scannable `OmniQrCodeView` (`omnilink://pair?...`), 6-digit pairing code, SHA-256 fingerprint, expiry countdown, `Pair Laptop` CTA, permission toggles (Clipboard Sync, File Share, Remote Control), and Learn More link. |
| 11 | **Settings** | Local profile header (`OMNILINK User`), search shortcut, grouped rows: App Preferences (including **Theme: Dark / Light / System**), Permissions, Security & Privacy (routes to Security Centre), Connection Settings (auto-reconnect, strict encryption, scan interval, battery throttle), Data Management (demo catalog toggle, clear demo/history/reset), About OMNILINK (version & open-source notes). |
| 12 | **Security Centre** | Glowing shield hero (*"Your Data is Secure"* or warnings count), live checklist powered by `SecurityAuditor` (Secure Connection, Trusted Devices, Privacy Protection, No Tracking, Keystore Encryption, Backup Exclusion), `Security Details` button, and recent `security_events` feed. |

---

## 6. Motion & Accessibility Guidelines

- **Purposeful Motion:** Subtle infinite sweep only while actively scanning (`OmniRadarScanner`), gentle ring glow/progress transitions, and live waveform sampling while on the Monitoring tab. Animations pause or calm down cleanly when inactive.
- **High Contrast & Legibility:** Primary text (`#F1F5F9` on `#050B1A` dark; `#0B1528` on `#F4F7FC` light) maintains strong contrast; semantic colour is always paired with text labels or icons so colour-blind users never rely on hue alone.
- **Honest Badges:** Seeded sample devices consistently display a visible `DEMO` indicator so demo UI never masquerades as real radio connections.
- **Zero-Jank Layouts:** Lists use `LazyColumn` / `LazyRow` with stable keys; heavy QR bitmap generation (`QRCodeWriter`) is memoised via `remember(payload)`.
