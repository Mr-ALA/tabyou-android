# TabYou Architecture

Current architecture as of **`v0.5.7`** (`arm64-v8a`, Android 12+ / API 31+, targetSdk 35).

## Stack
- **UI Shell:** Jetpack Compose + Material 3 with 17 paired Light/Dark palettes (including Chrome Material & Brave palettes) and adaptive phone (`< 600.dp`) / tablet & foldable (`>= 600.dp`) layouts.
- **Rendering Engine:** Mozilla GeckoView (`geckoview-omni-arm64-v8a`), configured in `TabYouApp.kt` with Enhanced Tracking Protection (`STRICT`), Total Cookie Protection (`ACCEPT_FIRST_PARTY_AND_ISOLATE_OTHERS`), and `WebExtensionController` support.
- **Vault & Crypto:**
  - On-device passwords & TOTP secrets: Android Keystore AES-256-GCM (`EncryptedPasswordVault.kt`), stored per profile (`passwords.ks.enc` / `passwords_<profileId>.ks.enc`). Profiles currently share one Keystore alias (`tabyou_password_vault_key`) for backward compatibility; profile deletion removes the profile's vault file via `EncryptedPasswordVault.deleteVaultFiles`.
  - Exported backups & remote sync: client-side **Argon2id + AES-256-GCM** (`VaultCrypto.kt`).
  - Sync transports: local SAF export/import, WebDAV (Basic auth), and Git via JGit (PAT). Both WebDAV and Git enforce HTTPS-only URLs, reject embedded URL credentials, and reject cross-scheme HTTP redirects (`VaultSyncManager.requireHttpsSyncUrl`).

## Module Layout
### Core & Services (`app/src/main/java/com/mrala/tabyou/`)
- `TabYouApp.kt` — Initializes the shared `GeckoRuntime` with strict content blocking.
- `MainActivity.kt` — Adaptive entry point handling `ACTION_VIEW` intents, default-browser role requests, PiP, and configuration changes across phones, foldables, and tablets.
- `BrowserState.kt` — `GeckoSession` tab lifecycle, multi-pane split groups, omnibox suggestions (including instant calculator/unit converter), history/bookmarks, and screenshot capture.
- `BrowserSettings.kt` — Persistent settings, custom search bangs (`customBangsJson`), theme/palette, phone address bar position, DNS, and auto-sleep configuration.
- `UrlResolver.kt` — URL normalization, built-in and custom `!bang` routing, internal `tabyou://` page constants, and `OmniboxCalculator`.
- `ProfileManager.kt` — Multi-profile engine managing profile metadata, per-profile directories, preferences, and vault cleanup on delete.
- `EncryptedPasswordVault.kt` — Keystore-backed password & TOTP vault wired to GeckoView `Autocomplete.StorageDelegate`, with centralized per-profile file path helpers.
- `VaultCrypto.kt` — Argon2id key derivation + AES-256-GCM encrypt/decrypt for `.tabyou.enc` blobs.
- `VaultSyncManager.kt` — SAF backup/restore, HTTPS-enforced WebDAV sync, and HTTPS-enforced JGit sync with conflict-merging JSON snapshots.

### UI Shell (`app/src/main/java/com/mrala/tabyou/ui/`)
- `TabYouScreen.kt` — Root layout orchestration switching between compact phone and desktop/tablet modes via `BoxWithConstraints`.
- `TopCommandBar.kt` — Address bar, omnibox suggestions, zoom badge pill, phone navigation controls, and `⋮` menu.
- `SidebarPanel.kt` — Vertical tab sidebar, collapsible icon rail, groups, bookmarks/history/downloads shortcuts, and profile switcher.
- `GeckoPane.kt` — Routes internal `tabyou://` pages (`start`, `settings`, `bookmarks`, `history`, `downloads`) and live `GeckoView` panes.
- `NativeManagersPages.kt` — Full-page `tabyou://bookmarks`, `tabyou://history`, and `tabyou://downloads` managers.
- `SettingsVaultDialog.kt` — Responsive settings, custom bangs, password vault, backup/sync, and self-updater UI.
- `BrowserDialogs.kt` — `ProfilesManagerDialog`, `ShieldNetworkInspectorDialog`, and supporting dialogs.
- `SplitDividers.kt` — Draggable split-pane dividers.
- `StartPageAndContext.kt` — Speed dial start page and context menus.
- `TabYouTheme.kt` — 17 paired Light/Dark color palettes.

## Distribution & Build Notes
- Release APKs are built via `.github/workflows/build.yml` (`arm64-v8a` only, signed when keystore secrets are configured) with **R8 minification and resource shrinking enabled** (`app/proguard-rules.pro`), measuring **~181.8 MB** (down from 222.58 MB pre-R8; remaining size is primarily bundled `geckoview-omni-arm64` native libraries).
- Instrumented Keystore/download tests live in `app/src/androidTest/` and run on weekly/manual `.github/workflows/android-test.yml`.
- Automated security scanning is defined in `.github/workflows/security-scan.yml` (Gitleaks + Gradle dependency graph submission + PR dependency review).

## Status (`v0.5.x` Complete)
- `v0.5.0` — Persistent per-profile downloads history, Android download notifications, filename deduplication, Clean Missing.
- `v0.5.1` — UI polish pass (`TabYouTokens`, rounded phone `⋮` bottom sheet, integrated address-bar loading hairline, icon-driven empty states, `animateItem()`).
- `v0.5.2` — Predictive back (`enableOnBackInvokedCallback="true"`), improved `BackHandler` priority, foldable hinge awareness (`androidx.window`).
- `v0.5.3` — Sync v3 diff summary (`SyncDiffCalculator`), auto-sync / Wi-Fi-only toggles, status & error banners.
- `v0.5.4` — Visual Tab Switcher Grid (`TabSwitcherDialog`), `[N]` tab badge, opt-in safe address-bar gestures, persistent recently closed tabs.
- `v0.5.5` — System media notification (`MediaNotificationHelper`), `ReaderTools`, and `ReadAloudHelper` (`TextToSpeech`).
- `v0.5.6` — Instrumented Android Keystore tests, emulator CI workflow, Node 24-ready GitHub Actions.
- `v0.5.7` — R8 minification & resource shrinking (**−40.78 MB / −18.3%** APK reduction).
