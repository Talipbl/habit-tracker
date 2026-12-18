package com.talipblnd.habittracker.ui.legal

import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.ui.locale.AppLanguage
import java.util.Locale

enum class LegalDocumentType(
    val routeArg: String,
    @StringRes val titleRes: Int,
    @StringRes val introRes: Int
) {
    PRIVACY_POLICY(
        routeArg = "privacy",
        titleRes = R.string.legal_privacy_title,
        introRes = R.string.legal_privacy_intro
    ),
    TERMS_OF_SERVICE(
        routeArg = "terms",
        titleRes = R.string.legal_terms_title,
        introRes = R.string.legal_terms_intro
    );

    companion object {
        fun parseRouteArg(value: String?): LegalDocumentType? =
            entries.firstOrNull { it.routeArg.equals(value?.trim(), ignoreCase = true) }

        fun fromRouteArg(value: String?): LegalDocumentType =
            parseRouteArg(value) ?: PRIVACY_POLICY
    }
}

data class LegalSection(
    @StringRes val titleRes: Int,
    @StringRes val bodyRes: Int
)

/**
 * Public legal document URLs and intent creation helpers.
 * Pure URL and section resolution are unit-tested; launching stays in the UI layer.
 */
object LegalLinks {
    const val BASE_URL = "https://talipbl.github.io/habit-tracker"
    const val HOME_PAGE_URL = "$BASE_URL/"
    const val PRIVACY_POLICY_URL = "$BASE_URL/privacy-policy.html"
    const val TERMS_OF_SERVICE_URL = "$BASE_URL/terms-of-service.html"

    fun urlFor(
        type: LegalDocumentType,
        systemLocale: Locale = Locale.getDefault()
    ): String {
        val base = when (type) {
            LegalDocumentType.PRIVACY_POLICY -> PRIVACY_POLICY_URL
            LegalDocumentType.TERMS_OF_SERVICE -> TERMS_OF_SERVICE_URL
        }
        return "$base?lang=${AppLanguage.languageCode(systemLocale)}"
    }

    fun isPublicHttpsUrl(url: String): Boolean =
        url.startsWith("https://") &&
            url.length > "https://".length &&
            url.none { it.isWhitespace() }

    fun createViewIntent(
        type: LegalDocumentType,
        systemLocale: Locale = Locale.getDefault()
    ): Intent =
        Intent(Intent.ACTION_VIEW, Uri.parse(urlFor(type, systemLocale)))
}

object LegalContent {
    private val privacySections = listOf(
        LegalSection(R.string.legal_privacy_s1_title, R.string.legal_privacy_s1_body),
        LegalSection(R.string.legal_privacy_s2_title, R.string.legal_privacy_s2_body),
        LegalSection(R.string.legal_privacy_s3_title, R.string.legal_privacy_s3_body),
        LegalSection(R.string.legal_privacy_s4_title, R.string.legal_privacy_s4_body),
        LegalSection(R.string.legal_privacy_s5_title, R.string.legal_privacy_s5_body)
    )

    private val termsSections = listOf(
        LegalSection(R.string.legal_terms_s1_title, R.string.legal_terms_s1_body),
        LegalSection(R.string.legal_terms_s2_title, R.string.legal_terms_s2_body),
        LegalSection(R.string.legal_terms_s3_title, R.string.legal_terms_s3_body),
        LegalSection(R.string.legal_terms_s4_title, R.string.legal_terms_s4_body),
        LegalSection(R.string.legal_terms_s5_title, R.string.legal_terms_s5_body),
        LegalSection(R.string.legal_terms_s6_title, R.string.legal_terms_s6_body)
    )

    fun sectionsFor(type: LegalDocumentType): List<LegalSection> = when (type) {
        LegalDocumentType.PRIVACY_POLICY -> privacySections
        LegalDocumentType.TERMS_OF_SERVICE -> termsSections
    }
}
