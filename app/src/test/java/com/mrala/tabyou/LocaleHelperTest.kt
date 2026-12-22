package com.mrala.tabyou

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocaleHelperTest {

    @Test
    fun normalizeTag_handlesKnownAndRegionalTags() {
        assertEquals(LocaleHelper.TAG_SYSTEM, LocaleHelper.normalizeTag(null))
        assertEquals(LocaleHelper.TAG_SYSTEM, LocaleHelper.normalizeTag(""))
        assertEquals(LocaleHelper.TAG_SYSTEM, LocaleHelper.normalizeTag("  system "))
        assertEquals("en", LocaleHelper.normalizeTag("en"))
        assertEquals("en", LocaleHelper.normalizeTag("en-US"))
        assertEquals("en", LocaleHelper.normalizeTag("EN_gb"))
        assertEquals("ar", LocaleHelper.normalizeTag("ar"))
        assertEquals("ar", LocaleHelper.normalizeTag("ar-SA"))
        assertEquals("ar", LocaleHelper.normalizeTag("ar_EG"))
        assertEquals("fr", LocaleHelper.normalizeTag("fr-FR"))
        assertEquals("es", LocaleHelper.normalizeTag("es-ES"))
        assertEquals("de", LocaleHelper.normalizeTag("de-DE"))
        assertEquals("tr", LocaleHelper.normalizeTag("tr-TR"))
        assertEquals("pt-BR", LocaleHelper.normalizeTag("pt-BR"))
        assertEquals("pt-BR", LocaleHelper.normalizeTag("pt_br"))
        assertEquals("pt-BR", LocaleHelper.normalizeTag("pt"))
        assertEquals(LocaleHelper.TAG_SYSTEM, LocaleHelper.normalizeTag("zz-ZZ"))
    }

    @Test
    fun isRtlTag_detectsArabicAsRtl() {
        assertTrue(LocaleHelper.isRtlTag("ar"))
        assertTrue(LocaleHelper.isRtlTag("ar-AE"))
        assertFalse(LocaleHelper.isRtlTag("en"))
        assertFalse(LocaleHelper.isRtlTag("en-US"))
        assertFalse(LocaleHelper.isRtlTag(LocaleHelper.TAG_SYSTEM))
    }

    @Test
    fun findLanguage_returnsExpectedMetadata() {
        val ar = LocaleHelper.findLanguage("ar-SA")
        assertEquals("ar", ar.tag)
        assertEquals("العربية", ar.nativeName)
        assertTrue(ar.isRtl)

        val fallback = LocaleHelper.findLanguage("unknown")
        assertEquals(LocaleHelper.TAG_SYSTEM, fallback.tag)
    }

    @Test
    fun supportedLanguages_containsUniqueTags() {
        val tags = LocaleHelper.SUPPORTED_LANGUAGES.map { it.tag }
        assertEquals(tags.size, tags.toSet().size)
        assertTrue(tags.contains(LocaleHelper.TAG_SYSTEM))
        assertTrue(tags.contains("en"))
        assertTrue(tags.contains("ar"))
        assertTrue(tags.contains("fr"))
        assertTrue(tags.contains("es"))
        assertTrue(tags.contains("de"))
        assertTrue(tags.contains("tr"))
        assertTrue(tags.contains("pt-BR"))
    }
}
