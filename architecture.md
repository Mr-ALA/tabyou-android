# TabYou Architecture

## Stack
- **UI Shell:** Jetpack Compose + Material 3 (dark-first tablet workspace).
- **Rendering Engine:** Mozilla GeckoView (`geckoview-omni-arm64-v8a`), providing hardware-accelerated `SurfaceView` rendering, Enhanced Tracking Protection (Strict), Total Cookie Protection, Contextual Identities, and `WebExtensionController`.
- **Crypto / Sync (Planned `v0.0.5`):** Pure Kotlin (`argon2kt` / `AES-256-GCM`) for zero-knowledge `.tabyou.enc` local SAF backups and optional WebDAV / Git encrypted blob sync.

## Module Layout (`v0.0.1`)
- `TabYouApp.kt` — Initializes the shared `GeckoRuntime` with strict content blocking.
- `TabletGuard.kt` — Enforces `smallestScreenWidthDp >= 600` and wraps `RoleManager.ROLE_BROWSER`.
- `UrlResolver.kt` — Normalizes address bar input and search queries.
- `BrowserState.kt` — Manages `GeckoSession` tabs, split-view pane assignment, and lifecycle cleanup.
- `ui/TabYouScreen.kt` — Collapsible vertical tab sidebar, command bar, and draggable multi-pane `GeckoView` layout.
- `MainActivity.kt` — Handles `ACTION_VIEW` browser intents, runtime tablet guard, and default-browser role requests.
