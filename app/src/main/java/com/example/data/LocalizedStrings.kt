package com.example.data

object LocalizedStrings {
    fun tr(lang: AppLanguage, en: String, hi: String): String =
        if (lang == AppLanguage.HI) hi else en

    fun trackLabel(track: MainTrack, lang: AppLanguage): String = when (track) {
        MainTrack.SCHOOL -> tr(lang, "School Study", "स्कूल अध्ययन")
        MainTrack.MP_BOARD -> tr(lang, "MP Board", "एमपी बोर्ड")
        MainTrack.GOVT -> tr(lang, "Govt Exams", "सरकारी परीक्षा")
    }

    fun trackSubtitle(track: MainTrack, lang: AppLanguage): String = when (track) {
        MainTrack.SCHOOL -> tr(lang, "Classes 9, 10, 11 & 12 Notes", "कक्षा 9, 10, 11 और 12 नोट्स")
        MainTrack.MP_BOARD -> tr(lang, "Blueprint, Models & PYQs", "ब्लूप्रिंट, मॉडल एवं पुराने पेपर")
        MainTrack.GOVT -> tr(lang, "SSC, Railway, Police, Patwari & Banking", "एसएससी, रेलवे, पुलिस, पटवारी एवं बैंकिंग")
    }

    fun govtExamLabel(cat: GovtExamCategory, lang: AppLanguage): String = when (cat) {
        GovtExamCategory.SSC -> tr(lang, "SSC", "एसएससी")
        GovtExamCategory.RAILWAY -> tr(lang, "Railway", "रेलवे")
        GovtExamCategory.POLICE -> tr(lang, "Police", "पुलिस")
        GovtExamCategory.PATWARI -> tr(lang, "Patwari", "पटवारी")
        GovtExamCategory.BANKING -> tr(lang, "Banking", "बैंकिंग")
    }

    fun quizFilterLabel(filter: QuizFilter, lang: AppLanguage): String = when (filter) {
        QuizFilter.MIXED -> tr(lang, "All Tracks", "सभी ट्रैक")
        QuizFilter.SCHOOL -> tr(lang, "School", "स्कूल")
        QuizFilter.MP_BOARD -> tr(lang, "MP Board", "एमपी बोर्ड")
        QuizFilter.SSC -> tr(lang, "SSC", "एसएससी")
        QuizFilter.RAILWAY -> tr(lang, "Railway", "रेलवे")
        QuizFilter.POLICE -> tr(lang, "Police", "पुलिस")
        QuizFilter.PATWARI -> tr(lang, "Patwari", "पटवारी")
        QuizFilter.BANKING -> tr(lang, "Banking", "बैंकिंग")
    }

    fun dayShort(dayIndex: Int, lang: AppLanguage): String = when (dayIndex) {
        0 -> tr(lang, "Mon", "सोम")
        1 -> tr(lang, "Tue", "मंगल")
        2 -> tr(lang, "Wed", "बुध")
        3 -> tr(lang, "Thu", "गुरु")
        4 -> tr(lang, "Fri", "शुक्र")
        5 -> tr(lang, "Sat", "शनि")
        else -> tr(lang, "Sun", "रवि")
    }

    fun dayFull(dayIndex: Int, lang: AppLanguage): String = when (dayIndex) {
        0 -> tr(lang, "Monday", "सोमवार")
        1 -> tr(lang, "Tuesday", "मंगलवार")
        2 -> tr(lang, "Wednesday", "बुधवार")
        3 -> tr(lang, "Thursday", "गुरुवार")
        4 -> tr(lang, "Friday", "शुक्रवार")
        5 -> tr(lang, "Saturday", "शनिवार")
        else -> tr(lang, "Sunday", "रविवार")
    }

    // Navigation labels
    fun navHome(lang: AppLanguage) = tr(lang, "Home", "होम")
    fun navStudy(lang: AppLanguage) = tr(lang, "Study", "अध्ययन")
    fun navAi(lang: AppLanguage) = tr(lang, "AI Solver", "AI गुरु")
    fun navQuiz(lang: AppLanguage) = tr(lang, "Quiz", "क्विज़")
    fun navProgress(lang: AppLanguage) = tr(lang, "Progress", "प्रगति")
}
