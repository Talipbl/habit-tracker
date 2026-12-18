package com.talipblnd.habittracker.ui.locale

import com.talipblnd.habittracker.domain.AppLanguageMode
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class AppLanguageModeTest {

    @Test
    fun resolvedLocale_systemFollowsTurkishOrEnglishRule() {
        assertEquals(
            "tr",
            AppLanguage.resolvedLocale(AppLanguageMode.SYSTEM, Locale.forLanguageTag("tr-TR")).language
        )
        assertEquals(
            Locale.ENGLISH.language,
            AppLanguage.resolvedLocale(AppLanguageMode.SYSTEM, Locale.GERMAN).language
        )
    }

    @Test
    fun resolvedLocale_explicitModesIgnoreSystemLanguage() {
        assertEquals(
            "tr",
            AppLanguage.resolvedLocale(AppLanguageMode.TURKISH, Locale.ENGLISH).language
        )
        assertEquals(
            Locale.ENGLISH.language,
            AppLanguage.resolvedLocale(AppLanguageMode.ENGLISH, Locale.forLanguageTag("tr")).language
        )
    }
}
