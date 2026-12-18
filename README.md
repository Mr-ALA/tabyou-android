# TabYou — Desktop-Grade Tablet Browser (`v0.0.13`)

> [!NOTE]
> **Tablet-Only (`arm64-v8a` / Android 12+ / API 31+):** TabYou is built exclusively for Android tablets, foldables, and Desktop Mode / Samsung DeX (`smallestScreenWidthDp >= 600`). It is intentionally blocked on small/phone screens.

**TabYou** brings a true desktop-style workspace browser to Android tablets—powered by **Jetpack Compose** and **Mozilla GeckoView**.

## Install & Auto-Update

- **Obtainium (Recommended):**
  1. In Obtainium → **Add app** → paste `https://github.com/Mr-ALA/tabyou-android`
  2. Or import [`obtainium.json`](https://raw.githubusercontent.com/Mr-ALA/tabyou-android/main/obtainium.json) directly.
- **GitHub Releases:** Download `TabYou-v0.0.x.apk` from [**Releases**](https://github.com/Mr-ALA/tabyou-android/releases/latest).
- **In-App Self-Updater:** Built into **Settings → Updates → Check for Updates** (`v0.0.5`).

---

## Specifications & Planned Feature Matrix

| Category | Capability | Status |
| :--- | :--- | :--- |
| **Platform** | Android 12+ (API 31+), `arm64-v8a`, Tablet-Only (`>= 600dp`) | `v0.0.1` |
| **System Role** | Recognized by Android as a Default Internet Browser (`ROLE_BROWSER`, `http`/`https`) | `v0.0.1` |
| **Engine** | Mozilla GeckoView (`geckoview-omni-arm64-v8a`), Strict ETP + Total Cookie Protection | `v0.0.1` |
| **Workspace** | Collapsible Vertical Tabs + 2-Pane Side-by-Side Split View with draggable divider | `v0.0.1` |
| **Multitasking** | 2–4 Pane Grids, Tab Groups, Sleeping Tabs, Contextual Identity Workspaces, PiP | `v0.0.2`–`v0.0.4` |
| **Extensions** | Full `.xpi` WebExtensions (`addons.mozilla.org` storefront + toolbar popups) | `v0.0.3` |
| **DevTools** | Embedded offline **Eruda** in-page console + USB/Wi-Fi `about:debugging` | `v0.0.3` |
| **Backup & Sync** | Single-passphrase **Argon2id + AES-256-GCM** SAF export/import + WebDAV/Git sync | `v0.0.5` |
| **Maintenance** | Automated weekly GeckoView/Eruda upstream checks + in-app self-updater | `v0.0.1` / `v0.0.5` |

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
