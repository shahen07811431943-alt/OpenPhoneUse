package com.phoneuse.i18n

/**
 * Arabic text for [tr]. Every key is the exact English string the code passes to [tr]; a string with no entry
 * stays English, so the app never shows a blank. Text with a changing part (a number, a name) goes through
 * [templates]. Names and identifiers the app or the model rely on are left in English on purpose.
 */
object ArabicStrings {
    private val exact: Map<String, String> by lazy {
        HashMap<String, String>().apply {
            putAll(arabicErrors)
            putAll(arabicPermissions)
            putAll(arabicChat)
            putAll(arabicHome)
            putAll(arabicSettings)
            putAll(arabicOverlay)
            putAll(arabicMore)
        }
    }

    private class Template(val regex: Regex, val build: (MatchResult) -> String)

    /** A captured part of a template: its Arabic text when it has an entry, otherwise as written. */
    private fun part(text: String): String = exact[text] ?: text

    /** Arabic number agreement: 1 and 2 have their own forms, 3 to 10 take the plural, 11 and up the singular. */
    private fun plural(n: Int, one: String, two: String, few: String, many: String): String = when {
        n == 1 -> one
        n == 2 -> two
        n in 3..10 -> "$n $few"
        else -> "$n $many"
    }

    private val templates: List<Template> = listOf(
        Template(Regex("(.+) permission needed")) { "صلاحية «${part(it.groupValues[1])}» مطلوبة" },
        Template(Regex("(\\d+) seconds")) {
            plural(it.groupValues[1].toInt(), "ثانية واحدة", "ثانيتان", "ثوانٍ", "ثانية")
        },
        Template(Regex("(\\d+)d ago")) {
            val n = it.groupValues[1].toInt()
            when {
                n == 1 -> "قبل يوم واحد"
                n == 2 -> "قبل يومين"
                n in 3..10 -> "قبل $n أيام"
                else -> "قبل $n يوماً"
            }
        },
        Template(Regex("Task finished · (.+)")) { "انتهت المهمة · ${it.groupValues[1]}" },
        Template(Regex("Remembered: (.+)")) { "تم حفظه في الذاكرة: ${it.groupValues[1]}" },
        Template(Regex("Forgot: (.+)")) { "تم نسيانه: ${it.groupValues[1]}" },
        Template(Regex("Done: (.+)")) { "اكتملت المهمة: ${it.groupValues[1]}" },
        Template(Regex("Failed: (.+)")) { "تعذّر إكمال المهمة: ${it.groupValues[1]}" },
        Template(Regex("Me: (.+)")) { "أنا: ${it.groupValues[1]}" },
        Template(Regex("Start: (.+)")) { "ابدأ: ${it.groupValues[1]}" },
        Template(Regex("Routine · (.+)")) { "الروتين · ${it.groupValues[1]}" },
        Template(Regex("Couldn't erase some items: (.+)")) { "تعذّر مسح بعض العناصر: ${it.groupValues[1]}" },
        Template(Regex("Routine preview '(.+)': ")) { "معاينة الروتين «${it.groupValues[1]}»: " },
        Template(Regex("Permission card: (.+) \\[Allow permission\\]")) { "بطاقة الصلاحية: ${it.groupValues[1]} [السماح بالصلاحية]" },
        Template(Regex("MCP server error \\(HTTP (\\d+)\\)")) { "خطأ خادم MCP (HTTP ${it.groupValues[1]})" },
        Template(Regex("MCP error: (.+)")) { "خطأ MCP: ${it.groupValues[1]}" },
        Template(Regex("App registration failed \\(HTTP (\\d+)\\)")) { "فشل تسجيل التطبيق (HTTP ${it.groupValues[1]})" },
        Template(Regex("Usage limit reached for your ChatGPT plan or this app\\. See (.+)")) { "وصلت إلى حد الاستخدام في خطة ChatGPT أو هذا التطبيق. راجع ${it.groupValues[1]}" },
        Template(Regex("The ChatGPT plan sign-in isn't set up right \\((.+)\\)\\. Please sign in again")) { "إعداد تسجيل الدخول بخطة ChatGPT غير صحيح (${it.groupValues[1]}). سجّل الدخول مجدداً" },
        Template(Regex("photo (\\d+) on the '(.+)' card")) { "الصورة ${it.groupValues[1]} في بطاقة «${it.groupValues[2]}»" },
        Template(Regex("(.+) p\\.(\\d+)")) { "${it.groupValues[1]}، الصفحة ${it.groupValues[2]}" },
        Template(Regex("Attached only the first (\\d+) pages of the PDF")) { "تم إرفاق أول ${it.groupValues[1]} صفحات فقط من ملف PDF" },
        Template(Regex("(.+) \\(first 20,000 characters\\)")) { "${it.groupValues[1]} (أول 20,000 حرف)" },
        Template(Regex("A preview card is showing\\. Nothing is saved yet\\. (.+) When the user taps \\[Save as is\\] on the card, call calendar_add\\(confirmed=true\\) with the same values\\. Only ask briefly for confirmation\\.")) {
            "تظهر بطاقة معاينة. لم يُحفظ شيء بعد. ${it.groupValues[1]} عندما يضغط المستخدم على [حفظ كما هو] في البطاقة، استدعِ calendar_add(confirmed=true) بالقيم نفسها. اطلب تأكيداً مختصراً فقط."
        },
    )

    fun translate(en: String): String {
        exact[en]?.let { return it }
        for (template in templates) {
            template.regex.matchEntire(en)?.let { return template.build(it) }
        }
        return en
    }
}
