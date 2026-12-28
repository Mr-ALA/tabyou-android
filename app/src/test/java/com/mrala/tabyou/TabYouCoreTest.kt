package com.mrala.tabyou

import com.mrala.tabyou.ui.CommandPaletteFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TabYouCoreTest {

    @Test
    fun tabletGuardRejectsSmallAndNormalScreens() {
        assertFalse(TabletGuard.isTabletScreen(320))
        assertFalse(TabletGuard.isTabletScreen(411))
        assertFalse(TabletGuard.isTabletScreen(599))
    }

    @Test
    fun tabletGuardAcceptsTablets() {
        assertTrue(TabletGuard.isTabletScreen(600))
        assertTrue(TabletGuard.isTabletScreen(800))
        assertTrue(TabletGuard.isTabletScreen(1024))
    }

    @Test
    fun urlResolverHandlesSchemesHostsBangsAndSearchQueries() {
        assertEquals(UrlResolver.DEFAULT_HOME_URL, UrlResolver.resolveInputToUrl("   "))
        assertEquals("https://example.com", UrlResolver.resolveInputToUrl("https://example.com"))
        assertEquals("https://example.com", UrlResolver.resolveInputToUrl("example.com"))
        assertEquals("http://localhost:8080", UrlResolver.resolveInputToUrl("localhost:8080"))
        assertEquals(
            "https://duckduckgo.com/?q=geckoview+extensions",
            UrlResolver.resolveInputToUrl("geckoview extensions")
        )
        assertEquals(
            "https://github.com/search?q=TabYou",
            UrlResolver.resolveInputToUrl("!gh TabYou")
        )
        assertEquals(
            "https://www.youtube.com/results?search_query=lofi+beats",
            UrlResolver.resolveInputToUrl("!yt lofi beats")
        )
        assertEquals(
            "https://addons.mozilla.org/en-US/android/search/?q=ublock",
            UrlResolver.resolveInputToUrl("!amo ublock")
        )
    }

    @Test
    fun commandPaletteFilterMatchesTitleOrSubtitleCaseInsensitively() {
        assertTrue(CommandPaletteFilter.matches("", "Anything", "https://example.com"))
        assertTrue(CommandPaletteFilter.matches("gecko", "GeckoView Docs", "https://mozilla.org"))
        assertTrue(CommandPaletteFilter.matches("MOZILLA", "Docs", "https://mozilla.org"))
        assertFalse(CommandPaletteFilter.matches("chrome", "GeckoView Docs", "https://mozilla.org"))
    }

    @Test
    fun extensionUrlHelperDetectsXpiLinks() {
        assertTrue(ExtensionUrlHelper.isXpiUrl("https://addons.mozilla.org/firefox/downloads/file/12345/ublock_origin-1.60.0.xpi"))
        assertTrue(ExtensionUrlHelper.isXpiUrl("https://addons.mozilla.org/file.XPI?src=dp-btn-primary"))
        assertFalse(ExtensionUrlHelper.isXpiUrl("https://addons.mozilla.org/en-US/android/"))
        assertFalse(ExtensionUrlHelper.isXpiUrl(null))
    }

    @Test
    fun userScriptMatcherMatchesWildcardAndSubdomains() {
        assertTrue(UserScriptMatcher.matchesHost("*", "https://example.com/path"))
        assertTrue(UserScriptMatcher.matchesHost("github.com", "https://gist.github.com/Mr-ALA"))
        assertTrue(UserScriptMatcher.matchesHost("github.com", "https://github.com/Mr-ALA"))
        assertFalse(UserScriptMatcher.matchesHost("github.com", "https://notgithub.com"))
    }

    @Test
    fun downloadFilenameExtractionPrefersContentDisposition() {
        assertEquals(
            "report.pdf",
            DownloadManagerHelper.extractFileName(
                "https://example.com/dl?id=1",
                "attachment; filename=\"report.pdf\""
            )
        )
        assertEquals(
            "archive.zip",
            DownloadManagerHelper.extractFileName("https://example.com/files/archive.zip?token=abc", null)
        )
    }

    @Test
    fun vaultCryptoRoundTripsAndRejectsWrongPassphrase() {
        val secret = """{"bookmarks":[{"url":"https://mozilla.org"}]}""".toByteArray()
        val encrypted = VaultCrypto.encrypt(secret, "correct-horse-battery-staple")
        val decrypted = VaultCrypto.decrypt(encrypted, "correct-horse-battery-staple")
        assertEquals(String(secret), String(decrypted))

        var failed = false
        try {
            VaultCrypto.decrypt(encrypted, "wrong-passphrase")
        } catch (_: Exception) {
            failed = true
        }
        assertTrue(failed)
    }

    @Test
    fun versionHelperComparesSemverTags() {
        assertTrue(VersionHelper.isNewerVersion("0.0.5", "v0.0.6"))
        assertTrue(VersionHelper.isNewerVersion("0.0.5-debug", "v0.1.0"))
        assertFalse(VersionHelper.isNewerVersion("0.0.5", "v0.0.5"))
        assertFalse(VersionHelper.isNewerVersion("0.0.5", "v0.0.4"))
    }

    @Test
    fun faviconCacheExtractsHttpHostsOnly() {
        assertEquals("github.com", FaviconCache.extractHost("https://github.com/Mr-ALA"))
        assertEquals(null, FaviconCache.extractHost("tabyou://start"))
        assertEquals(null, FaviconCache.extractHost("about:config"))
    }

    @Test
    fun browserSettingsEnumFallbackHandlesInvalidValues() {
        assertEquals(
            AppThemeMode.LIGHT,
            BrowserSettingsState.enumValueOfOrDefault("LIGHT", AppThemeMode.DARK)
        )
        assertEquals(
            AppThemeMode.DARK,
            BrowserSettingsState.enumValueOfOrDefault("INVALID", AppThemeMode.DARK)
        )
        assertEquals(
            HttpsOnlyMode.PRIVATE_ONLY,
            BrowserSettingsState.enumValueOfOrDefault(null, HttpsOnlyMode.PRIVATE_ONLY)
        )
    }

    @Test
    fun bookmarkImporterParsesBraveChromeHtmlAndDeduplicates() {
        val html = """
            <!DOCTYPE NETSCAPE-Bookmark-file-1>
            <DL><p>
                <DT><A HREF="https://github.com/Mr-ALA" ADD_DATE="1700000000">Mr-ALA &amp; Repos</A>
                <DT><A HREF="https://github.com/Mr-ALA">Duplicate Link</A>
                <DT><A HREF="javascript:void(0)">Bookmarklet</A>
                <DT><A HREF="https://duckduckgo.com/">DuckDuckGo</A>
            </DL><p>
        """.trimIndent()
        val parsed = BookmarkImporter.parseNetscapeBookmarksHtml(html)
        assertEquals(2, parsed.size)
        assertEquals("Mr-ALA & Repos", parsed[0].title)
        assertEquals("https://github.com/Mr-ALA", parsed[0].url)
        assertEquals("DuckDuckGo", parsed[1].title)
    }

    @Test
    fun passwordCsvImporterHandlesQuotedCommasAndNormalizesOrigins() {
        val csv = """
            name,url,username,password,note
            "GitHub, Inc.",https://github.com/login,ala,"p@ss,word""123",work
            GitHub Dup,https://github.com/signup,ala,other,dup
            Local,localhost:8080/auth,admin,secret,
        """.trimIndent()
        val parsed = PasswordCsvImporter.parseCsv(csv)
        assertEquals(2, parsed.size)
        assertEquals("https://github.com", parsed[0].origin)
        assertEquals("ala", parsed[0].username)
        assertEquals("p@ss,word\"123", parsed[0].password)
        assertEquals("https://localhost:8080", parsed[1].origin)
    }

    @Test
    fun splitUnitAndDohPresetsBehaveAsExpected() {
        val unit = SplitUnit(initialTabIds = listOf("t1", "t2"))
        assertEquals(2, unit.tabIds.size)
        assertEquals(0.5f, unit.splitRatio, 0.001f)

        assertTrue(DohPreset.entries.any { it == DohPreset.ADGUARD })
        assertTrue(DohPreset.entries.any { it == DohPreset.CLOUDFLARE_MALWARE })
        assertTrue(DohPreset.entries.any { it == DohPreset.MULLVAD_ADBLOCK })
        assertEquals(SidebarCollapseMode.ICON_RAIL, BrowserSettingsState.enumValueOfOrDefault("ICON_RAIL", SidebarCollapseMode.HIDDEN))
    }

    @Test
    fun speedDialAndWorkspaceModelsStoreFields() {
        val tile = SpeedDialTile(title = "GitHub", url = "https://github.com")
        assertEquals("GitHub", tile.title)
        assertEquals("https://github.com", tile.url)

        val ws = WorkspaceProfile(id = "ws1", name = "Research", contextId = "ctx1", isPrivate = false, colorHex = 0xFF34D399)
        assertEquals("Research", ws.name)
        assertEquals(0xFF34D399, ws.colorHex)
    }

    @Test
    fun userScriptMetadataParserExtractsNameAndMatch() {
        assertTrue(UserScriptMetadataParser.isUserScriptUrl("https://greasyfork.org/scripts/123/code/test.user.js?v=1"))
        assertFalse(UserScriptMetadataParser.isUserScriptUrl("https://example.com/app.js"))

        val script = """
            // ==UserScript==
            // @name         Dark GitHub Tweaks
            // @match        https://github.com/*
            // ==/UserScript==
            console.log('ok');
        """.trimIndent()
        val parsed = UserScriptMetadataParser.parse("https://example.com/dark.user.js", script)
        assertEquals("Dark GitHub Tweaks", parsed.name)
        assertEquals("github.com", parsed.hostPattern)
    }

    @Test
    fun downloadSizeFormattingAndSplitLayoutModesWork() {
        assertEquals("", DownloadManagerHelper.formatSize(0L))
        assertEquals("512 B", DownloadManagerHelper.formatSize(512L))
        assertEquals("24 KB", DownloadManagerHelper.formatSize(24_576L))

        val unit = SplitUnit(initialTabIds = listOf("a", "b"))
        assertEquals(SplitLayoutMode.SIDE_BY_SIDE, unit.layoutMode)
        unit.layoutMode = SplitLayoutMode.TOP_BOTTOM
        assertEquals(SplitLayoutMode.TOP_BOTTOM, unit.layoutMode)
        assertEquals(3, LoginSaveAction.entries.size)
    }

    @Test
    fun totpAndPasswordAuditWorkAccurately() {
        val secret = TotpGenerator.extractSecret("otpauth://totp/GitHub:user?secret=JBSWY3DPEHPK3PXP&issuer=GitHub")
        assertEquals("JBSWY3DPEHPK3PXP", secret)
        val code = TotpGenerator.generateCode(secret, 1_700_000_000_000L)
        assertTrue(code != null)
        assertEquals(6, code!!.length)
        assertEquals(code, TotpGenerator.generateCode(secret, 1_700_000_000_000L))
        assertTrue(TotpGenerator.secondsRemaining(1_700_000_000_000L) in 1..30)

        val entries = listOf(
            SavedLoginEntry(origin = "https://a.com", username = "u1", password = "123", totpSecret = secret),
            SavedLoginEntry(origin = "https://b.com", username = "u2", password = "StrongPassword123!"),
            SavedLoginEntry(origin = "https://c.com", username = "u3", password = "StrongPassword123!")
        )
        val summary = PasswordHealthAuditor.audit(entries)
        assertEquals(3, summary.totalCount)
        assertEquals(1, summary.weakCount)
        assertEquals(2, summary.reusedCount)
        assertEquals(1, summary.twoFaCount)
    }

    @Test
    fun neverSleepMatcherAndChromeBravePalettesAreConfigured() {
        assertTrue(NeverSleepMatcher.isNeverSleepUrl("https://app.discord.com/channels", "discord.com, spotify.com"))
        assertFalse(NeverSleepMatcher.isNeverSleepUrl("https://news.ycombinator.com", "discord.com, spotify.com"))
        assertTrue(ThemePalette.entries.any { it == ThemePalette.CHROME_BLUE })
        assertTrue(ThemePalette.entries.any { it == ThemePalette.BRAVE_CLASSIC })
        assertEquals(17, ThemePalette.entries.size)
    }

    @Test
    fun customBangsAndOmniboxCalculatorWorkAccurately() {
        val custom = mapOf("!r" to "https://www.reddit.com/search/?q=%s")
        assertEquals(
            "https://www.reddit.com/search/?q=android",
            UrlResolver.resolveInputToUrl("!r android", customBangs = custom)
        )
        assertEquals("= 281.75", OmniboxCalculator.tryEvaluate("245*1.15"))
        assertEquals("= 14", OmniboxCalculator.tryEvaluate("2 + 3 * 4"))
        assertEquals("= 31.07 mi", OmniboxCalculator.tryEvaluate("50 km to mi"))
        assertEquals("= 100 c", OmniboxCalculator.tryEvaluate("212 f to c"))
        assertEquals(null, OmniboxCalculator.tryEvaluate("hello world"))
    }

    @Test
    fun profileVaultFileDeletionTargetsOnlySelectedProfileAndLegacyFile() {
        val tempDir = java.nio.file.Files.createTempDirectory("tabyou_vault_test").toFile()
        try {
            assertEquals("passwords.ks.enc", EncryptedPasswordVault.vaultFileName("default"))
            assertEquals("passwords_work.ks.enc", EncryptedPasswordVault.vaultFileName("work"))

            val defaultVault = EncryptedPasswordVault.vaultFile(tempDir, "default").apply { writeText("def") }
            val workVault = EncryptedPasswordVault.vaultFile(tempDir, "work").apply { writeText("work") }
            val workLegacy = java.io.File(tempDir, "tabyou_passwords_work.enc").apply { writeText("legacy") }
            val personalVault = EncryptedPasswordVault.vaultFile(tempDir, "personal").apply { writeText("pers") }

            assertFalse(EncryptedPasswordVault.deleteVaultFiles(tempDir, "default"))
            assertTrue(defaultVault.exists())

            assertTrue(EncryptedPasswordVault.deleteVaultFiles(tempDir, "work"))
            assertFalse(workVault.exists())
            assertFalse(workLegacy.exists())
            assertTrue(defaultVault.exists())
            assertTrue(personalVault.exists())
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun syncUrlValidationEnforcesHttpsAndBlocksCredentialDowngrades() {
        assertEquals(
            "https://dav.example.com/tabyou",
            VaultSyncManager.requireHttpsSyncUrl("  https://dav.example.com/tabyou  ")
        )
        assertEquals(
            "https://dav.example.com/v2/tabyou-vault.enc",
            VaultSyncManager.resolveHttpsRedirect("https://dav.example.com/tabyou-vault.enc", "/v2/tabyou-vault.enc")
        )
        assertEquals(
            "https://dav.example.com:443/v2/tabyou-vault.enc",
            VaultSyncManager.resolveHttpsRedirect("https://dav.example.com/tabyou-vault.enc", "https://dav.example.com:443/v2/tabyou-vault.enc")
        )

        var crossOriginRejected = false
        try {
            VaultSyncManager.resolveHttpsRedirect("https://dav.example.com/tabyou-vault.enc", "https://cdn.example.com/tabyou-vault.enc")
        } catch (_: IllegalArgumentException) {
            crossOriginRejected = true
        }
        assertTrue("Expected cross-origin HTTPS redirect to be rejected", crossOriginRejected)

        val rejected = listOf(
            "",
            "http://dav.example.com/tabyou",
            "ftp://dav.example.com/tabyou",
            "https://",
            "https://user:pass@dav.example.com/tabyou",
            "not a url"
        )
        for (bad in rejected) {
            var threw = false
            try {
                VaultSyncManager.requireHttpsSyncUrl(bad)
            } catch (_: IllegalArgumentException) {
                threw = true
            }
            assertTrue("Expected rejection for '$bad'", threw)
        }

        var downgradeRejected = false
        try {
            VaultSyncManager.resolveHttpsRedirect("https://dav.example.com/vault.enc", "http://evil.example.com/vault.enc")
        } catch (_: IllegalArgumentException) {
            downgradeRejected = true
        }
        assertTrue("Expected redirect downgrade to HTTP to be rejected", downgradeRejected)
    }

    @Test
    fun trackingParameterStripperRemovesKnownTrackersAndPreservesFunctionalParams() {
        assertEquals(
            "https://example.com/article?id=42&page=2#comments",
            UrlResolver.stripTrackingParameters(
                "https://example.com/article?id=42&utm_source=newsletter&utm_medium=email&fbclid=abc&page=2&gclid=xyz#comments"
            )
        )
        assertEquals(
            "https://youtu.be/dQw4w9WgXcQ",
            UrlResolver.stripTrackingParameters("https://youtu.be/dQw4w9WgXcQ?si=tracking123")
        )
        assertEquals(
            "https://example.com/clean?q=kotlin",
            UrlResolver.stripTrackingParameters("https://example.com/clean?q=kotlin")
        )
        assertEquals(
            "tabyou://settings",
            UrlResolver.stripTrackingParameters("tabyou://settings")
        )
    }

    @Test
    fun sessionTemplateCodecAndSplitShareTextWorkAccurately() {
        val sample = listOf(
            SessionTemplate(
                id = "tpl_1",
                name = "Morning",
                urls = listOf("https://news.ycombinator.com", "https://github.com"),
                createdAt = 1_700_000_000_000L
            )
        )
        val encoded = SessionTemplateCodec.encode(sample)
        val decoded = SessionTemplateCodec.decode(encoded)
        assertEquals(1, decoded.size)
        assertEquals("Morning", decoded[0].name)
        assertEquals(sample[0].urls, decoded[0].urls)

        val shared = SessionTemplateCodec.formatSplitGroupShareText(
            title = "TabYou Split Group",
            layoutLabel = "Side-by-Side",
            urls = sample[0].urls
        )
        assertTrue(shared.contains("TabYou Split Group (Side-by-Side)"))
        assertTrue(shared.contains("1. https://news.ycombinator.com"))
        assertTrue(shared.contains("2. https://github.com"))
    }

    @Test
    fun profileDownloadSubfolderIsolatesAndSanitizesProfileIds() {
        assertEquals("Downloads", DownloadManagerHelper.profileDownloadSubfolder("default"))
        assertEquals("Downloads", DownloadManagerHelper.profileDownloadSubfolder("   "))
        assertEquals("Downloads/profile_work", DownloadManagerHelper.profileDownloadSubfolder("work"))
        assertEquals("Downloads/profile_p_1_a", DownloadManagerHelper.profileDownloadSubfolder("p 1/a"))
    }

    @Test
    fun treeCollapseHandlesNestedBranchesAndCyclesSafely() {
        val root = TabEntry(id = "r", session = null, initialUrl = "https://example.com").apply {
            isBranchCollapsed = true
        }
        val child = TabEntry(id = "c", session = null, initialUrl = "https://example.com/1").apply {
            parentTabId = "r"
        }
        val grandChild = TabEntry(id = "g", session = null, initialUrl = "https://example.com/2").apply {
            parentTabId = "c"
        }
        assertTrue(isHiddenByCollapsedParent(child, listOf(root, child, grandChild)))
        assertTrue(isHiddenByCollapsedParent(grandChild, listOf(root, child, grandChild)))
        assertFalse(isHiddenByCollapsedParent(root, listOf(root, child, grandChild)))

        // Cycle safety check
        val a = TabEntry(id = "a", session = null).apply { parentTabId = "b" }
        val b = TabEntry(id = "b", session = null).apply { parentTabId = "a" }
        assertFalse(isHiddenByCollapsedParent(a, listOf(a, b)))
    }

    @Test
    fun codecAndCalculatorHandleEdgeCasesGracefully() {
        assertTrue(SessionTemplateCodec.decode("").isEmpty())
        assertTrue(SessionTemplateCodec.decode("corrupt|data").isEmpty())
        assertEquals("= 20", OmniboxCalculator.tryEvaluate("(2 + 3) * 4"))
        assertEquals(null, OmniboxCalculator.tryEvaluate("10 / 0"))
        assertEquals(null, OmniboxCalculator.tryEvaluate("10 foo to bar"))
    }

    @Test
    fun downloadHistoryCodecAndFilenameDeduplicationWorkAccurately() {
        val entries = listOf(
            DownloadEntry(
                id = "dl_1",
                fileName = "report.pdf",
                url = "https://example.com/report.pdf",
                destinationLabel = "Downloads",
                status = "Completed",
                mimeType = "application/pdf",
                bytesWritten = 4096L,
                localUri = "content://com.mrala.tabyou.fileprovider/downloads/report.pdf"
            ),
            DownloadEntry(
                id = "dl_2",
                fileName = "partial.bin",
                url = "https://example.com/partial.bin",
                destinationLabel = "Downloads",
                status = "Downloading…",
                mimeType = "application/octet-stream"
            )
        )
        val encoded = DownloadHistoryCodec.encode(entries)
        val decoded = DownloadHistoryCodec.decode(encoded)
        assertEquals(2, decoded.size)
        assertEquals("report.pdf", decoded[0].fileName)
        assertEquals(4096L, decoded[0].bytesWritten)
        assertEquals("Failed: interrupted", decoded[1].status)
        assertTrue(DownloadHistoryCodec.decode("bad|row").isEmpty())

        assertEquals("notes.txt", DownloadManagerHelper.deduplicateFileName(emptySet(), "notes.txt"))
        assertEquals("notes (1).txt", DownloadManagerHelper.deduplicateFileName(setOf("notes.txt"), "notes.txt"))
        assertEquals("notes (2).txt", DownloadManagerHelper.deduplicateFileName(setOf("notes.txt", "notes (1).txt"), "notes.txt"))
        assertEquals("archive (1)", DownloadManagerHelper.deduplicateFileName(setOf("archive"), "archive"))
    }

    @Test
    fun syncDiffCalculatorReportsExactNewItemCounts() {
        val diff = SyncDiffCalculator.compute(
            localBookmarkUrls = setOf("https://a.com"),
            remoteBookmarkUrls = setOf("https://a.com", "https://b.com", "https://c.com"),
            localLoginKeys = setOf("https://a.com\u0000alice"),
            remoteLoginKeys = setOf("https://a.com\u0000alice", "https://b.com\u0000bob"),
            localProfileNames = setOf("Default"),
            remoteProfileNames = setOf("default", "Work"),
            localTemplateKeys = emptySet(),
            remoteTemplateKeys = setOf("morning\u0000https://a.com"),
            localBangs = setOf("!yt"),
            remoteBangs = setOf("!YT", "!gh")
        )
        assertEquals(2, diff.newBookmarks)
        assertEquals(1, diff.newLogins)
        assertEquals(1, diff.newProfiles)
        assertEquals(1, diff.newTemplates)
        assertEquals(1, diff.newBangs)
        assertEquals(6, diff.totalNew)
        assertTrue(diff.formatSummary().contains("+2 bookmarks"))

        val empty = SyncDiffCalculator.compute(
            emptySet(), emptySet(), emptySet(), emptySet(), emptySet(),
            emptySet(), emptySet(), emptySet(), emptySet(), emptySet()
        )
        assertEquals("Already up to date (0 new items)", empty.formatSummary())
    }

    @Test
    fun adjacentTabIndexWrapsCleanlyAcrossBoundaries() {
        assertEquals(null, adjacentTabIndex(0, 0, 1))
        assertEquals(null, adjacentTabIndex(0, 1, 1))
        assertEquals(1, adjacentTabIndex(0, 3, 1))
        assertEquals(2, adjacentTabIndex(0, 3, -1))
        assertEquals(0, adjacentTabIndex(2, 3, 1))
        assertEquals(1, adjacentTabIndex(2, 3, -1))
    }

    @Test
    fun readerToolsEstimateReadingTimeAndBuildSafeStyleJs() {
        assertEquals(0, ReaderTools.estimateReadingMinutes(""))
        assertEquals(1, ReaderTools.estimateReadingMinutes("one two three four five"))
        val fourHundredWords = List(400) { "word" }.joinToString(" ")
        assertEquals(2, ReaderTools.estimateReadingMinutes(fourHundredWords, wordsPerMinute = 200))

        val serifJs = ReaderTools.buildReaderStyleJs(fontFamily = "serif", fontSizePx = 20, lineHeight = 1.8f, maxWidthCh = 70)
        assertTrue(serifJs.contains("Georgia, serif"))
        assertTrue(serifJs.contains("20px"))
        assertTrue(serifJs.contains("70ch"))

        val clampedJs = ReaderTools.buildReaderStyleJs(fontFamily = "mono", fontSizePx = 999, lineHeight = 9f, maxWidthCh = 10)
        assertTrue(clampedJs.contains("monospace"))
        assertTrue(clampedJs.contains("30px"))
        assertTrue(clampedJs.contains("45ch"))
    }

    @Test
    fun settingsSearchIndexMatchesEnglishAndArabicKeywords() {
        val all = com.mrala.tabyou.ui.settings.SettingsSearchIndex.filter("")
        assertEquals(9, all.size)
        assertTrue(com.mrala.tabyou.ui.settings.SettingsSearchIndex.filter("dns").any { it.categoryId == "PRIVACY" })
        assertTrue(com.mrala.tabyou.ui.settings.SettingsSearchIndex.filter("totp").any { it.categoryId == "PASSWORDS" })
        assertTrue(com.mrala.tabyou.ui.settings.SettingsSearchIndex.filter("خصوصية").any { it.categoryId == "PRIVACY" })
        assertTrue(com.mrala.tabyou.ui.settings.SettingsSearchIndex.filter("تحديث").any { it.categoryId == "UPDATES" })
    }

    @Test
    fun internalUrlDetectionMatchesTabYouSchemeOnly() {
        assertTrue(UrlResolver.isInternalUrl("tabyou://start"))
        assertTrue(UrlResolver.isInternalUrl("TABYOU://settings"))
        assertTrue(UrlResolver.isInternalUrl("  tabyou://downloads "))
        assertFalse(UrlResolver.isInternalUrl("https://tabyou.app"))
        assertFalse(UrlResolver.isInternalUrl("https://example.com/?ref=tabyou://start"))
        assertFalse(UrlResolver.isInternalUrl(null))
        assertFalse(UrlResolver.isInternalUrl(""))
    }

    @Test
    fun privacyStatsFormatterNormalizesHostAndFormatsTimeSaved() {
        assertEquals("example.com", PrivacyStatsFormatter.normalizeHost("  Example.COM  "))
        assertEquals("", PrivacyStatsFormatter.normalizeHost("   "))
        assertEquals("0s", PrivacyStatsFormatter.formatTimeSaved(0))
        assertEquals("5s", PrivacyStatsFormatter.formatTimeSaved(100))
        assertEquals("2m", PrivacyStatsFormatter.formatTimeSaved(2400))
        assertEquals("1h", PrivacyStatsFormatter.formatTimeSaved(72000))
    }

    @Test
    fun readerToolsCyclesRateSpacingAndWidth() {
        assertEquals(1.0f, ReaderTools.nextReadAloudRate(0.8f), 0.001f)
        assertEquals(1.25f, ReaderTools.nextReadAloudRate(1.0f), 0.001f)
        assertEquals(1.5f, ReaderTools.nextReadAloudRate(1.25f), 0.001f)
        assertEquals(2.0f, ReaderTools.nextReadAloudRate(1.5f), 0.001f)
        assertEquals(0.8f, ReaderTools.nextReadAloudRate(2.0f), 0.001f)
        assertEquals(1.65f, ReaderTools.nextLineHeight(1.4f), 0.001f)
        assertEquals(2.0f, ReaderTools.nextLineHeight(1.65f), 0.001f)
        assertEquals(1.4f, ReaderTools.nextLineHeight(2.0f), 0.001f)
        assertEquals(68, ReaderTools.nextColumnWidth(54))
        assertEquals(84, ReaderTools.nextColumnWidth(68))
        assertEquals(54, ReaderTools.nextColumnWidth(84))
    }

    @Test
    fun downloadManagerClassifiesFileKinds() {
        assertEquals(DownloadManagerHelper.DownloadFileKind.IMAGE, DownloadManagerHelper.classifyFile("photo.webp", ""))
        assertEquals(DownloadManagerHelper.DownloadFileKind.VIDEO, DownloadManagerHelper.classifyFile("clip", "video/mp4"))
        assertEquals(DownloadManagerHelper.DownloadFileKind.AUDIO, DownloadManagerHelper.classifyFile("song.m4a", ""))
        assertEquals(DownloadManagerHelper.DownloadFileKind.PDF, DownloadManagerHelper.classifyFile("invoice.pdf", ""))
        assertEquals(DownloadManagerHelper.DownloadFileKind.APK, DownloadManagerHelper.classifyFile("TabYou.apk", ""))
        assertEquals(DownloadManagerHelper.DownloadFileKind.ARCHIVE, DownloadManagerHelper.classifyFile("backup.zip", ""))
        assertEquals(DownloadManagerHelper.DownloadFileKind.DOCUMENT, DownloadManagerHelper.classifyFile("notes.md", ""))
        assertEquals(DownloadManagerHelper.DownloadFileKind.FILE, DownloadManagerHelper.classifyFile("blob.bin", "application/octet-stream"))
    }

    @Test
    fun amoledTrueBlackOverridesDarkSurfacesOnly() {
        val dark = com.mrala.tabyou.ui.paletteToColors(ThemePalette.MIDNIGHT_COBALT, isDark = true)
        val amoled = com.mrala.tabyou.ui.applyAmoledTrueBlack(dark)
        assertEquals(0xFF000000L, amoled.bgFrame.value.toLong().ushr(32))
        assertEquals(dark.accent, amoled.accent)

        val light = com.mrala.tabyou.ui.paletteToColors(ThemePalette.DAYLIGHT_PAPER, isDark = false)
        assertEquals(light, com.mrala.tabyou.ui.applyAmoledTrueBlack(light))
    }

    @Test
    fun workspaceRouterMatchesExactAndSubdomains() {
        val rules = """
            # Work sites
            github.com = Work
            docs.google.com=Docs
        """.trimIndent()
        assertEquals("Work", WorkspaceRouter.matchWorkspaceName("github.com", rules))
        assertEquals("Work", WorkspaceRouter.matchWorkspaceName("gist.github.com", rules))
        assertEquals("Docs", WorkspaceRouter.matchWorkspaceName("www.docs.google.com", rules))
        assertEquals(null, WorkspaceRouter.matchWorkspaceName("notgithub.com", rules))
        assertEquals(null, WorkspaceRouter.matchWorkspaceName("example.org", rules))
    }
}
