package com.mrala.tabyou

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.compose.runtime.mutableStateListOf
import org.json.JSONArray
import org.json.JSONObject
import org.mozilla.geckoview.Autocomplete
import org.mozilla.geckoview.GeckoResult
import java.io.File
import java.net.URI
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

enum class LoginSaveAction {
    SAVE_NEW,
    UPDATE_EXISTING,
    ALREADY_SAVED
}

/**
 * Hardware-backed Android Keystore AES-256-GCM password vault wired to GeckoView [Autocomplete.StorageDelegate].
 */
class EncryptedPasswordVault(context: Context, val profileId: String = "default") : Autocomplete.StorageDelegate {
    companion object {
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        // Shared hardware-backed Keystore alias across profiles for backward compatibility.
        // Profile separation at rest is enforced via per-profile vault files and ProfileManager.
        private const val KEY_ALIAS = "tabyou_password_vault_key"
        private const val GCM_TAG_BITS = 128
        private const val IV_LEN = 12

        /** Single source of truth for per-profile encrypted vault filenames. */
        fun vaultFileName(profileId: String): String =
            if (profileId == "default") "passwords.ks.enc" else "passwords_${profileId}.ks.enc"

        /** Resolves the encrypted vault file for [profileId] inside [filesDir]. */
        fun vaultFile(filesDir: File, profileId: String): File =
            File(filesDir, vaultFileName(profileId))

        /** Deletes the encrypted vault file (and any legacy filename) for a non-default profile. */
        fun deleteVaultFiles(filesDir: File, profileId: String): Boolean {
            if (profileId == "default") return false
            val current = vaultFile(filesDir, profileId)
            val legacy = File(filesDir, "tabyou_passwords_${profileId}.enc")
            val deletedCurrent = if (current.exists()) current.delete() else false
            val deletedLegacy = if (legacy.exists()) legacy.delete() else false
            return deletedCurrent || deletedLegacy
        }
    }

    private val vaultFile = vaultFile(context.filesDir, profileId)
    val entries = mutableStateListOf<SavedLoginEntry>()

    init {
        loadFromDisk()
    }

    fun importEntries(newEntries: List<SavedLoginEntry>): Int {
        if (newEntries.isEmpty()) return 0
        var added = 0
        val existingKeys = entries.map { "${it.origin}\u0000${it.username}" }.toMutableSet()
        for (item in newEntries) {
            val key = "${item.origin}\u0000${item.username}"
            if (existingKeys.add(key)) {
                entries.add(item)
                added++
            }
        }
        if (added > 0) {
            saveToDisk()
        }
        return added
    }

    fun addOrUpdateEntry(origin: String, username: String, password: String, totpSecret: String = "") {
        val cleanOrigin = origin.trim()
        val cleanUser = username.trim()
        val cleanTotp = TotpGenerator.extractSecret(totpSecret)
        if (cleanOrigin.isBlank() || cleanUser.isBlank() || password.isBlank()) return
        val existingIdx = entries.indexOfFirst { it.origin == cleanOrigin && it.username == cleanUser }
        if (existingIdx >= 0) {
            val prev = entries[existingIdx]
            entries[existingIdx] = prev.copy(
                password = password,
                totpSecret = cleanTotp.ifBlank { prev.totpSecret }
            )
        } else {
            entries.add(0, SavedLoginEntry(origin = cleanOrigin, username = cleanUser, password = password, totpSecret = cleanTotp))
        }
        saveToDisk()
    }

    fun removeEntry(id: String) {
        if (entries.removeAll { it.id == id }) {
            saveToDisk()
        }
    }

    fun clearAll() {
        entries.clear()
        if (vaultFile.exists()) {
            vaultFile.delete()
        }
    }

    fun findMatchingLogins(urlOrDomain: String): List<SavedLoginEntry> {
        val raw = urlOrDomain.trim().lowercase()
        val targetHost = (runCatching { URI(raw).host?.lowercase() }.getOrNull() ?: raw)
            .removePrefix("www.")
        if (targetHost.isBlank()) return emptyList()
        return entries.filter { entry ->
            val host = runCatching { URI(entry.origin).host?.lowercase() }.getOrNull()
                .orEmpty()
                .removePrefix("www.")
            host == targetHost || host.endsWith(".$targetHost") || targetHost.endsWith(".$host")
        }
    }

    fun classifyLoginSave(rawOrigin: String?, username: String?, password: String?): LoginSaveAction {
        val origin = PasswordCsvImporter.normalizeOrigin(rawOrigin.orEmpty()) ?: return LoginSaveAction.SAVE_NEW
        val user = username.orEmpty()
        val pass = password.orEmpty()
        val existing = entries.firstOrNull { it.origin == origin && it.username == user }
            ?: return LoginSaveAction.SAVE_NEW
        return if (existing.password == pass) LoginSaveAction.ALREADY_SAVED else LoginSaveAction.UPDATE_EXISTING
    }

    override fun onLoginFetch(domain: String): GeckoResult<Array<Autocomplete.LoginEntry>> {
        val matches = findMatchingLogins(domain).map { entry ->
            Autocomplete.LoginEntry.Builder()
                .guid(entry.id)
                .origin(entry.origin)
                .formActionOrigin(entry.origin)
                .username(entry.username)
                .password(entry.password)
                .build()
        }.toTypedArray()

        return GeckoResult.fromValue(matches)
    }

    override fun onLoginSave(login: Autocomplete.LoginEntry) {
        val origin = PasswordCsvImporter.normalizeOrigin(login.origin) ?: return
        val username = login.username.orEmpty()
        val password = login.password
        if (password.isEmpty()) return

        val existingIdx = entries.indexOfFirst { it.origin == origin && it.username == username }
        if (existingIdx >= 0) {
            entries[existingIdx] = entries[existingIdx].copy(password = password)
        } else {
            entries.add(SavedLoginEntry(origin = origin, username = username, password = password))
        }
        saveToDisk()
    }

    private fun loadFromDisk() {
        if (!vaultFile.exists()) return
        runCatching {
            val raw = vaultFile.readBytes()
            if (raw.size <= IV_LEN + 16) return
            val iv = raw.copyOfRange(0, IV_LEN)
            val ciphertext = raw.copyOfRange(IV_LEN, raw.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
            val json = String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8)
            val arr = JSONArray(json)
            entries.clear()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                entries.add(
                    SavedLoginEntry(
                        id = obj.optString("id"),
                        origin = obj.optString("origin"),
                        username = obj.optString("username"),
                        password = obj.optString("password"),
                        totpSecret = obj.optString("totpSecret", "")
                    )
                )
            }
        }
    }

    private fun saveToDisk() {
        val arr = JSONArray()
        entries.forEach { e ->
            arr.put(
                JSONObject()
                    .put("id", e.id)
                    .put("origin", e.origin)
                    .put("username", e.username)
                    .put("password", e.password)
                    .put("totpSecret", e.totpSecret)
            )
        }
        val plaintext = arr.toString().toByteArray(StandardCharsets.UTF_8)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(plaintext)

        val out = ByteArray(iv.size + ciphertext.size)
        iv.copyInto(out, 0)
        ciphertext.copyInto(out, iv.size)
        vaultFile.writeBytes(out)
    }

    private fun getOrCreateKey(): SecretKey {
        val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existing = ks.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }
}
