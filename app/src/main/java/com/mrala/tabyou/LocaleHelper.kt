package com.mrala.tabyou

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import android.view.View
import androidx.compose.ui.unit.LayoutDirection
import java.util.Locale

data class AppLanguage(
    val tag: String,
    val nativeName: String,
    val englishName: String,
    val isRtl: Boolean
)

object LocaleHelper {
    const val TAG_SYSTEM = ""
    private const val PREFS_NAME = "tabyou_locale_prefs"
    private const val KEY_APP_LOCALE = "app_locale_tag"

    val SUPPORTED_LANGUAGES: List<AppLanguage> = listOf(
        AppLanguage(tag = TAG_SYSTEM, nativeName = "System Default", englishName = "System Default", isRtl = false),
        AppLanguage(tag = "en", nativeName = "English", englishName = "English", isRtl = false),
        AppLanguage(tag = "ar", nativeName = "العربية", englishName = "Arabic", isRtl = true),
        AppLanguage(tag = "fr", nativeName = "Français", englishName = "French", isRtl = false),
        AppLanguage(tag = "es", nativeName = "Español", englishName = "Spanish", isRtl = false),
        AppLanguage(tag = "de", nativeName = "Deutsch", englishName = "German", isRtl = false),
        AppLanguage(tag = "tr", nativeName = "Türkçe", englishName = "Turkish", isRtl = false),
        AppLanguage(tag = "pt-BR", nativeName = "Português (Brasil)", englishName = "Portuguese (Brazil)", isRtl = false)
    )

    fun normalizeTag(rawTag: String?): String {
        val cleaned = rawTag?.trim()?.replace('_', '-')?.lowercase(Locale.ROOT).orEmpty()
        if (cleaned.isEmpty() || cleaned == "system") return TAG_SYSTEM
        val primary = cleaned.substringBefore('-')
        val exact = SUPPORTED_LANGUAGES.firstOrNull { it.tag.equals(cleaned, ignoreCase = true) }
        if (exact != null) return exact.tag
        if (primary == "pt") return "pt-BR"
        val byPrimary = SUPPORTED_LANGUAGES.firstOrNull { it.tag.isNotEmpty() && it.tag.equals(primary, ignoreCase = true) }
        return byPrimary?.tag ?: TAG_SYSTEM
    }

    fun findLanguage(rawTag: String?): AppLanguage {
        val normalized = normalizeTag(rawTag)
        return SUPPORTED_LANGUAGES.firstOrNull { it.tag == normalized } ?: SUPPORTED_LANGUAGES.first()
    }

    fun isRtlTag(rawTag: String?): Boolean {
        val normalized = normalizeTag(rawTag)
        return when {
            normalized.isEmpty() -> false
            else -> findLanguage(normalized).isRtl
        }
    }

    fun getCurrentLanguageTag(context: Context): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val lm = context.getSystemService(LocaleManager::class.java)
            val locales = lm?.applicationLocales
            if (locales != null && !locales.isEmpty) {
                return normalizeTag(locales[0]?.toLanguageTag())
            }
            return TAG_SYSTEM
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return normalizeTag(prefs.getString(KEY_APP_LOCALE, TAG_SYSTEM))
    }

    fun resolveLayoutDirection(context: Context, tag: String = getCurrentLanguageTag(context)): LayoutDirection {
        val effectiveLocale = if (tag.isNotEmpty()) {
            Locale.forLanguageTag(tag)
        } else {
            context.resources.configuration.locales[0] ?: Locale.getDefault()
        }
        val isRtl = android.text.TextUtils.getLayoutDirectionFromLocale(effectiveLocale) == View.LAYOUT_DIRECTION_RTL
        return if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    }

    fun wrapContextIfNeeded(base: Context): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return base
        }
        val savedTag = normalizeTag(
            base.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_APP_LOCALE, TAG_SYSTEM)
        )
        if (savedTag.isEmpty()) return base
        val locale = Locale.forLanguageTag(savedTag)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return base.createConfigurationContext(config)
    }

    fun applyLanguage(activity: Activity, rawTag: String) {
        val normalized = normalizeTag(rawTag)
        val current = getCurrentLanguageTag(activity)
        if (normalized == current) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val lm = activity.getSystemService(LocaleManager::class.java)
            lm?.applicationLocales = if (normalized.isEmpty()) {
                LocaleList.getEmptyLocaleList()
            } else {
                LocaleList.forLanguageTags(normalized)
            }
        } else {
            activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_APP_LOCALE, normalized)
                .apply()
        }
        activity.recreate()
    }
}
