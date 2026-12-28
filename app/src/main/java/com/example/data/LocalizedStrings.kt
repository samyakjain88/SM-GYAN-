package com.example.data

object LocalizedStrings {
    fun tr(lang: AppLanguage, en: String, hi: String): String =
        if (lang == AppLanguage.HI) hi else en

    fun tri(lang: AppLanguage, en: String, hi: String, hinglish: String): String = when (lang) {
        AppLanguage.HI -> hi
        AppLanguage.HINGLISH -> hinglish
        AppLanguage.EN -> en
    }

    fun trackLabel(track: MainTrack, lang: AppLanguage): String = when (track) {
        MainTrack.SCHOOL -> tr(lang, "School Study", "स्कूल अध्ययन")
        MainTrack.MP_BOARD -> tr(lang, "MP Board", "एमपी बोर्ड")
        MainTrack.GOVT -> tr(lang, "Govt Exams", "सरकारी परीक्षा")
    }

    fun trackSubtitle(track: MainTrack, lang: AppLanguage): String = when (track) {
        MainTrack.SCHOOL -> tr(lang, "Classes 1–12 • MP Board, CBSE & State Boards", "कक्षा 1–12 • एमपी बोर्ड, CBSE व राज्य बोर्ड")
        MainTrack.MP_BOARD -> tr(lang, "Syllabus, Blueprint & Sample Papers", "सिलेबस, ब्लूप्रिंट व सैंपल पेपर")
        MainTrack.GOVT -> tr(lang, "UPSC, MPPSC, SSC, RRB, Banking, Police, Army, Patwari & Teaching", "UPSC, MPPSC, SSC, रेलवे, बैंकिंग, पुलिस, आर्मी, पटवारी व शिक्षण")
    }

    fun boardLabel(board: BoardType, lang: AppLanguage): String = when (board) {
        BoardType.MP_BOARD -> tr(lang, "MP Board", "एमपी बोर्ड")
        BoardType.CBSE -> tr(lang, "CBSE", "CBSE")
        BoardType.OTHER -> tr(lang, "Other State Board", "अन्य राज्य बोर्ड")
    }

    fun streamLabel(stream: StudyStream, lang: AppLanguage): String = when (stream) {
        StudyStream.GENERAL -> tr(lang, "General (1–10)", "सामान्य (1–10)")
        StudyStream.PCM -> tr(lang, "Science (PCM)", "विज्ञान (गणित)")
        StudyStream.PCB -> tr(lang, "Science (PCB)", "विज्ञान (जीव)")
        StudyStream.COMMERCE -> tr(lang, "Commerce", "वाणिज्य")
        StudyStream.ARTS -> tr(lang, "Arts / Humanities", "कला संकाय")
    }

    fun govtExamLabel(cat: GovtExamCategory, lang: AppLanguage): String = when (cat) {
        GovtExamCategory.UPSC -> tr(lang, "UPSC", "UPSC")
        GovtExamCategory.MPPSC -> tr(lang, "MPPSC", "एमपीपीएससी")
        GovtExamCategory.SSC -> tr(lang, "SSC", "एसएससी")
        GovtExamCategory.RAILWAY -> tr(lang, "Railway", "रेलवे")
        GovtExamCategory.BANKING -> tr(lang, "Banking", "बैंकिंग")
        GovtExamCategory.POLICE -> tr(lang, "Police", "पुलिस")
        GovtExamCategory.ARMY -> tr(lang, "Army / Agniveer", "आर्मी / अग्निवीर")
        GovtExamCategory.PATWARI -> tr(lang, "MP Patwari", "एमपी पटवारी")
        GovtExamCategory.MP_GROUP_2_4 -> tr(lang, "MP Group 2 & 4", "MP ग्रुप 2 व 4")
        GovtExamCategory.TEACHING -> tr(lang, "Teaching Exams", "शिक्षण परीक्षा")
        GovtExamCategory.OTHER -> tr(lang, "Other Exams", "अन्य परीक्षाएँ")
    }

    fun quizFilterLabel(filter: QuizFilter, lang: AppLanguage): String = when (filter) {
        QuizFilter.MIXED -> tr(lang, "All Tracks", "सभी ट्रैक")
        QuizFilter.SCHOOL -> tr(lang, "School", "स्कूल")
        QuizFilter.MP_BOARD -> tr(lang, "MP Board", "एमपी बोर्ड")
        QuizFilter.UPSC -> tr(lang, "UPSC", "UPSC")
        QuizFilter.MPPSC -> tr(lang, "MPPSC", "MPPSC")
        QuizFilter.SSC -> tr(lang, "SSC", "एसएससी")
        QuizFilter.RAILWAY -> tr(lang, "Railway", "रेलवे")
        QuizFilter.BANKING -> tr(lang, "Banking", "बैंकिंग")
        QuizFilter.POLICE -> tr(lang, "Police", "पुलिस")
        QuizFilter.ARMY -> tr(lang, "Army", "आर्मी")
        QuizFilter.PATWARI -> tr(lang, "Patwari", "पटवारी")
        QuizFilter.MP_GROUP_2_4 -> tr(lang, "Group 2 & 4", "ग्रुप 2 व 4")
        QuizFilter.TEACHING -> tr(lang, "Teaching", "शिक्षण")
        QuizFilter.OTHER -> tr(lang, "Other", "अन्य")
    }

    fun aiModeLabel(mode: AiLearningMode, lang: AppLanguage): String = when (mode) {
        AiLearningMode.TEACH_ME -> tr(lang, "Teach Me", "मुझे पढ़ाएँ")
        AiLearningMode.EXPLAIN_SIMPLY -> tr(lang, "Explain Simply", "सरल भाषा")
        AiLearningMode.STEP_BY_STEP -> tr(lang, "Solve Step by Step", "चरण-दर-चरण")
        AiLearningMode.WHITEBOARD -> tr(lang, "Whiteboard", "व्हाइटबोर्ड")
        AiLearningMode.SHORT_ANSWER -> tr(lang, "Short Answer", "संक्षिप्त उत्तर")
        AiLearningMode.DETAILED_ANSWER -> tr(lang, "Detailed", "विस्तृत उत्तर")
        AiLearningMode.EXAM_PREP -> tr(lang, "Exam Preparation", "परीक्षा तैयारी")
        AiLearningMode.PRACTICE_WITH_ME -> tr(lang, "Practice With Me", "मेरे साथ अभ्यास")
        AiLearningMode.QUICK_REVISION -> tr(lang, "Quick Revision", "त्वरित रिवीज़न")
        AiLearningMode.PRACTICE_HINTS -> tr(lang, "With Hints", "संकेत सहित")
        AiLearningMode.CHECK_UNDERSTANDING -> tr(lang, "Quiz Me", "समझ जाँचें")
        AiLearningMode.ENGLISH_COACH -> tr(lang, "English Coach", "इंग्लिश कोच")
    }

    fun learningLevelLabel(level: LearningLevel, lang: AppLanguage): String = when (level) {
        LearningLevel.AUTO -> tr(lang, "Auto", "ऑटो")
        LearningLevel.BEGINNER -> tr(lang, "Beginner", "आधारभूत")
        LearningLevel.STANDARD -> tr(lang, "Standard", "सामान्य")
        LearningLevel.EXAM_PRO -> tr(lang, "Exam Pro", "एग्ज़ाम प्रो")
    }

    fun photoModeLabel(mode: PhotoSolveMode, lang: AppLanguage): String = when (mode) {
        PhotoSolveMode.GENERAL -> tr(lang, "General / Handwritten", "सामान्य / हस्तलिखित")
        PhotoSolveMode.MATH_EQUATION -> tr(lang, "Math Equation", "गणित समीकरण")
        PhotoSolveMode.SCIENCE_DIAGRAM -> tr(lang, "Science Diagram", "विज्ञान चित्र")
    }

    fun aiNoteTypeLabel(type: AiNoteType, lang: AppLanguage): String = when (type) {
        AiNoteType.SHORT_NOTES -> tr(lang, "Short Notes", "संक्षिप्त नोट्स")
        AiNoteType.MEDIUM_NOTES -> tr(lang, "Medium Notes", "मध्यम नोट्स")
        AiNoteType.DETAILED_NOTES -> tr(lang, "Detailed Notes", "विस्तृत नोट्स")
        AiNoteType.CHAPTER_SUMMARY -> tr(lang, "Summary", "सारांश")
        AiNoteType.IMPORTANT_QA -> tr(lang, "Important Q&A", "महत्वपूर्ण प्रश्नोत्तर")
        AiNoteType.FORMULA_SHEET -> tr(lang, "Formula Sheet", "सूत्र शीट")
        AiNoteType.REVISION_SHEET -> tr(lang, "Revision Sheet", "रिवीज़न शीट")
        AiNoteType.PRACTICE_WORKSHEET -> tr(lang, "Worksheet", "वर्कशीट")
        AiNoteType.MIND_MAP -> tr(lang, "Mind Map", "माइंड मैप")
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

    // Navigation labels (5 compact bottom tabs + extra quick-access / 7-item tablet rail)
    fun navHome(lang: AppLanguage) = tr(lang, "Home", "होम")
    fun navLearn(lang: AppLanguage) = tr(lang, "Subjects", "विषय")
    fun navAi(lang: AppLanguage) = tr(lang, "AI Teacher", "AI गुरु")
    fun navDoubtSolver(lang: AppLanguage) = tr(lang, "Doubt Solver", "डाउट सॉल्वर")
    fun navTests(lang: AppLanguage) = tr(lang, "Tests", "टेस्ट")
    fun navProgress(lang: AppLanguage) = tr(lang, "My Progress", "मेरी प्रगति")
    fun navProfile(lang: AppLanguage) = tr(lang, "Profile", "प्रोफ़ाइल")
}
