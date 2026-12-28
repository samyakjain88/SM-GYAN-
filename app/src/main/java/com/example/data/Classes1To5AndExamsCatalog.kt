package com.example.data

/**
 * Structured bilingual foundational catalog for Classes 1–5 (MP Board, CBSE & State Boards)
 * and the 4 added Government Exam hubs (UPSC, Army/Agniveer, MP Group 2 & 4, Teaching Exams).
 * All entries are clearly marked as sample/reference guides — always verify official notices.
 */
object Classes1To5AndExamsCatalog {

    private val allBoards = listOf(BoardType.MP_BOARD, BoardType.CBSE, BoardType.OTHER)

    val classes1To5Chapters: List<ChapterNote> = listOf(
        ChapterNote(
            id = "sch_1_math_1",
            track = MainTrack.SCHOOL,
            classLevel = 1,
            govtCategory = null,
            subject = BiText("Mathematics", "गणित"),
            chapterNumber = 1,
            title = BiText("Numbers 1 to 100 & Counting", "1 से 100 तक संख्याएँ व गिनती"),
            summary = BiText(
                "Learn counting forward and backward, number names, and comparing bigger/smaller numbers.",
                "आगे-पीछे की गिनती, संख्या नाम और बड़ी-छोटी संख्या की तुलना सीखें।"
            ),
            keyPoints = listOf(
                BiText("10 ones make 1 ten; 10 tens make 1 hundred.", "10 इकाई मिलकर 1 दहाई और 10 दहाई मिलकर 1 सैकड़ा बनती है।"),
                BiText("Use + to add groups together and - to take away.", "जोड़ने के लिए + और घटाने के लिए - चिह्न का प्रयोग करते हैं।")
            ),
            formulas = listOf(BiText("10 = 1 Ten | 100 = 10 Tens", "10 = 1 दहाई | 100 = 10 दहाई")),
            examTip = BiText("Practice counting objects around the house aloud daily.", "रोज़ घर की वस्तुओं को गिनकर अभ्यास करें।"),
            estimatedMinutes = 12,
            supportedBoards = allBoards
        ),
        ChapterNote(
            id = "sch_1_hi_1",
            track = MainTrack.SCHOOL,
            classLevel = 1,
            govtCategory = null,
            subject = BiText("Hindi", "हिंदी"),
            chapterNumber = 1,
            title = BiText("Swar & Vyanjan (Varnamala)", "स्वर एवं व्यंजन (वर्णमाला)"),
            summary = BiText(
                "Recognize Hindi vowels (अ–अः), consonants (क–ह), and simple two-letter words.",
                "हिंदी वर्णमाला के स्वर (अ–अः), व्यंजन (क–ह) और सरल दो-अक्षर शब्द सीखें।"
            ),
            keyPoints = listOf(
                BiText("Vowels (Swar) give matra sounds to consonants.", "स्वर की सहायता से व्यंजनों की मात्राएँ बनती हैं।"),
                BiText("Join simple letters to read words like कमल, घर, फल.", "सरल अक्षर जोड़कर कमल, घर, फल जैसे शब्द पढ़ें।")
            ),
            formulas = listOf(BiText("अ आ इ ई उ ऊ ऋ ए ऐ ओ औ अं अः", "अ आ इ ई उ ऊ ऋ ए ऐ ओ औ अं अः")),
            examTip = BiText("Say each sound clearly while writing in your notebook.", "कॉपी में लिखते समय प्रत्येक वर्ण को बोलकर पढ़ें।"),
            estimatedMinutes = 12,
            supportedBoards = allBoards
        ),
        ChapterNote(
            id = "sch_2_math_1",
            track = MainTrack.SCHOOL,
            classLevel = 2,
            govtCategory = null,
            subject = BiText("Mathematics", "गणित"),
            chapterNumber = 1,
            title = BiText("Addition, Subtraction & Shapes", "जोड़, घटाव व आकार"),
            summary = BiText(
                "Solve 2-digit addition/subtraction with regrouping and spot circles, triangles, squares, and rectangles.",
                "दो अंकों के जोड़-घटाव और वृत्त, त्रिभुज, वर्ग व आयत की पहचान सीखें।"
            ),
            keyPoints = listOf(
                BiText("A triangle has 3 sides; a square has 4 equal sides.", "त्रिभुज की 3 भुजाएँ और वर्ग की 4 समान भुजाएँ होती हैं।"),
                BiText("Always add ones column first, then tens.", "जोड़ते समय पहले इकाई और फिर दहाई जोड़ें।")
            ),
            formulas = listOf(BiText("Sum = Part 1 + Part 2 | Difference = Big - Small", "योग = भाग 1 + भाग 2")),
            examTip = BiText("Check your subtraction answer by adding back the smaller number.", "छोटी संख्या जोड़कर घटाव का उत्तर जाँचें।"),
            estimatedMinutes = 15,
            supportedBoards = allBoards
        ),
        ChapterNote(
            id = "sch_2_en_1",
            track = MainTrack.SCHOOL,
            classLevel = 2,
            govtCategory = null,
            subject = BiText("English", "अंग्रेज़ी"),
            chapterNumber = 1,
            title = BiText("Naming Words & Action Words", "संज्ञा (Nouns) व क्रिया (Verbs)"),
            summary = BiText(
                "Build early English grammar by identifying people, places, animals, things, and everyday actions.",
                "व्यक्ति, स्थान, जानवर, वस्तु (Naming words) और रोज़मर्रा की क्रियाओं को पहचानें।"
            ),
            keyPoints = listOf(
                BiText("Nouns name a person, place, animal, or thing.", "Noun किसी व्यक्ति, स्थान या वस्तु का नाम है।"),
                BiText("Verbs show actions like run, read, write, play.", "Verb कार्य दर्शाता है जैसे पढ़ना, लिखना, खेलना।")
            ),
            formulas = listOf(BiText("Sentence = Naming Word + Action Word", "वाक्य = कर्ता + क्रिया")),
            examTip = BiText("Start every sentence with a capital letter and end with a full stop.", "हर वाक्य बड़े अक्षर से शुरू करें और पूर्ण विराम लगाएँ।"),
            estimatedMinutes = 14,
            supportedBoards = allBoards
        ),
        ChapterNote(
            id = "sch_3_evs_1",
            track = MainTrack.SCHOOL,
            classLevel = 3,
            govtCategory = null,
            subject = BiText("EVS", "पर्यावरण अध्ययन"),
            chapterNumber = 1,
            title = BiText("Plants, Animals & Water Around Us", "पौधे, जीव एवं जल संरक्षण"),
            summary = BiText(
                "Explore plant parts, clean drinking water habits, and how animals help our environment.",
                "पौधों के भाग, स्वच्छ जल के नियम और पर्यावरण में जीवों की भूमिका समझें।"
            ),
            keyPoints = listOf(
                BiText("Roots absorb water and minerals; leaves make food in sunlight.", "जड़ें पानी सोखती हैं और पत्तियाँ धूप में भोजन बनाती हैं।"),
                BiText("Always cover drinking water and save every drop.", "पीने का पानी ढककर रखें और पानी बचाएँ।")
            ),
            formulas = listOf(BiText("Roots → Stem → Leaves → Flowers → Fruits", "जड़ → तना → पत्ती → फूल → फल")),
            examTip = BiText("Draw a neat labelled plant diagram for full marks.", "पूरे अंकों के लिए पौधे का साफ नामांकित चित्र बनाएँ।"),
            estimatedMinutes = 15,
            supportedBoards = allBoards
        ),
        ChapterNote(
            id = "sch_4_math_1",
            track = MainTrack.SCHOOL,
            classLevel = 4,
            govtCategory = null,
            subject = BiText("Mathematics", "गणित"),
            chapterNumber = 1,
            title = BiText("Multiplication Tables, Division & Fractions", "पहाड़े, भाग एवं भिन्न"),
            summary = BiText(
                "Master equal sharing, multiplication facts up to 20, and simple fractions like half (1/2) and quarter (1/4).",
                "बराबर बाँटना (भाग), 20 तक पहाड़े और सरल भिन्न (1/2, 1/4) सीखें।"
            ),
            keyPoints = listOf(
                BiText("Multiplication is repeated addition (4 × 3 = 4 + 4 + 4).", "गुणा बार-बार जोड़ने का सरल रूप है।"),
                BiText("In a fraction a/b, a is numerator and b is denominator.", "भिन्न a/b में a अंश और b हर होता है।")
            ),
            formulas = listOf(BiText("Dividend = Divisor × Quotient + Remainder", "भाज्य = भाजक × भागफल + शेषफल")),
            examTip = BiText("Check every division sum using Divisor × Quotient + Remainder.", "भागफल की जाँच सूत्र से अवश्य करें।"),
            estimatedMinutes = 18,
            supportedBoards = allBoards
        ),
        ChapterNote(
            id = "sch_5_sci_1",
            track = MainTrack.SCHOOL,
            classLevel = 5,
            govtCategory = null,
            subject = BiText("EVS", "पर्यावरण अध्ययन"),
            chapterNumber = 1,
            title = BiText("Food, Digestion & Balanced Diet", "भोजन, पाचन व संतुलित आहार"),
            summary = BiText(
                "Understand carbohydrates, proteins, fats, vitamins, minerals, and why hygiene keeps us healthy.",
                "कार्बोहाइड्रेट, प्रोटीन, वसा, विटामिन, खनिज और स्वच्छता के महत्व को जानें।"
            ),
            keyPoints = listOf(
                BiText("Proteins help body growth; carbohydrates give instant energy.", "प्रोटीन शरीर की वृद्धि और कार्बोहाइड्रेट ऊर्जा देते हैं।"),
                BiText("Vitamins and minerals protect us from diseases.", "विटामिन और खनिज रोगों से रक्षा करते हैं।")
            ),
            formulas = listOf(BiText("Balanced Diet = Carbs + Protein + Fat + Vitamins + Water", "संतुलित आहार = पोषक तत्व + जल")),
            examTip = BiText("Give two food examples for each nutrient group.", "प्रत्येक पोषक तत्व के दो-दो उदाहरण याद रखें।"),
            estimatedMinutes = 18,
            supportedBoards = allBoards
        ),
        ChapterNote(
            id = "sch_5_math_1",
            track = MainTrack.SCHOOL,
            classLevel = 5,
            govtCategory = null,
            subject = BiText("Mathematics", "गणित"),
            chapterNumber = 1,
            title = BiText("Perimeter, Area & Decimals", "परिमाप, क्षेत्रफल व दशमलव"),
            summary = BiText(
                "Calculate boundary length (perimeter), surface space (area), and place value of decimals.",
                "परिमाप, क्षेत्रफल और दशमलव स्थानीय मान के सवाल हल करें।"
            ),
            keyPoints = listOf(
                BiText("Perimeter is the total length around a closed shape.", "परिमाप किसी बंद आकृति की कुल सीमा की लंबाई है।"),
                BiText("Area is measured in square units (cm², m²).", "क्षेत्रफल हमेशा वर्ग इकाई में मापा जाता है।")
            ),
            formulas = listOf(
                BiText("Rectangle Perimeter = 2 × (L + B)", "आयत परिमाप = 2 × (लंबाई + चौड़ाई)"),
                BiText("Rectangle Area = L × B", "आयत क्षेत्रफल = लंबाई × चौड़ाई")
            ),
            examTip = BiText("Never forget to write cm or cm² next to your final answer.", "उत्तर के साथ इकाई (cm या cm²) लिखना न भूलें।"),
            estimatedMinutes = 20,
            supportedBoards = allBoards
        )
    )

    val extraExamChapters: List<ChapterNote> = listOf(
        ChapterNote(
            id = "gov_upsc_1",
            track = MainTrack.GOVT,
            classLevel = null,
            govtCategory = GovtExamCategory.UPSC,
            subject = BiText("Polity & Economy", "राजव्यवस्था व अर्थव्यवस्था"),
            chapterNumber = 1,
            title = BiText("Indian Constitution Preamble & Federal Structure", "संविधान की प्रस्तावना एवं संघीय ढाँचा"),
            summary = BiText(
                "Core UPSC Prelims/Mains foundation covering Sovereign, Socialist, Secular, Democratic Republic, Fundamental Rights, and DPSPs.",
                "संप्रभु, समाजवादी, पंथनिरपेक्ष, लोकतांत्रिक गणराज्य, मौलिक अधिकार और नीति निदेशक तत्वों का विश्लेषणात्मक सार।"
            ),
            keyPoints = listOf(
                BiText("42nd Amendment (1976) added Socialist, Secular, and Integrity to the Preamble.", "42वें संशोधन (1976) से प्रस्तावना में समाजवादी, पंथनिरपेक्ष व अखंडता जोड़े गए।"),
                BiText("Basic Structure doctrine was established in Kesavananda Bharati (1973).", "केशवानंद भारती वाद (1973) में मूल ढाँचे का सिद्धांत प्रतिपादित हुआ।")
            ),
            formulas = listOf(BiText("Prelims: GS (+2 / -0.66) | CSAT Qualifying 33%", "प्रीलिम्स: GS (1/3 नेगेटिव) | CSAT 33% अर्हक")),
            examTip = BiText("Link current Supreme Court judgements with static Constitutional Articles.", "समसामयिक निर्णयों को संविधान के अनुच्छेदों से जोड़कर पढ़ें।"),
            estimatedMinutes = 35
        ),
        ChapterNote(
            id = "gov_army_1",
            track = MainTrack.GOVT,
            classLevel = null,
            govtCategory = GovtExamCategory.ARMY,
            subject = BiText("General Knowledge & Science", "सामान्य ज्ञान व विज्ञान"),
            chapterNumber = 1,
            title = BiText("Indian Armed Forces, Units & Core Physics", "भारतीय सशस्त्र बल एवं सामान्य विज्ञान"),
            summary = BiText(
                "High-frequency Agniveer / Army CEE revision: military commands, SI units, human body systems, and basic arithmetic.",
                "अग्निवीर / आर्मी CEE हेतु रक्षा तथ्य, SI मात्रक, मानव शरीर प्रणाली और आधारभूत गणित।"
            ),
            keyPoints = listOf(
                BiText("Army Day is observed on 15 January; Navy Day on 4 December; Air Force Day on 8 October.", "थल सेना दिवस 15 जनवरी, नौसेना 4 दिसंबर, वायु सेना 8 अक्टूबर।"),
                BiText("SI Unit of Force is Newton (N); Work/Energy is Joule (J); Power is Watt (W).", "बल का SI मात्रक न्यूटन, कार्य का जूल और शक्ति का वाट है।")
            ),
            formulas = listOf(BiText("Speed = Distance / Time | Force = Mass × Acceleration", "चाल = दूरी / समय | बल = द्रव्यमान × त्वरण")),
            examTip = BiText("Practice 15-minute timed drills to balance speed with negative-marking accuracy.", "नेगेटिव मार्किंग से बचने हेतु तेज़ और सटीक अभ्यास करें।"),
            estimatedMinutes = 22
        ),
        ChapterNote(
            id = "gov_mpgrp_1",
            track = MainTrack.GOVT,
            classLevel = null,
            govtCategory = GovtExamCategory.MP_GROUP_2_4,
            subject = BiText("General Hindi & Computer", "सामान्य हिंदी व कंप्यूटर"),
            chapterNumber = 1,
            title = BiText("Sandhi, Samas & Office Productivity Basics", "संधि, समास व कंप्यूटर मूल बातें"),
            summary = BiText(
                "Key scoring areas for MPESB Group 2 (Sub Group 4) and Group 4: Hindi grammar rules, English basics, MS Excel, and MP GK.",
                "MP ग्रुप 2 एवं ग्रुप 4 के लिए हिंदी व्याकरण, अंग्रेज़ी, MS Excel और म.प्र. सामान्य ज्ञान का उच्च-स्कोरिंग रिवीज़न।"
            ),
            keyPoints = listOf(
                BiText("Swar Sandhi combines two vowels; Vyanjan involves consonants.", "स्वर संधि में दो स्वरों का मेल होता है।"),
                BiText("In Excel, formulas always begin with '=' such as =SUM(A1:A5).", "Excel में हर सूत्र '=' चिह्न से शुरू होता है।")
            ),
            formulas = listOf(BiText("Exam Pattern: 100/200 Marks • No Negative Marking (Verify Notice)", "पेपर पैटर्न: आधिकारिक सूचना अवश्य जाँचें")),
            examTip = BiText("Revise Hindi idioms (मुहावरे) and computer shortcut keys daily.", "हिंदी मुहावरे व कंप्यूटर शॉर्टकट रोज़ दोहराएँ।"),
            estimatedMinutes = 24
        ),
        ChapterNote(
            id = "gov_teach_1",
            track = MainTrack.GOVT,
            classLevel = null,
            govtCategory = GovtExamCategory.TEACHING,
            subject = BiText("Child Development & Pedagogy", "बाल विकास व शिक्षाशास्त्र"),
            chapterNumber = 1,
            title = BiText("Piaget, Vygotsky & Inclusive Education", "पियाजे, वायगोत्स्की एवं समावेशी शिक्षा"),
            summary = BiText(
                "Essential pedagogy theories for CTET, MPTET Varg 1/2/3, UPTET, and KVS/NVS exams.",
                "CTET, MPTET वर्ग 1/2/3 एवं अन्य शिक्षक पात्रता परीक्षाओं हेतु प्रमुख बाल विकास सिद्धांत।"
            ),
            keyPoints = listOf(
                BiText("Piaget's 4 stages: Sensorimotor, Pre-operational, Concrete, Formal operational.", "पियाजे के 4 चरण: संवेदी-गामक, पूर्व-संक्रियात्मक, मूर्त, औपचारिक।"),
                BiText("Vygotsky introduced ZPD (Zone of Proximal Development) and Scaffolding.", "वायगोत्स्की ने समीपस्थ विकास क्षेत्र (ZPD) और पाड़ (Scaffolding) दिया।")
            ),
            formulas = listOf(BiText("Inclusive Classroom = Equal Access + Differentiated Support", "समावेशी कक्षा = समान अवसर + आवश्यक सहयोग")),
            examTip = BiText("Always pick child-centered, constructive, inclusive options in pedagogy MCQs.", "शिक्षाशास्त्र प्रश्नों में हमेशा बाल-केंद्रित और समावेशी विकल्प चुनें।"),
            estimatedMinutes = 25
        )
    )

    val extraExamOverviews: List<GovtExamOverview> = listOf(
        GovtExamOverview(
            category = GovtExamCategory.UPSC,
            title = BiText("UPSC Civil Services", "UPSC सिविल सेवा"),
            subtitle = BiText("Prelims (GS + CSAT) • Mains • Interview • −1/3 Negative Marking", "प्रीलिम्स • मेंस • साक्षात्कार • 1/3 नेगेटिव मार्किंग"),
            stages = BiText("Prelims → Mains (9 Papers) → Personality Test", "प्रीलिम्स → मुख्य परीक्षा → साक्षात्कार"),
            syllabusTopics = listOf(
                BiText("History, Art & Culture, Geography & Environment", "इतिहास, कला व संस्कृति, भूगोल एवं पर्यावरण"),
                BiText("Indian Polity, Governance & International Relations", "भारतीय राजव्यवस्था, शासन एवं अंतर्राष्ट्रीय संबंध"),
                BiText("Economy, Science & Tech, Ethics & CSAT", "अर्थव्यवस्था, विज्ञान-प्रौद्योगिकी, नीतिशास्त्र व CSAT")
            ),
            eligibilityNote = BiText(
                "Graduate degree; verify latest age, attempts & dates on upsc.gov.in.",
                "स्नातक उपाधि; नवीनतम तिथि व योग्यता हेतु upsc.gov.in देखें।"
            ),
            lastUpdatedLabel = "Sample Reference • −0.33 per wrong in Prelims"
        ),
        GovtExamOverview(
            category = GovtExamCategory.ARMY,
            title = BiText("Indian Army / Agniveer", "भारतीय सेना / अग्निवीर"),
            subtitle = BiText("CEE Online Test • Physical & Medical • −0.25 Negative Marking", "CEE ऑनलाइन परीक्षा • फिजिकल व मेडिकल • −0.25 नेगेटिव"),
            stages = BiText("Online CEE → Physical Rally → Medical Test", "ऑनलाइन CEE → शारीरिक दक्षता → मेडिकल"),
            syllabusTopics = listOf(
                BiText("General Knowledge & Defence Current Affairs", "सामान्य ज्ञान एवं रक्षा समसामयिकी"),
                BiText("General Science (Physics, Chemistry, Biology)", "सामान्य विज्ञान (भौतिकी, रसायन, जीव)"),
                BiText("Arithmetic, Algebra & Logical Reasoning", "अंकगणित, बीजगणित व तर्कशक्ति")
            ),
            eligibilityNote = BiText(
                "Check latest trade-wise age & height rules on joinindianarmy.nic.in.",
                "ट्रेड-वार योग्यता व तिथियाँ joinindianarmy.nic.in पर जाँचें।"
            ),
            lastUpdatedLabel = "Sample Reference • −0.25 per wrong"
        ),
        GovtExamOverview(
            category = GovtExamCategory.MP_GROUP_2_4,
            title = BiText("MP Group 2 & Group 4", "MP ग्रुप 2 एवं ग्रुप 4"),
            subtitle = BiText("MPESB Combined Recruitment • No Negative Marking", "MPESB संयुक्त भर्ती • कोई नेगेटिव मार्किंग नहीं"),
            stages = BiText("Online Written CBT → Document Verification", "ऑनलाइन लिखित परीक्षा → दस्तावेज़ सत्यापन"),
            syllabusTopics = listOf(
                BiText("General Hindi, English & Science", "सामान्य हिंदी, अंग्रेज़ी एवं विज्ञान"),
                BiText("Quantitative Aptitude & Reasoning", "गणित एवं तर्कशक्ति"),
                BiText("MP GK, Computer & Management", "म.प्र. सामान्य ज्ञान, कंप्यूटर एवं प्रबंधन")
            ),
            eligibilityNote = BiText(
                "Verify latest post-wise rules and dates on esb.mp.gov.in.",
                "पद-वार योग्यता व तिथियाँ esb.mp.gov.in पर जाँचें।"
            ),
            lastUpdatedLabel = "Sample Reference • Check MPESB Notice"
        ),
        GovtExamOverview(
            category = GovtExamCategory.TEACHING,
            title = BiText("Teaching Exams (CTET / MPTET)", "शिक्षण परीक्षाएँ (CTET / MPTET)"),
            subtitle = BiText("Pedagogy, Languages, Maths/EVS/Subject • No Negative Marking", "बाल विकास, भाषा, विषय शिक्षाशास्त्र • नो नेगेटिव"),
            stages = BiText("Paper 1 (Classes 1–5) & Paper 2 (Classes 6–8) / Varg 1–3", "पेपर 1 (1–5) व पेपर 2 (6–8) / वर्ग 1–3"),
            syllabusTopics = listOf(
                BiText("Child Development & Inclusive Pedagogy", "बाल विकास एवं समावेशी शिक्षाशास्त्र"),
                BiText("Language I (Hindi) & Language II (English/Sanskrit)", "भाषा I (हिंदी) व भाषा II (अंग्रेज़ी/संस्कृत)"),
                BiText("EVS, Mathematics, Science or Social Studies", "पर्यावरण, गणित, विज्ञान या सामाजिक विज्ञान")
            ),
            eligibilityNote = BiText(
                "Check B.Ed/D.El.Ed eligibility on ctet.nic.in or esb.mp.gov.in.",
                "योग्यता नियम ctet.nic.in अथवा esb.mp.gov.in से जाँचें।"
            ),
            lastUpdatedLabel = "Sample Reference • Check Official Notice"
        )
    )

    val extraQuizzes: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q_c1_math_1",
            track = MainTrack.SCHOOL,
            filter = QuizFilter.SCHOOL,
            subject = BiText("Mathematics", "गणित"),
            prompt = BiText("How many ones make 1 ten?", "1 दहाई में कितनी इकाई होती हैं?"),
            options = listOf(BiText("5", "5"), BiText("10", "10"), BiText("15", "15"), BiText("20", "20")),
            correctIndex = 1,
            explanation = BiText("10 ones grouped together equal 1 ten.", "10 इकाइयाँ मिलकर 1 दहाई बनती हैं।")
        ),
        QuizQuestion(
            id = "q_upsc_1",
            track = MainTrack.GOVT,
            filter = QuizFilter.UPSC,
            subject = BiText("Polity", "राजव्यवस्था"),
            prompt = BiText(
                "Which Constitutional Amendment added 'Socialist' and 'Secular' to the Preamble?",
                "किस संविधान संशोधन द्वारा प्रस्तावना में 'समाजवादी' और 'पंथनिरपेक्ष' जोड़े गए?"
            ),
            options = listOf(
                BiText("24th Amendment", "24वाँ संशोधन"),
                BiText("42nd Amendment (1976)", "42वाँ संशोधन (1976)"),
                BiText("44th Amendment (1978)", "44वाँ संशोधन (1978)"),
                BiText("73rd Amendment (1992)", "73वाँ संशोधन (1992)")
            ),
            correctIndex = 1,
            explanation = BiText("The 42nd Amendment Act of 1976 added Socialist, Secular, and Integrity.", "42वें संशोधन 1976 ने ये शब्द जोड़े।")
        ),
        QuizQuestion(
            id = "q_upsc_2",
            track = MainTrack.GOVT,
            filter = QuizFilter.UPSC,
            subject = BiText("Economy", "अर्थव्यवस्था"),
            prompt = BiText(
                "Which body is responsible for framing Monetary Policy in India?",
                "भारत में मौद्रिक नीति (Monetary Policy) कौन तैयार करता है?"
            ),
            options = listOf(
                BiText("SEBI", "SEBI"),
                BiText("Reserve Bank of India (RBI)", "भारतीय रिज़र्व बैंक (RBI)"),
                BiText("NITI Aayog", "नीति आयोग"),
                BiText("Finance Commission", "वित्त आयोग")
            ),
            correctIndex = 1,
            explanation = BiText("RBI's Monetary Policy Committee (MPC) sets the repo rate and manages inflation.", "RBI की MPC मौद्रिक नीति तय करती है।")
        ),
        QuizQuestion(
            id = "q_army_1",
            track = MainTrack.GOVT,
            filter = QuizFilter.ARMY,
            subject = BiText("Defence GK", "रक्षा सामान्य ज्ञान"),
            prompt = BiText("On which date is Indian Army Day celebrated every year?", "भारतीय थल सेना दिवस प्रतिवर्ष कब मनाया जाता है?"),
            options = listOf(BiText("4 December", "4 दिसंबर"), BiText("8 October", "8 अक्टूबर"), BiText("15 January", "15 जनवरी"), BiText("26 July", "26 जुलाई")),
            correctIndex = 2,
            explanation = BiText("Indian Army Day is celebrated on 15 January every year.", "थल सेना दिवस 15 जनवरी को मनाया जाता है।")
        ),
        QuizQuestion(
            id = "q_army_2",
            track = MainTrack.GOVT,
            filter = QuizFilter.ARMY,
            subject = BiText("Science", "विज्ञान"),
            prompt = BiText("What is the SI unit of Force?", "बल (Force) का SI मात्रक क्या है?"),
            options = listOf(BiText("Joule", "जूल"), BiText("Watt", "वाट"), BiText("Newton", "न्यूटन"), BiText("Pascal", "पास्कल")),
            correctIndex = 2,
            explanation = BiText("Force = mass × acceleration, measured in Newtons (N).", "बल का SI मात्रक न्यूटन है।")
        ),
        QuizQuestion(
            id = "q_mpgrp_1",
            track = MainTrack.GOVT,
            filter = QuizFilter.MP_GROUP_2_4,
            subject = BiText("Computer", "कंप्यूटर"),
            prompt = BiText("Which symbol starts every formula in MS Excel?", "MS Excel में प्रत्येक फ़ॉर्मूला किस चिह्न से शुरू होता है?"),
            options = listOf(BiText("#", "#"), BiText("=", "="), BiText("@", "@"), BiText("&", "&")),
            correctIndex = 1,
            explanation = BiText("Excel formulas always start with the equals (=) sign.", "Excel सूत्र '=' चिह्न से शुरू होते हैं।")
        ),
        QuizQuestion(
            id = "q_mpgrp_2",
            track = MainTrack.GOVT,
            filter = QuizFilter.MP_GROUP_2_4,
            subject = BiText("Hindi", "हिंदी"),
            prompt = BiText("'विद्यालय' शब्द में कौन सी संधि है?", "'विद्यालय' शब्द में कौन सी संधि है?"),
            options = listOf(BiText("दीर्घ स्वर संधि", "दीर्घ स्वर संधि"), BiText("गुण स्वर संधि", "गुण स्वर संधि"), BiText("वृद्धि संधि", "वृद्धि संधि"), BiText("व्यंजन संधि", "व्यंजन संधि")),
            correctIndex = 0,
            explanation = BiText("विद्या + आलय = विद्यालय (आ + आ = आ) — दीर्घ स्वर संधि।", "विद्या + आलय = विद्यालय, यह दीर्घ स्वर संधि है।")
        ),
        QuizQuestion(
            id = "q_teach_1",
            track = MainTrack.GOVT,
            filter = QuizFilter.TEACHING,
            subject = BiText("Pedagogy", "शिक्षाशास्त्र"),
            prompt = BiText("Who proposed the concept of Zone of Proximal Development (ZPD)?", "समीपस्थ विकास क्षेत्र (ZPD) की अवधारणा किसने दी?"),
            options = listOf(BiText("B.F. Skinner", "बी.एफ. स्किनर"), BiText("Lev Vygotsky", "लेव वायगोत्स्की"), BiText("Ivan Pavlov", "इवान पावलोव"), BiText("Edward Thorndike", "एडवर्ड थार्नडाइक")),
            correctIndex = 1,
            explanation = BiText("Lev Vygotsky emphasized social learning, ZPD, and scaffolding.", "वायगोत्स्की ने ZPD व पाड़ का सिद्धांत दिया।")
        ),
        QuizQuestion(
            id = "q_teach_2",
            track = MainTrack.GOVT,
            filter = QuizFilter.TEACHING,
            subject = BiText("Pedagogy", "शिक्षाशास्त्र"),
            prompt = BiText("Inclusive education promotes:", "समावेशी शिक्षा किसे बढ़ावा देती है?"),
            options = listOf(
                BiText("Segregation by ability", "क्षमता अनुसार अलगाव"),
                BiText("Equal learning opportunities for all children", "सभी बच्चों को समान सीखने के अवसर"),
                BiText("Only textbook memorization", "केवल रटकर याद करना"),
                BiText("Excluding slow learners", "धीमे सीखने वालों को बाहर रखना")
            ),
            correctIndex = 1,
            explanation = BiText("Inclusive education ensures diverse learners thrive together in the same classroom.", "समावेशी शिक्षा सभी बच्चों की सहभागिता सुनिश्चित करती है।")
        )
    )
}
