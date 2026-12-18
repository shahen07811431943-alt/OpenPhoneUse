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

    @Test fun floatingPanelAndMemoryWidgetStringsAreArabic() {
        Lang.korean = false
        Lang.arabic = true
        assertEquals("أضف توجيهاً…", tr("Add instruction…", "지시 추가…"))
        assertEquals("أتحكم بالهاتف", tr("Operating the phone", "폰 조작 중"))
        assertEquals("رفض", tr("Deny", "거부"))
        assertEquals("الذاكرة متوقفة في الإعدادات.", tr("Memory is off in Settings.", "설정에서 기억이 꺼져 있어요."))
        assertEquals("قبل 3 أيام", tr("3d ago", "3일 전"))
        assertEquals("قبل يوم واحد", tr("1d ago", "1일 전"))
    }

    @Test fun remainingStaticUiLabelsAreArabic() {
        Lang.korean = false
        Lang.arabic = true
        assertEquals("التقويم", tr("Calendar", "캘린더"))
        assertEquals("خطأ", tr("Error", "오류"))
        assertEquals("تم الإيقاف", tr("Stopped", "중단됨"))
        assertEquals("المحادثات", tr("Chats", "대화"))
        assertEquals("ملف", tr("file", "파일"))
        assertEquals("الإنجليزية", tr("English", "영어"))
    }

    @Test fun dynamicAgentMessagesAreArabic() {
        Lang.korean = false
        Lang.arabic = true
        assertEquals("تم حفظه في الذاكرة: موعد الطبيب", tr("Remembered: موعد الطبيب", "기억: موعد الطبيب"))
        assertEquals("انتهت المهمة · تم الحفظ", tr("Task finished · تم الحفظ", "작업 끝 · تم الحفظ"))
        assertEquals("خطأ خادم MCP (HTTP 429)", tr("MCP server error (HTTP 429)", "MCP 서버 오류 (HTTP 429)"))
        assertEquals("الصورة 2 في بطاقة «السفر»", tr("photo 2 on the 'السفر' card", "사진 카드 2"))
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
