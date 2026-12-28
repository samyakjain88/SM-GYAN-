package com.example.data

/**
 * Starter sample guides for Classes 6, 7, 8 and Other Boards so students from
 * Classes 6–12 have immediate offline foundation notes alongside live Gemini AI
 * tutoring. Every entry is strictly marked isSampleContent = true.
 */
object Classes6To8Catalog {
    val starterChapters: List<ChapterNote> = listOf(
        ChapterNote(
            id = "sch_6_math_1",
            track = MainTrack.SCHOOL,
            classLevel = 6,
            govtCategory = null,
            subject = BiText("Mathematics", "गणित"),
            chapterNumber = 1,
            title = BiText("Knowing Our Numbers & Place Value (Sample)", "संख्याओं की जानकारी व स्थानीय मान (सैंपल)"),
            summary = BiText(
                "Compare large numbers, understand Indian vs International place value systems, rounding off, and estimation tricks.",
                "बड़ी संख्याओं की तुलना, भारतीय व अंतर्राष्ट्रीय स्थानीय मान प्रणाली, सन्निकटन और अनुमान की सरल विधियाँ समझें।"
            ),
            keyPoints = listOf(
                BiText("Indian system uses commas as 3-2-2 (e.g., 12,34,567).", "भारतीय प्रणाली में अल्पविराम 3-2-2 के क्रम में लगते हैं।"),
                BiText("1 Lakh = 100 Thousand; 1 Crore = 10 Million.", "1 लाख = 100 हज़ार; 1 करोड़ = 10 मिलियन।")
            ),
            formulas = listOf(
                BiText("Place Value = Digit × Position Value", "स्थानीय मान = अंक × स्थान का मान")
            ),
            examTip = BiText("Always write digits under exact place value columns while adding or subtracting.", "जोड़ या घटाव करते समय अंकों को ठीक स्थानीय मान के नीचे लिखें।"),
            estimatedMinutes = 18,
            isSampleContent = true,
            supportedBoards = listOf(BoardType.MP_BOARD, BoardType.CBSE, BoardType.OTHER)
        ),
        ChapterNote(
            id = "sch_6_sci_1",
            track = MainTrack.SCHOOL,
            classLevel = 6,
            govtCategory = null,
            subject = BiText("Science", "विज्ञान"),
            chapterNumber = 1,
            title = BiText("Components of Food & Balanced Diet (Sample)", "भोजन के घटक व संतुलित आहार (सैंपल)"),
            summary = BiText(
                "Learn the roles of carbohydrates, proteins, fats, vitamins, minerals, water, and roughage in keeping us healthy.",
                "कार्बोहाइड्रेट, प्रोटीन, वसा, विटामिन, खनिज, जल और रूक्षांश की हमारे स्वास्थ्य में भूमिका जानें।"
            ),
            keyPoints = listOf(
                BiText("Carbohydrates and fats are energy-giving foods.", "कार्बोहाइड्रेट और वसा ऊर्जा देने वाले भोजन हैं।"),
                BiText("Proteins help in body growth and tissue repair.", "प्रोटीन शरीर की वृद्धि और मरम्मत में सहायक होते हैं।")
            ),
            formulas = listOf(
                BiText("Balanced Diet = All Nutrients in Right Proportion", "संतुलित आहार = सभी पोषक तत्व उचित मात्रा में")
            ),
            examTip = BiText("Remember common vitamin deficiency matches like Vitamin C (Scurvy) and Vitamin D (Rickets).", "विटामिन कमी से होने वाले रोग (जैसे C: स्कर्वी, D: रिकेट्स) जरूर दोहराएँ।"),
            estimatedMinutes = 16,
            isSampleContent = true,
            supportedBoards = listOf(BoardType.MP_BOARD, BoardType.CBSE, BoardType.OTHER)
        ),
        ChapterNote(
            id = "sch_7_math_1",
            track = MainTrack.SCHOOL,
            classLevel = 7,
            govtCategory = null,
            subject = BiText("Mathematics", "गणित"),
            chapterNumber = 1,
            title = BiText("Integers & Sign Rules (Sample)", "पूर्णांक व चिन्ह नियम (सैंपल)"),
            summary = BiText(
                "Master positive and negative integers on the number line, addition/subtraction, and multiplication sign rules.",
                "संख्या रेखा पर धनात्मक व ऋणात्मक पूर्णांक, जोड़-घटाव और गुणा के चिन्ह नियमों का अभ्यास करें।"
            ),
            keyPoints = listOf(
                BiText("Product of two like signs is positive (+); unlike signs is negative (-).", "समान चिन्हों का गुणनफल धनात्मक (+) और विपरीत चिन्हों का ऋणात्मक (-) होता है।"),
                BiText("Zero is neither positive nor negative.", "शून्य न तो धनात्मक है और न ही ऋणात्मक।")
            ),
            formulas = listOf(
                BiText("(-) × (-) = (+) | (-) × (+) = (-)", "(-) × (-) = (+) | (-) × (+) = (-)")
            ),
            examTip = BiText("Double-check bracket signs before simplifying long expressions.", "बड़े प्रश्नों में कोष्ठक के चिन्ह पहले ध्यान से जाँचें।"),
            estimatedMinutes = 18,
            isSampleContent = true,
            supportedBoards = listOf(BoardType.MP_BOARD, BoardType.CBSE, BoardType.OTHER)
        ),
        ChapterNote(
            id = "sch_7_sci_1",
            track = MainTrack.SCHOOL,
            classLevel = 7,
            govtCategory = null,
            subject = BiText("Science", "विज्ञान"),
            chapterNumber = 1,
            title = BiText("Nutrition in Plants & Photosynthesis (Sample)", "पादपों में पोषण व प्रकाश संश्लेषण (सैंपल)"),
            summary = BiText(
                "Understand autotrophic vs heterotrophic nutrition and how green leaves prepare food using sunlight, water, and CO₂.",
                "स्वपोषी व विषमपोषी पोषण और हरे पौधों द्वारा प्रकाश संश्लेषण की प्रक्रिया को सरलता से समझें।"
            ),
            keyPoints = listOf(
                BiText("Chlorophyll traps sunlight energy inside leaf cells.", "क्लोरोफिल सूर्य के प्रकाश की ऊर्जा को अवशोषित करता है।"),
                BiText("Oxygen (O₂) is released as a vital by-product.", "इस प्रक्रिया में ऑक्सीजन (O₂) बाहर निकलती है।")
            ),
            formulas = listOf(
                BiText("6CO₂ + 6H₂O → C₆H₁₂O₆ + 6O₂ (Sunlight & Chlorophyll)", "6CO₂ + 6H₂O → C₆H₁₂O₆ + 6O₂ (सूर्यप्रकाश व क्लोरोफिल)")
            ),
            examTip = BiText("Practice drawing and labeling leaf stomata for short science questions.", "लघु प्रश्नों के लिए पत्ती के रंध्र (स्टोमेटा) का नामांकित चित्र अभ्यास करें।"),
            estimatedMinutes = 20,
            isSampleContent = true,
            supportedBoards = listOf(BoardType.MP_BOARD, BoardType.CBSE, BoardType.OTHER)
        ),
        ChapterNote(
            id = "sch_8_math_1",
            track = MainTrack.SCHOOL,
            classLevel = 8,
            govtCategory = null,
            subject = BiText("Mathematics", "गणित"),
            chapterNumber = 1,
            title = BiText("Linear Equations in One Variable (Sample)", "एक चर वाले रैखिक समीकरण (सैंपल)"),
            summary = BiText(
                "Solve real-life word problems by forming simple algebraic equations and applying transposition correctly.",
                "दैनिक जीवन के प्रश्नों को सरल समीकरण बनाकर पक्षांतरण विधि से हल करना सीखें।"
            ),
            keyPoints = listOf(
                BiText("Moving + across '=' changes it to -, and × changes to ÷.", "'=' के दूसरी ओर ले जाने पर + का - और × का ÷ हो जाता है।"),
                BiText("Always verify your answer by substituting back into LHS and RHS.", "हमेशा उत्तर को बाएँ और दाएँ पक्ष में रखकर जाँचें।")
            ),
            formulas = listOf(
                BiText("ax + b = c → x = (c - b) / a (a ≠ 0)", "ax + b = c → x = (c - b) / a (a ≠ 0)")
            ),
            examTip = BiText("Define the unknown clearly as 'Let x = ...' before forming the equation.", "समीकरण बनाने से पहले अज्ञात राशि को स्पष्ट मानें।"),
            estimatedMinutes = 20,
            isSampleContent = true,
            supportedBoards = listOf(BoardType.MP_BOARD, BoardType.CBSE, BoardType.OTHER)
        ),
        ChapterNote(
            id = "sch_8_sci_1",
            track = MainTrack.SCHOOL,
            classLevel = 8,
            govtCategory = null,
            subject = BiText("Science", "विज्ञान"),
            chapterNumber = 1,
            title = BiText("Force and Pressure (Sample)", "बल तथा दाब (सैंपल)"),
            summary = BiText(
                "Explore contact and non-contact forces, how force changes motion or shape, and why pressure depends on area.",
                "संपर्क व असंपर्क बल, बल के प्रभाव और क्षेत्रफल के अनुसार दाब में परिवर्तन को समझें।"
            ),
            keyPoints = listOf(
                BiText("Smaller contact area produces higher pressure for the same force.", "समान बल पर कम क्षेत्रफल से अधिक दाब उत्पन्न होता है।"),
                BiText("SI unit of Force is Newton (N); Pressure is Pascal (Pa = N/m²).", "बल का SI मात्रक न्यूटन (N) और दाब का पास्कल (Pa) है।")
            ),
            formulas = listOf(
                BiText("Pressure (P) = Force (F) ÷ Area (A)", "दाब (P) = बल (F) ÷ क्षेत्रफल (A)")
            ),
            examTip = BiText("Use everyday examples like sharp knives and broad school-bag straps.", "तेज़ चाकू और चौड़ी स्कूल-बैग पट्टियों जैसे दैनिक उदाहरण लिखें।"),
            estimatedMinutes = 18,
            isSampleContent = true,
            supportedBoards = listOf(BoardType.MP_BOARD, BoardType.CBSE, BoardType.OTHER)
        )
    )
}
