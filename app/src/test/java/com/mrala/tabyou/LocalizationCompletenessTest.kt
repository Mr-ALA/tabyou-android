package com.mrala.tabyou

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class LocalizationCompletenessTest {

    private val locales = listOf(
        "values-ar",
        "values-fr",
        "values-es",
        "values-de",
        "values-tr",
        "values-pt-rBR"
    )

    private val placeholderRegex = Regex("""%\d+\$[ds]|%%""")

    private fun resolveResDir(): File {
        val candidates = listOf(
            File("src/main/res"),
            File("app/src/main/res")
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Could not locate src/main/res from ${File(".").absolutePath}")
    }

    private fun parseStrings(file: File): Pair<Map<String, String>, Set<String>> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val stringNodes = doc.getElementsByTagName("string")
        val strings = linkedMapOf<String, String>()
        for (i in 0 until stringNodes.length) {
            val el = stringNodes.item(i)
            val attrs = el.attributes
            val name = attrs.getNamedItem("name")?.nodeValue ?: continue
            val formatted = attrs.getNamedItem("formatted")?.nodeValue
            val signature = if (formatted == "false") {
                "RAW"
            } else {
                placeholderRegex.findAll(el.textContent.orEmpty())
                    .map { it.value }
                    .sorted()
                    .joinToString(",")
            }
            strings[name] = signature
        }

        val pluralNodes = doc.getElementsByTagName("plurals")
        val plurals = linkedSetOf<String>()
        for (i in 0 until pluralNodes.length) {
            val name = pluralNodes.item(i).attributes.getNamedItem("name")?.nodeValue ?: continue
            plurals.add(name)
        }
        return strings to plurals
    }

    @Test
    fun allTranslatedLocalesMatchBaseEnglishKeysAndPlaceholders() {
        val resDir = resolveResDir()
        val baseFile = File(resDir, "values/strings.xml")
        assertTrue("Missing base strings.xml", baseFile.isFile)
        val (baseStrings, basePlurals) = parseStrings(baseFile)
        assertTrue("Expected at least 300 base strings", baseStrings.size >= 300)
        assertTrue("Expected tab_count plural in base strings.xml", "tab_count" in basePlurals)

        locales.forEach { localeDir ->
            val localeFile = File(resDir, "$localeDir/strings.xml")
            assertTrue("Missing $localeDir/strings.xml", localeFile.isFile)
            val (locStrings, locPlurals) = parseStrings(localeFile)

            val missing = baseStrings.keys - locStrings.keys
            val extra = locStrings.keys - baseStrings.keys
            assertTrue("$localeDir missing keys: $missing", missing.isEmpty())
            assertTrue("$localeDir extra keys: $extra", extra.isEmpty())

            baseStrings.forEach { (key, expectedSig) ->
                assertEquals(
                    "Placeholder mismatch in $localeDir for '$key'",
                    expectedSig,
                    locStrings[key]
                )
            }
            assertEquals("Plural set mismatch in $localeDir", basePlurals, locPlurals)
        }
    }
}
