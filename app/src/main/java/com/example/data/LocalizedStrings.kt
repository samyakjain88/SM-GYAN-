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
        MainTrack.SCHOOL -> tr(lang, "Classes 9–12 • MP Board & CBSE", "कक्षा 9–12 • एमपी बोर्ड व CBSE")
        MainTrack.MP_BOARD -> tr(lang, "Syllabus, Blueprint & Sample Papers", "सिलेबस, ब्लूप्रिंट व सैंपल पेपर")
        MainTrack.GOVT -> tr(lang, "SSC, RRB, Banking, Police, Patwari & MPPSC", "SSC, रेलवे, बैंकिंग, पुलिस, पटवारी व MPPSC")
    }

    fun boardLabel(board: BoardType, lang: AppLanguage): String = when (board) {
        BoardType.MP_BOARD -> tr(lang, "MP Board", "एमपी बोर्ड")
        BoardType.CBSE -> tr(lang, "CBSE", "CBSE")
    }

    fun streamLabel(stream: StudyStream, lang: AppLanguage): String = when (stream) {
        StudyStream.GENERAL -> tr(lang, "General (9–10)", "सामान्य (9–10)")
        StudyStream.PCM -> tr(lang, "Science (PCM)", "विज्ञान (गणित)")
        StudyStream.PCB -> tr(lang, "Science (PCB)", "विज्ञान (जीव)")
        StudyStream.COMMERCE -> tr(lang, "Commerce", "वाणिज्य")
        StudyStream.ARTS -> tr(lang, "Arts / Humanities", "कला संकाय")
    }

    fun govtExamLabel(cat: GovtExamCategory, lang: AppLanguage): String = when (cat) {
        GovtExamCategory.SSC -> tr(lang, "SSC", "एसएससी")
        GovtExamCategory.RAILWAY -> tr(lang, "Railway", "रेलवे")
        GovtExamCategory.POLICE -> tr(lang, "Police", "पुलिस")
        GovtExamCategory.PATWARI -> tr(lang, "MP Patwari", "एमपी पटवारी")
        GovtExamCategory.BANKING -> tr(lang, "Banking", "बैंकिंग")
        GovtExamCategory.MPPSC -> tr(lang, "MPPSC", "एमपीपीएससी")
        GovtExamCategory.OTHER -> tr(lang, "Other Exams", "अन्य परीक्षाएँ")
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
        QuizFilter.MPPSC -> tr(lang, "MPPSC", "MPPSC")
        QuizFilter.OTHER -> tr(lang, "Other", "अन्य")
    }

    fun aiModeLabel(mode: AiLearningMode, lang: AppLanguage): String = when (mode) {
        AiLearningMode.EXPLAIN_SIMPLY -> tr(lang, "Explain Simply", "सरल भाषा")
        AiLearningMode.STEP_BY_STEP -> tr(lang, "Step-by-Step", "चरण-दर-चरण")
        AiLearningMode.SHORT_ANSWER -> tr(lang, "Short Answer", "संक्षिप्त उत्तर")
        AiLearningMode.DETAILED_ANSWER -> tr(lang, "Detailed", "विस्तृत उत्तर")
        AiLearningMode.EXAM_PREP -> tr(lang, "Exam Prep", "परीक्षा तैयारी")
        AiLearningMode.PRACTICE_HINTS -> tr(lang, "With Hints", "संकेत सहित")
    }

    fun aiNoteTypeLabel(type: AiNoteType, lang: AppLanguage): String = when (type) {
        AiNoteType.SHORT_NOTES -> tr(lang, "Short Notes", "संक्षिप्त नोट्स")
        AiNoteType.MEDIUM_NOTES -> tr(lang, "Medium Notes", "मध्यम नोट्स")
        AiNoteType.DETAILED_NOTES -> tr(lang, "Detailed Notes", "विस्तृत नोट्स")
        AiNoteType.IMPORTANT_QA -> tr(lang, "Important Q&A", "महत्वपूर्ण प्रश्नोत्तर")
        AiNoteType.FORMULA_SHEET -> tr(lang, "Formula Sheet", "सूत्र शीट")
        AiNoteType.REVISION_SHEET -> tr(lang, "Revision Sheet", "रिवीज़न शीट")
        AiNoteType.FLASHCARDS -> tr(lang, "Flashcards", "फ़्लैशकार्ड")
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

    // Updated Bottom Navigation labels matching spec: Home, Learn, AI Teacher, Tests, Profile
    fun navHome(lang: AppLanguage) = tr(lang, "Home", "होम")
    fun navLearn(lang: AppLanguage) = tr(lang, "Learn", "सीखें")
    fun navAi(lang: AppLanguage) = tr(lang, "AI Teacher", "AI गुरु")
    fun navTests(lang: AppLanguage) = tr(lang, "Tests", "टेस्ट")
    fun navProfile(lang: AppLanguage) = tr(lang, "Profile", "प्रोफ़ाइल")
}
