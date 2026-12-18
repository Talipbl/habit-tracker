package com.talipblnd.habittracker.ui.locale

import com.talipblnd.habittracker.domain.AppLanguageMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/**
 * App copy is Turkish only when the resolved language is Turkish.
 * System mode uses Turkish only for `tr` / `tr-*`; every other locale uses English.
 */
object AppLanguage {
    private val TURKISH: Locale = Locale.forLanguageTag("tr")

    fun isTurkish(locale: Locale): Boolean =
        locale.language.equals("tr", ignoreCase = true)

    fun displayLocale(systemLocale: Locale): Locale =
        if (isTurkish(systemLocale)) TURKISH else Locale.ENGLISH

    fun resolvedLocale(mode: AppLanguageMode, systemLocale: Locale): Locale = when (mode) {
        AppLanguageMode.SYSTEM -> displayLocale(systemLocale)
        AppLanguageMode.TURKISH -> TURKISH
        AppLanguageMode.ENGLISH -> Locale.ENGLISH
    }

    fun languageCode(systemLocale: Locale): String =
        if (isTurkish(systemLocale)) "tr" else "en"

    fun formatTodayDate(date: LocalDate, systemLocale: Locale): String =
        date.format(DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", displayLocale(systemLocale)))

    fun monthDisplayName(month: Int, systemLocale: Locale): String {
        val locale = displayLocale(systemLocale)
        return Month.of(month)
            .getDisplayName(TextStyle.FULL, locale)
            .replaceFirstChar { char ->
                if (char.isLowerCase()) char.titlecase(locale) else char.toString()
            }
    }

    fun weekdayNarrowName(day: DayOfWeek, systemLocale: Locale): String =
        day.getDisplayName(TextStyle.NARROW, displayLocale(systemLocale))
}
