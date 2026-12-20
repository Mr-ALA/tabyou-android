package com.mrala.tabyou

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class BrowserProfile(
    val id: String = UUID.randomUUID().toString().take(8),
    val name: String,
    val colorHex: Long = 0xFF4C8DFFL,
    val requireBiometric: Boolean = false
)

/**
 * Manages true multi-user browser profiles with isolated storage, settings,
 * Keystore password vaults, and GeckoView contextIds.
 */
class ProfileManager(private val context: Context) {
    private val prefs = context.getSharedPreferences("tabyou_profiles", Context.MODE_PRIVATE)
    private val profilesFile = File(context.filesDir, "profiles_registry.json")

    val profiles = mutableStateListOf<BrowserProfile>()
    var activeProfileId by mutableStateOf(prefs.getString("active_profile_id", "default") ?: "default")
        private set

    val activeProfile: BrowserProfile
        get() = profiles.firstOrNull { it.id == activeProfileId } ?: profiles.first()

    init {
        loadProfiles()
        if (profiles.none { it.id == "default" }) {
            profiles.add(0, BrowserProfile(id = "default", name = "Default", colorHex = 0xFF4C8DFFL))
            saveProfiles()
        }
        if (profiles.none { it.id == activeProfileId }) {
            activeProfileId = "default"
            prefs.edit().putString("active_profile_id", "default").apply()
        }
    }

    fun setActiveProfile(id: String) {
        if (profiles.any { it.id == id }) {
            activeProfileId = id
            prefs.edit().putString("active_profile_id", id).apply()
        }
    }

    fun createProfile(name: String, colorHex: Long = 0xFF34D399L, requireBiometric: Boolean = false): BrowserProfile {
        val clean = name.trim().ifBlank { "Profile ${profiles.size + 1}" }
        val profile = BrowserProfile(
            id = "p_${UUID.randomUUID().toString().take(8)}",
            name = clean,
            colorHex = colorHex,
            requireBiometric = requireBiometric
        )
        profiles.add(profile)
        saveProfiles()
        return profile
    }

    fun renameProfile(id: String, newName: String) {
        val clean = newName.trim()
        if (clean.isBlank()) return
        val idx = profiles.indexOfFirst { it.id == id }
        if (idx >= 0) {
            profiles[idx] = profiles[idx].copy(name = clean)
            saveProfiles()
        }
    }

    fun setProfileBiometric(id: String, required: Boolean) {
        val idx = profiles.indexOfFirst { it.id == id }
        if (idx >= 0) {
            profiles[idx] = profiles[idx].copy(requireBiometric = required)
            saveProfiles()
        }
    }

    fun updateProfile(id: String, newName: String, newColorHex: Long, requireBiometric: Boolean) {
        val clean = newName.trim()
        val idx = profiles.indexOfFirst { it.id == id }
        if (idx >= 0) {
            val prev = profiles[idx]
            profiles[idx] = prev.copy(
                name = if (clean.isNotBlank()) clean else prev.name,
                colorHex = newColorHex,
                requireBiometric = requireBiometric
            )
            saveProfiles()
        }
    }

    fun deleteProfile(id: String): Boolean {
        if (id == "default") return false
        val removed = profiles.removeAll { it.id == id }
        if (removed) {
            if (activeProfileId == id) {
                setActiveProfile("default")
            }
            runCatching {
                File(context.filesDir, "profiles/$id").deleteRecursively()
                EncryptedPasswordVault.deleteVaultFiles(context.filesDir, id)
                context.deleteSharedPreferences("tabyou_settings_$id")
            }
            saveProfiles()
        }
        return removed
    }

    private fun loadProfiles() {
        profiles.clear()
        if (!profilesFile.exists()) return
        runCatching {
            val arr = JSONArray(profilesFile.readText())
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                profiles.add(
                    BrowserProfile(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        colorHex = obj.optLong("colorHex", 0xFF4C8DFFL),
                        requireBiometric = obj.optBoolean("requireBiometric", false)
                    )
                )
            }
        }
    }

    private fun saveProfiles() {
        val arr = JSONArray()
        profiles.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("colorHex", p.colorHex)
                    put("requireBiometric", p.requireBiometric)
                }
            )
        }
        profilesFile.writeText(arr.toString())
    }
}
