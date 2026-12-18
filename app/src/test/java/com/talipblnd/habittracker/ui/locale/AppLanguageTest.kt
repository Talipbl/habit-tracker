package com.talipblnd.habittracker.ui.locale

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class AppLanguageTest {

    @Test
    fun isTurkish_trueForTurkishLanguageTags() {
        assertTrue(AppLanguage.isTurkish(Locale.forLanguageTag("tr")))
        assertTrue(AppLanguage.isTurkish(Locale.forLanguageTag("tr-TR")))
        assertTrue(AppLanguage.isTurkish(Locale("tr", "TR")))
    }

    @Test
    fun isTurkish_falseForEnglishGermanAndBlank() {
        assertFalse(AppLanguage.isTurkish(Locale.ENGLISH))
        assertFalse(AppLanguage.isTurkish(Locale.forLanguageTag("en-US")))
        assertFalse(AppLanguage.isTurkish(Locale.GERMAN))
        assertFalse(AppLanguage.isTurkish(Locale.forLanguageTag("de-DE")))
        assertFalse(AppLanguage.isTurkish(Locale.forLanguageTag("")))
        assertFalse(AppLanguage.isTurkish(Locale.ROOT))
    }

    @Test
    fun displayLocale_usesTurkishOnlyWhenSystemLanguageIsTurkish() {
        assertEquals("tr", AppLanguage.displayLocale(Locale.forLanguageTag("tr")).language)
        assertEquals("tr", AppLanguage.displayLocale(Locale.forLanguageTag("tr-TR")).language)
        assertEquals(Locale.ENGLISH.language, AppLanguage.displayLocale(Locale.ENGLISH).language)
        assertEquals(Locale.ENGLISH.language, AppLanguage.displayLocale(Locale.GERMAN).language)
        assertEquals(Locale.ENGLISH.language, AppLanguage.displayLocale(Locale.FRENCH).language)
        assertEquals(Locale.ENGLISH.language, AppLanguage.displayLocale(Locale.ROOT).language)
    }

    @Test
    fun languageCode_isTrOrEn() {
        assertEquals("tr", AppLanguage.languageCode(Locale.forLanguageTag("tr-TR")))
        assertEquals("en", AppLanguage.languageCode(Locale.ENGLISH))
        assertEquals("en", AppLanguage.languageCode(Locale.GERMAN))
    }

    @Test
    fun formatTodayDate_followsAppLanguageNotForeignSystemMonths() {
        val date = LocalDate.of(2026, 12, 17)
        val turkish = AppLanguage.formatTodayDate(date, Locale.forLanguageTag("tr"))
        val english = AppLanguage.formatTodayDate(date, Locale.ENGLISH)
        val germanFallsBackToEnglish = AppLanguage.formatTodayDate(date, Locale.GERMAN)

        assertTrue(turkish.contains("Aralık") || turkish.contains("aralık"))
        assertTrue(english.contains("December"))
        assertEquals(english, germanFallsBackToEnglish)
        assertFalse(germanFallsBackToEnglish.contains("Dezember"))
    }

    @Test
    fun monthAndWeekdayNames_followAppLanguage() {
        val turkishMonth = AppLanguage.monthDisplayName(12, Locale.forLanguageTag("tr"))
        val englishMonth = AppLanguage.monthDisplayName(12, Locale.ENGLISH)
        val germanMonth = AppLanguage.monthDisplayName(12, Locale.GERMAN)

        assertTrue(turkishMonth.contains("Aralık", ignoreCase = true))
        assertEquals("December", englishMonth)
        assertEquals(englishMonth, germanMonth)

        val turkishMonday = AppLanguage.weekdayNarrowName(java.time.DayOfWeek.MONDAY, Locale.forLanguageTag("tr"))
        val englishMonday = AppLanguage.weekdayNarrowName(java.time.DayOfWeek.MONDAY, Locale.ENGLISH)
        assertTrue(turkishMonday.isNotBlank())
        assertTrue(englishMonday.isNotBlank())
        assertEquals(
            englishMonday,
            AppLanguage.weekdayNarrowName(java.time.DayOfWeek.MONDAY, Locale.GERMAN)
        )
    }
}
