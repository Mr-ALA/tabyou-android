package com.mrala.tabyou

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import javax.crypto.AEADBadTagException

/**
 * Focused regression tests for vault crypto, profile vault deletion isolation,
 * and HTTPS-only sync URL/redirect enforcement.
 */
class SecurityHardeningTest {

    @Test
    fun vaultCryptoRoundTripsAndRejectsEmptyPassphrase() {
        val payload = "{\"schema\":2,\"bookmarks\":[]}".toByteArray(StandardCharsets.UTF_8)
        val encrypted = VaultCrypto.encrypt(payload, "correct-horse-battery-staple")
        val decrypted = VaultCrypto.decrypt(encrypted, "correct-horse-battery-staple")
        assertArrayEquals(payload, decrypted)

        assertThrows(IllegalArgumentException::class.java) {
            VaultCrypto.encrypt(payload, "")
        }
        assertThrows(IllegalArgumentException::class.java) {
            VaultCrypto.decrypt(encrypted, "")
        }
    }

    @Test
    fun vaultCryptoRejectsWrongPassphraseTamperedCiphertextAndInvalidHeaders() {
        val payload = "secret-vault-data".toByteArray(StandardCharsets.UTF_8)
        val encrypted = VaultCrypto.encrypt(payload, "pass-one")

        assertThrows(AEADBadTagException::class.java) {
            VaultCrypto.decrypt(encrypted, "pass-two")
        }

        // Flip a byte inside the ciphertext/GCM tag
        val tampered = encrypted.copyOf()
        tampered[tampered.lastIndex] = (tampered[tampered.lastIndex].toInt() xor 0xFF).toByte()
        assertThrows(AEADBadTagException::class.java) {
            VaultCrypto.decrypt(tampered, "pass-one")
        }

        // Truncated payload
        assertThrows(IllegalArgumentException::class.java) {
            VaultCrypto.decrypt(encrypted.copyOfRange(0, 10), "pass-one")
        }

        // Bad magic header
        val badHeader = encrypted.copyOf()
        badHeader[0] = 'X'.code.toByte()
        assertThrows(IllegalArgumentException::class.java) {
            VaultCrypto.decrypt(badHeader, "pass-one")
        }
    }

    @Test
    fun vaultCryptoProducesDistinctCiphertextForSamePlaintext() {
        val payload = "identical-payload".toByteArray(StandardCharsets.UTF_8)
        val first = VaultCrypto.encrypt(payload, "same-pass")
        val second = VaultCrypto.encrypt(payload, "same-pass")
        assertFalse("Fresh random salt/nonce must produce distinct ciphertexts", first.contentEquals(second))
    }

    @Test
    fun deleteVaultFilesHandlesMissingDirectoryAndProtectsDefault() {
        val tempDir = Files.createTempDirectory("tabyou_sec_test").toFile()
        try {
            assertFalse(EncryptedPasswordVault.deleteVaultFiles(tempDir, "nonexistent"))

            val defaultFile = EncryptedPasswordVault.vaultFile(tempDir, "default").apply { writeText("keep") }
            assertFalse(EncryptedPasswordVault.deleteVaultFiles(tempDir, "default"))
            assertTrue(defaultFile.exists())

            val p1 = EncryptedPasswordVault.vaultFile(tempDir, "p1").apply { writeText("one") }
            val p2 = EncryptedPasswordVault.vaultFile(tempDir, "p2").apply { writeText("two") }
            assertTrue(EncryptedPasswordVault.deleteVaultFiles(tempDir, "p1"))
            assertFalse(p1.exists())
            assertTrue(p2.exists())
            assertTrue(defaultFile.exists())
            assertEquals("passwords_p2.ks.enc", p2.name)
            assertFalse(File(tempDir, "tabyou_passwords_p1.enc").exists())
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun httpsSyncUrlValidationCoversEdgeCases() {
        assertEquals(
            "HTTPS://DAV.EXAMPLE.COM:8443/sync?profile=1",
            VaultSyncManager.requireHttpsSyncUrl("HTTPS://DAV.EXAMPLE.COM:8443/sync?profile=1")
        )
        assertEquals(
            "https://[::1]:8443/dav",
            VaultSyncManager.requireHttpsSyncUrl("https://[::1]:8443/dav")
        )
        assertThrows(IllegalArgumentException::class.java) {
            VaultSyncManager.requireHttpsSyncUrl("javascript:alert(1)")
        }
        assertThrows(IllegalArgumentException::class.java) {
            VaultSyncManager.resolveHttpsRedirect("https://dav.example.com/a", null)
        }
        assertThrows(IllegalArgumentException::class.java) {
            VaultSyncManager.resolveHttpsRedirect("https://dav.example.com/a", "   ")
        }
        assertThrows(IllegalArgumentException::class.java) {
            VaultSyncManager.resolveHttpsRedirect("https://dav.example.com/a", "https://evil.example.com/a")
        }
        assertThrows(IllegalArgumentException::class.java) {
            VaultSyncManager.resolveHttpsRedirect("https://dav.example.com/a", "https://dav.example.com:8443/a")
        }
    }

    @Test
    fun loginOriginMatchingRequiresExactHostAndPreventsHttpsDowngrade() {
        assertTrue(EncryptedPasswordVault.matchesLoginOrigin("https://app.example.com", "https://app.example.com/login"))
        assertTrue(EncryptedPasswordVault.matchesLoginOrigin("https://app.example.com", "app.example.com"))
        assertTrue(EncryptedPasswordVault.matchesLoginOrigin("https://APP.EXAMPLE.COM", "https://app.example.com/auth"))

        // Reject parent/subdomain broadening
        assertFalse(EncryptedPasswordVault.matchesLoginOrigin("https://app.example.com", "https://example.com"))
        assertFalse(EncryptedPasswordVault.matchesLoginOrigin("https://app.example.com", "https://evil.app.example.com"))
        assertFalse(EncryptedPasswordVault.matchesLoginOrigin("https://example.com", "https://phish.example.com"))
        assertFalse(EncryptedPasswordVault.matchesLoginOrigin("https://a.github.io", "https://github.io"))

        // Reject HTTPS -> HTTP downgrade
        assertFalse(EncryptedPasswordVault.matchesLoginOrigin("https://app.example.com", "http://app.example.com/login"))

        // Reject blank/malformed origins
        assertFalse(EncryptedPasswordVault.matchesLoginOrigin("", "https://example.com"))
        assertFalse(EncryptedPasswordVault.matchesLoginOrigin("https://example.com", ""))
    }

    private fun <T : Throwable> assertThrows(expected: Class<T>, block: () -> Unit) {
        try {
            block()
        } catch (t: Throwable) {
            if (expected.isInstance(t)) return
            throw AssertionError("Expected ${expected.simpleName}, got ${t::class.java.simpleName}: ${t.message}", t)
        }
        throw AssertionError("Expected ${expected.simpleName} to be thrown, but nothing was thrown")
    }
}
