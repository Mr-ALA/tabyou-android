# TabYou — Desktop-Grade Adaptive Browser (`v0.3.11`)

> [!NOTE]
> **Adaptive Phone, Foldable & Tablet Support (`arm64-v8a` / Android 12+ / API 31+):** TabYou adapts live by window width with **zero features stripped**:
> - **Expanded (`≥ 600dp` — tablets & unfolded inner foldable screens):** Full desktop workspace (persistent vertical sidebar, top command bar, 2–4 pane split view).
> - **Compact (`< 600dp` — phones, folded cover screens, narrow split-screen):** Clean phone-browser layout with slide-over Tabs & Profiles drawer, responsive Settings & Start Page, mobile viewport scaling, inline `Back`/`Forward`/`Reload`/`Home`/`Settings` bar, and optional **Address Bar at Bottom** mode.

**TabYou** brings a desktop-grade workspace browser to Android tablets, foldables, and phones—powered by **Jetpack Compose** and **Mozilla GeckoView**.

## Install & Auto-Update

- **Obtainium (Recommended):**
  1. In Obtainium → **Add app** → paste `https://github.com/Mr-ALA/tabyou-android`
  2. Or import [`obtainium.json`](https://raw.githubusercontent.com/Mr-ALA/tabyou-android/main/obtainium.json) directly.
- **GitHub Releases:** Download the latest `TabYou-v0.3.x.apk` from [**Releases**](https://github.com/Mr-ALA/tabyou-android/releases/latest).
- **In-App Self-Updater:** Built into **Settings → Updates & About → Check for Updates** (with live download progress bar).

---

## Specifications & Feature Matrix

| Category | Capability | Since |
| :--- | :--- | :--- |
| **Platform** | Android 12+ (API 31+), `arm64-v8a`, Adaptive Phone / Foldable / Tablet (`< 600dp` & `≥ 600dp`) | `v0.3.9`–`v0.3.11` |
| **System Role** | Default Internet Browser (`ROLE_BROWSER`), Standalone Web App Windows (`WebAppActivity` with site favicons), Multi-Window (`SecondaryBrowserActivity`), Share Target (`ACTION_SEND`), Multi-Window Drag & Drop | `v0.2.0`–`v0.2.5` |
| **Multi-Profile Engine** | True separate users (`ProfileManager`): isolated GeckoView `contextId`, separate Bookmarks, History, Reading List, Speed Dial, Password Vault namespace, Userscripts, Theme/Settings, optional `BiometricPrompt` lock, and Edit/Confirm-Delete on long-press | `v0.3.0`, `v0.3.8` |
| **Themes & Palettes** | 17 paired **Light** & **Dark** themes including TabYou classics, 7 official **Chrome Material** palettes, and 4 **Brave** palettes | `v0.3.1` |
| **Workspace & Split View** | Collapsible Vertical Tabs (Hidden or 56dp Icon Rail), Auto-Collapse, Instant Tab Search (`Filter tabs…`), Drag-and-Drop Reorder, Tree-Style Tab Nesting, Tab Groups, Merged `SplitUnit` 2–4 Pane Grids (`Side-by-Side` & `Top / Bottom`), **Compare Scroll Sync**, F11 Focus Mode, Quick-Peek, Burn Workspace (`🔥`) | `v0.2.1`, `v0.3.4`, `v0.3.6` |
| **Passwords & 2FA Vault** | Hardware-backed Keystore **AES-256-GCM** vault, Auto-Prompt to Save & Auto-Detect Password Updates, optional **Biometric / Device PIN** lock, built-in **RFC 6238 TOTP (2FA)** generator (`otpauth://` / Base32) with 30s countdown & 1-tap copy, local **Password Health Audit** (weak/reused/2FA), Android System Autofill, Installed-Browser Import Wizard (`.html`/`.csv` with auto-delete) | `v0.2.4`, `v0.3.2` |
| **Privacy & Shields** | Mozilla GeckoView, Strict ETP, Live Tracker Badge, **Shield Network Inspector** (blocked request URLs), 1-tap **Visual Element Hider**, Per-Site Shields (Tracking/JS/Site Data), **Site Storage & Cookie Inspector**, 12 DoH Presets + Custom | `v0.2.3`, `v0.3.3` |
| **Extensions & DevTools** | Firefox `.xpi` WebExtensions (`addons.mozilla.org` + per-session popups/options), 1-click **`.user.js` Userscript Installer**, Offline **Eruda** Console, Custom CSS/JS rules | `v0.1.13`, `v0.2.3` |
| **Media, Reading & Tools** | Picture-in-Picture, Per-Tab Mute/Speaker badge, Playback Speed (`1.0x–2.0x`), Volume Boost (`100%–200%`), Reader Mode v2, **Offline Reading List**, **1-Tap Page Translation**, Save as PDF, Viewport Screenshot (`.png`), Downloads Manager v2 (`FileProvider` tap-to-open & Retry) | `v0.2.2`, `v0.3.4`, `v0.3.5` |
| **Performance & Shortcuts** | Auto-Sleep Background Tabs + **Never Sleep Domains** allowlist, **Keyboard Shortcut Customizer** (`Ctrl+<Key>`), Command Palette v2 (`Ctrl+K`) | `v0.2.1`, `v0.3.4`, `v0.3.6` |
| **Backup & Sync v2** | **Argon2id + AES-256-GCM** encrypted `.tabyou.enc` SAF backup, WebDAV / Git sync (`schema = 2`: Bookmarks, Userscripts, Speed Dial, Custom Workspaces, Reading List, Profiles, Keystore logins & TOTP secrets), and **Scheduled Background Backup** (`WorkManager`) | `v0.2.4`, `v0.3.7` |

---

## Build from Source

### Requirements
- JDK 17
- Android SDK (API 34) configured in `local.properties` or `ANDROID_HOME`

```sh
./gradlew testDebugUnitTest assembleDebug
```

## Documentation
- [`CHANGELOG.md`](CHANGELOG.md)
- [`architecture.md`](architecture.md)
- [`SECURITY.md`](SECURITY.md)
