package com.mrala.tabyou

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented Android tests exercising the real Android Keystore-backed
 * [EncryptedPasswordVault] lifecycle and per-profile isolation.
 * Uses unique throwaway profile IDs so user data in `default` is never touched.
 */
@RunWith(AndroidJUnit4::class)
class EncryptedPasswordVaultInstrumentedTest {

    @Test
    fun vaultCreateReloadUpdateAndProfileDeletionAreIsolated() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val suffix = System.currentTimeMillis()
        val profileA = "inst_test_a_$suffix"
        val profileB = "inst_test_b_$suffix"

        try {
            val vaultA = EncryptedPasswordVault(context, profileA)
            val vaultB = EncryptedPasswordVault(context, profileB)

            vaultA.addOrUpdateEntry("https://alpha.example.com", "alice", "StrongPass1!", "JBSWY3DPEHPK3PXP")
            vaultB.addOrUpdateEntry("https://beta.example.com", "bob", "StrongPass2!")

            // Reload fresh instances from Android Keystore encrypted files
            val reloadedA = EncryptedPasswordVault(context, profileA)
            val reloadedB = EncryptedPasswordVault(context, profileB)

            assertEquals(1, reloadedA.entries.size)
            assertEquals("alice", reloadedA.entries[0].username)
            assertEquals("StrongPass1!", reloadedA.entries[0].password)
            assertEquals(1, reloadedB.entries.size)
            assertEquals("bob", reloadedB.entries[0].username)

            // Exact-host matching must not cross domains
            assertEquals(1, reloadedA.findMatchingLogins("https://alpha.example.com/login").size)
            assertTrue(reloadedA.findMatchingLogins("https://sub.alpha.example.com").isEmpty())
            assertTrue(reloadedA.findMatchingLogins("http://alpha.example.com").isEmpty())

            // Update password & verify persistence
            reloadedA.addOrUpdateEntry("https://alpha.example.com", "alice", "UpdatedPass9!")
            val reloadedA2 = EncryptedPasswordVault(context, profileA)
            assertEquals("UpdatedPass9!", reloadedA2.entries[0].password)

            // Deleting profile A removes only profile A's vault file
            assertTrue(EncryptedPasswordVault.deleteVaultFiles(context.filesDir, profileA))
            assertFalse(EncryptedPasswordVault.vaultFile(context.filesDir, profileA).exists())
            assertTrue(EncryptedPasswordVault.vaultFile(context.filesDir, profileB).exists())
        } finally {
            EncryptedPasswordVault.deleteVaultFiles(context.filesDir, profileA)
            EncryptedPasswordVault.deleteVaultFiles(context.filesDir, profileB)
        }
    }

    @Test
    fun downloadHistoryPersistsAndPrunesMissingFilesPerProfile() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val profileId = "inst_dl_${System.currentTimeMillis()}"
        val storage = WorkspaceStorage(context, profileId)
        try {
            val dm = DownloadManagerHelper(context, storage, profileId)
            val entry = DownloadEntry(
                id = "missing_1",
                fileName = "does_not_exist.pdf",
                url = "https://example.com/does_not_exist.pdf",
                destinationLabel = DownloadManagerHelper.profileDownloadSubfolder(profileId),
                status = "Completed",
                mimeType = "application/pdf"
            )
            dm.downloads.add(entry)
            assertEquals(1, dm.pruneMissingFiles())
            assertTrue(dm.downloads.isEmpty())
        } finally {
            context.deleteSharedPreferences("tabyou_prefs_$profileId")
        }
    }
}
