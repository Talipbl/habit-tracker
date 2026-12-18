package com.talipblnd.habittracker.ui.legal

import com.talipblnd.habittracker.ui.navigation.Routes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LegalDocumentTest {

    @Test
    fun parseRouteArg_matchesKnownTypesCaseInsensitively() {
        assertEquals(LegalDocumentType.PRIVACY_POLICY, LegalDocumentType.parseRouteArg("privacy"))
        assertEquals(LegalDocumentType.PRIVACY_POLICY, LegalDocumentType.parseRouteArg(" PRIVACY "))
        assertEquals(LegalDocumentType.TERMS_OF_SERVICE, LegalDocumentType.parseRouteArg("terms"))
        assertNull(LegalDocumentType.parseRouteArg("unknown"))
        assertNull(LegalDocumentType.parseRouteArg(null))
    }

    @Test
    fun fromRouteArg_fallsBackToPrivacyPolicyWhenUnknown() {
        assertEquals(LegalDocumentType.PRIVACY_POLICY, LegalDocumentType.fromRouteArg(null))
        assertEquals(LegalDocumentType.PRIVACY_POLICY, LegalDocumentType.fromRouteArg("invalid"))
        assertEquals(LegalDocumentType.TERMS_OF_SERVICE, LegalDocumentType.fromRouteArg("terms"))
    }

    @Test
    fun urlFor_returnsDistinctPublicHttpsUrls() {
        val privacyUrl = LegalLinks.urlFor(LegalDocumentType.PRIVACY_POLICY, java.util.Locale.ENGLISH)
        val termsUrl = LegalLinks.urlFor(LegalDocumentType.TERMS_OF_SERVICE, java.util.Locale.ENGLISH)

        assertTrue(LegalLinks.isPublicHttpsUrl(privacyUrl))
        assertTrue(LegalLinks.isPublicHttpsUrl(termsUrl))
        assertNotEquals(privacyUrl, termsUrl)
        assertTrue(privacyUrl.contains("/privacy-policy.html"))
        assertTrue(termsUrl.contains("/terms-of-service.html"))
        assertTrue(privacyUrl.endsWith("?lang=en"))
        assertTrue(termsUrl.endsWith("?lang=en"))
    }

    @Test
    fun urlFor_usesTurkishQueryWhenSystemLanguageIsTurkish() {
        val privacyUrl = LegalLinks.urlFor(
            LegalDocumentType.PRIVACY_POLICY,
            java.util.Locale.forLanguageTag("tr-TR")
        )
        assertTrue(LegalLinks.isPublicHttpsUrl(privacyUrl))
        assertTrue(privacyUrl.endsWith("/privacy-policy.html?lang=tr"))
    }

    @Test
    fun urlFor_usesEnglishQueryWhenSystemLanguageIsNotTurkish() {
        val termsUrl = LegalLinks.urlFor(
            LegalDocumentType.TERMS_OF_SERVICE,
            java.util.Locale.GERMAN
        )
        assertTrue(LegalLinks.isPublicHttpsUrl(termsUrl))
        assertTrue(termsUrl.endsWith("/terms-of-service.html?lang=en"))
    }

    @Test
    fun isPublicHttpsUrl_rejectsInsecureOrMalformedUrls() {
        assertFalse(LegalLinks.isPublicHttpsUrl("http://example.com/privacy"))
        assertFalse(LegalLinks.isPublicHttpsUrl("https://"))
        assertFalse(LegalLinks.isPublicHttpsUrl("https://example.com/my policy.html"))
        assertFalse(LegalLinks.isPublicHttpsUrl(""))
    }

    @Test
    fun homePageUrl_isConfigured() {
        assertTrue(LegalLinks.isPublicHttpsUrl(LegalLinks.HOME_PAGE_URL))
        assertTrue(LegalLinks.HOME_PAGE_URL.endsWith("/"))
    }

    @Test
    fun sectionsFor_returnsDistinctNonEmptySectionsForEachDocument() {
        val privacySections = LegalContent.sectionsFor(LegalDocumentType.PRIVACY_POLICY)
        val termsSections = LegalContent.sectionsFor(LegalDocumentType.TERMS_OF_SERVICE)

        assertTrue(privacySections.isNotEmpty())
        assertTrue(termsSections.isNotEmpty())
        assertEquals(privacySections.size, privacySections.map { it.titleRes }.toSet().size)
        assertEquals(termsSections.size, termsSections.map { it.titleRes }.toSet().size)
        assertNotEquals(privacySections, termsSections)
    }

    @Test
    fun routesLegal_buildsExpectedRouteStrings() {
        assertEquals("legal/privacy", Routes.legal(LegalDocumentType.PRIVACY_POLICY))
        assertEquals("legal/terms", Routes.legal(LegalDocumentType.TERMS_OF_SERVICE))
    }
}
