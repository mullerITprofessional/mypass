<p align="center">
  <img src="app/src/main/res/drawable/app_logo.png" alt="myPass Logo" width="110" />
</p>

<h1 align="center">myPass — Your Personal Credential Vault</h1>

<p align="center">
  <a href="https://developer.android.com/"><img src="https://img.shields.io/badge/Platform-Android%20(API%2026%2B)-green.svg" alt="Platform" /></a>
  <a href="https://kotlinlang.org/"><img src="https://img.shields.io/badge/Language-Kotlin%202.0-blue.svg" alt="Language" /></a>
  <a href="https://developer.android.com/jetpack/compose"><img src="https://img.shields.io/badge/UI-Jetpack%20Compose%20%7C%20Material%203-blueviolet.svg" alt="UI" /></a>
  <a href="#security-architecture"><img src="https://img.shields.io/badge/Security-AES--256--GCM%20%7C%20Argon2id%20%7C%20SQLCipher-red.svg" alt="Security" /></a>
  <img src="https://img.shields.io/badge/Network-100%25%20Offline-00D4FF.svg" alt="Offline" />
</p>

**myPass** (package `com.privatevault.app`) is a modern, lightweight, highly secure, and completely offline personal credential manager designed for Android. It stores and organizes login credentials for email accounts, servers, websites, administration panels, security tools, applications, online services, and personal accounts—without ever touching the Internet.

---

## Screenshots & UI Showcase

<p align="center">
  <img src="docs/screenshots/mypass-ui-showcase.jpg" alt="myPass UI Showcase" width="100%" />
</p>

* **Splash, Setup & Unlock**: Animated Neon Blue myPass lock branding, master password strength meter, and hardware-backed fingerprint unlock.
* **Dashboard**: Quick overview of Total Items, Favorites, Categories grid with live counts, Search bar, and Recently Added credentials.
* **Vault & Filtering**: Search by title, email, username, URL, or IP address with category filter chips and sorting options.
* **Add / Edit & Details**: Flexible credential form with one-tap password generator, custom fields (sensitive fields masked by default), and one-tap copy with clipboard auto-clear.
* **Dark & Light Themes**: Cyber Navy Dark Mode, crisp Light Mode, and Follow System support.

---

## Key Features

- **Strict Zero-Knowledge & Offline-First**: No `android.permission.INTERNET` requested. Cloud backups and device-transfer extractions are disabled at the manifest and OS levels.
- **Hardware-Level Encryption**: All sensitive fields and database records are encrypted using **AES-256-GCM** with authenticated integrity tags and unique 96-bit random IVs.
- **Vetted Key Derivation**: Uses memory-hard **Argon2id** (with PBKDF2-HMAC-SHA256 fallback) and a 16-byte random salt to derive a 256-bit Key Encryption Key (KEK) from your Master Password.
- **Encrypted Local Database**: Encrypted Room SQLite database running **SQLCipher 4.5.4**.
- **Biometric Authentication**: Fingerprint unlocking integrated with `BiometricPrompt` and backed by hardware **AndroidKeyStore** keys without storing or exposing the master password.
- **Screenshot & App-Switcher Protection**: Screen captures, screen recording, and recent-app previews are blocked across sensitive screens using `FLAG_SECURE`.
- **Flexible Credential Model**: Supports title, category, URL, hostname/IP, port, email, username, encrypted password, encrypted notes, and unlimited custom fields (sensitive fields masked by default).
- **Default & Custom Categories**: Preloaded with *Email*, *Servers*, *Websites*, *Tools & Accounts*, *Personal Logins*, and *Other*. Users can create, edit, and delete custom categories.
- **Cryptographic Password Generator**: Powered by `SecureRandom` with customizable length, character sets (uppercase, lowercase, numbers, symbols), and ambiguous character filtering.
- **Auto-Lock & Clipboard Auto-Clear**: Automatically locks the vault on app backgrounding or inactivity timeout, and clears sensitive clipboard data automatically.

---

## Security Architecture

```text
+-------------------------------------------------------------------------+
|                              USER INPUT                                 |
|                  Master Password  /  Fingerprint                        |
+------------------------------------+------------------------------------+
                                     |
                                     v
+------------------------------------+------------------------------------+
|                         KEY DERIVATION LAYER                            |
|  - Argon2id / PBKDF2-HMAC-SHA256 with 16-byte random salt               |
|  - Derives 256-bit Key Encryption Key (KEK)                             |
|  - Or Android KeyStore Biometric Wrap Key (Hardware-backed)             |
+------------------------------------+------------------------------------+
                                     |
                                     v
+------------------------------------+------------------------------------+
|                         DATABASE KEY UNWRAP                             |
|  - AES-256-GCM authenticated decryption with 128-bit integrity tag      |
|  - Obtains random 256-bit Database Encryption Key                       |
+------------------------------------+------------------------------------+
                                     |
                                     v
+------------------------------------+------------------------------------+
|                         STORAGE ENGINE                                  |
|  - SQLCipher Encrypted SQLite Database (Room)                           |
|  - Individual sensitive fields AES-256-GCM encrypted in memory/disk     |
|  - Key zeroization on vault lock (RAM scrubbed with zeroes)             |
+-------------------------------------------------------------------------+
```

1. **Random 256-bit Database Key**: When the vault is initialized, a cryptographically secure random 256-bit key is generated via `SecureRandom`.
2. **Key-Encryption Key (KEK)**: The master password is never stored anywhere. It is processed through **Argon2id** with a 16-byte random salt to produce the KEK.
3. **AES-256-GCM Wrapping**: The database key is wrapped (encrypted) with the KEK using authenticated AES-256-GCM.
4. **Android KeyStore Biometric Integration**: When fingerprint unlock is enabled, the database key is additionally wrapped using a hardware-backed AES-256 key in `AndroidKeyStore`. The fingerprint never replaces the master password, and any biometric changes invalidate the biometric key, safely falling back to master password authentication.
5. **Memory Zeroization**: Whenever the vault is locked (manually or via timeout), the in-memory keys and byte buffers are explicitly overwritten with zeroes, and the active SQLCipher database connection is closed.

---

## Project Structure & Architecture

Built following **Clean Architecture + MVVM** principles:

```text
com.privatevault.app
├── data
│   ├── crypto              # AES-256-GCM, Argon2id/PBKDF2, Android KeyStore
│   ├── local               # SQLCipher Room DB, Entities, DAOs, DatabaseFactory
│   └── repository          # Repository implementations with automated encryption
├── domain
│   ├── model               # Pure Kotlin domain models (Credential, Category, CustomField, etc.)
│   ├── repository          # Clean repository interfaces
│   └── usecase             # Discrete use cases (Credential, Category, Security)
├── security                # VaultSessionManager, BiometricHelper, Auto-lock
└── presentation
    ├── components          # Reusable Premium Material 3 composables
    ├── navigation          # Navigation Graph and Route definitions
    ├── screens             # Splash, Setup, Unlock, Dashboard, Vault, Details, Edit, Settings
    └── theme               # Material 3 colors, typography, Dark/Light theme definitions
```

---

## Build and Installation Instructions

### Prerequisites

- **Java Development Kit (JDK)**: JDK 17 or JDK 21 (e.g., Android Studio JBR).
- **Android SDK**: Compile/Target SDK 34.
- **Minimum Device SDK**: Android 8.0 (API 26) or higher.

### Compile and Run Unit Tests

```bash
./gradlew testDebugUnitTest
```

On Windows PowerShell / CMD:
```cmd
gradlew.bat testDebugUnitTest
```

### Build the Debug APK

```bash
./gradlew assembleDebug
```

The compiled APK will be located at:
```text
app/build/outputs/apk/debug/app-debug.apk
```

### Install onto an Android Phone or Emulator

Connect your Android phone via USB (with Developer Mode & USB Debugging enabled) and run:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## Verification and Security Guarantees

- **No Internet Access**: The application cannot make network requests or leak data.
- **Strict Privacy**: Android auto-backup (`android:allowBackup="false"`) and device transfer backups are fully blocked.
- **Tampering Detection**: Any tampering with encrypted payloads or database files throws an `AEADBadTagException` and prevents unauthorized decryption.
- **Zero Hardcoded Secrets**: All keys, salts, and nonces are generated dynamically with `SecureRandom`.
