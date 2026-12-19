# TabYou — Desktop-Grade Tablet Browser (`v0.1.10`)

> [!NOTE]
> **Tablet-Only (`arm64-v8a` / Android 12+ / API 31+):** TabYou is built exclusively for Android tablets, foldables, and Desktop Mode / Samsung DeX (`smallestScreenWidthDp >= 600`). It is intentionally blocked on small/phone screens.

**TabYou** brings a true desktop-style workspace browser to Android tablets—powered by **Jetpack Compose** and **Mozilla GeckoView**.

## Install & Auto-Update

- **Obtainium (Recommended):**
  1. In Obtainium → **Add app** → paste `https://github.com/Mr-ALA/tabyou-android`
  2. Or import [`obtainium.json`](https://raw.githubusercontent.com/Mr-ALA/tabyou-android/main/obtainium.json) directly.
- **GitHub Releases:** Download `TabYou-v0.1.x.apk` from [**Releases**](https://github.com/Mr-ALA/tabyou-android/releases/latest).
- **In-App Self-Updater:** Built into **Settings → Updates & About → Check for Updates**.

---

## Specifications & Feature Matrix

| Category | Capability | Status |
| :--- | :--- | :--- |
| **Platform** | Android 12+ (API 31+), `arm64-v8a`, Tablet-Only (`>= 600dp`) | `v0.1.10` |
| **System Role** | Default Internet Browser (`ROLE_BROWSER`), Web App Shortcuts (PWA), Share Target (`ACTION_SEND`), Multi-Window Drag & Drop | `v0.1.10` |
| **Engine & Privacy** | Mozilla GeckoView, Strict ETP, Live Tracker Badge, Per-Site Shields (Tracking/JS/Site Data), 12 DoH Presets + Custom | `v0.1.10` |
| **Workspace** | Collapsible Vertical Tabs (Hidden or 56dp Icon Rail), Auto-Collapse, Drag-and-Drop Reorder, Tab Groups, Merged `SplitUnit` 2–4 Pane Grids, F11 Focus Mode, Quick-Peek | `v0.1.10` |
| **Workspaces & Burn** | Custom Color-Coded Isolated Contexts + One-Tap **Burn Workspace** (`🔥`) | `v0.1.9` |
| **Media & Reading** | Picture-in-Picture (manual + auto), Per-Tab Mute, Playback Speed (`1.0x–2.0x`), Volume Boost (`100%–200%`), Reader Mode v2, Save as PDF | `v0.1.9` |
| **Extensions & DevTools** | Firefox `.xpi` WebExtensions (`addons.mozilla.org` + per-session popups/options), Offline **Eruda** Console, Userscripts & Custom CSS | `v0.1.0` |
| **Passwords & Import** | Hardware-backed Keystore AES-256-GCM Password Vault, Android System Autofill, Smart Installed-Browser Import Wizard (`.html`/`.csv` with auto-delete) | `v0.1.8` |
| **Backup & Sync** | **Argon2id + AES-256-GCM** encrypted `.tabyou.enc` SAF backup + WebDAV / Git sync (Bookmarks, Userscripts, Speed Dial, Custom Workspaces) | `v0.1.10` |

---

## Build from Source

### Requirements
- JDK 17
- Android SDK (API 34) configured in `local.properties` or `ANDROID_HOME`

```sh
./gradlew testDebugUnitTest assembleDebug
```

## Documentation
- [`architecture.md`](architecture.md)
- [`CHANGELOG.md`](CHANGELOG.md)
- [`SECURITY.md`](SECURITY.md)
