# Changelog

All notable changes to **TabYou** are documented in this file.
TabYou stays in **`v0.0.x`** throughout the initial build phases.

## [0.0.1] - 2026-12-18
### Added
- Initial Jetpack Compose + Mozilla GeckoView (`arm64-v8a`, API 31+) tablet project scaffold.
- Tablet-only enforcement via `<supports-screens requiresSmallestWidthDp="600">` and runtime `TabletGuard`.
- System browser registration (`ACTION_VIEW` for `http`/`https`, `APP_BROWSER`, `RoleManager.ROLE_BROWSER`).
- Collapsible vertical tab sidebar, address bar, and 2-pane side-by-side Split View with draggable divider.
- Unit tests for `TabletGuard` and `UrlResolver`.
- GitHub Actions CI (`build.yml`, `security-scan.yml`, `upstream-sync.yml`) and `obtainium.json`.
