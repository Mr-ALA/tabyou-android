# TabYou Architecture

Current architecture as of **`v0.4.1`** (`arm64-v8a`, Android 12+ / API 31+, targetSdk 35).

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
- Release APKs are built via `.github/workflows/build.yml` (`arm64-v8a` only, signed when keystore secrets are configured) and are ~221 MB primarily due to bundled `geckoview-omni-arm64` native libraries.
- `isMinifyEnabled` is currently `false` pending device-verified ProGuard/R8 keep rules for JGit, BouncyCastle, and GeckoView reflection.
- Automated security scanning is defined in `.github/workflows/security-scan.yml` (Gitleaks + Gradle dependency graph submission + PR dependency review).

## Planned (`v0.4.2+`)
- `v0.4.2` — Per-site permissions center, URL tracking parameter stripper, optional cookie banner auto-dismiss.
- `v0.4.3` — Named session templates, export/share split group, collapsible tree-tab branches.
- `v0.4.4` — Global media mini-controller, video download/cast helper, per-profile download folders.
- `v0.4.5` — Automatic live conflict-free sync v3, full-page screenshot polish, expanded tests (including instrumented Keystore tests).
