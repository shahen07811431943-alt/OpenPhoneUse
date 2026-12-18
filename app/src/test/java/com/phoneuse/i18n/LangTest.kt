package com.phoneuse.i18n

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class LangTest {
    private val beforeKorean = Lang.korean
    private val beforeArabic = Lang.arabic

    @After fun restore() {
        Lang.korean = beforeKorean
        Lang.arabic = beforeArabic
    }

    @Test fun testsRunInKorean() {
        Lang.korean = true
        Lang.arabic = false
        assertTrue(Lang.isKorean(Locale.KOREA))
        assertEquals("검색", tr("Search", "검색"))
    }

    @Test fun arabicIsDetectedAndHasItsOwnTag() {
        assertTrue(Lang.isArabic(Locale("ar")))
        assertTrue(Lang.isArabic(Locale("ar", "IQ")))
        assertFalse(Lang.isArabic(Locale.US))
        Lang.korean = false
        Lang.arabic = true
        assertEquals("Arabic", Lang.name)
        assertEquals("ar", Lang.tag)
        assertEquals("بحث", tr("Search", "검색", "بحث"))
    }

    @Test fun untranslatedArabicEntriesFallBackToEnglish() {
        Lang.korean = false
        Lang.arabic = true
        assertEquals("AccessibilityService", tr("AccessibilityService", "AccessibilityService"))
        assertEquals("AccessibilityService", tr("AccessibilityService", "AccessibilityService", "AccessibilityService"))
    }

    @Test fun twoLanguageCallSitesUseArabicCatalogWithoutChangingTechnicalIdentifiers() {
        Lang.korean = false
        Lang.arabic = true
        assertEquals("محادثة جديدة", tr("New chat", "새 대화"))
        assertEquals("إيقاف", tr("Stop", "중지"))
        assertEquals("AccessibilityService", tr("AccessibilityService", "AccessibilityService"))
    }

    @Test fun otherLanguagesRemainEnglishAndKoreanRemainsUnchanged() {
        assertTrue(Lang.isKorean(Locale.KOREA))
        assertFalse(Lang.isKorean(Locale.US))
        assertFalse(Lang.isKorean(Locale.JAPAN))
        Lang.korean = false
        Lang.arabic = false
        assertEquals("Search", tr("Search", "검색"))
        assertEquals("Search", tr("Search", "검색", "بحث"))
        assertEquals("en", Lang.tag)
        Lang.korean = true
        assertEquals("검색", tr("Search", "검색", "بحث"))
        assertEquals("Korean", Lang.name)
        assertEquals("ko", Lang.tag)
    }
}
