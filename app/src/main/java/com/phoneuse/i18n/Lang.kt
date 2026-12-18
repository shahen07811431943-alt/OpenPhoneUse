package com.phoneuse.i18n

import android.os.LocaleList
import java.util.Locale

/**
 * The app follows the first app/device locale. English remains the fallback for any language
 * that does not have a translation for a particular string.
 *
 * User-facing text is written in place as tr("English", "한국어") or
 * tr("English", "한국어", "العربية"). Keeping translations beside their source makes it
 * possible to preserve untranslated technical terms exactly as the existing translations do.
 */
object Lang {
    @Volatile
    var korean: Boolean = isKorean(Locale.getDefault())

    @Volatile
    var arabic: Boolean = isArabic(Locale.getDefault())

    /** Follows [locales]' first language; called at startup and when the configuration changes. */
    fun update(locales: LocaleList) {
        val locale = locales.takeIf { !it.isEmpty }?.get(0) ?: Locale.getDefault()
        korean = isKorean(locale)
        arabic = isArabic(locale)
    }

    fun isKorean(locale: Locale): Boolean = locale.language == "ko"

    fun isArabic(locale: Locale): Boolean = locale.language == "ar"

    /** The language's English name, for instructions to the model. */
    val name: String
        get() = when {
            arabic -> "Arabic"
            korean -> "Korean"
            else -> "English"
        }

    /** The language tag the model is told to answer in when the user's own words do not settle it. */
    val tag: String
        get() = when {
            arabic -> "ar"
            korean -> "ko"
            else -> "en"
        }
}

/** Existing two-language call sites use the shared Arabic catalog when Arabic is selected. */
fun tr(en: String, ko: String): String = when {
    Lang.korean -> ko
    Lang.arabic -> ArabicStrings.translate(en)
    else -> en
}

/** [en], [ko], or [ar] according to the current app/device language. */
fun tr(en: String, ko: String, ar: String): String = when {
    Lang.arabic -> ar
    Lang.korean -> ko
    else -> en
}
