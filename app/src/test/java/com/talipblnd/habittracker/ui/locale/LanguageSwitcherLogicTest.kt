package com.talipblnd.habittracker.ui.locale

import com.talipblnd.habittracker.domain.AppLanguageMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class LanguageSwitcherLogicTest {

    @Test
    fun isTurkishSelected_followsSystemLocaleWhenModeIsSystem() {
        assertTrue(
            LanguageSwitcherLogic.isTurkishSelected(
                AppLanguageMode.SYSTEM,
                Locale.forLanguageTag("tr-TR")
            )
        )
        assertFalse(
            LanguageSwitcherLogic.isTurkishSelected(
                AppLanguageMode.SYSTEM,
                Locale.ENGLISH
            )
        )
        assertFalse(
            LanguageSwitcherLogic.isTurkishSelected(
                AppLanguageMode.SYSTEM,
                Locale.GERMAN
            )
        )
    }

    @Test
    fun isTurkishSelected_respectsExplicitModeRegardlessOfActiveLocale() {
        assertTrue(
            LanguageSwitcherLogic.isTurkishSelected(
                AppLanguageMode.TURKISH,
                Locale.ENGLISH
            )
        )
        assertFalse(
            LanguageSwitcherLogic.isTurkishSelected(
                AppLanguageMode.ENGLISH,
                Locale.forLanguageTag("tr-TR")
            )
        )
    }

    @Test
    fun nextModeOnSelect_writesExplicitChoiceFromSystem() {
        assertEquals(
            AppLanguageMode.TURKISH,
            LanguageSwitcherLogic.nextModeOnSelect(
                AppLanguageMode.SYSTEM,
                AppLanguageMode.TURKISH
            )
        )
        assertEquals(
            AppLanguageMode.ENGLISH,
            LanguageSwitcherLogic.nextModeOnSelect(
                AppLanguageMode.SYSTEM,
                AppLanguageMode.ENGLISH
            )
        )
    }

    @Test
    fun nextModeOnSelect_ignoresRedundantSelectionAndTogglesConsistently() {
        assertNull(
            LanguageSwitcherLogic.nextModeOnSelect(
                AppLanguageMode.TURKISH,
                AppLanguageMode.TURKISH
            )
        )
        assertNull(
            LanguageSwitcherLogic.nextModeOnSelect(
                AppLanguageMode.ENGLISH,
                AppLanguageMode.ENGLISH
            )
        )

        var mode = AppLanguageMode.TURKISH
        mode = LanguageSwitcherLogic.nextModeOnSelect(mode, AppLanguageMode.ENGLISH)!!
        assertEquals(AppLanguageMode.ENGLISH, mode)
        mode = LanguageSwitcherLogic.nextModeOnSelect(mode, AppLanguageMode.TURKISH)!!
        assertEquals(AppLanguageMode.TURKISH, mode)
        mode = LanguageSwitcherLogic.nextModeOnSelect(mode, AppLanguageMode.ENGLISH)!!
        assertEquals(AppLanguageMode.ENGLISH, mode)
    }
}
