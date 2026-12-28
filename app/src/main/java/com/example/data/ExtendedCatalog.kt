package com.example.data

/**
 * Extended clearly-labelled SAMPLE practice content for Commerce, CBSE,
 * MPPSC, and Other Government Exams, complementing EducationalCatalog
 * and Class10Catalog without modifying existing record IDs.
 */
object ExtendedCatalog {

    val extraChapters: List<ChapterNote> = listOf(
        ChapterNote(
            id = "sch_11_com_1",
            track = MainTrack.SCHOOL,
            classLevel = 11,
            govtCategory = null,
            subject = BiText("Accountancy", "लेखाशास्त्र"),
            chapterNumber = 1,
            title = BiText("Double-Entry & Accounting Equation (Sample)", "दोहरा लेखा एवं लेखांकन समीकरण (सैंपल)"),
            summary = BiText(
                "Understand assets, liabilities, capital, golden rules of accounting, and the fundamental equation Assets = Liabilities + Capital.",
                "परिसंपत्ति, दायित्व, पूंजी, लेखांकन के सुनहरे नियम और मूल समीकरण (Assets = Liabilities + Capital) को समझें।"
            ),
            keyPoints = listOf(
                BiText("Every transaction affects at least two accounts equally (Debit = Credit).", "प्रत्येक लेन-देन कम से कम दो खातों को समान रूप से प्रभावित करता है।"),
                BiText("Real Account: Debit what comes in, Credit what goes out.", "वास्तविक खाता: जो आए उसे डेबिट, जो जाए उसे क्रेडिट करें।")
            ),
            formulas = listOf(
                BiText("Assets = Liabilities + Capital", "संपत्ति = दायित्व + पूंजी"),
                BiText("Profit = Revenue - Expenses", "लाभ = आय - व्यय")
            ),
            examTip = BiText("Check that both sides of the accounting equation balance after every transaction.", "हर लेन-देन के बाद लेखांकन समीकरण के दोनों पक्षों का संतुलन जाँचें।"),
            estimatedMinutes = 25,
            isSampleContent = true,
            supportedBoards = listOf(BoardType.MP_BOARD, BoardType.CBSE),
            stream = StudyStream.COMMERCE
        ),
        ChapterNote(
            id = "sch_12_com_1",
            track = MainTrack.SCHOOL,
            classLevel = 12,
            govtCategory = null,
            subject = BiText("Business Studies", "व्यवसाय अध्ययन"),
            chapterNumber = 1,
            title = BiText("Principles of Management — Fayol & Taylor (Sample)", "प्रबंध के सिद्धांत — फेयोल एवं टेलर (सैंपल)"),
            summary = BiText(
                "Key overview of Henri Fayol's 14 management principles and F.W. Taylor's scientific management techniques for Class 12 board prep.",
                "कक्षा 12 बोर्ड तैयारी हेतु हेनरी फेयोल के 14 प्रबंध सिद्धांत और टेलर के वैज्ञानिक प्रबंध की संक्षिप्त समझ।"
            ),
            keyPoints = listOf(
                BiText("Unity of Command: One employee should receive orders from one boss only.", "आदेश की एकता: एक कर्मचारी को केवल एक ही अधिकारी से आदेश मिलना चाहिए।"),
                BiText("Division of Work increases specialization and efficiency.", "कार्य विभाजन से विशेषज्ञता और दक्षता बढ़ती है।")
            ),
            formulas = listOf(
                BiText("Fayol: 14 General Principles | Taylor: Scientific Method", "फेयोल: 14 सामान्य सिद्धांत | टेलर: वैज्ञानिक प्रबंध")
            ),
            examTip = BiText("Always write real-life business examples when answering 4-mark case-based questions.", "केस स्टडी प्रश्नों में व्यावहारिक उदाहरण ज़रूर लिखें।"),
            estimatedMinutes = 24,
            isSampleContent = true,
            supportedBoards = listOf(BoardType.MP_BOARD, BoardType.CBSE),
            stream = StudyStream.COMMERCE
        ),
        ChapterNote(
            id = "gov_mppsc_1",
            track = MainTrack.GOVT,
            classLevel = null,
            govtCategory = GovtExamCategory.MPPSC,
            subject = BiText("MP GK & Polity", "म.प्र. सामान्य ज्ञान व राजव्यवस्था"),
            chapterNumber = 1,
            title = BiText("Madhya Pradesh Formation & Constitutional Basics (Sample)", "म.प्र. गठन एवं संविधान मूल तथ्य (सैंपल)"),
            summary = BiText(
                "High-yield revision notes covering MP's reorganization (1 Nov 1956), rivers, biosphere reserves, and core Indian Constitution articles.",
                "म.प्र. पुनर्गठन (1 नवंबर 1956), प्रमुख नदियाँ, जैवमंडल आरक्षित क्षेत्र और भारतीय संविधान के मुख्य अनुच्छेदों का त्वरित रिवीज़न।"
            ),
            keyPoints = listOf(
                BiText("Madhya Pradesh was formed on 1 November 1956; Chhattisgarh separated on 1 November 2000.", "म.प्र. का गठन 1 नवंबर 1956 को हुआ तथा 1 नवंबर 2000 को छत्तीसगढ़ अलग हुआ।"),
                BiText("Narmada is the longest river flowing through Madhya Pradesh (~1077 km in MP).", "नर्मदा मध्य प्रदेश में बहने वाली सबसे लंबी नदी है।")
            ),
            formulas = listOf(
                BiText("Art. 14–18: Equality | Art. 19–22: Freedom | Art. 32: Remedies", "अनु. 14–18: समानता | अनु. 19–22: स्वतंत्रता | अनु. 32: उपचार")
            ),
            examTip = BiText("Verify latest district count and current schemes from official MP Govt portals before exams.", "परीक्षा से पहले नवीनतम जिलों और योजनाओं की आधिकारिक पुष्टि करें।"),
            estimatedMinutes = 28,
            isSampleContent = true
        ),
        ChapterNote(
            id = "gov_other_comp_1",
            track = MainTrack.GOVT,
            classLevel = null,
            govtCategory = GovtExamCategory.OTHER,
            subject = BiText("Computer Knowledge", "कंप्यूटर ज्ञान"),
            chapterNumber = 1,
            title = BiText("Computer Fundamentals & MS Office Shortcuts (Sample)", "कंप्यूटर मूल बातें व MS Office शॉर्टकट (सैंपल)"),
            summary = BiText(
                "Essential concepts for Patwari, CPCT, SSC, and state exams: memory hierarchy, CPU parts, OS basics, and networking terms.",
                "पटवारी, CPCT, SSC व अन्य राज्य परीक्षाओं हेतु मेमोरी, CPU, ऑपरेटिंग सिस्टम और नेटवर्किंग की प्रमुख बातें।"
            ),
            keyPoints = listOf(
                BiText("RAM is volatile primary memory; ROM is non-volatile memory storing boot instructions.", "RAM अस्थायी (वोलेटाइल) और ROM स्थायी (नॉन-वोलेटाइल) मेमोरी है।"),
                BiText("1 Byte = 8 Bits; 1 KB = 1024 Bytes.", "1 बाइट = 8 बिट; 1 KB = 1024 बाइट।")
            ),
            formulas = listOf(
                BiText("Ctrl+C Copy | Ctrl+V Paste | Ctrl+Z Undo | Ctrl+S Save", "Ctrl+C कॉपी | Ctrl+V पेस्ट | Ctrl+Z पूर्ववत | Ctrl+S सहेजें")
            ),
            examTip = BiText("Revise OSI layers, Excel formulas (SUM, AVERAGE, IF), and file extensions regularly.", "OSI लेयर, Excel सूत्र और फ़ाइल एक्सटेंशन नियमित दोहराएँ।"),
            estimatedMinutes = 20,
            isSampleContent = true
        )
    )

    val extraGovtOverviews: List<GovtExamOverview> = listOf(
        GovtExamOverview(
            category = GovtExamCategory.MPPSC,
            title = BiText("MPPSC State Services", "एमपीपीएससी राज्य सेवा"),
            subtitle = BiText("Sample Guide • Prelims, Mains & Interview", "सैंपल गाइड • प्रारंभिक, मुख्य एवं साक्षात्कार"),
            stages = BiText("Prelims (GS + CSAT) → Mains → Interview", "प्रारंभिक (GS + CSAT) → मुख्य → साक्षात्कार"),
            syllabusTopics = listOf(
                BiText("History, Culture & Geography of MP", "म.प्र. का इतिहास, संस्कृति एवं भूगोल"),
                BiText("Indian Polity, Economy & Science", "भारतीय राजव्यवस्था, अर्थव्यवस्था एवं विज्ञान"),
                BiText("Current Events & ICT / Computer", "समसामयिकी एवं सूचना प्रौद्योगिकी")
            ),
            eligibilityNote = BiText(
                "Generally graduate degree; confirm exact age limit & dates from official mppsc.mp.gov.in notification.",
                "सामान्यतः स्नातक उपाधि; सटीक आयु सीमा व तिथियाँ mppsc.mp.gov.in की आधिकारिक अधिसूचना से जाँचें।"
            ),
            lastUpdatedLabel = "Sample Reference • Check Official Notification"
        ),
        GovtExamOverview(
            category = GovtExamCategory.OTHER,
            title = BiText("Other Govt & State Exams", "अन्य सरकारी व राज्य परीक्षाएँ"),
            subtitle = BiText("Sample Guide • CPCT, TET, Forest Guard & More", "सैंपल गाइड • CPCT, TET, वन रक्षक एवं अन्य"),
            stages = BiText("Written CBT / Skill Test (varies by exam)", "लिखित CBT / कौशल परीक्षा (परीक्षा अनुसार भिन्न)"),
            syllabusTopics = listOf(
                BiText("General Hindi & English Grammar", "सामान्य हिंदी एवं अंग्रेज़ी व्याकरण"),
                BiText("Basic Computer & Typing Awareness", "मूलभूत कंप्यूटर ज्ञान"),
                BiText("Quantitative Aptitude & Reasoning", "गणितीय योग्यता एवं तर्कशक्ति")
            ),
            eligibilityNote = BiText(
                "Eligibility varies by post and department. Always verify official board notices before applying.",
                "योग्यता पद व विभाग के अनुसार अलग होती है। आवेदन से पहले आधिकारिक सूचना अवश्य जाँचें।"
            ),
            lastUpdatedLabel = "Sample Reference • Verify Official Sources"
        )
    )

    val extraQuizzes: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q_ext_mppsc_1",
            track = MainTrack.GOVT,
            filter = QuizFilter.MPPSC,
            subject = BiText("MP GK", "म.प्र. सामान्य ज्ञान"),
            prompt = BiText(
                "On which date was Madhya Pradesh formed as a reorganized state?",
                "मध्य प्रदेश राज्य का पुनर्गठन किस तिथि को हुआ था?"
            ),
            options = listOf(
                BiText("15 August 1947", "15 अगस्त 1947"),
                BiText("1 November 1956", "1 नवंबर 1956"),
                BiText("26 January 1950", "26 जनवरी 1950"),
                BiText("1 November 2000", "1 नवंबर 2000")
            ),
            correctIndex = 1,
            explanation = BiText(
                "Madhya Pradesh was formed on 1 November 1956 under the States Reorganisation Act.",
                "राज्य पुनर्गठन अधिनियम के अंतर्गत मध्य प्रदेश का गठन 1 नवंबर 1956 को हुआ था।"
            )
        ),
        QuizQuestion(
            id = "q_ext_mppsc_2",
            track = MainTrack.GOVT,
            filter = QuizFilter.MPPSC,
            subject = BiText("Polity", "राजव्यवस्था"),
            prompt = BiText(
                "Which Article of the Indian Constitution is known as the Right to Constitutional Remedies?",
                "भारतीय संविधान का कौन सा अनुच्छेद संवैधानिक उपचारों के अधिकार से संबंधित है?"
            ),
            options = listOf(
                BiText("Article 14", "अनुच्छेद 14"),
                BiText("Article 19", "अनुच्छेद 19"),
                BiText("Article 21", "अनुच्छेद 21"),
                BiText("Article 32", "अनुच्छेद 32")
            ),
            correctIndex = 3,
            explanation = BiText(
                "Article 32 empowers citizens to approach the Supreme Court to enforce fundamental rights.",
                "अनुच्छेद 32 नागरिकों को मौलिक अधिकारों की रक्षा हेतु सर्वोच्च न्यायालय जाने का अधिकार देता है।"
            )
        ),
        QuizQuestion(
            id = "q_ext_other_1",
            track = MainTrack.GOVT,
            filter = QuizFilter.OTHER,
            subject = BiText("Computer", "कंप्यूटर"),
            prompt = BiText(
                "Which of the following is a volatile (temporary) memory?",
                "निम्नलिखित में से कौन सी अस्थायी (वोलेटाइल) मेमोरी है?"
            ),
            options = listOf(
                BiText("ROM", "ROM"),
                BiText("Hard Disk", "हार्ड डिस्क"),
                BiText("RAM", "RAM"),
                BiText("SSD", "SSD")
            ),
            correctIndex = 2,
            explanation = BiText(
                "RAM loses its stored data when power is switched off, making it volatile memory.",
                "बिजली बंद होने पर RAM का डेटा समाप्त हो जाता है, इसलिए यह अस्थायी मेमोरी है।"
            )
        ),
        QuizQuestion(
            id = "q_ext_other_2",
            track = MainTrack.GOVT,
            filter = QuizFilter.OTHER,
            subject = BiText("Computer", "कंप्यूटर"),
            prompt = BiText(
                "How many bits equal 1 Byte?",
                "1 बाइट में कितने बिट होते हैं?"
            ),
            options = listOf(
                BiText("4 bits", "4 बिट"),
                BiText("8 bits", "8 बिट"),
                BiText("16 bits", "16 बिट"),
                BiText("1024 bits", "1024 बिट")
            ),
            correctIndex = 1,
            explanation = BiText(
                "1 Byte consists of 8 binary digits (bits).",
                "1 बाइट 8 बाइनरी अंकों (बिट्स) के बराबर होता है।"
            )
        ),
        QuizQuestion(
            id = "q_ext_com_1",
            track = MainTrack.SCHOOL,
            filter = QuizFilter.SCHOOL,
            subject = BiText("Accountancy", "लेखाशास्त्र"),
            prompt = BiText(
                "According to the fundamental accounting equation, Assets are equal to:",
                "मूल लेखांकन समीकरण के अनुसार संपत्ति किसके बराबर होती है?"
            ),
            options = listOf(
                BiText("Liabilities - Capital", "दायित्व - पूंजी"),
                BiText("Liabilities + Capital", "दायित्व + पूंजी"),
                BiText("Revenue + Expenses", "आय + व्यय"),
                BiText("Capital - Drawings", "पूंजी - आहरण")
            ),
            correctIndex = 1,
            explanation = BiText(
                "Total Assets always equal Liabilities plus Owner's Equity (Capital).",
                "कुल संपत्ति हमेशा दायित्व और पूंजी के योग के बराबर होती है।"
            )
        )
    )

    val allChaptersCombined: List<ChapterNote> by lazy {
        Classes1To5AndExamsCatalog.classes1To5Chapters +
            Classes6To8Catalog.starterChapters +
            EducationalCatalog.chapters +
            extraChapters +
            Classes1To5AndExamsCatalog.extraExamChapters
    }

    val allGovtOverviewsCombined: List<GovtExamOverview> by lazy {
        EducationalCatalog.govtExamOverviews + extraGovtOverviews + Classes1To5AndExamsCatalog.extraExamOverviews
    }

    val allQuizzesCombined: List<QuizQuestion> by lazy {
        EducationalCatalog.quizQuestions + extraQuizzes + Classes1To5AndExamsCatalog.extraQuizzes
    }
}
