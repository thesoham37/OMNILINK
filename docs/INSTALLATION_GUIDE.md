# Installation & Developer Setup Guide

This guide covers setting up the build environment, compiling **OMNILINK**, installing it onto an Android device or emulator, configuring permissions, and troubleshooting common issues.

---

## 1. Prerequisites

| Requirement | Version / Details |
| :--- | :--- |
| **Operating System** | Windows 10/11, macOS 13+, or Linux (Ubuntu 22.04+/24.04+) |
| **JDK** | **Java 17** (required by AGP `8.5.2` and `jvmTarget = "17"`) |
| **Android Studio** | Ladybug (2024.2+) or newer (CLI-only SDK build also supported) |
| **Android SDK Platform** | **API 35** (`compileSdk = 35`, `targetSdk = 35`) |
| **Android SDK Build-Tools** | `35.0.0` (installed via SDK Manager) |
| **Minimum Target Device** | Android 8.0 (**API 26**, `minSdk = 26`) |
| **Dependencies (managed automatically)** | Kotlin `2.0.21`, KSP `2.0.21-1.0.27`, Compose BOM `2024.10.01`, Room `2.6.1`, DataStore `1.1.1`, ZXing `3.5.3` |

---

## 2. Project Configuration

1. Open `/home/antigravity/OMNILINK` (or your cloned repository path) in Android Studio — **or** use the command line directly.
2. Verify `local.properties` points to your local Android SDK installation:
   ```properties
   sdk.dir=/path/to/your/Android/Sdk
   ```
   *(Never commit machine-specific `local.properties` paths to shared Git repositories.)*
3. Confirm JDK 17 is active:
   ```bash
   java -version
   ```
4. Gradle repositories are configured in `settings.gradle.kts` (`google()`, Google Maven Central mirror, `mavenCentral()`, and `gradlePluginPortal()`).

---

## 3. Build, Test & Install Commands

Run from the root `OMNILINK/` directory:

```bash
# Build the debug APK (applicationId: com.omnilink.app.debug)
./gradlew assembleDebug

# Run JVM unit tests
./gradlew testDebugUnitTest

# Run Android Lint verification
./gradlew lintDebug

# Build & install debug APK onto a connected device or emulator (adb required)
./gradlew installDebug

# Build minified release APK (isMinifyEnabled = true, isShrinkResources = true)
./gradlew assembleRelease
```

### APK Output Paths
- **Debug APK:** `app/build/outputs/apk/debug/app-debug.apk`
- **Release APK:** `app/build/outputs/apk/release/app-release-unsigned.apk` *(sign with your keystore via Android Studio or `apksigner` before distribution)*

> **Note:** Exact build timings and test pass/fail counts are verified separately by running the Gradle tasks above in your environment.

---

## 4. Installing on a Physical Android Device (Recommended)

A physical phone gives real results in the **Hardware Capability Checker** and **Device Discovery** screens:

1. Enable **Developer Options** → **USB Debugging** on the Android device.
2. Connect via USB and authorise the host computer.
3. Verify visibility with `adb devices`.
4. Run `./gradlew installDebug` (or click **Run** in Android Studio).
5. Launch **OMNILINK** (`com.omnilink.app.debug`).

### Installing on an Android Emulator
- Works well for inspecting all **12 screens**, dark/light themes, Room persistence, `SeedData` demo catalog, `OmniQrCodeView`, and `SecurityAuditor`.
- Remember: emulators lack real BLE, NFC, UWB, IR, and USB OTG radios, so the Hardware Capability Checker will honestly report those as `UNAVAILABLE` or `EXTERNAL_HARDWARE_REQUIRED`.

---

## 5. First-Launch Walkthrough & Permission Checklist

1. **Splash Screen** → transitions automatically once `AppContainer` initialises.
2. **Onboarding** → review the ecosystem overview and tap **Get Started** (or **Skip**).
3. **Home Dashboard** → note the glowing status ring and optional `DEMO` starter devices (removable in Settings).
4. **Hardware Capability Checker** → tap into diagnostics to inspect which of the 19 physical technologies your phone natively supports vs which require adapters/gateways.
5. **Runtime Permissions (Just-in-Time):**
   - **Android 13+ (API 33+):** Grants `NEARBY_WIFI_DEVICES` (`neverForLocation`), `BLUETOOTH_SCAN` (`neverForLocation`), `BLUETOOTH_CONNECT`, and optionally `POST_NOTIFICATIONS`.
   - **Android 12 (API 31–32):** Grants `BLUETOOTH_SCAN` (`neverForLocation`), `BLUETOOTH_CONNECT`, and legacy location if Wi-Fi scanning requires it.
   - **Android 8–11 (API 26–30):** Grants legacy location for Bluetooth/Wi-Fi discovery.
   - *All permissions are optional at startup:* denying a radio permission never crashes OMNILINK; it simply updates that capability row to `PERMISSION_REQUIRED`.
6. **Settings → Theme & Data Management:** Switch between `DARK`, `LIGHT`, and `SYSTEM` themes, toggle **Strict Encryption Only**, or disable/clear the transparent `DEMO` catalog.

---

## 6. USB OTG & NFC Testing Notes

- **USB OTG:** Attaching a matching peripheral (Mass Storage, CDC, HID, Audio, or Vendor class in `app/src/main/res/xml/usb_device_filter.xml`) triggers `USB_DEVICE_ATTACHED` directly into `MainActivity` (`launchMode="singleTop"`).
- **NFC:** Tapping an NDEF tag with MIME type `application/vnd.omnilink.pair` or a supported `NfcA` / `IsoDep` / `MifareClassic` tag (`app/src/main/res/xml/nfc_tech_filter.xml`) routes straight into OMNILINK.

---

## 7. Troubleshooting

| Issue | Resolution |
| :--- | :--- |
| **`SDK location not found`** | Set `ANDROID_HOME` or update `sdk.dir` in `local.properties` to your Android SDK path. |
| **Java / Gradle version mismatch** | Ensure `JAVA_HOME` points to **JDK 17** (AGP 8.5.2 does not target older JDKs like 8/11). |
| **KSP / Room schema export error** | Verify `app/schemas/` is writable and run `./gradlew clean assembleDebug`. |
| **No devices appear during scan** | Confirm Bluetooth/Wi-Fi are enabled, grant `BLUETOOTH_SCAN` / `NEARBY_WIFI_DEVICES`, and remember emulators cannot scan physical RF devices. |
| **Debug & Release conflict** | Not an issue by design — debug builds use `.debug` suffix (`com.omnilink.app.debug`). |
| **R8 strips reflection classes in Release** | Keep rules in `app/proguard-rules.pro` protect Room entities/DAOs, ZXing core, and `com.omnilink.app.domain.model.**`. |
| **Gradle network/proxy timeout** | Verify outbound access to `dl.google.com` and Maven Central, or pass `--offline` once dependencies are cached. |

---

## 8. Uninstalling & Clearing Local Data

Because `allowBackup="false"` and backup exclusion rules prevent cloud persistence, uninstalling **OMNILINK** or clearing its app storage in Android Settings permanently erases `omnilink.db`, DataStore preferences, and Android Keystore entries created by the app.
