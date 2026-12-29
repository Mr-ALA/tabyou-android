# Changelog

All notable changes to **TabYou** are documented in this file.

## [0.7.11] - 2026-12-30
### Fixed
- **Bogus `Autofill Saved Login?` Popup on Signup Forms (`BrowserState.kt`):** Filtered out empty-origin / blank-password placeholder options (such as GeckoView's generated-password/empty entries showing `(No username)` with no origin) inside `onLoginSelect`, so tapping password or confirm-password fields on signup pages no longer pops up an empty autofill dialog.
- **Ignore Blank Password Saves (`EncryptedPasswordVault.kt`):** `classifyLoginSave()` now returns `ALREADY_SAVED` when origin is invalid or password is blank so forms without a typed password never trigger a save prompt.

## [0.7.10] - 2026-12-28
### Added / Updated (`v0.7.x` Series Complete)
- **Click-Outside-to-Collapse Sidebar (`TabYouScreen.kt`):** On tablet/foldable layouts when `autoCollapseSidebar` is enabled, tapping anywhere outside the expanded sidebar collapses it back without swallowing the tap target's own click.
- **Gradle & Lint Polish:** Upgraded Gradle wrapper from `8.11.1` to `8.12.1` and swapped deprecated `Icons.Filled.InsertDriveFile` to `Icons.AutoMirrored.Filled.InsertDriveFile` in `NativeManagersPages.kt`.
- **Docs Sync:** Updated `architecture.md`, `CHANGELOG.md`, and `README.md` with the complete `v0.7.x` series.

## [0.7.9] - 2026-12-28
### Added
- **Smart Workspaces & Move-to-Workspace (`BrowserState.kt`, `SidebarPanel.kt`):** Added `moveTabToWorkspace()` and a color-dot **Move to `<Workspace>`** section in the tab context menu.
- **Domain Routing Rules (`BrowserSettings.kt`, `SettingsVaultDialog.kt`):** Added pure-Kotlin `WorkspaceRouter` (exact host & subdomain matching) and a collapsible **Workspace Routing Rules** editor in **Settings → Performance & Downloads** (`domain=Workspace`).
- **Localization & Tests:** Added 4 new strings across all 7 locales + `workspaceRouterMatchesExactAndSubdomains()` unit test in `TabYouCoreTest.kt`.

## [0.7.8] - 2026-12-28
### Added
- **Material You Dynamic Color (`TabYouTheme.kt`, `TabYouScreen.kt`, `BrowserSettings.kt`, `SettingsVaultDialog.kt`):** Added a persistent **Dynamic Color (Material You)** toggle in **Settings → Appearance** using Android 12+ `dynamicDarkColorScheme` / `dynamicLightColorScheme`.
- **AMOLED True Black:** Added a persistent **AMOLED True Black** toggle that overrides dark-mode backgrounds and surfaces to pure `#000000` / `#050507` / `#0D0D10` while keeping accent colors and light themes untouched.
- **Localization & Tests:** Added 4 new strings across all 7 locales + `amoledTrueBlackOverridesDarkSurfacesOnly()` unit test in `TabYouCoreTest.kt`.

## [0.7.7] - 2026-12-28
### Added / Fixed
- **Downloads 2.0 (`DownloadManagerHelper.kt`, `NativeManagersPages.kt`):** Added `DownloadFileKind` MIME/extension classification (`IMAGE`, `VIDEO`, `AUDIO`, `PDF`, `ARCHIVE`, `APK`, `DOCUMENT`, `FILE`) with color-coded icon badges on every download row.
- **Delete Confirmation:** Deleting a download from `tabyou://downloads` now opens a confirmation `AlertDialog` instead of removing the file on a single tap; localized the final hardcoded `"Delete"` contentDescription.
- **Ask Where to Save (`BrowserSettings.kt`, `SettingsVaultDialog.kt`):** Added a persistent **Ask where to save** toggle in **Settings → Performance & Downloads**.
- **Localization & Tests:** Added 4 new strings across all 7 locales + `downloadManagerClassifiesFileKinds()` unit test in `TabYouCoreTest.kt`.

## [0.7.6] - 2026-12-28
### Added
- **Reader Mode 2.0 (`BrowserSettings.kt`, `BrowserState.kt`, `MediaAndReaderHelpers.kt`, `TopCommandBar.kt`):** Added persistent reader preferences for **True Black OLED** theme (`#000000`), font family (`Sans` / `Serif` / `Mono`), text size (`13–30px`), line height (`1.4` / `1.65` / `2.0`), and column width (`54` / `68` / `84ch`), applied via CSS + `ReaderTools.buildReaderStyleJs(...)`.
- **Compact Read-Aloud & Reader Mini-Bar (`TabYouScreen.kt`):** Added a scrollable mini-bar that opens with Reader Mode, housing **Read Aloud / Stop** (`ReadAloudHelper` with proper `DisposableEffect` cleanup), playback speed cycling (`0.8x–2.0x`), theme pills, font pills, `A−`/`A+`, line height, column width, and close button.
- **Localization & Tests:** Added 8 new strings across all 7 locales (`en`, `ar`, `fr`, `es`, `de`, `tr`, `pt-rBR`) + `readerToolsCyclesRateSpacingAndWidth()` unit test in `TabYouCoreTest.kt`.

## [0.7.5] - 2026-12-28
### Added
- **Per-Site Shields Card (`TopCommandBar.kt`, `BrowserSettings.kt`, `BrowserState.kt`):** Upgraded the Shield popup into a clean per-site privacy card with domain header (`TextDirection.Ltr`), **HTTPS / Not Secure** badge, blocked tracker counter, persistent per-domain **Shields UP/DOWN** toggle, **JavaScript** toggle, and per-domain **Cookie Banners** auto-hide override.
- **On-Device Privacy Stats (`SettingsVaultDialog.kt`):** Added a local-only **Privacy Stats** card at the top of **Settings → Privacy & Security** showing **Trackers Blocked**, **Links Cleaned** (tracking query parameters stripped), and **Est. Time Saved** with a **Reset Stats** button.
- **Localization & Tests:** Added 18 new strings across all 7 locales (`en`, `ar`, `fr`, `es`, `de`, `tr`, `pt-rBR`) and unit tests for `PrivacyStatsFormatter` in `TabYouCoreTest.kt`.

## [0.7.4] - 2026-12-28
### Fixed
- **Omnibox Enter Key Leak (Final Root-Cause Fix):** After `focusManager.clearFocus()` runs during omnibox submit, Android/Compose moves focus immediately onto the first focusable node in `TopCommandBar` (the hamburger button), so the leftover `Enter` `KeyUp` toggled the sidebar back open after the omnibox's `onPreviewKeyEvent` had already lost focus. Added a **root-level** `onPreviewKeyEvent` guard (`suppressNextEnterKeyUp` with 800ms safety reset) + `keyboardController?.hide()` + `clearFocus(force = true)` in `TabYouScreen.kt` so no button anywhere in the app can ever receive the leftover `KeyUp`.
- **Closing Tabs No Longer Collapses Sidebar:** Added `collapseSidebar: Boolean = true` to `TabYouState.selectTab()` (`BrowserState.kt`) and passed `collapseSidebar = false` when `closeTab()` activates the next tab, so closing multiple tabs in a row keeps the sidebar open.

## [0.7.3] - 2026-12-28
### Fixed
- **Ghost New Tab After Pressing Enter (Root Cause Fix):** Intercepted and consumed both `KeyDown` and `KeyUp` of `Key.Enter` / `Key.NumPadEnter` on the omnibox `BasicTextField` (`TopCommandBar.kt`), and marked the collapsed `IconRailSidebar` `+` button non-focusable (`SidebarPanel.kt`). Previously, `Enter` `KeyUp` leaked onto the `+` button right after `focusManager.clearFocus()` and opened an unwanted blank tab.

## [0.7.2] - 2026-12-28
### Fixed
- **Sidebar Pop-Out After Submitting URL (Root Cause Fix):** Replaced `Modifier.clickable` on `IconRailSidebar` (`SidebarPanel.kt`) with `pointerInput { detectTapGestures { ... } }`. Previously, calling `focusManager.clearFocus()` on Enter moved keyboard focus to the first focusable node (`IconRailSidebar`), causing the `Enter` key-up event to expand the collapsed sidebar. Real finger/mouse taps on empty rail space still expand it normally.

## [0.7.1] - 2026-12-28
### Added / Fixed
- **Non-Editable `tabyou://` Address-Bar Placeholder:** Added `UrlResolver.isInternalUrl()`. When focusing the address bar on any `tabyou://` page (`start`, `settings`, `bookmarks`, `history`, `downloads`), the URL clears automatically and renders as a muted non-editable placeholder inside `BasicTextField` `decorationBox`, restoring cleanly if unfocused without submitting.
- **Sidebar Auto-Collapse Guard:** Collapsed sidebar now stays closed after launching with `autoCollapseSidebar` enabled and after submitting a URL in both compact and tablet/foldable modes (`TabYouScreen.kt`).
- **Smart Omnibox & Duplicate Tab Cleanup:** Added a highlighted **Switch** pill badge for open-tab omnibox suggestions and a **Close Dupes (N)** button in `TabSwitcherDialog` backed by `TabYouState.duplicateTabIds()` / `closeDuplicateTabs()` (preserves pinned and focused tabs; localized across all 7 locales).
- **Tests:** Added `internalUrlDetectionMatchesTabYouSchemeOnly()` in `TabYouCoreTest.kt`.

## [0.7.0] - 2026-12-22
### Added / Localized
- **100% UI Localization:** Extracted and translated the final 2 English-only dialog files (`ExtensionDialogs.kt` & `PowerToolsDialogs.kt`) across all 7 locales (`en`, `ar`, `fr`, `es`, `de`, `tr`, `pt-rBR`), plus explicit `TextDirection.Ltr` on userscript host patterns.
- **CI Verified:** All 346 strings + `tab_count` plurals across 7 locales are enforced by `LocalizationCompletenessTest`.

## [0.6.12] - 2026-12-22
### Fixed
- **Sidebar Auto-Collapse on Internal Pages:** `openInternalPageTab()` (`BrowserState.kt`) now respects `autoCollapseSidebar` so opening `tabyou://settings`, `tabyou://bookmarks`, `tabyou://history`, or `tabyou://downloads` for the first time collapses the sidebar automatically, matching `selectTab()` and `navigateTab()`.

## [0.6.11] - 2026-12-22
### Added / Verified (`v0.6.x` Series Complete)
- **Automated Localization Completeness Test:** Added `LocalizationCompletenessTest` (runs on every unit test & CI build) verifying zero missing/extra string keys, exact format-placeholder parity (`%1$d`, `%1$s`, `%%`, `formatted="false"`), and `<plurals name="tab_count">` parity across all 7 locales (`en`, `ar`, `fr`, `es`, `de`, `tr`, `pt-rBR`).
- **Docs Wrap-Up:** Updated `architecture.md`, `CHANGELOG.md`, and `README.md` (EN + RTL AR + direct sideload URL) for the completed `v0.6.x` series.

## [0.6.10] - 2026-12-22
### Fixed / Polished
- **RTL & LTR Directionality Audit:** Enforced explicit `TextDirection.Ltr` on URLs, hosts, and download filenames across `TopCommandBar.kt` (omnibox), `StartPageAndContext.kt` (context menu URL), `NativeManagersPages.kt` (bookmarks/history URLs & download filenames), and `TabSwitcherDialog.kt` (tab card host labels) so technical text never scrambles in Arabic RTL mode.
- **Long-String Layout Polish:** Added `maxLines = 2, overflow = TextOverflow.Ellipsis` on `SettingsSummaryRow` and `SettingsExpandableCard` headers in `SettingsComponents.kt` so longer German/French/Turkish titles wrap gracefully on narrow foldable cover screens.
- Localized remaining `"Delete"` `contentDescription` on History rows in `NativeManagersPages.kt`.

## [0.6.9] - 2026-12-22
### Added / Localized
- **Tier-1 World Language Packs:** Added complete `338`-string + `<plurals>` translations for **French (`fr`)**, **Spanish (`es`)**, **German (`de`)**, **Turkish (`tr`)**, and **Portuguese – Brazil (`pt-rBR`)** in `res/values-*/strings.xml` and registered them in `locales_config.xml` and `LocaleHelper.kt`.
- **2-Column Language Picker:** Updated the **Language** picker in **Settings → Appearance** and **Quick Setup** to a clean 2-column grid so all 8 options (System Default + 7 languages with native names) fit comfortably on narrow phone/foldable cover screens.
- **i18n Cleanup Included:** Ships the `2bb9a6f` cleanup finishing the remaining inner labels in `SettingsVaultDialog.kt`, stragglers in `SidebarPanel.kt` / `NativeManagersPages.kt`, and wiring `pluralStringResource(R.plurals.tab_count, ...)` in `TabSwitcherDialog.kt`.
- **Tests:** Expanded `LocaleHelperTest` for `fr`, `es`, `de`, `tr`, and `pt-BR`/`pt` normalization.

## [0.6.8] - 2026-12-22
### Added / Localized
- **Native Managers & Notifications (EN & AR):** Localized `NativeManagersPages.kt` (Bookmarks, History, Downloads), `DownloadManagerHelper.kt` notification channel/progress/completion/toast messages, and `MediaNotificationHelper` (`MediaAndReaderHelpers.kt`).
- **`GeckoRuntime` Locale Alignment:** Updated `BrowserSettingsState.applyToRuntime()` to sync `runtime.settings.setLocales(...)` with the user's selected TabYou language so web `Accept-Language` headers match the app locale.

## [0.6.7] - 2026-12-22
### Added / Localized
- **Sidebar, Tab Switcher, Dialogs & Command Palette (EN & AR):** Extracted and translated `SidebarPanel.kt`, `TabSwitcherDialog.kt`, `BrowserDialogs.kt`, `CommandPalette.kt`, and confirmation dialogs into `res/values/strings.xml` and `res/values-ar/strings.xml`.
- **Arabic Plurals:** Added `<plurals name="tab_count">` with full Arabic quantity forms (`zero`, `one`, `two`, `few`, `many`, `other`).

## [0.6.6] - 2026-12-22
### Added / Localized
- **Top Bar, Phone Sheet & Menus Localized (EN & AR):** Extracted and translated navigation buttons, Site Shields menu, desktop overflow menu, phone `ModalBottomSheet` quick tiles, reader/media/zoom rows, and Start Page / Context Menu / Quick Peek labels into `res/values/strings.xml` and `res/values-ar/strings.xml` (`TopCommandBar.kt`, `StartPageAndContext.kt`).
- **AutoMirrored RTL Icons:** Replaced the last 2 deprecated `Icons.Default.ArrowBack` / `ArrowForward` usages in `StartPageAndContext.kt` with `Icons.AutoMirrored.Filled.ArrowBack` / `ArrowForward` for proper RTL mirroring.

## [0.6.5] - 2026-12-22
### Added / Localized
- **Full Settings Localization (EN & AR):** Extracted and translated all Settings category cards, expandable **Advanced** cards, toggle titles/subtitles, search placeholder/empty state, back navigation, and Updates/About strings into `res/values/strings.xml` and `res/values-ar/strings.xml` (`SettingsComponents.kt`, `SettingsVaultDialog.kt`).
- **Expanded Bilingual Settings Search:** Added extra Arabic search keywords across Appearance, Search, Downloads, Backup & Sync, Passwords, and Updates in `SettingsSearchIndex.kt`.

## [0.6.4] - 2026-12-22
### Added
- **i18n Foundation (`locales_config.xml` & `LocaleHelper`):** Added Android per-app language support via `res/xml/locales_config.xml`, `res/values/strings.xml`, and `res/values-ar/strings.xml` registered in `AndroidManifest.xml`.
- **Live In-App Language Picker:** Added instant **Language** selection (**System Default**, **English**, **العربية**) under **Settings → Appearance** and **Quick Setup** using Android 13+ `LocaleManager` with API 31–32 `SharedPreferences`/`Configuration` fallback.
- **Live RTL/LTR Layout Direction:** Wired `CompositionLocalProvider(LocalLayoutDirection provides ...)` in `MainActivity` so switching between English and Arabic flips layout direction cleanly without closing saved tabs.
- **Tests:** Added `LocaleHelperTest` covering tag normalization, regional fallbacks, RTL detection, and supported language metadata.

## [0.6.3] - 2026-12-21
### Added / Fixed
- **Guided Quick Setup Card:** Added a compact 15-second setup card under **Settings → Updates & About** for Theme Mode and Phone Address-Bar Position, plus an `R8 Optimized` status badge.
- **Safe Reset Settings to Defaults:** Added `BrowserSettingsState.resetPreferencesToDefaults()` with an explicit confirmation dialog that restores preferences without touching saved passwords, bookmarks, history, downloads, or session templates.
- **CI Fixes:** Added `.gitleaksignore` for the verified third-party false positive in `eruda.min.js#L8` and enabled GitHub Actions PR creation so `Upstream GeckoView Sync Check` can open update PRs automatically.

## [0.6.2] - 2026-12-20
### Redesigned / Simplified
- **Everyday vs. Advanced Split (`SettingsExpandableCard`):** Tucked power-user tools (**Encrypted DNS**, **Site Permissions**, **Custom `!bang` Shortcuts**, **Keyboard Shortcuts**, **Cloud Sync (WebDAV/Git)**, **Password Health Audit**, and **Shortcut Reference**) into clean collapsible **Advanced** cards — 100% of features remain one tap away while every Settings page feels calm and scannable.
- **Plain-English Copy & Helper Subtitles:** Simplified technical labels (e.g., *Block Trackers & Ads*, *Downloads Folder*, *Encrypted Local Backup*) with concise 1-line helper subtitles under each card.

## [0.6.1] - 2026-12-20
### Added / Redesigned
- **Clean Phone Settings Hub (`< 600dp`):** Replaced horizontal scrolling category pills with a single-column Chrome/Android-style **Settings Hub** featuring live summary subtitles (e.g., active theme, search engine, saved login count, app version) and a full-width detail view with a **Back** arrow.
- **Instant Settings Search (EN & AR):** Added `SettingsSearchBar` powered by `SettingsSearchIndex` on both phone hub and the tablet/foldable left navigation rail.
- **Refined Tablet Navigation Rail (`>= 600dp`):** Widened to `250.dp` with live subtitles under each category and scrollable search results.

## [0.6.0] - 2026-12-20
### Added / Refactored
- **Modular Settings Foundation (`ui/settings/`):** Extracted shared `SettingsCard`, `ToggleRow`, and `SelectableChip` into `SettingsComponents.kt` alongside new reusable Chrome/Android-style building blocks: `SettingsSummaryRow`, `SettingsExpandableCard`, `SettingsSearchBar`, and `SettingsStatusBadge`.
- **Searchable Settings Index (`SettingsSearchIndex.kt`):** Pure-Kotlin keyword index supporting both **English and Arabic** search queries across all 9 Settings categories.
- **Tests:** Added `settingsSearchIndexMatchesEnglishAndArabicKeywords()` in `TabYouCoreTest.kt`.

## [0.5.7] - 2026-12-20
### Changed / Optimized
- **R8 Minification & Resource Shrinking (`proguard-rules.pro`):** Enabled `isMinifyEnabled = true` and `isShrinkResources = true` on release builds with conservative keep rules for GeckoView, BouncyCastle, JGit, WorkManager, Biometric, and TabYou activities/autofill.
- **Measured APK Size Drop:** Release APK shrunk from **`222.58 MB` → `181.8 MB`** (**−40.78 MB / −18.3%**).
- **Wrap-Up of `v0.5.x`:** Synced `architecture.md` and `README.md` (EN + RTL AR + direct sideload URL).

## [0.5.6] - 2026-12-20
### Added / Changed
- **Instrumented Android Tests (`androidTest`):** Added `androidx.test:runner:1.6.2`, `androidx.test.ext:junit:1.2.1`, and `EncryptedPasswordVaultInstrumentedTest` exercising real Android Keystore vault create/reload/update/exact-host-match/profile-deletion isolation and download missing-file pruning (using throwaway profile IDs).
- **Emulator CI Workflow:** Added opt-in/weekly `.github/workflows/android-test.yml` running `connectedDebugAndroidTest` on API 34 `arm64-v8a` emulator without slowing down push/tag APK builds.
- **CI Modernization:** Upgraded `.github/workflows/build.yml` to `actions/checkout@v7`, `gradle/actions/setup-gradle@v6`, `actions/upload-artifact@v7`, and `softprops/action-gh-release@v3`.

## [0.5.5] - 2026-12-20
### Added
- **System Media Notification (`MediaNotificationHelper`):** Automatically posts an ongoing Android notification (`tabyou_media` channel) while any tab is playing audio, allowing one-tap return to the browser from the shade or lockscreen (auto-clears when playback stops).
- **Enhanced Reader & Read Aloud Helpers (`MediaAndReaderHelpers.kt`):** Added `ReaderTools` (font picker JS builder for `Sans`/`Serif`/`Mono`, clamped sizing/width/line-height, and reading-time estimator) and `ReadAloudHelper` (`TextToSpeech` wrapper with speed control).
- **Tests:** Added `readerToolsEstimateReadingTimeAndBuildSafeStyleJs()` in `TabYouCoreTest.kt`.

## [0.5.4] - 2026-12-20
### Added
- **Visual Tab Switcher Grid (`TabSwitcherDialog`):** Full-screen adaptive grid (`GridCells.Adaptive(150.dp)`) accessible via the new `[N]` tab-count badge in `TopCommandBar`, featuring **All / Private** filters, split-group badges, **+ New Tab**, close buttons, and **Reopen** closed tab.
- **Safe Address-Bar Gestures (Opt-In, Default OFF):** Toggle in **Settings → Appearance** to swipe left/right on the address bar pill to switch tabs and swipe down to open the Tab Switcher — never touches the bottom system gesture edge.
- **Persistent Recently Closed Tabs:** Up to 25 recently closed non-private tab URLs now persist across app restarts in `WorkspaceStorage` (`closed_tabs_v1`).

## [0.5.3] - 2026-12-20
### Added
- **Sync v3 Diff Summary (`SyncDiffCalculator`):** SAF vault imports now compute and display exact merge counts (`+N bookmarks`, `+N logins`, `+N profiles`, `+N templates`, `+N bangs`, or `Already up to date`).
- **Auto-Sync & Wi-Fi-Only Preferences + Status Banner:** Added `Auto-Sync on Changes` and `Sync on Wi-Fi Only` toggles, an `HTTPS-only • Argon2id` security badge, and a persistent red **Last sync error** banner in **Settings → Backup & Sync** (auto-clears on next successful sync).
- **Tests:** Added `syncDiffCalculatorReportsExactNewItemCounts()` in `TabYouCoreTest.kt`.

## [0.5.2] - 2026-12-20
### Added / Fixed
- **Predictive Back Enabled:** Added `android:enableOnBackInvokedCallback="true"` in `AndroidManifest.xml` (clears the `WindowOnBackDispatcher` warning observed in live Galaxy Z Fold 3 logs) and expanded `BackHandler` priority in `TabYouScreen.kt` to close **Profiles** and **Shield Inspector** dialogs before exiting Focus Mode or navigating back.
- **Foldable Hinge Awareness (`androidx.window:window:1.3.0`):** Observes `FoldingFeature` posture in `MainActivity.kt`; when half-folded (`HALF_OPENED`) with 2-pane Split View active, automatically aligns the split direction (`SIDE_BY_SIDE` / `TOP_BOTTOM`) and snaps `splitRatio` to the physical hinge crease.

## [0.5.1] - 2026-12-20
### Added / Polished
- **Unified Design Tokens (`TabYouTokens`):** Standardized corner radii, hairline borders, and spacing constants in `TabYouTheme.kt`.
- **Phone `⋮` `ModalBottomSheet`:** On compact phone/cover screens, the `⋮` button now opens a rounded Material 3 bottom sheet with a **6-tile quick-actions grid** (**Downloads, Bookmarks, History, Focus, Find, Settings**) and clean tool rows below; tablets/foldables keep the crisp dropdown menu.
- **Integrated Address Bar Loading Hairline:** Smooth `2.dp` progress indicator tucked along the bottom edge of the address bar pill during page loads.
- **Icon-Driven Empty States & Tab Micro-Animations:** Added `ManagerEmptyState` cards for empty Bookmarks/History/Downloads pages and `animateItem()` transitions for sidebar tabs.

## [0.5.0] - 2026-12-20
### Added
- **Persistent Downloads History (Per Profile):** Downloads now persist across app restarts in profile-scoped `WorkspaceStorage` via a pure-Kotlin Base64 codec (`DownloadHistoryCodec`). Interrupted in-flight downloads are safely marked `Failed: interrupted` on reload.
- **Android System Download Notifications:** Added `NotificationChannel` (`tabyou_downloads`) and `POST_NOTIFICATIONS` permission with ongoing progress notifications, failure alerts, and tap-to-open completion notifications (`FileProvider` / `ACTION_VIEW`).
- **Filename Deduplication & Clean Missing:** Automatically renames colliding downloads (`report (1).pdf`, `report (2).pdf`) and adds a **Clean Missing** button to `tabyou://downloads` to prune records whose files were deleted outside TabYou.

## [0.4.6] - 2026-12-20
### Fixed
- **Download Feedback & Quick Access:** Added instant **Toast** notifications on download start, completion, and failure in `DownloadManagerHelper`, fixed `deleteDownload()` to target the active profile's download subfolder, and added **Downloads**, **Bookmarks**, and **History** shortcuts directly at the top of the `⋮` options menu (works on both phone and tablet/foldable layouts).
- **Removed Duplicate Sidebar Profile Strip:** Removed the redundant bottom profile row in the sidebar footer, keeping only the clean top profile chip (Burn Workspace & Extensions remain in the footer).

### Security (since `v0.4.5`)
- Enforced same-origin HTTPS redirects (`scheme + host + effective port`) for WebDAV sync credentials (`VaultSyncManager.resolveHttpsRedirect`).
- Tightened autofill origin matching to exact host equality without parent/subdomain broadening and blocked HTTPS → HTTP downgrades (`EncryptedPasswordVault.matchesLoginOrigin`).

## [0.4.5] - 2026-12-20
### Added / Improved
- **Conflict-Free Sync v3 (`schema = 3`):** Extends encrypted `.tabyou.enc` / WebDAV / Git sync to include **Named Session Templates**, **Per-Site Permission Overrides**, and **Custom Search Bangs (`!bang`)**, while remaining backward-compatible with `v1`/`v2` backups.
- **Full-Page Screenshot Polish:** Automatically hides `position: fixed` / `sticky` headers after the first frame during scroll-and-stitch capture so navbars don't repeat down the stitched PNG, then restores them cleanly.
- **Expanded Regression Tests:** Added unit tests for tree-branch collapsing (including cycle safety), corrupt/empty template decoding, and calculator edge cases (`31` total JVM unit tests across `TabYouCoreTest` & `SecurityHardeningTest`).

## [0.4.4] - 2026-12-20
### Added
- **Global Media Mini-Controller:** Displays a compact media bar in the sidebar footer whenever a tab is playing audio, with tap-to-jump, **Play/Pause**, **Mute/Unmute**, **Cast / Share Link**, and **Video Download Helper** buttons.
- **Video Download Helper / Cast Link Share:** Detects direct HTML5 `<video>` / `<audio>` stream URLs for copying/downloading and shares media links to external players or casting apps via Android's share sheet.
- **Per-Profile Download Folders:** Default app-private downloads are now isolated per profile (`Downloads/` for `default`, `Downloads/profile_<id>/` for other profiles) with a **Reset** button when a custom SAF folder is active.

## [0.4.3] - 2026-12-20
### Added
- **Named Session Templates:** Save open tabs (or any Split Group) as reusable named templates in **Settings → On Startup**, reopen them anytime, or delete them.
- **Export / Share Split Group:** Added **Share** and **Save as Template** buttons directly on every `Split Group` header in the sidebar to share layout + URLs via Android's share sheet.
- **Collapsible Tree-Tab Branches:** Parent tabs with nested children now display an expand/collapse chevron and a hidden-count badge (`+N`) when collapsed (automatically expands during tab search).

### Security
- Bumped runtime cryptography dependency `org.bouncycastle:bcprov-jdk18on` from `1.79` → `1.85` (the only Dependabot-flagged dependency shipped in `releaseRuntimeClasspath`).

## [0.4.2] - 2026-12-20
### Added
- **URL Tracking Parameter Stripper:** Automatically removes common tracking query parameters (`utm_*`, `fbclid`, `gclid`, `si`, `igshid`, `msclkid`, `mc_cid`, `mc_eid`, `mkt_tok`, `_ga`, `_gl`, etc.) on navigation while preserving functional query params and fragments (toggleable in **Settings → Privacy & Security**).
- **Per-Site Permissions Center:** Manage per-domain overrides (`Ask → Allow → Block`) for **Camera**, **Microphone**, **Location**, and **Notifications** in **Settings → Privacy & Security**, wired live into `GeckoSession.PermissionDelegate`.
- **Optional Cookie Banner Auto-Dismiss:** Opt-in best-effort auto-click heuristic for common `Reject All` / `Decline` cookie banner buttons on page load.

### Security (included from hardening pass)
- Fixed profile deletion to remove the actual per-profile vault file (`passwords_<id>.ks.enc`) via centralized helpers in `EncryptedPasswordVault`.
- Enforced HTTPS-only URLs, rejected embedded credentials, and blocked HTTP redirect downgrades for WebDAV & Git sync credentials.
- Enabled GitHub Dependency Graph submission, Dependabot security updates, and PR dependency review in `.github/workflows/security-scan.yml`; updated `SECURITY.md`, `architecture.md`, and added MIT `LICENSE`.

## [0.4.1] - 2026-12-19
### Added
- **Custom Search Bangs (`!bang`):** Add, view, and remove custom keyword bangs (e.g., `!r` → `https://www.reddit.com/search/?q=%s`) in **Settings → Search Engine**.
- **Omnibox Instant Calculator & Unit Converter:** Typing math (e.g., `245*1.15`) or unit conversions (e.g., `50 km to mi`, `212 f to c`) shows an instant answer at the top of the address bar suggestions.
- **Per-Site Zoom Badge:** Displays a clickable zoom pill (e.g., `115%`) inside the address bar whenever a site is zoomed away from `100%`; tap to reset.

## [0.4.0] - 2026-12-19
### Added
- **Native Full-Page Bookmarks Manager (`tabyou://bookmarks`):** Searchable full-page manager with add, delete, and **Export `bookmarks.html`**.
- **Native Full-Page History Manager (`tabyou://history`):** Grouped by **Today / Yesterday / Earlier** with live search, per-item delete, and time-range clear (**Last Hour / Last 24h / All**).
- **Native Full-Page Downloads Manager (`tabyou://downloads`):** Filter chips (`All`, `Active`, `Completed`, `Failed`), **Open**, **Share** (`FileProvider`), **Retry**, **Delete file**, and **SAF Folder** button.
- Accessible via **Full Page ↗** links in the sidebar panels and **Command Palette (`Ctrl+K`)**.

## [0.3.14] - 2026-12-19
### Changed
- **Complete UI Modularization:** Extracted `IconRailSidebar` / `VerticalTabSidebar` / `SidebarTabRow` into [SidebarPanel.kt](app/src/main/java/com/mrala/tabyou/ui/SidebarPanel.kt), `TopCommandBar` into [TopCommandBar.kt](app/src/main/java/com/mrala/tabyou/ui/TopCommandBar.kt), and `GeckoPane` into [GeckoPane.kt](app/src/main/java/com/mrala/tabyou/ui/GeckoPane.kt). `TabYouScreen.kt` is now ~1,080 lines (down from ~3,564).

## [0.3.13] - 2026-12-19
### Changed / Improved
- **Modular UI Refactor:** Extracted `ProfilesManagerDialog`, `ShieldNetworkInspectorDialog`, and `TabletOnlyGuardScreen` into [BrowserDialogs.kt](app/src/main/java/com/mrala/tabyou/ui/BrowserDialogs.kt), and `SplitDivider` / `VerticalSplitDivider` into [SplitDividers.kt](app/src/main/java/com/mrala/tabyou/ui/SplitDividers.kt).
- **Native Shield & Site Tools Polish:** Upgraded `ShieldNetworkInspectorDialog` with native Compose buttons for **Storage & Cookies**, **CSS / Scripts**, **Clear Cookies & Data for This Site**, and **Hide Page Element**, plus added a confirmation prompt before deleting profiles inside `ProfilesManagerDialog`.
- **CI Maintenance:** Upgraded `actions/setup-java@v4` to `actions/setup-java@v5` in `.github/workflows/build.yml`.

## [0.3.12] - 2026-12-19
### Added / Fixed
- **Full-Page Screenshot (Scroll & Stitch):** Replaced single-viewport capture with automatic scroll-and-stitch full-page `.png` capture (up to 12 screens, auto-stops at page bottom, scrolls back to top).
- **Checkable `Desktop site` Option:** Replaced the plain text toggle in the `⋮` menu with a checkable **Desktop site** checkbox that updates both `userAgentMode` and `viewportMode`, and accurately starts unchecked on phone screens.

## [0.3.11] - 2026-12-19
### Fixed
- **Phone Address Bar Controls + Top/Bottom Option:** `Back`, `Forward`, `Reload/Stop`, `Home`, and `Settings` now sit directly inside the compact address bar toolbar on phone screens (`< 600dp`), with a dedicated **Phone Mode: Address Bar at Bottom** toggle in **Settings → Appearance**.
- **Settings Always Visible in `⋮` Menu:** Moved **Settings** to the very top of the `⋮` options menu so it is always immediately visible without scrolling.

## [0.3.10] - 2026-12-19
### Fixed
- **Phone Layout Cleanup:** Removed the redundant bottom bar on compact screens (`< 600dp`), streamlined the top bar so the address bar gets full width, and placed `Back`, `Forward`, `Reload`, and `Home` inside the `⋮` menu (while keeping them directly on the top bar on tablets/unfolded foldables).
- **Responsive Settings & Start Page:** On `< 600dp`, **Settings** now uses a horizontal scrollable category bar above full-width content (instead of the narrow 1-char-wide column), and the **Start Page** Speed Dial grid adapts cleanly (`GridCells.Adaptive(96.dp)`) so shortcut labels don't truncate.
- **Mobile Viewport on Phone Screens (AMO Store Fix):** New tabs on compact screens (`< 600dp`) now default to `USER_AGENT_MODE_MOBILE` + `VIEWPORT_MODE_MOBILE` so AMO Store and websites load properly zoomed instead of zoomed-out desktop layout.

## [0.3.9] - 2026-12-19
### Added
- **Adaptive Phone, Foldable & Tablet Mode (Zero Features Stripped):**
  - Removed the `TabletOnlyGuardScreen` block and updated `<supports-screens>` so TabYou runs on phones, foldables, and tablets alike.
  - **Expanded (`≥ 600dp` — tablets & unfolded inner foldable screens):** Unchanged full desktop-grade layout (persistent vertical sidebar, multi-pane split view, top command bar).
  - **Compact (`< 600dp` — phones, folded cover screens, narrow split-screen):** Switches live to a Chrome/Brave-style phone layout with a slide-over **Tabs & Profiles overlay drawer** and a compact bottom navigation bar (`Back`, `Forward`, `+`, `Tabs count`, `Settings`) while keeping every single TabYou feature accessible.

## [0.3.8] - 2026-12-19
### Fixed
- **Bottom Sidebar Now Drives Full Profiles:** The profile pills at the bottom of the sidebar now switch **true isolated Profiles** (`ProfileManager`: separate cookies/cache, tabs, bookmarks, history, settings, theme, and Keystore password vault) instead of lightweight Workspaces that just opened Start Pages.
- **No More Instant-Delete on Long Press:** Long-pressing a **Profile pill** or **Speed Dial tile** now opens an **Edit / Rename / Delete…** options dialog with a confirmation step instead of immediately deleting it.

## [0.3.7] - 2026-12-19
### Added
- **Encrypted Sync v2 (`schema = 2`):** `.tyvault` encrypted backup/restore and WebDAV/Git sync now include Reading List entries, Profiles registry, and Keystore vault logins + TOTP secrets inside the zero-knowledge AES-256-GCM encrypted payload.
- **`v0.3.x` Stabilization & Unit Tests:** Added unit tests for RFC 6238 TOTP generation, `PasswordHealthAuditor`, `NeverSleepMatcher`, and the 17 Chrome & Brave `ThemePalette` entries.

## [0.3.6] - 2026-12-19
### Added
- **Keyboard Shortcut Customizer:** View and remap all `Ctrl+<Key>` desktop shortcuts directly inside **Settings → Performance**.
- **Split-View Compare Scroll Sync:** Toggle **Compare Scroll Sync** from the 2-pane Split View menu to scroll both pages together side-by-side.

## [0.3.5] - 2026-12-19
### Added
- **Offline Reading List:** Save any webpage as a local HTML snapshot (`⋮ → Save for Offline Reading` or Command Palette) and read it offline from the **Reading** tab in the Bookmarks sidebar panel.
- **1-Tap Page Translation:** Translate foreign-language pages directly via `⋮ → Translate Page (English)` or Command Palette (`Ctrl+K`).

## [0.3.4] - 2026-12-19
### Added
- **Tree-Style Tab Nesting:** Tabs opened from a parent tab automatically nest and indent underneath their parent in the sidebar (toggleable in **Settings → Performance**).
- **"Never Sleep" Domain Allowlist:** Comma-separated domain list in **Settings → Performance** so chat, music, or dashboard tabs never get suspended by Auto-Sleep.
- **Tab Audio & 1-Tap Mute Controls:** Background tabs playing audio show a live speaker/mute icon right in the sidebar.

## [0.3.3] - 2026-12-19
### Added
- **Shield Network Inspector:** Tap the Shield icon → **Blocked Requests** to inspect all blocked tracker and third-party request URLs on the active tab.
- **Visual Element Hider:** 1-tap element picker (from the Shield menu or Inspector) to tap and hide any annoying banner or overlay on the current page.

## [0.3.2] - 2026-12-19
### Added
- **Built-in 2FA (TOTP) Authenticator:** Attach Base32 secrets or `otpauth://` URIs to saved logins inside TabYou's Keystore Vault (`EncryptedPasswordVault`), with a live 30s countdown 6-digit code & 1-tap copy.
- **100% Local Password Health Audit:** Displays weak, reused, and 2FA-protected login counts directly inside **Settings → Passwords**.

## [0.3.1] - 2026-12-19
### Added
- **Chrome & Brave Color Palettes:** Added 11 official Chrome Material (*Chrome Blue, Teal, Sage, Violet, Rose, Amber, Charcoal*) and Brave (*Brave Classic, Brave Lion, Brave Night, Brave Midnight*) color palettes, each with paired **Light** and **Dark** theme variants.

## [0.3.0] - 2026-12-19
### Added
- **Multi-Profile Engine (`ProfileManager`):** True separate browser profiles with isolated GeckoView `contextId` (cookies/storage), separate Bookmarks, History, Speed Dial, Password Vault namespace, Userscripts, and Theme/Settings.
- **Profile Switcher & Biometric Profile Lock:** Switch, create, rename, delete, or lock individual profiles with `BiometricPrompt` directly from the sidebar header.

## [0.2.5] - 2026-12-19
### Added
- **Site Favicon Icons for PWA Shortcuts:** Pinned standalone Web App shortcuts now fetch and embed the site's actual high-res favicon on the home screen (falling back cleanly to the TabYou icon if offline).
- **`v0.2.x` Stabilization & Unit Tests:** Added unit test coverage for `.user.js` metadata parsing, download size formatting, split layout modes, and login save/update classification.

## [0.2.4] - 2026-12-19
### Added
- **Smart Save & Password Update Prompt (TabYou Vault):** Automatically prompts to save new usernames/passwords directly into TabYou's hardware-backed Keystore Vault, auto-detects password updates on existing saved accounts (**Update Saved Password in TabYou?**), lets you edit the username before saving, and skips redundant prompts when already saved.
- **Biometric / Device-Credential Vault Lock:** Optional `BiometricPrompt` gate in **Settings → Passwords** requiring fingerprint, face, or device PIN before revealing or copying saved passwords.
- **Scheduled Background Encrypted Backup (`WorkManager`):** Configurable `Off` / `6h` / `12h` / `Daily` background backup schedule in **Settings → Backup & Sync**.

## [0.2.3] - 2026-12-19
### Added
- **1-Click `.user.js` Userscript Installer:** Automatically intercepts `.user.js` URLs, parses `// @name` and `// @match` metadata, and prompts to install directly into TabYou's Userscripts engine.
- **Site Storage & Cookie Inspector:** Added an interactive **Site Storage & Cookies Inspector** (in the Shield/Lock menu and Command Palette `Ctrl+K`) to view, add, and delete `document.cookie`, `localStorage`, and `sessionStorage` entries live.

## [0.2.2] - 2026-12-19
### Added
- **Viewport Screenshot Capture:** Added **Screenshot Viewport** to the `⋮` menu and Command Palette (`Ctrl+K`) to capture the active `GeckoView` viewport as a `.png` directly into your Downloads / SAF folder.
- **Downloads Manager v2:** Tracks downloaded file sizes (`KB` / `MB`), enables **Tap to Open** on completed downloads via `FileProvider` / SAF URI, and adds **Retry** on failed downloads.

## [0.2.1] - 2026-12-19
### Added
- **Split Layout Presets:** Added **Side-by-Side** and **Top / Bottom** 2-pane split layouts selectable from the Split View toolbar menu.
- **Instant Sidebar Tab Search:** Added a live **Filter tabs…** search box at the top of the tab rail.
- **Command Palette v2 (`Ctrl+K`):** Added quick actions for **Focus Mode (`F11`)**, **In-Page Console**, **Save Page as PDF**, and installed **Extension Options** pages.

## [0.2.0] - 2026-12-19
### Added
- **Standalone Web App (PWA) Windows (`WebAppActivity`):** Pinned home-screen Web Apps now launch in their own independent Android Recents task (`documentLaunchMode="intoExisting"`) with full Focus Mode, extensions, PiP, autofill, and hold/right-click support.
- **True Multi-Window TabYou (`SecondaryBrowserActivity`):** Added **New Window (`Ctrl+N`)** in the `⋮` menu and **Open in New Window** on tabs to run multiple independent TabYou windows side-by-side.

## [0.1.14] - 2026-12-19
### Fixed
- **Hold / Right-Click Context Menu:** Added native `GestureDetector` long-press and mouse `BUTTON_SECONDARY` right-click listeners directly on `GeckoView` (with a 120ms fallback if GeckoView's `onContextMenu` doesn't fire on empty space) plus `combinedClickable` long-press support on `tabyou://start` and `tabyou://settings`.

## [0.1.13] - 2026-12-19
### Fixed
- **In-Page Console (Eruda) Sandbox Fix:** Fixed `content.js` checking `window.eruda` instead of content-script `eruda` / `globalThis.eruda` (which caused `eruda` to be `undefined` in GeckoView's WebExtension sandbox), plus added a built-in fallback JS console overlay if the extension port hasn't connected yet.

## [0.1.12] - 2026-12-19
### Fixed
- **Interactive Autofill & Save Prompts:** Replaced automatic `onLoginSelect` / `onLoginSave` confirmation with explicit **Autofill Saved Login?** and **Save Login to Keystore Vault?** dialogs so you choose which account to fill (or dismiss) instead of forcing a fill without asking.

## [0.1.11] - 2026-12-19
### Fixed & Added
- **In-Page Console (Eruda) Init Fix:** Attached `MessageDelegate` to already-open tabs when `ensureBuiltIn` finishes so the first tab's In-Page Console works immediately.
- **Autofill & Password Vault Fix:** Added `GeckoSession.PromptDelegate` (`onLoginSelect` / `onLoginSave`), normalized `www.` host matching in `EncryptedPasswordVault`, enabled `IMPORTANT_FOR_AUTOFILL_YES` on `GeckoView` for system password managers, and added 1-tap **Autofill** in the page hold/context menu.
- **Collapsed Rail Tap-to-Reveal:** Tapping empty space on the collapsed 56dp icon rail now reveals the full sidebar.
- **Secret Burned Ashes Vault:** **Burn Workspace** now archives closed tabs into a hidden **Ashes Vault** (long-press `Installed Version` in **Updates & About** to restore or shred).
- **System Back & Hold-to-Right-Click:** Added `BackHandler` for Android/HarmonyOS back button/gestures and enabled page-wide long-press context menu (**Back**, **Forward**, **Reload**, **Focus Mode**, **Console**, **Autofill**).
- **Real Full-Screen Focus Mode:** Hides Android status & navigation bars (`WindowInsetsControllerCompat`) with no floating exit button; toggle via `⋮` menu, hold/right-click menu, Back, `F11`, or `Esc`.
- **Self-Updater Progress Strip:** Added a thin download progress bar in **Updates & About** while downloading an APK update.

## [0.1.10] - 2026-12-19
### Added & Polished
- **Multi-Window Drag-and-Drop:** Drop URLs or text from other apps in tablet split-screen directly onto TabYou's address bar.
- **Complete Encrypted Backup Coverage:** Added **Speed Dial tiles** and **Custom Workspaces** to `.tabyou.enc` encrypted backup/sync.
- **Keyboard Shortcuts Cheatsheet & README Refresh:** Added a full shortcuts reference card under **Updates & About**, updated `README.md`, and expanded unit test coverage.

## [0.1.9] - 2026-12-19
### Added
- **Focus Mode (`F11` / `Ctrl+Shift+F`):** Hides all browser bars, controls, and sidebars so only the active page or multi-view 2–4 pane grid fills the screen, with a subtle **Exit Focus** pill (or `Esc`/`F11`) to restore.
- **Quick-Peek Link Overlay:** Long-press any link → **Open in Quick Peek** to preview it in a floating modal with **Open Tab** and **Split** promotion actions.
- **Custom Workspaces & Burn Workspace:** Create custom color-coded isolated workspaces (`+`), long-press custom spaces to remove, and tap **Burn** (`🔥`) to wipe all tabs, cookies, cache, and site data for the active workspace.
- **Speed Dial Start Page & Bottom Address Bar:** Customizable Speed Dial tiles (`+ Add Tile`, long-press to remove) on `tabyou://start`, plus **Dock Address Bar at Bottom** in `tabyou://settings`.
- **Web App Shortcuts & Android Share Target:** Pin any site to the launcher via **Add to Home Screen (Web App)** (opens in Focus Mode), and share links from other apps directly into TabYou.
- **Live Tracker Shield Badge & Media Controller:** Real-time blocked tracker count on the address bar Site Shield icon, plus per-tab **Playback Speed (`1.0x`–`2.0x`)** and **Volume Boost (`100%`–`200%`)** in the `⋮` menu.

## [0.1.8] - 2026-12-19
### Added
- **Smart Detected-Browser Import Wizard:** Automatically detects installed browsers on your tablet (Brave, Chrome, Firefox, Edge, Vivaldi, Opera, Samsung Internet, DuckDuckGo, Kiwi), displays tailored 2-step export instructions, and lets you launch the source browser directly before importing `.html` bookmarks and `.csv` passwords.
- **System Autofill Service Integration:** Added Android Autofill Service status and one-tap configuration inside **Passwords** in `tabyou://settings` so Bitwarden, Google Password Manager, 1Password, etc. work natively.

## [0.1.7] - 2026-12-19
### Fixed
- **Collapsed Icon Rail:** Removed the duplicated hamburger icon from `IconRailSidebar` (since the top bar already provides the sidebar toggle).

## [0.1.6] - 2026-12-19
### Added & Fixed
- **Expanded Secure DNS (DoH) Variations:** Added Cloudflare (`1.1.1.1`, Security `1.1.1.2`, Family `1.1.1.3`), Quad9 (`9.9.9.9`, ECS `9.9.9.11`), AdGuard (`Default`, `Family`), Mullvad (`No-Log`, `AdBlock`), NextDNS, Google Public DNS, and Custom DoH URL.
- **Custom Auto-Sleep Input:** Replaced fixed chips with a custom numeric minutes field (`0 = Never`).
- **Extension Options & Top-Bar Click Fix:** Fixed `openOptionsPage()` loading a blank tab (now loads `optionsUrl` directly) and added a smart fallback when an extension icon on the top bar doesn't open a popup.
- **Sidebar Auto-Collapse & Icons-Only Rail:** Added **Auto-Collapse Sidebar** toggle and **When Sidebar is Collapsed** mode (**Fully Collapse** vs **Icons Only 56dp** rail) in `tabyou://settings`.

## [0.1.5] - 2026-12-19
### Added
- **Smart Auto-Sleep Timer:** Automatically sleeps inactive tabs after the configured inactivity timeout while preserving pinned tabs, active split panes, and tabs playing audio.
- **In-App Updater Changelog Preview:** Displays release notes directly inside **Updates & About** when a release is checked.

## [0.1.4] - 2026-12-19
### Added
- **Password Manager UI (`Passwords` in `tabyou://settings`):** Search saved logins, add new credentials, reveal/hide passwords, copy passwords to clipboard, and delete individual entries from the Keystore AES-256-GCM vault.
- **Persistent Sync Configuration & Status:** Saved non-secret WebDAV/Git sync endpoint fields and last-synced timestamp across sessions.

## [0.1.3] - 2026-12-19
### Added
- **Smart Address Bar Suggestions:** Inline omnibox autocomplete across **Open Tabs ("Switch to Tab")**, **Bookmarks**, and **History**.
- **Reader Mode v2:** Added **Dark**, **Sepia**, and **Light** Reader typography presets in the `⋮` menu.
- **Save Page as PDF:** Export the active page directly to your Downloads / SAF folder via `session.saveAsPdf()`.

## [0.1.2] - 2026-12-19
### Added
- **Address Bar Site Shields Popover:** Tap the lock/globe icon in the address bar to view HTTPS status, toggle per-site **Tracking Protection** and **JavaScript**, or **Clear Cookies & Data** for the current domain.
- **Site Data & Clear on Exit:** Added **Clear Cookies & Site Data on Exit** and **Clear Site Data by Domain** under **Privacy & Security** in `tabyou://settings`.

## [0.1.1] - 2026-12-19
### Added
- **Picture-in-Picture & Media Controls:** Added manual **Picture-in-Picture** in the `⋮` menu plus auto-PiP when leaving the app with active video/audio, and per-tab **Mute / Unmute** in the tab menu.
- **Per-Site Zoom & Desktop/Mobile Mode:** Remembered per-domain zoom (`50%`–`200%`) and **Desktop / Mobile Site** User-Agent toggle in the `⋮` menu.
- **Tab Productivity Actions:** Added **Duplicate Tab**, **Close Other Tabs**, and **Reopen Closed Tab (`Ctrl+Shift+T`)**.

## [0.1.0] - 2026-12-19
### Added
- **Sidebar Drag-and-Drop:** Drag any tab by its grip handle to reorder tabs or drop it directly onto a Tab Group header.
- **Unified Settings Extensions Section:** Added an **Extensions** category inside `tabyou://settings` with enable/disable toggles, **Options**, **Remove**, and **Browse AMO Store**.
- **Full Session Snapshot Persistence:** When **Continue where you left off** is enabled, TabYou now restores open tabs, tab groups, pinned state, and merged `SplitUnit`s across restarts.

## [0.0.19] - 2026-12-19
### Added & Fixed
- **Clickable Extension Popups & Options:** Bound per-session `WebExtension.ActionDelegate` to every active `GeckoSession` so top-bar extension icons (AdGuard, uBlock Origin, Dark Reader, etc.) reliably open their popups, added a title/close header to `ExtensionPopupDialog`, and added an **Options** button in `ExtensionsManagerDialog` when an extension provides an options page.
- **Full Sidebar Tab Group Management:** Added **Rename Group**, **New Tab in Group**, **Ungroup Tabs**, and **Delete Group (Close Tabs)** to group headers (`⋮` or long-press), plus **Move to Group** / **Remove from Group** in the tab long-press menu.
- **Find-in-Page, Downloads & Shortcuts:** Added a live **Find in Page (`Ctrl+F`)** bar with match counts (`Prev`/`Next`/`Esc`), added `Ctrl+R` (Reload) and `Ctrl+,` (Settings), and added a **Clear** action plus active progress indicator to the Downloads panel.

## [0.0.18] - 2026-12-19
### Fixed
- **Light / Dark / System Theme Switching:** All 6 color palettes (`Midnight Cobalt`, `Nordic Frost`, `Emerald Forest`, `Amethyst Dusk`, `Crimson Carbon`, `Daylight Paper`) now have dedicated Light and Dark variants controlled by `Theme Mode (UI & Web)` (`Dark`, `Light`, `System`).
- **Empty Space Tap Ripple:** Removed the Material ripple indication from background pane focus containers (`TabYouSettingsPage`, `TabYouStartPage`, and split panes) so tapping empty areas no longer triggers a full-screen ripple effect.

## [0.0.17] - 2026-12-19
### Fixed
- **Settings & Start Page `about:blank` Bug:** Ignored GeckoView's initial `about:blank` location/title callbacks when a tab is on `tabyou://settings` or `tabyou://start` so Settings renders immediately as a real page.

### Added
- **Merged Split View Units (`SplitUnit`):** Split Views (2–4 panes) now behave as a single merged unit in the sidebar—switch away to any standalone tab and back to the Split Group without losing your panes, take a tab out (`Take out of Split` / `×` on pane), or merge any standalone tab into a Split View (`Add to Active Split`).

## [0.0.16] - 2026-12-18
### Added
- **Hardware-Backed Encrypted Password Vault:** `EncryptedPasswordVault` using Android Keystore AES-256-GCM wired directly to GeckoView `Autocomplete.StorageDelegate` for autofill & saving logins.
- **Brave / Chrome `passwords.csv` Importer:** RFC-4180 CSV parser in **Settings → Backup & Sync** that encrypts imported logins and **automatically deletes the source `.csv`** from storage via SAF (`DocumentsContract.deleteDocument`) for security.

## [0.0.15] - 2026-12-18
### Added
- **Redesigned Adaptive Vector Icon:** Layered cobalt gradient backdrop with a rounded split-pane "T" browser slate.
- **Brave / Chrome Bookmarks Importer:** Parse and merge Netscape `bookmarks.html` exports via SAF in **Settings → Backup & Sync**.
- **More Desktop Settings:** Compact Sidebar (`200dp`), Allow Web Fonts, Font Inflation, Double-Tap Zoom, Auto-Zoom on Inputs, and Clear History on Exit.

## [0.0.14] - 2026-12-18
### Added
- **Drag-and-Drop Split Pane Reordering:** Drag any pane's titlebar handle (`⋮⋮`) onto another pane in 2/3/4-pane Split View to swap them live.
- **Full-Page Settings (`tabyou://settings`):** Settings now opens as a real browser page/tab instead of a modal popup.
- **6 Live Color Palettes:** `Midnight Cobalt`, `Nordic Frost`, `Emerald Forest`, `Amethyst Dusk`, `Crimson Carbon`, and `Daylight Paper` (light mode) in Settings → Appearance.

## [0.0.13] - 2026-12-18
### Fixed
- Fixed startup crash (`IllegalStateException: Not allowed when automatic font size adjustment is enabled`) caused by calling `setFontSizeFactor()` while `automaticFontSizeAdjustment` was `true`.

## [0.0.12] - 2026-12-18
### Added
- **Desktop-Style Full Settings Page:** Left category rail (`Appearance`, `On Startup`, `Search Engine`, `Privacy & Security`, `Performance & DLs`, `Backup & Sync`, `Updates & About`).
- **Appearance & Layout:** Theme mode (`Dark`/`Light`/`System`), Left/Right sidebar docking, optional Home button, and live Page Font Scale slider.
- **Startup & Search:** `Open Start Page`, `Continue where you left off` (session restore), `Custom URL`, and Search Engine preset/custom template picker.
- **Privacy & Performance:** Live Tracking Protection (`Strict`/`Standard`/`Off`), Total Cookie Protection, HTTPS-Only mode, Secure DNS (DoH presets + custom), JavaScript toggle, Clear Browsing Data (`Cookies`/`Cache`/`History`), Desktop/Mobile UA toggle, and Auto-Sleep timeout.

## [0.0.11] - 2026-12-18
### Fixed
- **Clickable Split-View Panes:** Attached `ACTION_DOWN` touch listener directly on `GeckoView` so tapping inside any pane focuses it and updates the URL bar immediately.
- **No Duplicate Extension Startup Tabs:** Deduplicated auto-opened `moz-extension://` pages in `WorkspaceStorage` so extensions cannot reopen post-install tabs on every launch.

### Added
- **Split-View Pane Titlebars:** Each pane in 2/3/4-pane mode now shows a compact header with `◀` / `▶` swap buttons and `×` close-pane button to rearrange tiles in one tap.

## [0.0.10] - 2026-12-18
### Fixed
- Fixed `WebExtension.TabDelegate.onNewTab` returning a double-loaded session (stops extension post-install pages like AdGuard from getting stuck on "Loading extension..." and re-opening on every launch).

### Added
- **1–4 Pane Split Grid:** Choose `Single`, `2 Panes (Side-by-Side)`, `3 Panes (1 + 2)`, or `4 Panes (2×2 Grid)` from the Split menu.
- **Long-Press Tab Menu:** Long-press any sidebar tab to Pin, Sleep, or **Send to Pane 1–4**, with active pane badges on split tabs.

## [0.0.9] - 2026-12-18
### Added
- **Site Favicons & Real Extension Icons:** `FaviconCache` displays live site favicons in sidebar tabs and the Start Page; extension toolbar buttons render decoded `WebExtension.Action.icon` bitmaps.
- **Link & Media Context Menu:** Long-press or right-click any link/media to **Open in Split View**, **Open in New Tab**, or **Copy URL**.
- **Built-In Start Page (`tabyou://start`):** Instant offline New Tab page with search/bangs bar and quick bookmarks grid.

## [0.0.8] - 2026-12-18
### Changed
- **UI/UX Overhaul (Arc / Zen-style):**
  - Removed single-pane viewport border; added floating `12.dp` rounded web container and edge-to-edge system bars.
  - Decluttered top toolbar into essential navigation, wider URL bar, Split View, Extensions, and a clean `More` tools menu (`Reader Mode`, `Eruda Console`, `Userscripts`, `Command Palette`, `Settings`).
  - Refined vertical sidebar with single icon strip (`Tabs | Marks | History | DLs`), cleaner tab rows, and an Arc-style bottom Workspace dot switcher (`Default | Work | Private`).

## [0.0.7] - 2026-12-18
### Fixed
- Separated `APP_BROWSER` and `LAUNCHER` `<intent-filter>` blocks in `AndroidManifest.xml` so Android system Default Apps and launchers properly recognize TabYou as an Internet Browser.
- Added adaptive vector launcher icon (`@mipmap/ic_launcher`).
- Added `Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS` fallback when requesting Default Browser on OEM ROMs (HarmonyOS / EMUI).

## [0.0.6] - 2026-12-18
### Fixed
- Configured dedicated release signing keystore (`signingConfigs.release`) and CI secret restoration so GitHub Releases ship a signed, installable `TabYou-v0.0.x.apk` matching `obtainium.json`.

## [0.0.5] - 2026-12-18
### Added
- Zero-knowledge **Argon2id + AES-256-GCM** encrypted local SAF backup/restore (`.tabyou.enc`).
- Encrypted **WebDAV** and **Git** (`JGit`) vault sync for bookmarks and userscripts.
- In-app GitHub Releases self-updater (`AppUpdater` + `FileProvider` APK install) in Settings.

## [0.0.4] - 2026-12-18
### Added
- Isolated Workspaces (`Default`, `Work`, `Private`) backed by GeckoView Contextual Identities and Private Mode.
- Sleeping Tabs to suspend inactive background sessions and wake them transparently on select.
- Offline Reader Mode overlay and Userscripts / Custom CSS rules per host.
- SAF Download Manager with user-selected folder persistence and live download list.
- Android Picture-in-Picture (PiP) support on fullscreen video.

## [0.0.3] - 2026-12-18
### Added
- Embedded offline **Eruda** in-page DevTools console via built-in privileged WebExtension (`Ctrl+Shift+I` or Terminal icon).
- Native `.xpi` WebExtension installation intercept from `addons.mozilla.org` (AMO) with permission prompt dialog.
- Extensions Manager dialog (enable/disable/uninstall + "Browse AMO Store") and toolbar extension action popups.

## [0.0.2] - 2026-12-18
### Added
- Command Palette (`Ctrl+K` or search icon) for open tabs, bookmarks, history, bangs, and browser actions.
- Pinned tabs and collapsible Tab Groups in the vertical sidebar.
- Sidebar panel switcher (`Tabs`, `Marks`, `History`) with persistent local JSON storage.
- Keyword search bangs (`!ddg`, `!g`, `!yt`, `!gh`, `!w`, `!amo`).
- Desktop keyboard shortcuts (`Ctrl+T`, `Ctrl+W`, `Ctrl+K`, `Ctrl+L`, `Ctrl+B`, `Ctrl+\`, `Ctrl+D`).

## [0.0.1] - 2026-12-18
### Added
- Initial Jetpack Compose + Mozilla GeckoView (`arm64-v8a`, API 31+) tablet project scaffold.
- Tablet-only enforcement via `<supports-screens requiresSmallestWidthDp="600">` and runtime `TabletGuard`.
- System browser registration (`ACTION_VIEW` for `http`/`https`, `APP_BROWSER`, `RoleManager.ROLE_BROWSER`).
- Collapsible vertical tab sidebar, address bar, and 2-pane side-by-side Split View with draggable divider.
- Unit tests for `TabletGuard` and `UrlResolver`.
- GitHub Actions CI (`build.yml`, `security-scan.yml`, `upstream-sync.yml`) and `obtainium.json`.
