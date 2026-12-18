package com.talipblnd.habittracker.ui.locale

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class LocalizedResourcesTest {

    @Test
    fun defaultAndTurkishStrings_haveMatchingNamesAndPlaceholders() {
        val english = readNamedValues(resFile("values/strings.xml"), "string")
        val turkish = readNamedValues(resFile("values-tr/strings.xml"), "string")

        assertTrue("Default strings.xml must exist", english.isNotEmpty())
        assertTrue("values-tr/strings.xml must exist", turkish.isNotEmpty())
        assertEquals(english.keys, turkish.keys)

        english.forEach { (name, value) ->
            assertEquals(
                "Placeholders differ for $name",
                placeholders(value),
                placeholders(turkish.getValue(name))
            )
        }
    }

    @Test
    fun defaultStrings_areEnglishAndTurkishOverrideKeepsTurkishCopy() {
        val english = readNamedValues(resFile("values/strings.xml"), "string")
        val turkish = readNamedValues(resFile("values-tr/strings.xml"), "string")

        assertEquals("Habit Tracker", english.getValue("app_name"))
        assertEquals("Alışkanlık Takibi", turkish.getValue("app_name"))
        assertEquals("Today", english.getValue("today_title"))
        assertEquals("Bugün", turkish.getValue("today_title"))
        assertEquals("December 17, 2026", english.getValue("legal_last_updated_date"))
        assertEquals("17 Aralık 2026", turkish.getValue("legal_last_updated_date"))
        assertEquals("Language", english.getValue("language_title"))
        assertEquals("Dil", turkish.getValue("language_title"))
        assertEquals("TR", english.getValue("language_switch_tr"))
        assertEquals("EN", turkish.getValue("language_switch_en"))
        assertFalse(english.getValue("today_empty_title").contains("alışkanlık", ignoreCase = true))
    }

    @Test
    fun defaultAndTurkishPlurals_haveMatchingNamesQuantitiesAndPlaceholders() {
        val english = readPlurals(resFile("values/plurals.xml"))
        val turkish = readPlurals(resFile("values-tr/plurals.xml"))

        assertTrue(english.isNotEmpty())
        assertEquals(english.keys, turkish.keys)
        listOf("days_count", "streak_goal_day", "streak_goal_next", "rescue_cta").forEach { name ->
            assertTrue("Missing plural $name", english.containsKey(name))
        }

        english.forEach { (name, quantities) ->
            val turkishQuantities = turkish.getValue(name)
            assertEquals("Quantities differ for $name", quantities.keys, turkishQuantities.keys)
            quantities.forEach { (quantity, value) ->
                assertEquals(
                    "Placeholders differ for $name/$quantity",
                    placeholders(value),
                    placeholders(turkishQuantities.getValue(quantity))
                )
            }
        }

        assertEquals("%d day", english.getValue("days_count").getValue("one"))
        assertEquals("%d days", english.getValue("days_count").getValue("other"))
        assertEquals("%d gün", turkish.getValue("days_count").getValue("one"))
        assertEquals("%d gün", turkish.getValue("days_count").getValue("other"))
    }

    @Test
    fun localesConfig_listsTurkishAndEnglish() {
        val file = resFile("xml/locales_config.xml")
        assertTrue(file.exists())
        val text = file.readText()
        assertTrue(text.contains("android:name=\"tr\"") || text.contains("android:name=\"tr-TR\""))
        assertTrue(text.contains("android:name=\"en\"") || text.contains("android:name=\"en-US\""))
    }

    private fun resFile(relative: String): File {
        val candidates = listOf(
            File("src/main/res/$relative"),
            File("app/src/main/res/$relative")
        )
        return candidates.firstOrNull { it.exists() } ?: candidates.first()
    }

    private fun readNamedValues(file: File, tag: String): Map<String, String> {
        assertTrue("Missing ${file.path}", file.exists())
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val nodes = document.getElementsByTagName(tag)
        val values = linkedMapOf<String, String>()
        for (index in 0 until nodes.length) {
            val element = nodes.item(index) as org.w3c.dom.Element
            val name = element.getAttribute("name")
            if (name.isNotBlank()) {
                values[name] = element.textContent
            }
        }
        return values
    }

    private fun readPlurals(file: File): Map<String, Map<String, String>> {
        assertTrue("Missing ${file.path}", file.exists())
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val nodes = document.getElementsByTagName("plurals")
        val values = linkedMapOf<String, Map<String, String>>()
        for (index in 0 until nodes.length) {
            val element = nodes.item(index) as org.w3c.dom.Element
            val name = element.getAttribute("name")
            val items = linkedMapOf<String, String>()
            val children = element.getElementsByTagName("item")
            for (childIndex in 0 until children.length) {
                val item = children.item(childIndex) as org.w3c.dom.Element
                items[item.getAttribute("quantity")] = item.textContent
            }
            values[name] = items
        }
        return values
    }

    private fun placeholders(value: String): List<String> =
        PLACEHOLDER.findAll(value).map { it.value }.toList()

    companion object {
        private val PLACEHOLDER = Regex("%(\\d+\\$)?[sd]")
    }
}
