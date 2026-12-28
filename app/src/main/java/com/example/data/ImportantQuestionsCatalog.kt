package com.example.data

/**
 * Curated bilingual sample Important Questions catalog for Classes 9–12 (MP Board & CBSE)
 * and high-yield exam revision. Every bundled entry is explicitly marked SAMPLE_PRACTICE
 * so SM GYAN never falsely claims official exam paper status.
 */
object ImportantQuestionsCatalog {

    val bundledItems: List<ImportantQuestionItem> = listOf(
        // --- Class 9 ---
        ImportantQuestionItem(
            id = "imp_9_sci_motion_short",
            board = BoardType.MP_BOARD,
            classLevel = 9,
            subject = BiText("Science", "विज्ञान"),
            chapter = BiText("Motion", "गति"),
            type = ImportantQuestionType.SHORT_ANSWER,
            question = BiText(
                "Differentiate between Speed and Velocity with SI units.",
                "चाल और वेग में अंतर लिखिए तथा उनके SI मात्रक बताइए।"
            ),
            answer = BiText(
                "Speed is distance travelled per unit time (scalar, always ≥ 0). Velocity is displacement per unit time (vector, has direction and can be 0 or negative). SI unit of both is m/s.",
                "चाल प्रति इकाई समय में तय की गई दूरी है (अदिश राशि, सदैव ≥ 0)। वेग प्रति इकाई समय में हुआ विस्थापन है (सदिश राशि, इसमें दिशा होती है और यह शून्य या ऋणात्मक भी हो सकता है)। दोनों का SI मात्रक m/s है।"
            ),
            explanation = BiText(
                "Remember: distance ≥ |displacement|, so average speed ≥ |average velocity|.",
                "याद रखें: दूरी सदैव |विस्थापन| से अधिक या बराबर होती है।"
            ),
            marks = 3,
            provenance = ContentProvenance.SAMPLE_PRACTICE,
            sourceLabel = "Sample Practice • Class 9 Revision"
        ),
        ImportantQuestionItem(
            id = "imp_9_math_poly_mcq",
            board = BoardType.CBSE,
            classLevel = 9,
            subject = BiText("Mathematics", "गणित"),
            chapter = BiText("Polynomials", "बहुपद"),
            type = ImportantQuestionType.MCQ,
            question = BiText(
                "What is the degree of the non-zero constant polynomial 7?",
                "अशून्य अचर बहुपद 7 की घात क्या है?"
            ),
            answer = BiText("0", "0"),
            explanation = BiText(
                "Because 7 = 7 × x⁰, the highest exponent of the variable is 0.",
                "चूँकि 7 = 7 × x⁰ होता है, इसलिए चर की अधिकतम घात 0 है।"
            ),
            options = listOf(BiText("0", "0"), BiText("1", "1"), BiText("7", "7"), BiText("Not defined", "परिभाषित नहीं")),
            correctIndex = 0,
            marks = 1,
            provenance = ContentProvenance.SAMPLE_PRACTICE,
            sourceLabel = "Sample Practice • Verify NCERT"
        ),
        ImportantQuestionItem(
            id = "imp_9_sci_formula",
            board = BoardType.MP_BOARD,
            classLevel = 9,
            subject = BiText("Science", "विज्ञान"),
            chapter = BiText("Motion", "गति"),
            type = ImportantQuestionType.FORMULA_DEFINITION,
            question = BiText(
                "Three Equations of Uniformly Accelerated Motion",
                "एकसमान त्वरित गति के तीनों समीकरण"
            ),
            answer = BiText(
                "1) v = u + at\n2) s = ut + ½at²\n3) v² - u² = 2as\n(u = initial velocity, v = final velocity, a = acceleration, t = time, s = displacement)",
                "1) v = u + at\n2) s = ut + ½at²\n3) v² - u² = 2as\n(u = प्रारंभिक वेग, v = अंतिम वेग, a = त्वरण, t = समय, s = विस्थापन)"
            ),
            marks = 3,
            provenance = ContentProvenance.SAMPLE_PRACTICE,
            sourceLabel = "Sample Practice • Core Formulas"
        ),

        // --- Class 10 ---
        ImportantQuestionItem(
            id = "imp_10_math_quad_long",
            board = BoardType.MP_BOARD,
            classLevel = 10,
            subject = BiText("Mathematics", "गणित"),
            chapter = BiText("Quadratic Equations", "द्विघात समीकरण"),
            type = ImportantQuestionType.LONG_ANSWER,
            question = BiText(
                "Explain the nature of roots of ax² + bx + c = 0 (a ≠ 0) using the discriminant D = b² - 4ac, and solve 2x² - 7x + 3 = 0.",
                "विविक्तकर D = b² - 4ac के आधार पर ax² + bx + c = 0 (a ≠ 0) के मूलों की प्रकृति समझाइए तथा 2x² - 7x + 3 = 0 को हल कीजिए।"
            ),
            answer = BiText(
                "Discriminant D = b² - 4ac:\n• If D > 0 → Two distinct real roots.\n• If D = 0 → Two equal real roots (-b/2a).\n• If D < 0 → No real roots.\n\nFor 2x² - 7x + 3 = 0: a = 2, b = -7, c = 3\nD = (-7)² - 4(2)(3) = 49 - 24 = 25 > 0\nx = (7 ± √25) / 4 = (7 ± 5) / 4\nRoots: x = 3 and x = 1/2.",
                "विविक्तकर D = b² - 4ac:\n• यदि D > 0 → दो भिन्न वास्तविक मूल।\n• यदि D = 0 → दो बराबर वास्तविक मूल (-b/2a)।\n• यदि D < 0 → कोई वास्तविक मूल नहीं।\n\n2x² - 7x + 3 = 0 के लिए: a = 2, b = -7, c = 3\nD = (-7)² - 4(2)(3) = 49 - 24 = 25 > 0\nx = (7 ± √25) / 4 = (7 ± 5) / 4\nमूल: x = 3 और x = 1/2।"
            ),
            marks = 4,
            provenance = ContentProvenance.SAMPLE_PRACTICE,
            sourceLabel = "Sample Practice • Class 10 Board Prep"
        ),
        ImportantQuestionItem(
            id = "imp_10_sci_ohm_short",
            board = BoardType.MP_BOARD,
            classLevel = 10,
            subject = BiText("Science", "विज्ञान"),
            chapter = BiText("Electricity", "विद्युत"),
            type = ImportantQuestionType.SHORT_ANSWER,
            question = BiText(
                "State Ohm's Law and define 1 Ohm.",
                "ओम का नियम लिखिए तथा 1 ओम को परिभाषित कीजिए।"
            ),
            answer = BiText(
                "At constant temperature, potential difference (V) across a conductor is directly proportional to current (I): V = I × R.\n1 Ohm: When 1 Volt potential difference produces 1 Ampere current, the resistance is 1 Ohm (1 Ω = 1 V/A).",
                "नियत ताप पर किसी चालक के सिरों के बीच विभवांतर (V) उसमें प्रवाहित धारा (I) के समानुपाती होता है: V = I × R।\n1 ओम: जब 1 वोल्ट विभवांतर से 1 ऐम्पियर धारा प्रवाहित हो, तो प्रतिरोध 1 ओम कहलाता है (1 Ω = 1 V/A)।"
            ),
            marks = 3,
            provenance = ContentProvenance.SAMPLE_PRACTICE,
            sourceLabel = "Sample Practice • Class 10 Science"
        ),
        ImportantQuestionItem(
            id = "imp_10_sci_res_mcq",
            board = BoardType.CBSE,
            classLevel = 10,
            subject = BiText("Science", "विज्ञान"),
            chapter = BiText("Electricity", "विद्युत"),
            type = ImportantQuestionType.MCQ,
            question = BiText(
                "If two 6 Ω resistors are connected in parallel, what is the equivalent resistance?",
                "यदि 6 Ω के दो प्रतिरोधक समानांतर क्रम में जोड़े जाएँ, तो तुल्य प्रतिरोध क्या होगा?"
            ),
            answer = BiText("3 Ω", "3 Ω"),
            explanation = BiText(
                "1/Rp = 1/6 + 1/6 = 2/6 = 1/3 → Rp = 3 Ω.",
                "1/Rp = 1/6 + 1/6 = 2/6 = 1/3 → Rp = 3 Ω।"
            ),
            options = listOf(BiText("12 Ω", "12 Ω"), BiText("6 Ω", "6 Ω"), BiText("3 Ω", "3 Ω"), BiText("1.5 Ω", "1.5 Ω")),
            correctIndex = 2,
            marks = 1,
            provenance = ContentProvenance.SAMPLE_PRACTICE,
            sourceLabel = "Sample Practice • CBSE/MP Board"
        ),
        ImportantQuestionItem(
            id = "imp_10_math_mistake",
            board = BoardType.MP_BOARD,
            classLevel = 10,
            subject = BiText("Mathematics", "गणित"),
            chapter = BiText("Trigonometry", "त्रिकोणमिति"),
            type = ImportantQuestionType.COMMON_MISTAKE,
            question = BiText(
                "Common Trap: sin(A + B) vs sin A + sin B",
                "सामान्य गलती: sin(A + B) बनाम sin A + sin B"
            ),
            answer = BiText(
                "WRONG: sin(A + B) = sin A + sin B.\nRIGHT: sin(30° + 60°) = sin 90° = 1, whereas sin 30° + sin 60° = 0.5 + 0.866 ≈ 1.366. Always check by plugging standard angles!",
                "गलत: sin(A + B) = sin A + sin B।\nसही: sin(30° + 60°) = sin 90° = 1, जबकि sin 30° + sin 60° = 0.5 + 0.866 ≈ 1.366। हमेशा मानक कोण रखकर जाँचें!"
            ),
            marks = 2,
            provenance = ContentProvenance.SAMPLE_PRACTICE,
            sourceLabel = "Sample Practice • Common Exam Mistake"
        ),
        ImportantQuestionItem(
            id = "imp_10_sci_rev",
            board = BoardType.MP_BOARD,
            classLevel = 10,
            subject = BiText("Science", "विज्ञान"),
            chapter = BiText("Chemical Reactions", "रासायनिक अभिक्रियाएँ"),
            type = ImportantQuestionType.REVISION,
            question = BiText(
                "Quick Check: Why should chemical equations be balanced?",
                "त्वरित रिवीज़न: रासायनिक समीकरण को संतुलित करना क्यों आवश्यक है?"
            ),
            answer = BiText(
                "To obey the Law of Conservation of Mass — total mass (and number of atoms of each element) before and after a reaction must remain equal.",
                "द्रव्यमान संरक्षण के नियम का पालन करने के लिए — अभिक्रिया से पहले और बाद में प्रत्येक तत्व के परमाणुओं की संख्या समान रहनी चाहिए।"
            ),
            marks = 2,
            provenance = ContentProvenance.SAMPLE_PRACTICE,
            sourceLabel = "Sample Practice • Revision Q"
        ),
        ImportantQuestionItem(
            id = "imp_10_math_ap_formula",
            board = BoardType.CBSE,
            classLevel = 10,
            subject = BiText("Mathematics", "गणित"),
            chapter = BiText("Arithmetic Progressions", "समांतर श्रेढ़ी"),
            type = ImportantQuestionType.FORMULA_DEFINITION,
            question = BiText(
                "Key Formulas for Arithmetic Progression (AP)",
                "समांतर श्रेढ़ी (AP) के मुख्य सूत्र"
            ),
            answer = BiText(
                "• nth term: aₙ = a + (n - 1)d\n• Sum of n terms: Sₙ = (n/2) × [2a + (n - 1)d] = (n/2)(a + l)\n• Common difference: d = a₂ - a₁",
                "• nवाँ पद: aₙ = a + (n - 1)d\n• n पदों का योग: Sₙ = (n/2) × [2a + (n - 1)d] = (n/2)(a + l)\n• सार्व अंतर: d = a₂ - a₁"
            ),
            marks = 2,
            provenance = ContentProvenance.SAMPLE_PRACTICE,
            sourceLabel = "Sample Practice • Formula Sheet"
        ),

        // --- Class 11 ---
        ImportantQuestionItem(
            id = "imp_11_phy_newton_short",
            board = BoardType.MP_BOARD,
            classLevel = 11,
            subject = BiText("Physics", "भौतिकी"),
            chapter = BiText("Laws of Motion", "गति के नियम"),
            type = ImportantQuestionType.SHORT_ANSWER,
            question = BiText(
                "State Newton's Second Law of Motion and derive F = ma.",
                "न्यूटन के गति का द्वितीय नियम लिखिए और F = ma सिद्ध कीजिए।"
            ),
            answer = BiText(
                "The rate of change of momentum is directly proportional to applied unbalanced force: F ∝ d(mv)/dt. For constant mass m, F = k·m·(dv/dt) = k·m·a. In SI units k = 1, hence F = ma.",
                "संवेग में परिवर्तन की दर आरोपित असंतुलित बल के समानुपाती होती है: F ∝ d(mv)/dt। नियत द्रव्यमान m के लिए F = k·m·a। SI मात्रकों में k = 1, अतः F = ma।"
            ),
            marks = 3,
            provenance = ContentProvenance.SAMPLE_PRACTICE,
            sourceLabel = "Sample Practice • Class 11 Physics"
        ),
        ImportantQuestionItem(
            id = "imp_11_chem_mole_mistake",
            board = BoardType.CBSE,
            classLevel = 11,
            subject = BiText("Chemistry", "रसायन विज्ञान"),
            chapter = BiText("Some Basic Concepts", "रसायन की मूल अवधारणाएँ"),
            type = ImportantQuestionType.COMMON_MISTAKE,
            question = BiText(
                "Common Trap: Molarity vs Molality with Temperature",
                "सामान्य गलती: मोलरता बनाम मोललता पर ताप का प्रभाव"
            ),
            answer = BiText(
                "Molarity (M = mol / L of solution) depends on volume, so it CHANGES with temperature. Molality (m = mol / kg of solvent) depends on mass, so it is INDEPENDENT of temperature.",
                "मोलरता (M = विलेय के मोल / विलयन का आयतन L में) आयतन पर निर्भर करती है, अतः ताप बदलने पर बदल जाती है। मोललता (m = मोल / विलायक का द्रव्यमान kg में) ताप से स्वतंत्र रहती है।"
            ),
            marks = 2,
            provenance = ContentProvenance.SAMPLE_PRACTICE,
            sourceLabel = "Sample Practice • Common Exam Mistake"
        ),

        // --- Class 12 ---
        ImportantQuestionItem(
            id = "imp_12_phy_coulomb_long",
            board = BoardType.MP_BOARD,
            classLevel = 12,
            subject = BiText("Physics", "भौतिकी"),
            chapter = BiText("Electrostatics", "स्थिर वैद्युतिकी"),
            type = ImportantQuestionType.LONG_ANSWER,
            question = BiText(
                "State Coulomb's Law, write its formula in vacuum, and give the SI unit and value of ε₀.",
                "कूलॉम का नियम लिखिए, निर्वात में सूत्र बताइए तथा ε₀ का SI मात्रक व मान लिखिए।"
            ),
            answer = BiText(
                "The electrostatic force between two stationary point charges q₁ and q₂ separated by distance r in vacuum is:\nF = (1 / 4πε₀) × (|q₁q₂| / r²)\nwhere 1 / 4πε₀ ≈ 9 × 10⁹ N·m²/C² and permittivity of free space ε₀ ≈ 8.854 × 10⁻¹² C²/(N·m²).",
                "निर्वात में r दूरी पर स्थित दो बिंदु आवेशों q₁ व q₂ के बीच वैद्युत बल:\nF = (1 / 4πε₀) × (|q₁q₂| / r²)\nजहाँ 1 / 4πε₀ ≈ 9 × 10⁹ N·m²/C² और निर्वात की विद्युतशीलता ε₀ ≈ 8.854 × 10⁻¹² C²/(N·m²)।"
            ),
            marks = 4,
            provenance = ContentProvenance.SAMPLE_PRACTICE,
            sourceLabel = "Sample Practice • Class 12 Physics"
        ),
        ImportantQuestionItem(
            id = "imp_12_math_deriv_mcq",
            board = BoardType.CBSE,
            classLevel = 12,
            subject = BiText("Mathematics", "गणित"),
            chapter = BiText("Calculus — Continuity & Differentiability", "कलन — अवकलनीयता"),
            type = ImportantQuestionType.MCQ,
            question = BiText(
                "What is d/dx (e^(2x))?",
                "d/dx (e^(2x)) का मान क्या है?"
            ),
            answer = BiText("2e^(2x)", "2e^(2x)"),
            explanation = BiText(
                "By chain rule: derivative of e^u is e^u · (du/dx) = e^(2x) · 2.",
                "शृंखला नियम से: d/dx(e^u) = e^u · (du/dx) = 2e^(2x)।"
            ),
            options = listOf(BiText("e^(2x)", "e^(2x)"), BiText("2e^(2x)", "2e^(2x)"), BiText("e^x", "e^x"), BiText("2xe^(2x)", "2xe^(2x)")),
            correctIndex = 1,
            marks = 1,
            provenance = ContentProvenance.SAMPLE_PRACTICE,
            sourceLabel = "Sample Practice • Class 12 Maths"
        ),
        ImportantQuestionItem(
            id = "imp_12_com_fayol_rev",
            board = BoardType.MP_BOARD,
            classLevel = 12,
            subject = BiText("Business Studies", "व्यवसाय अध्ययन"),
            chapter = BiText("Principles of Management", "प्रबंध के सिद्धांत"),
            type = ImportantQuestionType.REVISION,
            question = BiText(
                "Distinguish briefly between Unity of Command and Unity of Direction.",
                "आदेश की एकता और निर्देश की एकता में संक्षिप्त अंतर बताइए।"
            ),
            answer = BiText(
                "Unity of Command prevents confusion for an individual employee (one boss per employee). Unity of Direction aligns the whole team toward one common goal (one head, one plan).",
                "आदेश की एकता प्रत्येक कर्मचारी को केवल एक अधिकारी से आदेश सुनिश्चित करती है। निर्देश की एकता समान उद्देश्य वाली सभी क्रियाओं के लिए एक प्रमुख व एक योजना पर बल देती है।"
            ),
            marks = 3,
            provenance = ContentProvenance.SAMPLE_PRACTICE,
            sourceLabel = "Sample Practice • Class 12 Commerce"
        )
    )
}
