package com.saiful.cashflow.ui.i18n

object AppStrings {
    val LANGUAGES = listOf(
        "en" to "English",
        "bn" to "বাংলা (Bengali)",
        "hi" to "हिन्दी (Hindi)",
        "ar" to "العربية (Arabic)",
        "ur" to "اردو (Urdu)",
        "es" to "Español",
        "fr" to "Français",
        "de" to "Deutsch",
        "zh" to "中文 (Chinese)",
        "ja" to "日本語 (Japanese)"
    )

    private val nativeDigits = mapOf(
        "bn" to charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯'),
        "hi" to charArrayOf('०', '१', '२', '३', '४', '५', '६', '७', '८', '९'),
        "ar" to charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩'),
        "ur" to charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹'),
        "zh" to charArrayOf('〇', '一', '二', '三', '四', '五', '六', '七', '八', '九'),
        "ja" to charArrayOf('〇', '一', '二', '三', '四', '五', '六', '七', '八', '九')
    )

    fun localizeDigits(input: String, lang: String): String {
        val map = nativeDigits[lang] ?: return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(map[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun get(key: String, lang: String): String {
        val table = when (lang) {
            "bn" -> bn
            "hi" -> hi
            "ar" -> ar
            "ur" -> ur
            "es" -> es
            "fr" -> fr
            "de" -> de
            "zh" -> zh
            "ja" -> ja
            else -> en
        }
        return table[key] ?: en[key] ?: key
    }

    private val en = mapOf(
        "home" to "Home",
        "history" to "History",
        "analytics" to "Analytics",
        "settings" to "Settings",
        "cashIn" to "Cash In",
        "cashOut" to "Cash Out",
        "balance" to "Balance",
        "all" to "All",
        "today" to "Today",
        "week" to "Week",
        "month" to "Month",
        "year" to "Year",
        "recentRecords" to "Recent Records",
        "noRecords" to "No transactions recorded"
    )

    private val bn = mapOf(
        "home" to "হোম",
        "history" to "ইতিহাস",
        "analytics" to "অ্যানালিটিক্স",
        "settings" to "সেটিংস",
        "cashIn" to "ক্যাশ ইন",
        "cashOut" to "ক্যাশ আউট",
        "balance" to "ব্যালেন্স",
        "all" to "সব",
        "today" to "আজ",
        "week" to "সপ্তাহ",
        "month" to "মাস",
        "year" to "বছর",
        "recentRecords" to "সাম্প্রতিক লেনদেন",
        "noRecords" to "কোনো লেনদেন পাওয়া যায়নি"
    )

    private val hi = mapOf(
        "home" to "होम",
        "history" to "इतिहास",
        "analytics" to "एनालिटिक्स",
        "settings" to "सेटिंग्स",
        "cashIn" to "कैश इन",
        "cashOut" to "कैश आउट",
        "balance" to "बैलेंस",
        "all" to "सभी",
        "today" to "आज",
        "week" to "सप्ताह",
        "month" to "महीना",
        "year" to "साल",
        "recentRecords" to "हाल के रिकॉर्ड",
        "noRecords" to "कोई लेनदेन नहीं मिला"
    )

    private val ar = mapOf(
        "home" to "الرئيسية",
        "history" to "السجل",
        "analytics" to "التحليلات",
        "settings" to "الإعدادات",
        "cashIn" to "دخل",
        "cashOut" to "مصروف",
        "balance" to "الرصيد",
        "all" to "الكل",
        "today" to "اليوم",
        "week" to "أسبوع",
        "month" to "شهر",
        "year" to "سنة",
        "recentRecords" to "أحدث المعاملات",
        "noRecords" to "لا توجد معاملات"
    )

    private val ur = mapOf(
        "home" to "ہوم",
        "history" to "تاریخ",
        "analytics" to "تجزیات",
        "settings" to "ترتیبات",
        "cashIn" to "آمدنی",
        "cashOut" to "خرچ",
        "balance" to "بیلنس",
        "all" to "سب",
        "today" to "آج",
        "week" to "ہفتہ",
        "month" to "مہینہ",
        "year" to "سال",
        "recentRecords" to "حالیہ لین دین",
        "noRecords" to "کوئی لین دین نہیں ملا"
    )

    private val es = mapOf(
        "home" to "Inicio",
        "history" to "Historial",
        "analytics" to "Analítica",
        "settings" to "Ajustes",
        "cashIn" to "Ingresos",
        "cashOut" to "Gastos",
        "balance" to "Balance",
        "all" to "Todo",
        "today" to "Hoy",
        "week" to "Semana",
        "month" to "Mes",
        "year" to "Año"
    )

    private val fr = mapOf(
        "home" to "Accueil",
        "history" to "Historique",
        "analytics" to "Analyses",
        "settings" to "Paramètres",
        "cashIn" to "Entrées",
        "cashOut" to "Sorties",
        "balance" to "Solde",
        "all" to "Tout",
        "today" to "Aujourd'hui",
        "week" to "Semaine",
        "month" to "Mois",
        "year" to "Année"
    )

    private val de = mapOf(
        "home" to "Start",
        "history" to "Verlauf",
        "analytics" to "Analyse",
        "settings" to "Einstellungen",
        "cashIn" to "Einnahmen",
        "cashOut" to "Ausgaben",
        "balance" to "Saldo",
        "all" to "Alle",
        "today" to "Heute",
        "week" to "Woche",
        "month" to "Monat",
        "year" to "Jahr"
    )

    private val zh = mapOf(
        "home" to "首页",
        "history" to "历史",
        "analytics" to "分析",
        "settings" to "设置",
        "cashIn" to "收入",
        "cashOut" to "支出",
        "balance" to "余额",
        "all" to "全部",
        "today" to "今天",
        "week" to "本周",
        "month" to "本月",
        "year" to "本年",
        "recentRecords" to "最近记录",
        "noRecords" to "暂无交易记录"
    )

    private val ja = mapOf(
        "home" to "ホーム",
        "history" to "履歴",
        "analytics" to "分析",
        "settings" to "設定",
        "cashIn" to "収入",
        "cashOut" to "支出",
        "balance" to "残高",
        "all" to "すべて",
        "today" to "今日",
        "week" to "今週",
        "month" to "今月",
        "year" to "今年"
    )
}
